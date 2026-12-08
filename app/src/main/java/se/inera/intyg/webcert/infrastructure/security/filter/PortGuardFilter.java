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

import jakarta.servlet.DispatcherType;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.boot.actuate.endpoint.web.WebServerNamespace;
import org.springframework.web.context.support.WebApplicationContextUtils;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Keeps each of the application's four ports to its own paths, and answers every other path there
 * with 404 and an empty body, as a port that has no such path would:
 *
 * <ul>
 *   <li>the SOAP port, {@code soap.port}, serves {@code /services} only;
 *   <li>the internal port, {@code internal.api.port}, serves {@code /internalapi} only;
 *   <li>the management port, Spring Boot's management server, serves {@code /actuator} only;
 *   <li>the application port, {@code server.port}, serves every path but those three.
 * </ul>
 *
 * <p>It is a filter of the security chain, not a servlet filter of its own, because the management
 * server is a web server with a servlet context of its own, and of the application's filters it
 * runs the security chain only. It sits behind Spring Security's header writer, so its 404 carries
 * the headers every response the chain writes carries, and ahead of every filter that asks for a
 * login, so it still refuses before any login is asked and a client with a session and one without
 * get the same answer. It sets the status rather than sending an error: an error dispatch to {@code
 * /error} needs a login, and the chain would send a client that is not logged in to its error page
 * instead.
 *
 * <p>The SOAP and internal ports are connectors of the application's web server and are told by
 * their numbers; the management port by the server namespace of the application context its servlet
 * context belongs to. Only a request's first dispatch is checked: a forward or an error dispatch
 * goes on from a path the port was let in on.
 */
public class PortGuardFilter extends OncePerRequestFilter {

  private static final String SOAP_PREFIX = "/services";
  private static final String INTERNAL_API_PREFIX = "/internalapi";
  private static final String MANAGEMENT_PREFIX = "/actuator";
  private static final List<String> NOT_ON_THE_APPLICATION_PORT =
      List.of(SOAP_PREFIX, INTERNAL_API_PREFIX, MANAGEMENT_PREFIX);

  private final int soapPort;
  private final int internalApiPort;

  public PortGuardFilter(int soapPort, int internalApiPort) {
    this.soapPort = soapPort;
    this.internalApiPort = internalApiPort;
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    return request.getDispatcherType() != DispatcherType.REQUEST;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    if (isAllowedOnThisPort(request)) {
      filterChain.doFilter(request, response);
    } else {
      response.setStatus(HttpServletResponse.SC_NOT_FOUND);
    }
  }

  private boolean isAllowedOnThisPort(HttpServletRequest request) {
    final String path = pathWithinApplication(request);
    if (isOnTheManagementServer(request)) {
      return isUnder(path, MANAGEMENT_PREFIX);
    }
    if (request.getLocalPort() == soapPort) {
      return isUnder(path, SOAP_PREFIX);
    }
    if (request.getLocalPort() == internalApiPort) {
      return isUnder(path, INTERNAL_API_PREFIX);
    }
    return NOT_ON_THE_APPLICATION_PORT.stream().noneMatch(prefix -> isUnder(path, prefix));
  }

  /**
   * Whether the request came in on the application port, {@code server.port}: on none of the SOAP
   * and internal ports and not on the management server, whatever its path. For a filter of the
   * chain behind the guard that serves the application port alone.
   */
  public boolean isOnTheApplicationPort(HttpServletRequest request) {
    return !isOnTheManagementServer(request)
        && request.getLocalPort() != soapPort
        && request.getLocalPort() != internalApiPort;
  }

  private static boolean isOnTheManagementServer(HttpServletRequest request) {
    return WebServerNamespace.MANAGEMENT.equals(
        WebServerNamespace.from(
            WebApplicationContextUtils.getRequiredWebApplicationContext(
                request.getServletContext())));
  }

  /**
   * The path after the context path as the servlet container mapped it to a servlet, decoded and
   * normalised, so that a path the container serves under a prefix is seen under it.
   */
  private static String pathWithinApplication(HttpServletRequest request) {
    final String pathInfo = request.getPathInfo();
    return pathInfo == null ? request.getServletPath() : request.getServletPath() + pathInfo;
  }

  private static boolean isUnder(String path, String prefix) {
    return path.equals(prefix) || path.startsWith(prefix + "/");
  }
}
