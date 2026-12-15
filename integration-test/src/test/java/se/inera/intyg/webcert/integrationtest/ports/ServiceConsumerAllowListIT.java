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
package se.inera.intyg.webcert.integrationtest.ports;

import static org.assertj.core.api.Assertions.assertThat;
import static se.inera.intyg.webcert.integrationtest.ports.PortMatrix.assertServes;

import java.io.IOException;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import se.inera.intyg.webcert.integrationtest.ports.PortMatrix.Port;
import se.inera.intyg.webcert.integrationtest.ports.PortMatrix.Surface;
import se.inera.intyg.webcert.integrationtest.support.ProdIntegrationTest;
import se.inera.intyg.webcert.integrationtest.support.WebcertClient;

/**
 * The service consumer allow list on the SOAP port, which {@link ProdIntegrationTest} turns on with
 * the HSA-IDs {@code T-ALLOWED-1} and {@code T-ALLOWED-2}. A request with the mTLS proxy's headers
 * is served only for a listed HSA-ID; one without them, as an application inside the cluster and
 * the proxy's ping send it, is served as before.
 */
@ProdIntegrationTest
class ServiceConsumerAllowListIT {

  private static final String SECOND_LISTED = "T-ALLOWED-2";
  private static final String CLIENT_VERIFY = "X-SSL-Client-Verify";
  private static final String CLIENT_HSA_ID = "X-SSL-Client-HSAID";

  private final WebcertClient client = new WebcertClient();
  private final int soapPort;

  ServiceConsumerAllowListIT(@Autowired Environment environment) {
    this.soapPort = new PortMatrix(environment).number(Port.SOAP);
  }

  /** The second of the two, so a list bound as its first entry only, or as one string, fails. */
  @Test
  void aListedConsumerThroughTheProxyIsServed() throws IOException, InterruptedException {
    assertServes(fromTheProxy(SECOND_LISTED), Surface.SOAP);
  }

  @Test
  void anUnlistedConsumerThroughTheProxyIsRefusedWithAnEmptyBody()
      throws IOException, InterruptedException {
    final HttpResponse<String> response = fromTheProxy("T-OTHER");

    assertThat(response.statusCode()).isEqualTo(403);
    assertThat(response.body()).isEmpty();
  }

  @Test
  void aRequestWithoutTheProxyHeadersIsServed() throws IOException, InterruptedException {
    assertServes(client.get(soapPort, Surface.SOAP.path), Surface.SOAP);
  }

  /**
   * The path the proxy's ping forwards to, without the proxy's headers, answers as it did before.
   */
  @Test
  void theProxyPingsTargetAnswersAsWithoutTheList() throws IOException, InterruptedException {
    assertThat(client.get(soapPort, "/services").statusCode()).isEqualTo(200);
  }

  private HttpResponse<String> fromTheProxy(String hsaId) throws IOException, InterruptedException {
    return client.get(soapPort, Surface.SOAP.path, CLIENT_VERIFY, "SUCCESS", CLIENT_HSA_ID, hsaId);
  }
}
