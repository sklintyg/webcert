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
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static se.inera.intyg.webcert.integrationtest.ports.PortMatrix.HSA_ID;
import static se.inera.intyg.webcert.integrationtest.ports.PortMatrix.Port.APPLICATION;
import static se.inera.intyg.webcert.integrationtest.ports.PortMatrix.Port.INTERNAL;
import static se.inera.intyg.webcert.integrationtest.ports.PortMatrix.Port.MANAGEMENT;
import static se.inera.intyg.webcert.integrationtest.ports.PortMatrix.Port.SOAP;
import static se.inera.intyg.webcert.integrationtest.ports.PortMatrix.Surface.ACTUATOR;
import static se.inera.intyg.webcert.integrationtest.ports.PortMatrix.Surface.AUTH_TESTABILITY;
import static se.inera.intyg.webcert.integrationtest.ports.PortMatrix.Surface.INTERNAL_API;
import static se.inera.intyg.webcert.integrationtest.ports.PortMatrix.Surface.MODULE_API;
import static se.inera.intyg.webcert.integrationtest.ports.PortMatrix.Surface.SAML;
import static se.inera.intyg.webcert.integrationtest.ports.PortMatrix.Surface.TESTABILITY;
import static se.inera.intyg.webcert.integrationtest.ports.PortMatrix.Surface.WEB_CLIENT_API;
import static se.inera.intyg.webcert.integrationtest.ports.PortMatrix.assertRefused;
import static se.inera.intyg.webcert.integrationtest.ports.PortMatrix.assertServes;
import static se.inera.intyg.webcert.integrationtest.ports.PortMatrix.pathPatterns;

import java.io.IOException;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.env.Environment;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import se.inera.intyg.webcert.integrationtest.ports.PortMatrix.Port;
import se.inera.intyg.webcert.integrationtest.ports.PortMatrix.Surface;
import se.inera.intyg.webcert.integrationtest.support.IntegrationTest;
import se.inera.intyg.webcert.integrationtest.support.WebcertClient;

/**
 * What each port serves, and what it refuses, under the profiles {@code bootRun} starts the
 * application with, to a user logged in through the fake login: every surface's path on every one
 * of the four ports. A surface serves when it answers 200 with the body only it gives.
 *
 * <p>A surface is refused when the port answers 404 with an empty body. Each port serves its own
 * paths only — {@code /services} the SOAP port, {@code /internalapi} the internal port, {@code
 * /actuator} the management port, and the application port everything else — and the security
 * chain's port guard, ahead of every filter that asks for a login, refuses the rest before the
 * chain asks for one. The refusal is therefore the same on every port, and to a client with a
 * session as to one without.
 */
@IntegrationTest
class PortMatrixIT {

  private static final String UNIT_ID = "TSTNMT2321000156-ALMC";

  private final PortMatrix ports;

  PortMatrixIT(@Autowired Environment environment) {
    this.ports = new PortMatrix(environment);
  }

  static Stream<Arguments> serves() {
    return Stream.of(
        arguments(WEB_CLIENT_API, APPLICATION),
        arguments(MODULE_API, APPLICATION),
        arguments(SAML, APPLICATION),
        arguments(TESTABILITY, APPLICATION),
        arguments(AUTH_TESTABILITY, APPLICATION),
        arguments(Surface.SOAP, SOAP),
        arguments(INTERNAL_API, INTERNAL),
        arguments(ACTUATOR, MANAGEMENT));
  }

  @ParameterizedTest(name = "{0} serves on the {1} port")
  @MethodSource
  void serves(Surface surface, Port port) throws IOException, InterruptedException {
    assertServes(loggedIn().get(ports.number(port), surface.path), surface);
  }

  static Stream<Arguments> refused() {
    return Stream.of(
        arguments(WEB_CLIENT_API, SOAP),
        arguments(WEB_CLIENT_API, INTERNAL),
        arguments(WEB_CLIENT_API, MANAGEMENT),
        arguments(MODULE_API, SOAP),
        arguments(MODULE_API, INTERNAL),
        arguments(MODULE_API, MANAGEMENT),
        arguments(SAML, SOAP),
        arguments(SAML, INTERNAL),
        arguments(SAML, MANAGEMENT),
        arguments(Surface.SOAP, APPLICATION),
        arguments(Surface.SOAP, INTERNAL),
        arguments(Surface.SOAP, MANAGEMENT),
        arguments(TESTABILITY, SOAP),
        arguments(TESTABILITY, INTERNAL),
        arguments(TESTABILITY, MANAGEMENT),
        arguments(AUTH_TESTABILITY, SOAP),
        arguments(AUTH_TESTABILITY, INTERNAL),
        arguments(AUTH_TESTABILITY, MANAGEMENT),
        arguments(INTERNAL_API, APPLICATION),
        arguments(INTERNAL_API, SOAP),
        arguments(INTERNAL_API, MANAGEMENT),
        arguments(ACTUATOR, APPLICATION),
        arguments(ACTUATOR, SOAP),
        arguments(ACTUATOR, INTERNAL));
  }

  @ParameterizedTest(name = "{0} is refused on the {1} port")
  @MethodSource
  void refused(Surface surface, Port port) throws IOException, InterruptedException {
    assertRefused(loggedIn().get(ports.number(port), surface.path));
  }

  /**
   * Testability lets a client in without a session under {@code dev}, so the {@code prod} context's
   * refusal of the same anonymous client on the application port is the profile's doing and not a
   * login being needed.
   */
  @Test
  void testabilityServesWithoutASession() throws IOException, InterruptedException {
    assertServes(new WebcertClient().get(ports.number(APPLICATION), TESTABILITY.path), TESTABILITY);
  }

  /**
   * The other side of {@code ProdPortMatrixIT}'s check that testability and auth testability have
   * no handler under {@code prod}: here they have, so the check finds a handler where there is one.
   */
  @ParameterizedTest(name = "{0} has a handler")
  @ValueSource(strings = {"/testability", "/authtestability"})
  void hasAHandler(
      String prefix,
      @Autowired @Qualifier("requestMappingHandlerMapping") RequestMappingHandlerMapping mapping) {
    assertThat(pathPatterns(mapping)).anyMatch(pattern -> pattern.startsWith(prefix));
  }

  private WebcertClient loggedIn() throws IOException, InterruptedException {
    final WebcertClient client = new WebcertClient();
    assertThat(client.fakeLogIn(ports.number(APPLICATION), HSA_ID, UNIT_ID).statusCode())
        .as("the fake login")
        .isEqualTo(204);
    return client;
  }
}
