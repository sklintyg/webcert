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
package se.inera.intyg.webcert.infrastructure.integration.privatepractitioner.service;

import com.google.common.base.Strings;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import se.inera.intyg.webcert.infrastructure.integration.privatepractitioner.dto.GetHospInformationRequest;
import se.inera.intyg.webcert.infrastructure.integration.privatepractitioner.dto.HospInformation;
import se.inera.intyg.webcert.infrastructure.integration.privatepractitioner.dto.PrivatePractitioner;
import se.inera.intyg.webcert.infrastructure.integration.privatepractitioner.dto.PrivatePractitionerConfiguration;
import se.inera.intyg.webcert.infrastructure.integration.privatepractitioner.dto.PrivatePractitionerValidationRequest;
import se.inera.intyg.webcert.infrastructure.integration.privatepractitioner.dto.PrivatePractitionerValidationResponse;
import se.inera.intyg.webcert.infrastructure.integration.privatepractitioner.dto.PrivatePractitionerValidationResultCode;
import se.inera.intyg.webcert.infrastructure.integration.privatepractitioner.dto.RegisterPrivatePractitionerRequest;
import se.inera.intyg.webcert.infrastructure.integration.privatepractitioner.dto.UpdatePrivatePractitionerRequest;

@Slf4j
@Service
@RequiredArgsConstructor
public class PrivatePractitionerIntegrationServiceImpl
    implements PrivatePractitionerIntegrationService {

  private final PPSIntegrationService ppsIntegrationService;

  @Override
  public PrivatePractitionerValidationResponse validatePrivatePractitioner(
      String personalIdentityNumber) {
    validateIdentifier(personalIdentityNumber);
    final var response =
        ppsIntegrationService.validatePrivatePractitioner(
            new PrivatePractitionerValidationRequest(personalIdentityNumber));

    if (response == null) {
      throw new RestClientException("Validation failed. Validation response is null.");
    }
    logResult(response);

    return response;
  }

  @Override
  public PrivatePractitionerConfiguration getPrivatePractitionerConfig() {
    return ppsIntegrationService.getPrivatePractitionerConfig();
  }

  @Override
  public HospInformation getHospInformation(String personalOrHsaIdIdentityNumber) {
    return ppsIntegrationService.getHospInformation(
        new GetHospInformationRequest(personalOrHsaIdIdentityNumber));
  }

  @Override
  public PrivatePractitioner registerPrivatePractitioner(
      RegisterPrivatePractitionerRequest registrationRequest) {
    return ppsIntegrationService.registerPrivatePractitioner(registrationRequest);
  }

  @Override
  public PrivatePractitioner getPrivatePractitioner(String personOrHsaId) {
    validateIdentifier(personOrHsaId);
    return ppsIntegrationService.getPrivatePractitioner(personOrHsaId);
  }

  @Override
  public PrivatePractitioner updatePrivatePractitioner(
      UpdatePrivatePractitionerRequest privatePractitioner) {
    return ppsIntegrationService.updatePrivatePractitioner(privatePractitioner);
  }

  private void validateIdentifier(String personOrHsaId) {
    if (Strings.isNullOrEmpty(personOrHsaId)) {
      throw new IllegalArgumentException("No personOrHsaId available.");
    }
  }

  private void logResult(PrivatePractitionerValidationResponse response) {
    if (PrivatePractitionerValidationResultCode.NO_ACCOUNT.equals(response.resultCode())
        || PrivatePractitionerValidationResultCode.NOT_AUTHORIZED_IN_HOSP.equals(
            response.resultCode())) {
      log.info(response.resultText());
    }
  }
}
