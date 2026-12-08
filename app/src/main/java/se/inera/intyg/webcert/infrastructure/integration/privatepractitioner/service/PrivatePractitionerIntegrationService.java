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

import se.inera.intyg.webcert.infrastructure.integration.privatepractitioner.dto.HospInformation;
import se.inera.intyg.webcert.infrastructure.integration.privatepractitioner.dto.PrivatePractitioner;
import se.inera.intyg.webcert.infrastructure.integration.privatepractitioner.dto.PrivatePractitionerConfiguration;
import se.inera.intyg.webcert.infrastructure.integration.privatepractitioner.dto.PrivatePractitionerValidationResponse;
import se.inera.intyg.webcert.infrastructure.integration.privatepractitioner.dto.RegisterPrivatePractitionerRequest;
import se.inera.intyg.webcert.infrastructure.integration.privatepractitioner.dto.UpdatePrivatePractitionerRequest;

public interface PrivatePractitionerIntegrationService {

  PrivatePractitionerValidationResponse validatePrivatePractitioner(String personalIdentityNumber);

  PrivatePractitionerConfiguration getPrivatePractitionerConfig();

  HospInformation getHospInformation(String personalOrHsaIdIdentityNumber);

  PrivatePractitioner registerPrivatePractitioner(
      RegisterPrivatePractitionerRequest registrationRequest);

  PrivatePractitioner getPrivatePractitioner(String personOrHsaId);

  PrivatePractitioner updatePrivatePractitioner(
      UpdatePrivatePractitionerRequest privatePractitioner);
}
