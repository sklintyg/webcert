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
package se.inera.intyg.webcert.integrationtest.fixtures;

import static org.assertj.core.api.Assertions.assertThat;
import static se.inera.intyg.webcert.integrationtest.support.IntegrationTestContainers.MOCKSERVER;

import com.jayway.jsonpath.JsonPath;
import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;
import se.inera.intyg.webcert.integrationtest.support.IntegrationTest;
import se.inera.intyg.webcert.integrationtest.support.MockServerFixtures;
import se.inera.intyg.webcert.integrationtest.support.WebcertClient;

/**
 * The fake login answered by the suite's MockServer from {@code fixtures/fake-login}, captured from
 * intyg-proxy-service: the HSA client calls the MockServer and no intyg-proxy-service outside the
 * suite, and the MockServer answers the requests the login sends.
 *
 * <p>The employee, its units and their members are cached in Redis after the first login of the
 * JVM, whichever class makes it, so a login asks the MockServer only for the user's credentials for
 * certain. Redis caches a successful lookup only, so a cached employee came from the fixture too.
 */
@IntegrationTest
class FakeLoginFixtureIT {

  private static final String HSA_ID = "TSTNMT2321000156-DRAA";
  private static final String UNIT_ID = "TSTNMT2321000156-ALMC";

  /** The employee's {@code givenName} and {@code middleAndSurName} in the fixture. */
  private static final String NAME = "Ajla Doktor";

  private final WebcertClient client = new WebcertClient();
  private final MockServerFixtures mockServer = new MockServerFixtures(MOCKSERVER);

  @LocalServerPort private int port;

  @Test
  void theLoginAsksTheSuitesMockServerForTheUsersCredentials()
      throws IOException, InterruptedException {
    final int askedBefore = timesAskedForTheUsersCredentials();

    final HttpResponse<String> login = client.fakeLogIn(port, HSA_ID, UNIT_ID);

    assertThat(login.statusCode()).as("the fake login's status").isEqualTo(204);
    assertThat(timesAskedForTheUsersCredentials())
        .as("the times the MockServer was asked the user's credentials, after this login")
        .isGreaterThan(askedBefore);
  }

  @Test
  void theLoggedInUserHasTheNameTheEmployeeFixtureGives() throws IOException, InterruptedException {
    assertThat(client.fakeLogIn(port, HSA_ID, UNIT_ID).statusCode())
        .as("the fake login's status")
        .isEqualTo(204);

    final HttpResponse<String> user = client.get(port, "/api/user");

    assertThat(user.statusCode()).as("the status of /api/user").isEqualTo(200);
    assertThat(JsonPath.<String>read(user.body(), "$.user.name"))
        .as("the logged-in user's name")
        .isEqualTo(NAME);
  }

  /**
   * The MockServer's request log is the JVM's, so another class's login as the user is in it too; a
   * login is this test's only by the count it adds.
   */
  private int timesAskedForTheUsersCredentials() {
    final List<String> asked =
        JsonPath.read(
            mockServer.received("POST", "/api/v1/credentialinformation"),
            "$[*].body.json.personHsaId");
    return Collections.frequency(asked, HSA_ID);
  }
}
