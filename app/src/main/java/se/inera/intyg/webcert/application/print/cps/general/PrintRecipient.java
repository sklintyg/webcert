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
package se.inera.intyg.webcert.application.print.cps.general;

/**
 * What the general flow prints about a certificate's recipient: its id (the target of a {@code
 * SENT} status), its name, the classpath path of its logo, the prefix of the PDF's file name and
 * whether the certificate can be sent to it electronically. The logo is a path, loaded at print, so
 * the record carries no array.
 */
public record PrintRecipient(
    String id,
    String name,
    String logoPath,
    String fileNamePrefix,
    boolean canSendElectronically) {}
