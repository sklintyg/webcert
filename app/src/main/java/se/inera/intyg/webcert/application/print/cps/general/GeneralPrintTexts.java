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
 * The general print's own texts for one registered print. {@code leftMarginText} is
 * certificate-print-service's format string for the left margin, filled with the recipient's id,
 * the type, the version and the recipient's name; null prints CPS's default, "<type> <version> -
 * Fastställd av <name>". {@code draftAlertText} is printed in a draft's alert in place of the
 * recipient's name; null prints the name. {@link #NONE} sets neither.
 */
public record GeneralPrintTexts(String leftMarginText, String draftAlertText) {

  public static final GeneralPrintTexts NONE = new GeneralPrintTexts(null, null);
}
