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
package se.inera.intyg.webcert.infrastructure.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory;
import org.springframework.test.util.ReflectionTestUtils;

class TomcatConfigTest {

  private final TomcatConfig tomcatConfig = new TomcatConfig();
  private final TomcatServletWebServerFactory factory = new TomcatServletWebServerFactory();

  @BeforeEach
  void setUp() {
    ReflectionTestUtils.setField(tomcatConfig, "soapPort", 8083);
    ReflectionTestUtils.setField(tomcatConfig, "internalPort", 8081);
  }

  @Test
  void shouldBindTheAddedConnectorsToTheServerAddressWhenOneIsSet() throws UnknownHostException {
    final var loopback = InetAddress.getByName("127.0.0.1");
    factory.setAddress(loopback);

    tomcatConfig.additionalConnectorsCustomizer().customize(factory);

    assertEquals(List.of(loopback, loopback), addedConnectorAddresses());
  }

  @Test
  void shouldBindTheAddedConnectorsToNoAddressWhenNoServerAddressIsSet() {
    tomcatConfig.additionalConnectorsCustomizer().customize(factory);

    assertEquals(Arrays.asList(null, null), addedConnectorAddresses());
  }

  private List<Object> addedConnectorAddresses() {
    return factory.getAdditionalConnectors().stream()
        .map(connector -> connector.getProperty("address"))
        .toList();
  }
}
