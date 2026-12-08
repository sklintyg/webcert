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
package se.inera.intyg.webcert.application.notification.csintegration;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import se.inera.intyg.common.support.common.enumerations.HandelsekodEnum;
import se.inera.intyg.common.support.facade.model.Certificate;
import se.inera.intyg.webcert.application.integratedunit.IntegreradeEnheterRegistry;
import se.inera.intyg.webcert.application.notification.NotificationService;
import se.inera.intyg.webcert.application.notification.sender.services.redelivery.NotificationRedeliveryService;
import se.inera.intyg.webcert.application.user.WebCertUserService;
import se.inera.intyg.webcert.infrastructure.csintegration.CSIntegrationService;
import se.inera.intyg.webcert.infrastructure.persistence.arende.model.ArendeAmne;
import se.inera.intyg.webcert.infrastructure.persistence.handelse.model.Handelse;
import se.inera.intyg.webcert.infrastructure.persistence.integreradenhet.model.IntegreradEnhet;
import se.inera.intyg.webcert.infrastructure.persistence.integreradenhet.repository.IntegreradEnhetRepository;
import se.inera.intyg.webcert.infrastructure.persistence.notification.model.NotificationRedelivery;
import se.inera.intyg.webcert.infrastructure.security.model.IntygUser;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Service
@RequiredArgsConstructor
public class PublishCertificateStatusUpdateService {

  private final IntegreradeEnheterRegistry integreradeEnheterRegistry;
  private final CSIntegrationService csIntegrationService;
  private final NotificationMessageFactory notificationMessageFactory;
  private final NotificationRedeliveryService notificationRedeliveryService;
  private final NotificationService notificationService;
  private final WebCertUserService webCertUserService;
  private final JsonMapper objectMapper;
  private final IntegreradEnhetRepository integreradEnhetRepository;

  public void publish(Certificate certificate, HandelsekodEnum eventType, String xml) {
    publish(certificate, eventType, Optional.empty(), Optional.of(xml), null, null);
  }

  public void publish(Certificate certificate, HandelsekodEnum eventType) {
    publish(certificate, eventType, Optional.empty(), Optional.empty(), null, null);
  }

  public void publish(
      Certificate certificate,
      HandelsekodEnum eventType,
      ArendeAmne questionType,
      LocalDate lastDateToAnswer) {
    publish(
        certificate, eventType, Optional.empty(), Optional.empty(), questionType, lastDateToAnswer);
  }

  public void publish(
      Certificate certificate,
      HandelsekodEnum eventType,
      Optional<IntygUser> intygUser,
      Optional<String> xml,
      ArendeAmne questionType,
      LocalDate lastDateToAnswer) {
    final var integratedUnit = getIntegratedUnit(certificate);
    if (integratedUnit.isEmpty()) {
      return;
    }

    final var certificateXml =
        xml.orElseGet(
            () ->
                csIntegrationService.getInternalCertificateXml(certificate.getMetadata().getId()));

    final var handledByUserHsaId =
        intygUser
            .map(IntygUser::getHsaId)
            .orElseGet(
                () ->
                    webCertUserService.hasAuthenticationContext()
                        ? webCertUserService.getUser().getHsaId()
                        : null);

    final var notificationMessage =
        notificationMessageFactory.create(
            certificate,
            certificateXml,
            LocalDateTime.now(),
            eventType,
            handledByUserHsaId,
            questionType,
            lastDateToAnswer);

    final var integreradEnhet = integratedUnit.get();
    integreradEnhet.setSenasteKontrollDatum(LocalDateTime.now());
    integreradEnhetRepository.save(integreradEnhet);

    notificationService.send(
        notificationMessage,
        certificate.getMetadata().getUnit().getUnitId(),
        certificate.getMetadata().getTypeVersion());
  }

  public void resend(
      Certificate certificate, Handelse event, NotificationRedelivery notificationRedelivery) {
    resendEvent(certificate, event, notificationRedelivery);
  }

  private void resendEvent(
      Certificate certificate, Handelse event, NotificationRedelivery notificationRedelivery) {
    final var integratedUnit = getIntegratedUnit(certificate);
    if (integratedUnit.isEmpty()) {
      return;
    }

    notificationRedeliveryService.resend(
        notificationRedelivery,
        event,
        getStatusUpdateXml(certificate, event, notificationRedelivery));
  }

  private byte[] getStatusUpdateXml(
      Certificate certificate, Handelse event, NotificationRedelivery notificationRedelivery) {
    if (notificationRedelivery.getMessage() != null) {
      try {
        final var xml = objectMapper.readValue(notificationRedelivery.getMessage(), String.class);
        return xml.getBytes(StandardCharsets.UTF_8);
      } catch (JacksonException e) {
        log.error(
            "Failed to JSON-decode stored redelivery message for correlationId {}; "
                + "will regenerate status update XML.",
            notificationRedelivery.getCorrelationId(),
            e);
      }
    }

    final var certificateXml =
        csIntegrationService.getInternalCertificateXml(certificate.getMetadata().getId());

    final var notificationMessage =
        notificationMessageFactory.create(
            certificate,
            certificateXml,
            event.getTimestamp(),
            event.getCode(),
            event.getHanteratAv(),
            event.getAmne(),
            event.getSistaDatumForSvar());
    return notificationMessage.getStatusUpdateXml();
  }

  private Optional<IntegreradEnhet> getIntegratedUnit(Certificate certificate) {
    return Optional.ofNullable(
        integreradeEnheterRegistry.getIntegreradEnhet(
            certificate.getMetadata().getUnit().getUnitId()));
  }
}
