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
package se.inera.intyg.webcert.application.print.cps.ag114;

import se.inera.intyg.webcert.application.print.cps.general.PrintRecipient;

/**
 * Sveriges Kommuner och Regioner as AG1-14's recipient, as certificate-service's AG1-14 prints it:
 * the id {@code SKR}, with no electronic sending. The file name keeps {@code common}'s prefix,
 * {@code sjukloneintyg}. The logo is SKR's, on the classpath from the {@code ag114} module.
 */
public final class Ag114Recipient {

  public static final PrintRecipient SKR =
      new PrintRecipient(
          "SKR", "Sveriges Kommuner och Regioner", "/skr_logo.png", "sjukloneintyg", false);

  private Ag114Recipient() {}
}
