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
package se.inera.intyg.webcert.application.print.cps.ag7804;

import se.inera.intyg.webcert.application.print.cps.general.PrintRecipient;

/**
 * Sveriges Kommuner och Regioner as AG7804's recipient, as certificate-service's AG7804 prints it:
 * the id {@code SKR}, with no electronic sending. Every copy, the employer copy included, is named
 * by {@code common}'s full-copy prefix, {@code arbetsgivarintyg}. The logo is SKR's, on the runtime
 * classpath from {@code common}'s AG modules.
 */
public final class Ag7804Recipient {

  public static final PrintRecipient SKR =
      new PrintRecipient(
          "SKR", "Sveriges Kommuner och Regioner", "/skr_logo.png", "arbetsgivarintyg", false);

  private Ag7804Recipient() {}
}
