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
package se.inera.intyg.webcert.application.privatepractitioner.factory;

import org.springframework.stereotype.Component;
import se.inera.intyg.webcert.application.privatepractitioner.dto.PrivatePractitionerDetails;
import se.inera.intyg.webcert.infrastructure.integration.privatepractitioner.dto.RegisterPrivatePractitionerRequest;

@Component
public class RegisterPrivatePractitionerFactory {

  public RegisterPrivatePractitionerRequest create(
      PrivatePractitionerDetails privatePractitionerRegisterRequest) {

    return RegisterPrivatePractitionerRequest.builder()
        .position(privatePractitionerRegisterRequest.getPosition())
        .careUnitName(privatePractitionerRegisterRequest.getCareUnitName())
        .typeOfCare(privatePractitionerRegisterRequest.getTypeOfCare())
        .healthcareServiceType(privatePractitionerRegisterRequest.getHealthcareServiceType())
        .workplaceCode(privatePractitionerRegisterRequest.getWorkplaceCode())
        .phoneNumber(privatePractitionerRegisterRequest.getPhoneNumber())
        .email(privatePractitionerRegisterRequest.getEmail())
        .address(privatePractitionerRegisterRequest.getAddress())
        .zipCode(privatePractitionerRegisterRequest.getZipCode())
        .city(privatePractitionerRegisterRequest.getCity())
        .municipality(privatePractitionerRegisterRequest.getMunicipality())
        .county(privatePractitionerRegisterRequest.getCounty())
        .build();
  }
}
