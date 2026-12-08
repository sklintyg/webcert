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
package se.inera.intyg.webcert.application.print.cps.lisjp;

import se.inera.intyg.webcert.application.print.cps.general.PrintRecipient;

/**
 * Försäkringskassan as LISJP's recipient, with the values {@code common}'s lisjp module uses: the
 * id {@code FKASSA} ({@code FkAbstractModuleEntryPoint.DEFAULT_RECIPIENT_ID}), the name and file
 * name prefix of {@code LisjpModuleApiV1}, and Försäkringskassan's logo, on the classpath from the
 * fk-parent module, as its print uses it. The left margin carries certificate-print-service's
 * default, which names the version: "FK 7804 1.3 - Fastställd av Försäkringskassan".
 */
public final class LisjpRecipient {

  public static final PrintRecipient FORSAKRINGSKASSAN =
      new PrintRecipient(
          "FKASSA",
          "Försäkringskassan",
          "/images/forsakringskassans_logotyp.jpg",
          "lakarintyg_sjukpenning",
          true);

  private LisjpRecipient() {}
}
