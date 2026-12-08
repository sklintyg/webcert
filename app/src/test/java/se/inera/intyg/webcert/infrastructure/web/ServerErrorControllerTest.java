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
package se.inera.intyg.webcert.infrastructure.web;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.servlet.RequestDispatcher;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.boot.webmvc.autoconfigure.error.ErrorViewResolver;
import org.springframework.boot.webmvc.error.DefaultErrorAttributes;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.PropertiesLoaderUtils;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.bind.annotation.RequestMapping;

class ServerErrorControllerTest {

  private static final int APPLICATION_PORT = 8080;
  private static final int INTERNAL_API_PORT = 8081;
  private static final int SOAP_PORT = 8083;

  private static final URI THE_APPS_ERROR_PAGE = URI.create("/error?reason=unknown");

  private final ServerErrorController controller =
      new ServerErrorController(
          new DefaultErrorAttributes(),
          new WebProperties(),
          new StaticListableBeanFactory().getBeanProvider(ErrorViewResolver.class),
          SOAP_PORT,
          INTERNAL_API_PORT);

  private final MockHttpServletResponse response = new MockHttpServletResponse();

  @Test
  void errorHtmlSendsAPageNavigationOnTheApplicationPortToTheAppsErrorPage() {
    final var page = controller.errorHtml(errorDispatch(APPLICATION_PORT), response);

    assertThat(page.getViewName()).isEqualTo("redirect:" + THE_APPS_ERROR_PAGE);
  }

  @Test
  void errorSendsSecFetchDestDocumentOnTheApplicationPortToTheAppsErrorPage() {
    final var request = errorDispatch(APPLICATION_PORT);
    request.addHeader("Sec-Fetch-Dest", "document");
    request.addHeader("Accept", "*/*");

    final var answer = controller.error(request);

    assertThat(answer.getStatusCode()).isEqualTo(HttpStatus.FOUND);
    assertThat(answer.getHeaders().getLocation()).isEqualTo(THE_APPS_ERROR_PAGE);
  }

  /** An {@code Accept} that names {@code text/html} after another type reaches {@code error}. */
  @Test
  void errorSendsAnAcceptThatNamesHtmlOnTheApplicationPortToTheAppsErrorPage() {
    final var request = errorDispatch(APPLICATION_PORT);
    request.addHeader("Accept", "application/json, text/html");

    final var answer = controller.error(request);

    assertThat(answer.getStatusCode()).isEqualTo(HttpStatus.FOUND);
    assertThat(answer.getHeaders().getLocation()).isEqualTo(THE_APPS_ERROR_PAGE);
  }

  /** Spring reads every {@code Accept} line, so a {@code text/html} on the second one counts. */
  @Test
  void errorSendsTextHtmlOnASecondAcceptLineOnTheApplicationPortToTheAppsErrorPage() {
    final var request = errorDispatch(APPLICATION_PORT);
    request.addHeader("Accept", "application/json");
    request.addHeader("Accept", "text/html");

    final var answer = controller.error(request);

    assertThat(answer.getStatusCode()).isEqualTo(HttpStatus.FOUND);
    assertThat(answer.getHeaders().getLocation()).isEqualTo(THE_APPS_ERROR_PAGE);
  }

