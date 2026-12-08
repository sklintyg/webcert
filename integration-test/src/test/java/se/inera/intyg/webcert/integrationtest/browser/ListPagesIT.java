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
import java.io.IOException;
import org.junit.jupiter.api.Test;
import se.inera.intyg.webcert.integrationtest.support.BrowserTestSupport;
import se.inera.intyg.webcert.integrationtest.support.IntegrationTest;

/**
 * The list pages in the browser, for the doctor and the care administrator. The doctor's own draft
 * is listed on the draft list, which Webcert merges from its own drafts and certificate-service's,
 * and the doctor's signed list shows a certificate certificate-service signed and sent. Each guards
 * the path and the answer from the page through Webcert to the row, which no other suite drives.
 * The care administrator, VARDADMINISTRATOR, starts on the question list, which the frontend
 * chooses from the role's name in {@code authorities.yaml}, a file no unit test loads; and her deep
 * link to the signed list is refused to the error page by the page's own access guard, which no
 * vitest renders.
 *
 * <p>The answers are the scenario {@code lists}, which the support loads once per JVM before the
 * first list case's navigation. Its requests carry the user and the unit, and the date floor of the
 * list filter is not matched, so the scenario answers these users at this unit on any day. The
 * draft list's ts-diabetes draft is the case's own, created through testability in a session of its
 * own and deleted after the case by the support; the signed certificates are certificate-service's,
 * in the scenario.
 *
 * <p>The users are the fake-login fixture's doctor and the fake-login-admin fixture's care
 * administrator at Alfa Psykiatricentrum, a unit no non-browser test logs in at, under origin
 * NORMAL.
 */
@IntegrationTest
class ListPagesIT extends BrowserTestSupport {

  private static final String HSA_ID = "TSTNMT2321000156-DRAA";
  private static final String UNIT_ID = "TSTNMT2321000156-ALPC";
  private static final String ORIGIN = "NORMAL";

  @Test
  void aDoctorsOwnDraftIsListedOnTheDraftList() throws IOException, InterruptedException {
    createDraft(HSA_ID, UNIT_ID);
    loadTheLists();
    logIn(HSA_ID, UNIT_ID, ORIGIN);
    page.navigate("/");

    page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(DRAFT_LIST)).click();

    assertThat(
            page.getByRole(AriaRole.ROW)
                .filter(new Locator.FilterOptions().setHasText(READY_TO_SIGN_IN_A_LIST))
                .filter(new Locator.FilterOptions().setHasText(PATIENT_IN_A_LIST)))
        .isVisible();
  }

  @Test
  void theSignedListShowsTheDoctorsSignedCertificate() {
    loadTheLists();
    logIn(HSA_ID, UNIT_ID, ORIGIN);

    page.navigate("/list/certificate");

    // The sent one by its whole status: the other two rows' "Ej skickat" holds "Skickat".
    assertThat(
            page.getByRole(AriaRole.ROW)
                .filter(new Locator.FilterOptions().setHasText(FK7804_IN_A_LIST))
                .filter(
                    new Locator.FilterOptions()
                        .setHas(
                            page.getByRole(
                                AriaRole.CELL,
                                new Page.GetByRoleOptions()
                                    .setName(SENT_IN_A_LIST)
                                    .setExact(true)))))
        .isVisible();
  }

  @Test
  void anAdministratorStartsOnTheUnhandledList() {
    loadTheLists();
    logIn(ADMIN_HSA_ID, UNIT_ID, ORIGIN);

    page.navigate("/");

    assertThat(page).hasURL(urlOf("/list/unhandledcertificates"));
    assertThat(
            page.getByRole(
                AriaRole.HEADING,
                new Page.GetByRoleOptions().setName(UNHANDLED_LIST).setExact(true)))
        .isVisible();
    assertThat(
            page.getByRole(
                AriaRole.HEADING,
                new Page.GetByRoleOptions().setName(QUESTIONS_OF_ALL_UNITS).setExact(true)))
        .isVisible();
    // The draft list's link first: the menu has its links when the signed list's count is read.
    assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(DRAFT_LIST)))
        .isVisible();
    assertThat(
            page.getByRole(
                AriaRole.LINK, new Page.GetByRoleOptions().setName(SIGNED_LIST).setExact(true)))
        .hasCount(0);
  }

  @Test
  void anAdministratorIsRefusedTheSignedList() {
    loadTheLists();
    logIn(ADMIN_HSA_ID, UNIT_ID, ORIGIN);

    page.navigate("/list/certificate");

    assertThat(page).hasURL(urlOf("/error"));
    assertThat(exactText(NO_ACCESS)).isVisible();
  }
}
