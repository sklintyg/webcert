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

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import se.inera.intyg.webcert.integrationtest.support.BrowserTestSupport;
import se.inera.intyg.webcert.integrationtest.support.IntegrationTest;

/**
 * The journal launch in the browser: a journal system posts a form to {@code /visa/intyg/{id}} in a
 * session of origin DJUPINTEGRATION, or opens {@code
 * /webcert/web/user/launch/certificate/{id}/questions} in a session of origin NORMAL, and Webcert
 * redirects to the app's route for the case, which the app renders. Each case guards the seam
 * between the redirect Webcert builds and the routes the app has, which no other suite drives.
 *
 * <p>The certificates are of both paths. A ts-diabetes draft, Webcert's own, is the case's own and
 * kept in MySQL: created through testability in a session of its own, and deleted after the case by
 * the support, through testability, which needs no session. An FK7804, certificate-service's, is
 * the one the fixtures of {@code fk7804-launch-djupintegration} and {@code fk7804-launch-normal}
 * answer for, each case loading the part of its own origin: signed and sent, with a question from
 * Försäkringskassan. It is in no MySQL table, so there is nothing to delete.
 *
 * <p>The user is the fake-login fixture's doctor, at Alfa Psykiatricentrum, a unit no non-browser
 * test logs in at; the fixture gives the doctor more than one unit. The NORMAL launch logs in at
 * Alfa Medicincentrum, and the launch moves the user to the unit that issued the certificate.
 */
@IntegrationTest
class JournalLaunchIT extends BrowserTestSupport {

  private static final String HSA_ID = "TSTNMT2321000156-DRAA";
  private static final String UNIT_ID = "TSTNMT2321000156-ALPC";
  private static final String UNIT_NAME = "Alfa Psykiatricentrum";
  private static final String ORIGIN = "DJUPINTEGRATION";
  private static final String ALMC_ID = "TSTNMT2321000156-ALMC";
  private static final String NORMAL_ORIGIN = "NORMAL";

  @Test
  void aLaunchToAUnitOpensTheCertificate() throws IOException, InterruptedException {
    final String id = createDraft(HSA_ID, UNIT_ID);
    logIn(HSA_ID, UNIT_ID, ORIGIN);

    launch(id, UNIT_ID);

    assertThat(page).hasURL(urlOf("/certificate/" + id + "/"));
    assertThat(page.getByText(READY_TO_SIGN).first()).isVisible();
  }

  @Test
  void aLaunchWithoutAUnitOpensTheCertificateAfterTheUnitIsChosen()
      throws IOException, InterruptedException {
    final String id = createDraft(HSA_ID, UNIT_ID);
    logIn(HSA_ID, UNIT_ID, ORIGIN);

    launchWithoutAUnit(id);
    assertThat(page).hasURL(urlOf("/certificate/" + id + "/launch-unit-selection"));
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(UNIT_NAME)).click();

    assertThat(page).hasURL(urlOf("/certificate/" + id + "/"));
    assertThat(page.getByText(READY_TO_SIGN).first()).isVisible();
  }

  /**
   * Under DJUPINTEGRATION the app asks Webcert to log the user out when the page unloads, and the
   * reloaded page cancels it: the reload keeps the session and the certificate.
   */
  @Test
  void aReloadOfALaunchedCertificateKeepsIt() throws IOException, InterruptedException {
    final String id = createDraft(HSA_ID, UNIT_ID);
    logIn(HSA_ID, UNIT_ID, ORIGIN);
    launch(id, UNIT_ID);
    assertThat(page.getByText(READY_TO_SIGN).first()).isVisible();

    page.reload();

    assertThat(page.getByText(READY_TO_SIGN).first()).isVisible();
    assertThat(page).hasURL(urlOf("/certificate/" + id + "/"));
  }

  @Test
  void aLaunchOfACertificateServiceCertificateOpensIt() {
    loadTheFk7804Launch(ORIGIN);
    logIn(HSA_ID, UNIT_ID, ORIGIN);

    launch(FK7804_LAUNCH_CERTIFICATE_ID, UNIT_ID);

    assertThat(page).hasURL(urlOf("/certificate/" + FK7804_LAUNCH_CERTIFICATE_ID + "/"));
    assertThat(page.getByText(SENT).first()).isVisible();
  }

  @Test
  void aLaunchToTheQuestionsShowsTheQuestion() {
    loadTheFk7804Launch(NORMAL_ORIGIN);
    logIn(HSA_ID, ALMC_ID, NORMAL_ORIGIN);

    launchToTheQuestions(FK7804_LAUNCH_CERTIFICATE_ID);

    assertThat(page).hasURL(urlOf("/certificate/" + FK7804_LAUNCH_CERTIFICATE_ID + "/questions"));
    assertThat(page.getByText(QUESTION).first()).isVisible();
  }
}
