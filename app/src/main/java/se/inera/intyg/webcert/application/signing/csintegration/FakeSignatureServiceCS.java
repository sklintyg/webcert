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
package se.inera.intyg.webcert.application.signing.csintegration;

import java.nio.charset.StandardCharsets;
import java.security.cert.CertificateEncodingException;
import java.util.Base64;
import org.springframework.stereotype.Service;
import se.inera.intyg.common.support.modules.registry.IntygModuleRegistry;
import se.inera.intyg.webcert.application.certificate.signed.IntygService;
import se.inera.intyg.webcert.application.common.exception.WebCertServiceErrorCodeEnum;
import se.inera.intyg.webcert.application.common.exception.WebCertServiceException;
import se.inera.intyg.webcert.application.signing.BaseXMLSignatureService;
import se.inera.intyg.webcert.application.signing.tracker.RedisTicketTracker;
import se.inera.intyg.webcert.application.signing.xmldsig.UtkastModelToXMLConverter;
import se.inera.intyg.webcert.infrastructure.persistence.utkast.repository.UtkastRepository;
import se.inera.intyg.webcert.infrastructure.xmldsig.service.FakeSignatureService;
import se.inera.intyg.webcert.infrastructure.xmldsig.service.PrepareSignatureService;
import se.inera.intyg.webcert.infrastructure.xmldsig.service.XMLDSigService;

@Service
public class FakeSignatureServiceCS extends BaseXMLSignatureService {

  private final FakeSignatureService fakeSignatureService;

  public FakeSignatureServiceCS(
      UtkastRepository utkastRepository,
      IntygModuleRegistry moduleRegistry,
      IntygService intygService,
      RedisTicketTracker redisTicketTracker,
      UtkastModelToXMLConverter utkastModelToXMLConverter,
      PrepareSignatureService prepareSignatureService,
      SignCertificateService signCertificateService,
      XMLDSigService xmldSigService,
      FakeSignatureService fakeSignatureService) {
    super(
        utkastRepository,
        moduleRegistry,
        intygService,
        redisTicketTracker,
        utkastModelToXMLConverter,
        prepareSignatureService,
        signCertificateService,
        xmldSigService);
    this.fakeSignatureService = fakeSignatureService;
  }

  public FinalizedCertificateSignature finalizeFakeSignature(String ticketId) {
    final var ticket = redisTicketTracker.findBiljett(ticketId);
    if (ticket == null) {
      throw new IllegalStateException("No ticket found in Redis for " + ticketId);
    }

    final var base64EncodedSignedInfoXml =
        Base64.getEncoder()
            .encodeToString(
                ticket.getIntygSignature().getSigningData().getBytes(StandardCharsets.UTF_8));

    final var fakeSignatureData = fakeSignatureService.createSignature(base64EncodedSignedInfoXml);
    final var x509Certificate = fakeSignatureService.getX509Certificate();

    try {
      final var finalizedCertificateSignature =
          finalizeXMLDSigSignatureForCS(
              Base64.getEncoder().encodeToString(x509Certificate.getEncoded()),
              ticket,
              Base64.getDecoder().decode(fakeSignatureData));

      redisTicketTracker.updateStatus(
          finalizedCertificateSignature.getSignaturBiljett().getTicketId(),
          finalizedCertificateSignature.getSignaturBiljett().getStatus());

      return FinalizedCertificateSignature.builder()
          .signaturBiljett(finalizedCertificateSignature.getSignaturBiljett())
          .certificate(finalizedCertificateSignature.getCertificate())
          .build();

    } catch (CertificateEncodingException e) {
      throw new WebCertServiceException(
          WebCertServiceErrorCodeEnum.INTERNAL_PROBLEM, e.getMessage());
    }
  }
}
