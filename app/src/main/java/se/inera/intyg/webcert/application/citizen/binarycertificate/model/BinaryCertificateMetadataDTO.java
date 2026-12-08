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
package se.inera.intyg.webcert.application.citizen.binarycertificate.model;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Value;
import se.inera.intyg.webcert.application.citizen.binarycertificate.model.BinaryCertificateMetadataDTO.BinaryCertificateMetadataDTOBuilder;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonPOJOBuilder;

@Value
@Builder
@JsonDeserialize(builder = BinaryCertificateMetadataDTOBuilder.class)
public class BinaryCertificateMetadataDTO {

  String certificateId;
  BinaryCertificateCodeDTO type;
  String version;
  String recipientId;
  LocalDateTime signedAt;
  LocalDateTime revokedAt;
  LocalDateTime sentAt;
  BinaryCertificatePatientDTO patient;
  BinaryCertificateStaffDTO issuedBy;
  BinaryCertificateRelationDTO parentRelation;

  @JsonPOJOBuilder(withPrefix = "")
  public static class BinaryCertificateMetadataDTOBuilder {}
}
