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

import java.net.http.HttpResponse;
import java.util.List;
import org.assertj.core.api.Condition;
import org.springframework.core.env.Environment;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

/**
 * The port matrix's surfaces and ports, and what its test classes assert of a cell, so that a cell
 * is defined once whichever context asserts it. An instance gives the port numbers of one context.
 */
final class PortMatrix {

  /** Where the application port sends a client that is not logged in, when a login is needed. */
  static final String ERROR_PAGE = "/error?reason=auth-exception-resource";

  /** The fake login's user; the testability and internal API paths ask about its terms. */
  static final String HSA_ID = "TSTNMT2321000156-DRAA";

  /**
   * A surface by a path of it that changes nothing, and what its body has when it serves: a marker
   * only its body has, or, for testability and the internal API, the whole body. Their path asks
   * whether the fake login's user has approved the terms, and the answer is {@code false} because
   * nothing in the suite approves them in the MySQL the contexts share.
   */
  enum Surface {
    WEB_CLIENT_API("/api/user", "\"links\"", false),
    MODULE_API("/moduleapi/stat", "\"fragaSvarValdEnhet\"", false),
    SAML("/saml2/service-provider-metadata/siths", "md:EntityDescriptor", false),
    SOAP("/services/create-draft-certificate/v3.0?wsdl", "wsdl:definitions", false),
    TESTABILITY("/testability/anvandare/approvedTerms/" + HSA_ID, "false", true),
    AUTH_TESTABILITY("/authtestability/user/role", "LAKARE", false),
    INTERNAL_API("/internalapi/terms/approved/" + HSA_ID, "false", true),
    ACTUATOR("/actuator/health", "\"status\":\"UP\"", false);

    final String path;
    final String marker;
    final Condition<String> served;

    Surface(String path, String marker, boolean markerIsTheBody) {
      this.path = path;
      this.marker = marker;
      this.served =
          markerIsTheBody
              ? new Condition<>(marker::equals, "the body %s", marker)
              : new Condition<>(body -> body.contains(marker), "a body containing %s", marker);
    }
  }

  /** A port by the property its number is in, once the context has started. */
  enum Port {
    APPLICATION("local.server.port"),
    SOAP("soap.port"),
    INTERNAL("internal.api.port"),
    MANAGEMENT("local.management.port");

    private final String property;

    Port(String property) {
      this.property = property;
    }
  }

  private final Environment environment;

  PortMatrix(Environment environment) {
    this.environment = environment;
  }

  /** The port's number in this context. */
  int number(Port port) {
    return environment.getRequiredProperty(port.property, Integer.class);
  }

  /** The surface serves: 200, with the body it gives. */
  static void assertServes(HttpResponse<String> response, Surface surface) {
    assertThat(response.statusCode()).isEqualTo(200);
    assertThat(response.body()).is(surface.served);
  }

  /**
   * The surface is refused by the port: 404 with an empty body, what a port answers for a path that
   * is not its own, to every client.
   */
  static void assertRefused(HttpResponse<String> response) {
    assertThat(response.statusCode()).isEqualTo(404);
    assertThat(response.body()).isEmpty();
  }

  /**
   * The surface is refused to the error page: 302 there, without the surface's marker. The
   * application port's answer to a client that is not logged in, for a path it does not serve
   * without a login.
   */
  static void assertRefusedToTheErrorPage(HttpResponse<String> response, Surface surface) {
    assertThat(response.statusCode()).isEqualTo(302);
    assertThat(response.headers().firstValue("Location"))
        .hasValueSatisfying(location -> assertThat(location).endsWith(ERROR_PAGE));
    assertThat(response.body()).doesNotContain(surface.marker);
  }

  /** Every path pattern the context's controllers are mapped to. */
  static List<String> pathPatterns(RequestMappingHandlerMapping mapping) {
    return mapping.getHandlerMethods().keySet().stream()
        .flatMap(info -> info.getPatternValues().stream())
        .toList();
  }
}
