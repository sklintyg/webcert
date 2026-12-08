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
import static se.inera.intyg.webcert.integrationtest.ports.PortMatrix.Port.APPLICATION;
import static se.inera.intyg.webcert.integrationtest.ports.PortMatrix.Port.INTERNAL;
import static se.inera.intyg.webcert.integrationtest.ports.PortMatrix.Port.MANAGEMENT;
import static se.inera.intyg.webcert.integrationtest.ports.PortMatrix.Port.SOAP;
import static se.inera.intyg.webcert.integrationtest.ports.PortMatrix.Surface.AUTH_TESTABILITY;
import static se.inera.intyg.webcert.integrationtest.ports.PortMatrix.Surface.TESTABILITY;
import static se.inera.intyg.webcert.integrationtest.ports.PortMatrix.assertRefused;
import static se.inera.intyg.webcert.integrationtest.ports.PortMatrix.assertRefusedToTheErrorPage;
import static se.inera.intyg.webcert.integrationtest.ports.PortMatrix.pathPatterns;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.testcontainers.lifecycle.Startable;
import se.inera.intyg.webcert.integrationtest.ports.PortMatrix.Port;
import se.inera.intyg.webcert.integrationtest.ports.PortMatrix.Surface;
import se.inera.intyg.webcert.integrationtest.support.ProdIntegrationTest;
import se.inera.intyg.webcert.integrationtest.support.WebcertClient;

/**
 * The cells of the port matrix that depend on the profile: under {@code prod}, testability and auth
 * testability are refused on every port. The client is anonymous, because the fake login is
 * testability's and absent here.
 *
 * <p>On the SOAP, internal and management ports they are refused as every path that is not the
 * port's own is, 404 with an empty body, whatever the profile. On the application port the profile
 * refuses them, and the security chain sends the anonymous client to its error page. That status
 * does not say the surface is absent. Testability's refusal differs from {@code dev}, where {@link
 * PortMatrixIT} shows the same anonymous client served, but the rule that lets that client in is
 * gated by the same profiles as the controllers; auth testability sends an anonymous client to the
 * error page under {@code dev} as well. That neither has a handler here is asserted beside the
 * status.
 */
@ProdIntegrationTest
class ProdPortMatrixIT {

  private final WebcertClient client = new WebcertClient();
  private final PortMatrix ports;

  ProdPortMatrixIT(@Autowired Environment environment) {
    this.ports = new PortMatrix(environment);
  }

  static Stream<Arguments> refusedByThePort() {
    return Stream.of(
        arguments(TESTABILITY, SOAP),
        arguments(TESTABILITY, INTERNAL),
        arguments(TESTABILITY, MANAGEMENT),
        arguments(AUTH_TESTABILITY, SOAP),
        arguments(AUTH_TESTABILITY, INTERNAL),
        arguments(AUTH_TESTABILITY, MANAGEMENT));
  }

  @ParameterizedTest(name = "{0} is refused on the {1} port under prod")
  @MethodSource
  void refusedByThePort(Surface surface, Port port) throws IOException, InterruptedException {
    assertRefused(client.get(ports.number(port), surface.path));
  }

  static Stream<Arguments> refusedByTheProfile() {
    return Stream.of(arguments(TESTABILITY, APPLICATION), arguments(AUTH_TESTABILITY, APPLICATION));
  }

  @ParameterizedTest(name = "{0} is refused on the {1} port under prod, to the error page")
  @MethodSource
  void refusedByTheProfile(Surface surface, Port port) throws IOException, InterruptedException {
    assertRefusedToTheErrorPage(client.get(ports.number(port), surface.path), surface);
  }

  /**
   * The context serves what it should, so the refusals above are not a context that serves none.
   */
  @Test
  void configurationServesOnTheApplicationPort() throws IOException, InterruptedException {
    final HttpResponse<String> response = client.get(ports.number(APPLICATION), "/api/config");

    assertThat(response.statusCode()).isEqualTo(200);
    assertThat(response.body()).contains("\"VERSION\"");
  }

  /** That the surfaces are absent, which the anonymous refusals above cannot show. */
  @ParameterizedTest(name = "{0} has no handler")
  @ValueSource(strings = {"/testability", "/authtestability"})
  void hasNoHandler(
      String prefix,
      @Autowired @Qualifier("requestMappingHandlerMapping") RequestMappingHandlerMapping mapping) {
    assertThat(pathPatterns(mapping)).noneMatch(pattern -> pattern.startsWith(prefix));
  }

  /**
   * The containers are the JVM's, not this context's: Boot closes a container that is a bean with
   * the context that holds it, which would stop it under the suite's other context.
   */
  @Test
  void noContainerIsABeanOfTheContext(@Autowired ApplicationContext context) {
    assertThat(context.getBeanNamesForType(Startable.class)).as("the container beans").isEmpty();
  }
}
