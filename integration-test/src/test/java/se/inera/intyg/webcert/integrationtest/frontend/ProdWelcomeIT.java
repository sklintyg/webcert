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
package se.inera.intyg.webcert.integrationtest.frontend;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.web.server.LocalServerPort;
import se.inera.intyg.webcert.integrationtest.support.ProdIntegrationTest;
import se.inera.intyg.webcert.integrationtest.support.WebcertClient;

/**
 * The fake login's page without {@code testability-api}: {@code /welcome} and {@code /welcome.html}
 * are not the app, as the {@code /testability} the page calls is absent. A script gets a 404, and a
 * browser is sent to the app's error page as for any other path that is not found. {@link
 * SpaServingIT} shows both served as the app with the profile.
 */
@ProdIntegrationTest
class ProdWelcomeIT {

  /** What only the app's {@code index.html} has: the element the app renders into. */
  private static final String THE_APP = "<div id=\"root\">";

  /** Where Spring Boot's error path sends a browser's page navigation. */
  private static final String UNKNOWN_ERROR_PAGE = "/error?reason=unknown";

  private final WebcertClient anonymous = new WebcertClient();

  @LocalServerPort private int port;

  @ParameterizedTest(name = "GET {0} is not found and not the app")
  @ValueSource(strings = {"/welcome", "/welcome.html"})
  void theWelcomePageIsNotFoundAndNotTheApp(String path) throws IOException, InterruptedException {
    final HttpResponse<String> response = anonymous.get(port, path);

    assertThat(response.statusCode()).as("the status of GET %s", path).isEqualTo(404);
    assertThat(response.body()).as("the body of GET %s", path).doesNotContain(THE_APP);
  }

  @Test
  void aBrowserOpeningTheWelcomePageIsSentToTheAppsErrorPage()
      throws IOException, InterruptedException {
    final HttpResponse<String> response = anonymous.get(port, "/welcome", "Accept", "text/html");

    assertThat(response.statusCode()).as("the status of GET /welcome").isEqualTo(302);
    assertThat(response.headers().firstValue("Location"))
        .as("where GET /welcome is sent")
        .hasValueSatisfying(location -> assertThat(location).endsWith(UNKNOWN_ERROR_PAGE));
  }

  @Test
  void theRestOfTheAppIsStillServed() throws IOException, InterruptedException {
    final HttpResponse<String> response = anonymous.get(port, "/");

    assertThat(response.statusCode()).as("the status of GET /").isEqualTo(200);
    assertThat(response.body()).as("the body of GET /").contains(THE_APP);
  }
}
