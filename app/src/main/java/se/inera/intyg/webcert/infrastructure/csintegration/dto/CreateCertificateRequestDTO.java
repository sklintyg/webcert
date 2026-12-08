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
package se.inera.intyg.webcert.infrastructure.csintegration.dto;

import lombok.Builder;
import lombok.Value;
import se.inera.intyg.common.support.facade.model.CertificateStatus;
import se.inera.intyg.webcert.application.patient.csintegration.CertificateServicePatientDTO;
import se.inera.intyg.webcert.application.unit.csintegration.CertificateServiceUnitDTO;
import se.inera.intyg.webcert.application.user.csintegration.CertificateServiceUserDTO;
import se.inera.intyg.webcert.infrastructure.csintegration.dto.CreateCertificateRequestDTO.CreateCertificateRequestDTOBuilder;
import se.inera.intyg.webcert.testability.facade.dto.CreateCertificateFillType;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonPOJOBuilder;

@JsonDeserialize(builder = CreateCertificateRequestDTOBuilder.class)
@Value
@Builder
public class CreateCertificateRequestDTO {

  CertificateServiceUserDTO user;
  CertificateServicePatientDTO patient;
  CertificateServiceUnitDTO careUnit;
  CertificateServiceUnitDTO unit;
  CertificateServiceUnitDTO careProvider;
  CertificateModelIdDTO certificateModelId;
  CreateCertificateFillType fillType;
  CertificateStatus status;
  String externalReference;
  PrefillXmlDTO prefillXml;

  @JsonPOJOBuilder(withPrefix = "")
  public static class CreateCertificateRequestDTOBuilder {}
}
