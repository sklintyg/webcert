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
package se.inera.intyg.webcert.application.certificate.csintegration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import se.inera.intyg.common.support.common.enumerations.HandelsekodEnum;
import se.inera.intyg.common.support.facade.model.Certificate;
import se.inera.intyg.webcert.application.certificate.service.GetCertificateService;
import se.inera.intyg.webcert.application.notification.csintegration.PublishCertificateStatusUpdateService;
import se.inera.intyg.webcert.application.user.WebCertUserService;
import se.inera.intyg.webcert.infrastructure.csintegration.CSIntegrationRequestFactory;
import se.inera.intyg.webcert.infrastructure.csintegration.CSIntegrationService;
import se.inera.intyg.webcert.infrastructure.csintegration.dto.CertificateModelIdDTO;
import se.inera.intyg.webcert.infrastructure.csintegration.dto.PrefillXmlDTO;
import se.inera.intyg.webcert.infrastructure.monitoring.MonitoringLogService;
import se.inera.intyg.webcert.infrastructure.pdl.PDLLogService;
import se.riv.clinicalprocess.healthcond.certificate.v3.Intyg;
import se.riv.clinicalprocess.healthcond.certificate.v33.Forifyllnad;

@Slf4j
@Service
@RequiredArgsConstructor
public class RenewLegacyCertificateFromCertificateService {

  private final CSIntegrationService csIntegrationService;
  private final CSIntegrationRequestFactory csIntegrationRequestFactory;
  private final PDLLogService pdlLogService;
  private final MonitoringLogService monitoringLogService;
  private final WebCertUserService webCertUserService;
  private final IntegratedUnitRegistryHelper integratedUnitRegistryHelper;
  private final PublishCertificateStatusUpdateService publishCertificateStatusUpdateService;
  private final GetCertificateService getCertificateService;

  public String renewCertificate(
      Certificate certificate, CertificateModelIdDTO certificateModelId) {
    final var certificateId = certificate.getMetadata().getId();
    log.debug(
        "Attempting to renew legacy certificate '{}' from Certificate Service", certificateId);

    final var intyg =
        getCertificateService.getCertificateAsIntyg(
            certificateId, certificate.getMetadata().getType());

    final var renewalCertificate =
        csIntegrationService.renewLegacyCertificate(
            certificateId,
            csIntegrationRequestFactory.renewLegacyCertificateRequest(
                certificate.getMetadata().getPatient(),
                webCertUserService.getUser().getParameters(),
                certificateModelId,
                certificate.getMetadata().getStatus(),
                certificate.getMetadata().getUnit(),
                PrefillXmlDTO.marshall(getForifyllnad(intyg))));

    integratedUnitRegistryHelper.addUnitForCopy(certificate, renewalCertificate);

    log.debug("Renewed certificate '{}' from Certificate Service", certificateId);
    monitoringLogService.logIntygCopiedRenewal(
        renewalCertificate.getMetadata().getId(), certificateId);
    pdlLogService.logCreated(renewalCertificate);
    publishCertificateStatusUpdateService.publish(renewalCertificate, HandelsekodEnum.SKAPAT);

    return renewalCertificate.getMetadata().getId();
  }

  private Forifyllnad getForifyllnad(Intyg intyg) {
    final var prefill = new Forifyllnad();
    prefill.getSvar().addAll(intyg.getSvar());
    return prefill;
  }
}
