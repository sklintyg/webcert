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
package se.inera.intyg.webcert.infrastructure.integration.cps;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class CpsClientConfigTest {

  @Test
  void shallApplyBaseUrlToCpsRestClient() {
    final var config = new CpsClientConfig();
    final var properties =
        new CpsProperties("http://cps", "/api/print/custom", "/api/print/general");
    final var builder = RestClient.builder();
    final var server = MockRestServiceServer.bindTo(builder).build();
    server.expect(requestTo("http://cps/x")).andRespond(withSuccess());

    config.cpsRestClient(builder, properties).get().uri("/x").retrieve().toBodilessEntity();

    server.verify();
  }
}
