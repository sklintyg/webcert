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
package se.inera.intyg.webcert.application.print.cps.fk7263;

import se.inera.intyg.common.fk7263.support.Fk7263EntryPoint;
import se.inera.intyg.webcert.application.print.cps.general.PrintRecipient;

/**
 * Försäkringskassan as FK7263's recipient, with the file name {@code common}'s fk7263 print uses.
 * The logo is {@code common-pdf}'s Försäkringskassan logo, on the classpath from that module; it is
 * a JPEG despite its {@code .png} name. FK7263 cannot be sent electronically.
 */
public final class Fk7263Recipient {

  public static final PrintRecipient FORSAKRINGSKASSAN =
      new PrintRecipient(
          Fk7263EntryPoint.DEFAULT_RECIPIENT_ID,
          "Försäkringskassan",
          "/forsakringskassan-logo.png",
          "lakarintyg_fk7263",
          false);

  private Fk7263Recipient() {}
}