  /**
   * No {@code Accept}, a wildcard, or one that does not parse. That the JSON has no message and no
   * trace with the app's settings is {@code ServerErrorIT}'s to show.
   */
  @ParameterizedTest(name = "Accept: {0}")
  @NullSource
  @ValueSource(strings = {"*/*", "not-a-media-type"})
  void errorKeepsBootsJsonForAnyOtherRequest(@Nullable String accept) {
    final var request = withAccept(errorDispatch(APPLICATION_PORT), accept);

    final var answer = controller.error(request);

    assertThat(answer.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    assertThat(answer.getHeaders().getLocation()).isNull();
    assertThat(answer.getBody())
        .containsEntry("status", 404)
        .doesNotContainKeys("message", "trace");
  }

  @ParameterizedTest(name = "on port {0}")
  @ValueSource(ints = {INTERNAL_API_PORT, SOAP_PORT})
  void errorHtmlKeepsBootsPageOnAnotherPort(int port) {
    final var page = controller.errorHtml(errorDispatch(port), response);

    assertThat(page.getViewName()).isEqualTo("error");
    assertThat(response.getStatus()).isEqualTo(404);
  }

  @ParameterizedTest(name = "on port {0}")
  @ValueSource(ints = {INTERNAL_API_PORT, SOAP_PORT})
  void errorKeepsBootsJsonForSecFetchDestDocumentOnAnotherPort(int port) {
    final var request = errorDispatch(port);
    request.addHeader("Sec-Fetch-Dest", "document");

    final var answer = controller.error(request);

    assertThat(answer.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    assertThat(answer.getHeaders().getLocation()).isNull();
    assertThat(answer.getBody()).containsEntry("status", 404);
  }

  /** A failure of the app's error page itself is not sent back to it, round and round. */
  @Test
  void errorHtmlKeepsBootsPageWhenTheAppsErrorPageItselfFailed() {
    final var request = errorDispatch(APPLICATION_PORT);
    request.setAttribute(RequestDispatcher.ERROR_REQUEST_URI, "/error");
    request.addHeader("Accept", "text/html");

    final var page = controller.errorHtml(request, response);

    assertThat(page.getViewName()).isEqualTo("error");
    assertThat(response.getStatus()).isEqualTo(404);
  }

  @Test
  void errorKeepsBootsJsonWhenTheAppsErrorPageItselfFailed() {
    final var request = errorDispatch(APPLICATION_PORT);
    request.setAttribute(RequestDispatcher.ERROR_REQUEST_URI, "/error");
    request.addHeader("Sec-Fetch-Dest", "document");

    final var answer = controller.error(request);

    assertThat(answer.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    assertThat(answer.getHeaders().getLocation()).isNull();
  }

  @Test
  void errorHtmlAnswersADirectRequestNotFoundWithAnEmptyBody() {
    final var page = controller.errorHtml(directRequest(), response);

    assertThat(page.getViewName())
        .as("no view name to resolve; ServerErrorIT reads the body")
        .isNull();
    assertThat(page.getView()).as("a view that renders nothing").isNotNull();
    assertThat(response.getStatus()).isEqualTo(404);
  }

  @Test
  void errorAnswersADirectRequestNotFoundWithAnEmptyBody() {
    final var answer = controller.error(directRequest());

    assertThat(answer.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    assertThat(answer.getBody()).isNull();
  }

  /**
   * Spring Boot dispatches an error to {@code spring.web.error.path}, and the controller is mapped
   * literally, so the two must be the same path. The test source set has an {@code
   * application.properties} of its own, so every one on the classpath is read.
   */
  @Test
  void theMappingIsSpringBootsErrorPath() throws IOException {
    final List<String> errorPaths = errorPathsOnTheClasspath();
    final var mapping =
        AnnotatedElementUtils.findMergedAnnotation(
            ServerErrorController.class, RequestMapping.class);

    assertThat(errorPaths).as("spring.web.error.path in application.properties").isNotEmpty();
    assertThat(mapping).isNotNull();
    assertThat(errorPaths).containsOnly(mapping.path());
  }

  /** {@code spring.web.error.path} from every {@code application.properties} that sets it. */
  private static List<String> errorPathsOnTheClasspath() throws IOException {
    final List<String> errorPaths = new ArrayList<>();
    for (final Resource properties :
        new PathMatchingResourcePatternResolver()
            .getResources("classpath*:application.properties")) {
      final Properties loaded = PropertiesLoaderUtils.loadProperties(properties);
      if (loaded.containsKey("spring.web.error.path")) {
        errorPaths.add(loaded.getProperty("spring.web.error.path"));
      }
    }
    return errorPaths;
  }

  private static MockHttpServletRequest withAccept(
      MockHttpServletRequest request, @Nullable String accept) {
    if (accept != null) {
      request.addHeader("Accept", accept);
    }
    return request;
  }

  /** A 404 dispatched to the error path, as the container does after {@code sendError}. */
  private static MockHttpServletRequest errorDispatch(int port) {
    final var request = new MockHttpServletRequest("GET", "/server-error");
    request.setLocalPort(port);
    request.setAttribute(RequestDispatcher.ERROR_STATUS_CODE, 404);
    request.setAttribute(RequestDispatcher.ERROR_REQUEST_URI, "/api/no-such-endpoint");
    return request;
  }

  /** A request to the error path itself, which no error dispatch sent. */
  private static MockHttpServletRequest directRequest() {
    final var request = new MockHttpServletRequest("GET", "/server-error");
    request.setLocalPort(APPLICATION_PORT);
    return request;
  }
}
