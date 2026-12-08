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
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import se.inera.intyg.webcert.integrationtest.support.BrowserTestSupport;
import se.inera.intyg.webcert.integrationtest.support.IntegrationTest;

/**
 * The patient search and the create page in the browser, for the doctor. The search looks the
 * patient up and opens his create page, with his id encoded in the path; the create page lists the
 * types Webcert merges from certificate-service's type info and its own modules; and a click on a
 * Webcert type's create button posts the create and opens the new draft. Each guards the path and
 * the body from the page through Webcert, which no other suite drives: the patient lookup's answer
 * as the search reads it, certificate-service's type list as Webcert reads it, and the create's
 * body as the page sends it and Webcert reads it.
 *
 * <p>The answers are the scenario {@code create}, which the support loads once per JVM, before the
 * first create case's navigation. The draft is ts-diabetes, Webcert's own type: {@code
 * ts-diabetes-create} answers its create, and the support holds the create's answer until it has
 * recorded the draft's id from it and loaded {@code ts-diabetes-sign} for it; it deletes the draft
 * after the case.
 *
 * <p>The user is the fake-login fixture's doctor at Alfa Psykiatricentrum, a unit no non-browser
 * test logs in at, under origin NORMAL, and the patient is the fixtures' 19121212-1212.
 */
@IntegrationTest
class CreatePageIT extends BrowserTestSupport {

  private static final String HSA_ID = "TSTNMT2321000156-DRAA";
  private static final String UNIT_ID = "TSTNMT2321000156-ALPC";
  private static final String ORIGIN = "NORMAL";

  @Test
  void aPatientSearchLeadsToTheCreatePage() {
    loadTheCreate();
    logIn(HSA_ID, UNIT_ID, ORIGIN);
    page.navigate("/search");

    page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName(PATIENT_SEARCH_BOX))
        .fill(PATIENT_TO_SEARCH);
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(CONTINUE)).click();

    assertThat(page).hasURL(urlOf(CREATE_PAGE));
    assertThat(
            page.getByRole(
                AriaRole.HEADING, new Page.GetByRoleOptions().setName(CREATE).setExact(true)))
        .isVisible();
  }

  @Test
  void theTypeListShowsTheCertificateServiceAndTheWebcertTypes() {
    loadTheCreate();
    logIn(HSA_ID, UNIT_ID, ORIGIN);

    page.navigate(CREATE_PAGE);

    assertThat(exactText(FK7804_IN_THE_TYPE_LIST)).isVisible();
    assertThat(exactText(TS_DIABETES_IN_THE_TYPE_LIST)).isVisible();
  }

  @Test
  void aDraftIsCreatedFromTheTypeList() {
    loadTheCreate();
    logIn(HSA_ID, UNIT_ID, ORIGIN);
    page.navigate(CREATE_PAGE);
    answerAndRecordTheDraftThePageCreates();

    createButtonOf(TS_DIABETES_IN_THE_TYPE_LIST).click();

    // Playwright hands the pattern to the browser as a JavaScript regex, which has no \Q…\E.
    assertThat(page)
        .hasURL(
            Pattern.compile(
                ":\\d+/certificate/[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$"));
    assertThat(page.getByText(REQUIRED_MISSING).first()).isVisible();
  }

  /**
   * The create button of the type list's row whose name and type id are the text. The rows are no
   * ARIA rows, so the row is the innermost element that holds both that text and a create button:
   * of the elements around the text, the last in document order.
   */
  private Locator createButtonOf(String typeInTheList) {
    final Locator createButton =
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(CREATE));
    return page.locator("*")
        .filter(new Locator.FilterOptions().setHas(exactText(typeInTheList)))
        .filter(new Locator.FilterOptions().setHas(createButton))
        .last()
        .getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName(CREATE));
  }
}
