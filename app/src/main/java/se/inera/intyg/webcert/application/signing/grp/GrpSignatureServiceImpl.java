/*
 * Copyright (C) 2026 Inera AB (http://www.inera.se)
 *
 * This file is part of sklintyg (https://github.com/sklintyg).
 *
 * sklintyg is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * sklintyg is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package se.inera.intyg.webcert.application.signing.grp;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Hex;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import se.inera.intyg.common.support.common.enumerations.SignaturTyp;
import se.inera.intyg.common.support.modules.registry.IntygModuleRegistry;
import se.inera.intyg.webcert.application.certificate.signed.IntygService;
import se.inera.intyg.webcert.application.signing.BaseSignatureService;
import se.inera.intyg.webcert.application.signing.csintegration.FinalizedCertificateSignature;
import se.inera.intyg.webcert.application.signing.csintegration.SignCertificateService;
import se.inera.intyg.webcert.application.signing.grp.dto.GrpOrderResponse;
import se.inera.intyg.webcert.application.signing.grp.dto.IntygGRPSignature;
import se.inera.intyg.webcert.application.signing.grp.factory.GrpCollectPollerFactory;
import se.inera.intyg.webcert.application.signing.model.SignMethod;
import se.inera.intyg.webcert.application.signing.model.SignaturBiljett;
import se.inera.intyg.webcert.application.signing.model.SignaturStatus;
import se.inera.intyg.webcert.application.signing.tracker.RedisTicketTracker;
import se.inera.intyg.webcert.application.user.dto.WebCertUser;
import se.inera.intyg.webcert.infrastructure.persistence.utkast.model.Signatur;
import se.inera.intyg.webcert.infrastructure.persistence.utkast.model.Utkast;
import se.inera.intyg.webcert.infrastructure.persistence.utkast.repository.UtkastRepository;

@Slf4j
@Service
public class GrpSignatureServiceImpl extends BaseSignatureService implements GrpSignatureService {

  @Qualifier("grpTaskExecutor") private final ThreadPoolTaskExecutor taskExecutor;

  private final GrpCollectPollerFactory grpCollectPollerFactory;
  private final SignCertificateService signCertificateService;
  private final GrpRestService grpRestService;

  public GrpSignatureServiceImpl(
      UtkastRepository utkastRepository,
      IntygModuleRegistry moduleRegistry,
      IntygService intygService,
      RedisTicketTracker redisTicketTracker,
      @Qualifier("grpTaskExecutor") ThreadPoolTaskExecutor taskExecutor,
      GrpCollectPollerFactory grpCollectPollerFactory,
      SignCertificateService signCertificateService,
      GrpRestService grpRestService) {
    super(utkastRepository, moduleRegistry, intygService, redisTicketTracker);
    this.taskExecutor = taskExecutor;
    this.grpCollectPollerFactory = grpCollectPollerFactory;
    this.signCertificateService = signCertificateService;
    this.grpRestService = grpRestService;
  }

  @Override
  public SignaturBiljett skapaSigneringsBiljettMedDigest(
      String intygsId,
      String intygsTyp,
      long version,
      Optional<String> intygJson,
      SignMethod signMethod,
      String ticketId,
      String userIpAddress,
      String certificateXml) {
    final var jsonData = intygJson.orElse(null);
    final var hash = intygJson.map(this::createHash).orElse(null);
    final var intygGRPSignature = new IntygGRPSignature(jsonData, hash);
    final var biljett =
        SignaturBiljett.SignaturBiljettBuilder.aSignaturBiljett(
                UUID.randomUUID().toString(), SignaturTyp.PKCS7, signMethod)
            .withIntygsId(intygsId)
            .withVersion(version)
            .withIntygSignature(intygGRPSignature)
            .withStatus(SignaturStatus.BEARBETAR)
            .withSkapad(LocalDateTime.now())
            .withHash(intygGRPSignature.getSigningData())
            .withUserIpAddress(userIpAddress)
            .build();

    redisTicketTracker.trackBiljett(biljett);
    return biljett;
  }

  @Override
  public void startGrpCollectPoller(String personId, SignaturBiljett signaturBiljett) {
    final var orderResponse = grpRestService.init(personId, signaturBiljett);
    log.info(
        "Grp sign initiated for certificateId '{}' with transactionId: '{}'.",
        signaturBiljett.getIntygsId(),
        orderResponse.getTransactionId());
    updateTicketProperties(signaturBiljett, orderResponse);
    updateTicketTracker(signaturBiljett, orderResponse);
    validateOrderResponseId(signaturBiljett.getTicketId(), orderResponse.getTransactionId());
    startAsyncCollectPoller(orderResponse.getRefId(), orderResponse.getTransactionId());
  }

  private void validateOrderResponseId(String requestId, String responseId) {
    if (!requestId.equals(responseId)) {
      throw new IllegalStateException(
          "GrpOrderResponse transactionId did not match GrpOrderRequest transactionId.");
    }
  }

  @Override
  public SignaturBiljett finalizeSignature(
      SignaturBiljett biljett,
      byte[] signatur,
      String certifikat,
      Utkast utkast,
      WebCertUser user) {
    SignaturBiljett sb =
        finalizePkcs7Signature(user, biljett, new String(signatur, StandardCharsets.UTF_8), utkast);
    return redisTicketTracker.updateStatus(sb.getTicketId(), sb.getStatus());
  }

  @Override
  public FinalizedCertificateSignature finalizeSignatureForCS(
      SignaturBiljett ticket, byte[] signatur, String certifikat) {
    final var certificate =
        signCertificateService.signWithoutSignature(ticket.getIntygsId(), ticket.getVersion());
    ticket.setStatus(SignaturStatus.SIGNERAD);

    redisTicketTracker.updateStatus(ticket.getTicketId(), ticket.getStatus());

    return FinalizedCertificateSignature.builder()
        .certificate(certificate)
        .signaturBiljett(ticket)
        .build();
  }

  private void updateTicketProperties(SignaturBiljett ticket, GrpOrderResponse response) {
    ticket.setAutoStartToken(response.getAutoStartToken());
    ticket.setQrStartToken(response.getQrStartToken());
    ticket.setQrStartSecret(response.getQrStartSecret());
  }

  private void updateTicketTracker(SignaturBiljett ticket, GrpOrderResponse response) {
    final var ticketId = ticket.getTicketId();
    redisTicketTracker.updateAutoStartToken(ticketId, response.getAutoStartToken());
    redisTicketTracker.updateQrCodeProperties(
        ticketId, response.getQrStartToken(), response.getQrStartSecret());
  }

  // Used for BankID / Mobilt BankID.
  private SignaturBiljett finalizePkcs7Signature(
      WebCertUser user, SignaturBiljett biljett, String rawSignature, Utkast utkast) {
    final var payloadJson = biljett.getIntygSignature().getIntygJson();
    checkIntysId(utkast, biljett);
    checkVersion(utkast, biljett);

    Signatur signatur =
        new Signatur(
            biljett.getSkapad(),
            user.getHsaId(),
            biljett.getIntygsId(),
            payloadJson,
            biljett.getHash(),
            rawSignature,
            SignaturTyp.PKCS7);
    Utkast savedUtkast = updateAndSaveUtkast(utkast, payloadJson, signatur, user);

    // Send to Intygstjanst
    intygService.storeIntyg(savedUtkast);

    // If all good, change status of ticket
    biljett.setStatus(SignaturStatus.SIGNERAD);

    return biljett;
  }

  private void startAsyncCollectPoller(String refId, String transactionId) {
    final var collectTask = grpCollectPollerFactory.getInstance();
    collectTask.setRefId(refId);
    collectTask.setTransactionId(transactionId);
    collectTask.setMdcContextMap(MDC.getCopyOfContextMap());
    collectTask.setSecurityContext(SecurityContextHolder.getContext());
    taskExecutor.execute(collectTask);
  }

  private String createHash(String payload) {
    try {
      MessageDigest sha = MessageDigest.getInstance("SHA-256");
      sha.update(payload.getBytes(StandardCharsets.UTF_8));
      byte[] digest = sha.digest();
      return new String(Hex.encodeHex(digest));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException(e);
    }
  }
}
