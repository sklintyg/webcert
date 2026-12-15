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
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Lets a request that came through the mTLS proxy reach the SOAP services only when the client
 * certificate the proxy verified names a service consumer on the allow list, and answers the others
 * 403 with an empty body and one warning naming the consumer's HSA-ID and the path.
 *
 * <p>The proxy verifies the consumer's certificate and forwards the request to the SOAP port with
 * the result in {@code X-SSL-Client-Verify} and the certificate's HSA-ID in {@code
 * X-SSL-Client-HSAID}. The SOAP port is not the proxy's alone: an application inside the cluster
 * calls it directly, and the proxy's own ping reaches it without a client certificate. So the first
 * header, not the port, tells a request from the proxy, and a request without it passes. Only the
 * SOAP port is checked, the one the proxy forwards to, so a browser that sends the header to the
 * application port is not refused by it.
 *
 * <p>An HSA-ID is allowed only when the list holds it exactly, case included. A missing or blank
 * one is never allowed, even when the list holds a blank entry, and with the list empty every
 * request from the proxy is refused. When the list is not enabled, every request passes.
 *
 * <p>It is a filter of the security chain, behind {@link PortGuardFilter}, so that it sees only the
 * paths the SOAP port serves, and ahead of every filter that asks for a login. It sets the status
 * rather than sending an error, as {@link PortGuardFilter} does: an error dispatch to {@code
 * /error} needs a login, and the chain would send a client that is not logged in to its error page
 * instead. Only a request's first dispatch is checked.
 */
@Slf4j
public class ServiceConsumerAllowListFilter extends OncePerRequestFilter {

  private static final String CLIENT_VERIFY_HEADER = "X-SSL-Client-Verify";
  private static final String CLIENT_HSA_ID_HEADER = "X-SSL-Client-HSAID";
  private static final String MISSING = "missing";

  private final int soapPort;
  private final boolean enabled;
  private final List<String> hsaIds;

  /**
   * @param soapPort the SOAP port, {@code soap.port}, the only port it checks
   * @param enabled whether the list is checked at all
   * @param hsaIds the HSA-IDs of the service consumers let through; {@code null} is an empty list
   */
  public ServiceConsumerAllowListFilter(int soapPort, boolean enabled, List<String> hsaIds) {
    this.soapPort = soapPort;
    this.enabled = enabled;
    this.hsaIds = hsaIds == null ? List.of() : List.copyOf(hsaIds);
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    return request.getDispatcherType() != DispatcherType.REQUEST;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    if (!isChecked(request)) {
      filterChain.doFilter(request, response);
      return;
    }
    final String hsaId = request.getHeader(CLIENT_HSA_ID_HEADER);
    if (isAllowed(hsaId)) {
      filterChain.doFilter(request, response);
      return;
    }
    log.warn(
        "Request was BLOCKED for service consumer hsaId={} path={}",
        forLog(hsaId),
        pathWithinApplication(request));
    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
  }

  /** Whether the list applies: enabled, on the SOAP port, and carrying the proxy's header. */
  private boolean isChecked(HttpServletRequest request) {
    return enabled
        && request.getLocalPort() == soapPort
        && request.getHeader(CLIENT_VERIFY_HEADER) != null;
  }

  private boolean isAllowed(String hsaId) {
    return hsaId != null && !hsaId.isBlank() && hsaIds.contains(hsaId);
  }

  /** The HSA-ID as a client sent it, on one line, or {@code missing}. */
  private static String forLog(String hsaId) {
    return hsaId == null || hsaId.isBlank() ? MISSING : hsaId.replaceAll("[\r\n]", "_");
  }

  private static String pathWithinApplication(HttpServletRequest request) {
    return request.getRequestURI().substring(request.getContextPath().length());
  }
}
