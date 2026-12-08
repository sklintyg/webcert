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
package se.inera.intyg.webcert.integrationtest.browser;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.Test;
import se.inera.intyg.webcert.integrationtest.support.BrowserTestSupport;
import se.inera.intyg.webcert.integrationtest.support.IntegrationTest;

/**
 * The logged-in shell in the browser: after the fake login the app's header names the user and the
 * unit, on the start page and on a deep link opened in a new tab. Each case guards a seam between
 * the app and Webcert that no other suite sees: {@code /api/user}'s and the configuration's shapes
 * and the logged-in redirect, and the app's {@code index.html} for a deep link.
 *
 * <p>The user is the fake-login fixture's doctor at Alfa Psykiatricentrum, a unit no non-browser
 * test logs in at.
 */
@IntegrationTest
class LoggedInShellIT extends BrowserTestSupport {

  private static final String HSA_ID = "TSTNMT2321000156-DRAA";
  private static final String UNIT_ID = "TSTNMT2321000156-ALPC";

  /**
   * The employee's name in the fake-login fixture: the header's avatar and its mobile avatar both
   * show it, so the checks take the first.
   */
  private static final String NAME = "Ajla Doktor";

  /** The unit's name in the fake-login fixture. */
  private static final String UNIT_NAME = "Alfa Psykiatricentrum";

  @Test
  void theStartPageNamesTheUserAndTheUnit() {
    logIn(HSA_ID, UNIT_ID, "NORMAL");

    page.navigate("/");

    assertThat(page).hasURL(urlOf("/search"));
    assertThat(banner(page).getByText(NAME).first()).isVisible();
    assertThat(banner(page).getByText(UNIT_NAME).first()).isVisible();
  }

  @Test
  void aDeepLinkOpenedInANewTabShowsTheLoggedInShell() {
    logIn(HSA_ID, UNIT_ID, "NORMAL");
    final Page tab = newTab();

    tab.navigate("/list/draft");

    assertThat(tab).hasURL(urlOf("/list/draft"));
    assertThat(banner(tab).getByText(NAME).first()).isVisible();
  }

  private static Locator banner(Page page) {
    return page.getByRole(AriaRole.BANNER);
  }
}
