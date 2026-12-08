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
 * The certificate page in the browser, for a draft on each of its two paths: ts-diabetes, which
 * Webcert holds, and FK7804, which certificate-service holds and Webcert passes on. On each, an
 * empty draft shows what is missing, and a filled one is signed through its button and shown signed
 * in the header. Each case guards a seam between the page and Webcert that no other suite drives:
 * the validation the page asks for when it opens a draft, and the save and sign the page posts. A
 * third ts-diabetes case guards Webcert's authority rule on the page: a nurse gets the forward
 * button and no sign button.
 *
 * <p>{@code TsDiabetesSignIT} signs over HTTP by posting the certificate Webcert itself answered
 * with. Here the page posts its own: it saves the draft first, and then signs the certificate it
 * holds, with the version that save gave it, so the frontend's sign call and its body are guarded,
 * up to the signed status the page shows from Webcert's answer.
 *
 * <p>Each draft is the case's own, created through testability in a session of its own. A
 * ts-diabetes draft is deleted after the case by the support; an FK7804 draft is the one the
 * scenario {@code fk7804-draft} answers for its fill type. Signing is fake signing, which the fake
 * login gives the user: one click and no signing modal.
 *
 * <p>The support loads {@code fk7804-draft} once per JVM, before the first FK7804 create, and the
 * MockServer keeps it. From then on it also answers the doctor's unit statistics for every later
 * test in the JVM that logs the doctor in, of this class or another: Alfa Psykiatricentrum's draft
 * count 3 the first time and 4 after, where before it no expectation answered.
 *
 * <p>The users are the fake-login fixture's doctor and the fake-login-nurse fixture's nurse at Alfa
 * Psykiatricentrum, a unit no non-browser test logs in at, under origin NORMAL.
 */
@IntegrationTest
class CertificatePageIT extends BrowserTestSupport {

  private static final String HSA_ID = "TSTNMT2321000156-DRAA";
  private static final String UNIT_ID = "TSTNMT2321000156-ALPC";
  private static final String ORIGIN = "NORMAL";

  @Test
  void anEmptyDraftShowsWhatIsMissing() throws IOException, InterruptedException {
    final String id = createDraft(HSA_ID, UNIT_ID, "EMPTY");
    logIn(HSA_ID, UNIT_ID, ORIGIN);

    page.navigate("/certificate/" + id);

    assertThat(page.getByText(REQUIRED_MISSING).first()).isVisible();
  }

  @Test
  void aFilledDraftIsSignedThroughItsButton() throws IOException, InterruptedException {
    final String id = createDraft(HSA_ID, UNIT_ID);
    logIn(HSA_ID, UNIT_ID, ORIGIN);
    page.navigate("/certificate/" + id);
    assertThat(page.getByText(READY_TO_SIGN).first()).isVisible();

    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(SIGN)).click();

    assertThat(exactText(SIGNED)).isVisible();
  }

  @Test
  void anEmptyFk7804DraftShowsWhatIsMissing() throws IOException, InterruptedException {
    final String id = createFk7804Draft("EMPTY");
    logIn(HSA_ID, UNIT_ID, ORIGIN);

    page.navigate("/certificate/" + id);

    assertThat(page.getByText(REQUIRED_MISSING).first()).isVisible();
  }

  @Test
  void aFilledFk7804DraftIsSignedThroughItsButton() throws IOException, InterruptedException {
    final String id = createFk7804Draft("MAXIMAL");
    logIn(HSA_ID, UNIT_ID, ORIGIN);
    page.navigate("/certificate/" + id);
    assertThat(page.getByText(READY_TO_SIGN).first()).isVisible();

    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(SIGN)).click();

    assertThat(exactText(SIGNED)).isVisible();
  }

  @Test
  void aNurseGetsNoSignButtonOnATsDiabetesDraft() throws IOException, InterruptedException {
    final String id = createDraft(NURSE_HSA_ID, UNIT_ID);
    logIn(NURSE_HSA_ID, UNIT_ID, ORIGIN);

    page.navigate("/certificate/" + id);

    // The forward button first: the page has its links when the sign button's count is read.
    assertThat(page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(FORWARD)))
        .isVisible();
    assertThat(page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(SIGN)))
        .hasCount(0);
  }
}
