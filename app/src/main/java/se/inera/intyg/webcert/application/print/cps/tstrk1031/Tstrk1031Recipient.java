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
package se.inera.intyg.webcert.application.print.cps.tstrk1031;

import se.inera.intyg.webcert.application.print.cps.general.PrintRecipient;

/**
 * Transportstyrelsen as TSTRK1031's recipient, with the logo and file name {@code common}'s
 * ts-diabetes print uses. The logo is ts-diabetes's own copy, on the classpath from its module. The
 * left margin carries certificate-print-service's default, which names the version: "TSTRK1031 3.0
 * - Fastställd av Transportstyrelsen", as for certificate-service's TS8071.
 */
public final class Tstrk1031Recipient {

  public static final PrintRecipient TRANSPORTSTYRELSEN =
      new PrintRecipient(
          "TRANSP",
          "Transportstyrelsen",
          "/pdf/transportstyrelsens_logotyp_rgb.png",
          "lakarintyg_transportstyrelsen",
          true);

  private Tstrk1031Recipient() {}
}
