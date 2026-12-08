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

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.net.URI;
import java.util.Collections;
import java.util.Map;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.boot.webmvc.autoconfigure.error.BasicErrorController;
import org.springframework.boot.webmvc.autoconfigure.error.ErrorViewResolver;
import org.springframework.boot.webmvc.error.ErrorAttributes;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.View;

/**
 * Webcert's error controller at Spring Boot's error path, {@code spring.web.error.path}, in place
 * of Spring Boot's {@link BasicErrorController}, which backs off when the context has an error
 * controller of its own. The user of the app sees its error page, {@code /error}, whenever
 * something goes wrong, not Spring Boot's whitelabel page. It answers:
 *
 * <ul>
 *   <li>a page navigation on the application port, a request whose {@code Accept} names {@code
 *       text/html} or whose {@code Sec-Fetch-Dest} is {@code document}, with a redirect to the
 *       app's {@code /error?reason=unknown}, unless {@code /error} itself is what failed;
 *   <li>every other request with Spring Boot's answer, unchanged: its JSON, and on the SOAP and
 *       internal ports, which do not serve the app, its page for a request that asks for HTML;
 *   <li>a request to the error path itself, which no error dispatch sent, with 404 and an empty
 *       body, whatever its {@code Accept}, for every method but {@code OPTIONS}, which Spring MVC
 *       answers itself with its {@code Allow}.
 * </ul>
 *
 * <p>The mapping is the property's value written out, because {@code SpaPathsCoverageTest} reads
 * mappings literally; {@code ServerErrorControllerTest} pins the two to the same path. A request
 * Tomcat rejects before Spring sees it never reaches this controller, and keeps Tomcat's page.
 */
@Controller
@RequestMapping("/server-error")
public class ServerErrorController extends BasicErrorController {

  private static final URI THE_APPS_ERROR_PAGE = URI.create("/error?reason=unknown");

  /** Renders nothing, so that a direct request's 404 has an empty body. */
  private static final View NO_BODY = (model, request, response) -> {};

  private final int soapPort;
  private final int internalApiPort;

  public ServerErrorController(
      ErrorAttributes errorAttributes,
      WebProperties webProperties,
      ObjectProvider<ErrorViewResolver> errorViewResolvers,
      @Value("${soap.port}") int soapPort,
      @Value("${internal.api.port}") int internalApiPort) {
    super(errorAttributes, webProperties.getError(), errorViewResolvers.orderedStream().toList());
    this.soapPort = soapPort;
    this.internalApiPort = internalApiPort;
  }

  /**
   * A request whose {@code Accept} prefers HTML. A direct request's empty 404 is the status and a
   * view that renders nothing.
   */
  @Override
  @RequestMapping(produces = MediaType.TEXT_HTML_VALUE)
  public ModelAndView errorHtml(HttpServletRequest request, HttpServletResponse response) {
    if (isDirect(request)) {
      response.setStatus(HttpServletResponse.SC_NOT_FOUND);
      return new ModelAndView(NO_BODY);
    }
    if (isOnTheApplicationPort(request) && !isAFailureOfTheAppsErrorPage(request)) {
      return new ModelAndView("redirect:" + THE_APPS_ERROR_PAGE);
    }
    return super.errorHtml(request, response);
  }

  /** Every other request. */
  @Override
  @RequestMapping
  public ResponseEntity<Map<String, @Nullable Object>> error(HttpServletRequest request) {
    if (isDirect(request)) {
      return ResponseEntity.notFound().build();
    }
    if (isOnTheApplicationPort(request)
        && !isAFailureOfTheAppsErrorPage(request)
        && isPageNavigation(request)) {
      return ResponseEntity.status(HttpStatus.FOUND).location(THE_APPS_ERROR_PAGE).build();
    }
    return super.error(request);
  }

  /** The container sets the status attribute on an error dispatch, and on nothing else. */
  private static boolean isDirect(HttpServletRequest request) {
    return request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE) == null;
  }

  /** The SOAP and internal ports are told by their numbers, as {@code PortGuardFilter} does. */
  private boolean isOnTheApplicationPort(HttpServletRequest request) {
    return request.getLocalPort() != soapPort && request.getLocalPort() != internalApiPort;
  }

  /** Sent back to the app's error page, a failure of that page would fail again, and loop. */
  private static boolean isAFailureOfTheAppsErrorPage(HttpServletRequest request) {
    return THE_APPS_ERROR_PAGE
        .getPath()
        .equals(request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI));
  }

  private static boolean isPageNavigation(HttpServletRequest request) {
    return "document".equals(request.getHeader("Sec-Fetch-Dest")) || acceptNamesHtml(request);
  }

  /**
   * {@code text/html} named on any {@code Accept} line, as Spring reads them all; a wildcard does
   * not name it.
   */
  private static boolean acceptNamesHtml(HttpServletRequest request) {
    try {
      return MediaType.parseMediaTypes(Collections.list(request.getHeaders(HttpHeaders.ACCEPT)))
          .stream()
          .anyMatch(MediaType.TEXT_HTML::equalsTypeAndSubtype);
    } catch (InvalidMediaTypeException _) {
      return false;
    }
  }
}
