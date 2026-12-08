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
package se.inera.intyg.webcert.infrastructure.integration.cps.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import lombok.Builder;

/**
 * The general print flow's metadata. The dates are formatted strings, as CPS reads them; {@code
 * recipientLogo} is base64 on the wire; {@code watermarkText} is left out when null. {@code
 * issuerQualifications} is the issuer's befattningar and specialiteter, in the order CPS prints
 * them.
 *
 * <p>S6218 suppressed: the record is only passed along, never compared, hashed or logged.
 */
@SuppressWarnings("java:S6218")
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record GeneralPrintMetadata(
    String name,
    String fileName,
    String version,
    String typeId,
    String certificateId,
    String signingDate,
    String sentDate,
    byte[] recipientLogo,
    String recipientName,
    String recipientId,
    boolean canSendElectronically,
    String applicationOrigin,
    String personId,
    String description,
    String issuerName,
    List<String> issuerQualifications,
    String issuingUnit,
    List<String> unitInformation,
    GeneralPrintText generalPrintText,
    boolean revoked,
    String watermarkText) {}
