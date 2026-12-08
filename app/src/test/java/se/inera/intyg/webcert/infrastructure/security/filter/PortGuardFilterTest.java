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
package se.inera.intyg.webcert.infrastructure.security.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.ServletException;
import java.io.IOException;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.boot.actuate.endpoint.web.WebServerNamespace;
import org.springframework.boot.web.server.context.WebServerApplicationContext;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockServletContext;
import org.springframework.web.context.WebApplicationContext;

class PortGuardFilterTest {

  private static final int APPLICATION = 8080;
  private static final int INTERNAL = 8081;
  private static final int MANAGEMENT = 8082;
  private static final int SOAP = 8083;

  private final PortGuardFilter guard = new PortGuardFilter(SOAP, INTERNAL);
  private final MockHttpServletResponse response = new MockHttpServletResponse();
  private final MockFilterChain chain = new MockFilterChain();

  static Stream<Arguments> passes() {
    return Stream.of(
        arguments(APPLICATION, "/api/user", null),
        arguments(APPLICATION, "/servicesX", null),
        arguments(SOAP, "/services", "/create-draft-certificate/v3.0"),
        arguments(SOAP, "/services", null),
        arguments(INTERNAL, "/internalapi/terms/approved/TSTNMT2321000156-DRAA", null),
        arguments(MANAGEMENT, "/actuator/health", null),
        arguments(MANAGEMENT, "/actuator", null));
  }

  @ParameterizedTest(name = "on port {0}, servlet path {1} and path info {2} pass")
  @MethodSource
  void passes(int port, String servletPath, String pathInfo) throws ServletException, IOException {
    guard.doFilter(request(port, servletPath, pathInfo), response, chain);

    assertThat(chain.getRequest()).as("the request passed on").isNotNull();
    assertThat(response.getStatus()).isEqualTo(200);
  }

  static Stream<Arguments> refuses() {
    return Stream.of(
        arguments(APPLICATION, "/services", "/create-draft-certificate/v3.0"),
        arguments(APPLICATION, "/services", null),
        arguments(APPLICATION, "/internalapi/terms/approved/TSTNMT2321000156-DRAA", null),
        arguments(APPLICATION, "/actuator/health", null),
        arguments(APPLICATION, "/actuator", null),
        arguments(SOAP, "/api/user", null),
        arguments(SOAP, "/servicesX", null),
        arguments(SOAP, "/internalapi/terms/approved/TSTNMT2321000156-DRAA", null),
        arguments(INTERNAL, "/api/user", null),
        arguments(INTERNAL, "/services", "/create-draft-certificate/v3.0"),
        arguments(INTERNAL, "/actuator/health", null),
        arguments(MANAGEMENT, "/saml2/service-provider-metadata/siths", null),
        arguments(MANAGEMENT, "/internalapi/terms/approved/TSTNMT2321000156-DRAA", null));
  }

  @ParameterizedTest(name = "on port {0}, servlet path {1} and path info {2} are refused")
  @MethodSource
  void refuses(int port, String servletPath, String pathInfo) throws ServletException, IOException {
    guard.doFilter(request(port, servletPath, pathInfo), response, chain);

    assertThat(chain.getRequest()).as("the request passed on").isNull();
    assertThat(response.getStatus()).isEqualTo(404);
    assertThat(response.getContentAsString()).isEmpty();
    assertThat(response.isCommitted()).as("an error page dispatched").isFalse();
  }

  static Stream<Arguments> isOnTheApplicationPort() {
    return Stream.of(
        arguments(APPLICATION, true),
        arguments(SOAP, false),
        arguments(INTERNAL, false),
        arguments(MANAGEMENT, false));
  }

  /** What another filter asks the guard: the port is told whatever the path. */
  @ParameterizedTest(name = "on port {0}: {1}")
  @MethodSource
  void isOnTheApplicationPort(int port, boolean onTheApplicationPort) {
    assertThat(guard.isOnTheApplicationPort(request(port, "/api/user", null)))
        .as("on the application port")
        .isEqualTo(onTheApplicationPort);
  }

  @Test
  void anEncodedPathIsRefusedByThePathTheServletIsMappedTo() throws ServletException, IOException {
    final MockHttpServletRequest request =
        request(APPLICATION, "/services", "/create-draft-certificate/v3.0");
    request.setRequestURI("/%73ervices/create-draft-certificate/v3.0");

    guard.doFilter(request, response, chain);

    assertThat(chain.getRequest()).as("the request passed on").isNull();
    assertThat(response.getStatus()).isEqualTo(404);
  }

  @Test
  void anErrorDispatchPassesOnAnyPort() throws ServletException, IOException {
    final MockHttpServletRequest request = request(INTERNAL, "/error", null);
    request.setDispatcherType(DispatcherType.ERROR);

    guard.doFilter(request, response, chain);

    assertThat(chain.getRequest()).as("the request passed on").isNotNull();
  }

  /**
   * A request as Tomcat gives it to the filter: on the port, with the path split as the servlet
   * mapped to it splits it, and in the servlet context of the web server the port belongs to, the
   * management server's for {@link #MANAGEMENT}.
   */
  private static MockHttpServletRequest request(int port, String servletPath, String pathInfo) {
    final MockServletContext servletContext = new MockServletContext();
    servletContext.setAttribute(
        WebApplicationContext.ROOT_WEB_APPLICATION_CONTEXT_ATTRIBUTE,
        applicationContext(port == MANAGEMENT ? WebServerNamespace.MANAGEMENT.getValue() : null));
    final MockHttpServletRequest request =
        new MockHttpServletRequest(
            servletContext, "GET", servletPath + (pathInfo == null ? "" : pathInfo));
    request.setLocalPort(port);
    request.setServletPath(servletPath);
    request.setPathInfo(pathInfo);
    return request;
  }

  private static WebApplicationContext applicationContext(String serverNamespace) {
    final WebApplicationContext context =
        mock(
            WebApplicationContext.class,
            withSettings().extraInterfaces(WebServerApplicationContext.class));
    when(((WebServerApplicationContext) context).getServerNamespace()).thenReturn(serverNamespace);
    return context;
  }
}
