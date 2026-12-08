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
package se.inera.intyg.webcert.application.print.cps.port;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;

/**
 * Everything printed about the certificate besides its questions: its identity, its recipient, its
 * issuer and optional texts. {@code leftMarginText} is certificate-print-service's format string
 * for the left margin, filled with the recipient's id, the type, the version and the recipient's
 * name; null prints CPS's default, which names the type, the version and the recipient's name.
 * {@code draftAlertText} is printed in the draft alert in place of the recipient's name for a draft
 * that cannot be sent electronically. {@code signed} null prints the certificate as a draft; {@code
 * sent} null prints it as not sent. {@code issuerQualifications} is the issuer's befattningar and
 * specialiteter as display names, in print order.
 *
 * <p>S6218 suppressed: the record is only passed along, never compared, hashed or logged.
 */
@SuppressWarnings("java:S6218")
@Builder
public record PrintMetadata(
    String name,
    String fileName,
    String version,
    String typeId,
    String certificateId,
    LocalDateTime signed,
    LocalDateTime sent,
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
    String leftMarginText,
    String draftAlertText,
    boolean revoked,
    String watermarkText) {}
