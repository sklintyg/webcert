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
package se.inera.intyg.webcert.application.print.cps;

/**
 * The field IDs of a form's signature section, which {@link PrintSupport#putSignature} fills. The
 * IDs differ between forms, by page and in spelling; the values and the draft rule do not.
 *
 * @param signingDate the signing date
 * @param signerName the signer's name
 * @param jobTitles the signer's befattningar, as codes
 * @param specialities the signer's specialiteter
 * @param hsaId the signer's HSA-id
 * @param workplaceCode the care unit's arbetsplatskod
 * @param careUnit the care unit's name, address and phone
 */
public record SignatureFields(
    String signingDate,
    String signerName,
    String jobTitles,
    String specialities,
    String hsaId,
    String workplaceCode,
    String careUnit) {}
