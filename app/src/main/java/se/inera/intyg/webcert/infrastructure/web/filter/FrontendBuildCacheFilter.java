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
package se.inera.intyg.webcert.infrastructure.web.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.WebUtils;
import se.inera.intyg.webcert.infrastructure.security.cookie.IneraCookieSerializer;
import se.inera.intyg.webcert.infrastructure.security.filter.PortGuardFilter;

/**
 * Tells a browser that has never been told to clear its cache, once: an old {@code index.html} it
 * holds without asking the server, as nginx's cached heuristically, or a page its back-forward
 * cache keeps, still sends the backend's requests, its API calls, a journal system's launch and the
 * login's redirect. The browser's {@value #COOKIE} cookie records that it has been told; its value
 * is {@code FrontendBuild}'s id at the time, which nothing compares. A later build does not clear
 * again: the {@value #HEADER} header reloads a tab that runs an older one.
 *
 * <p>On a request on the application port without the cookie, the answer carries {@code
 * Clear-Site-Data: "cache"} and sets the cookie to the build for a year, {@code HttpOnly}, with the
 * session cookie's {@code SameSite} rule ({@link IneraCookieSerializer}), so that it reaches the
 * server wherever the session cookie does: no {@code SameSite} for a user agent that rule excludes,
 * whatever the scheme; otherwise {@code SameSite=None} on a secure request and {@code Lax} on a
 * plain one; and {@code Secure} on a secure one. It never writes through the session's serializer
 * bean.
 *
 * <p>Every answer it sees on the application port, with the cookie or without, carries the build in
 * {@value #HEADER}, so that a tab left open across a deploy, whose browser already holds the
 * cookie, learns that it runs another build than the server's and reloads.
 *
 * <p>It does nothing without a build, as for a jar without the bundle, nor on the SOAP, internal or
 * management port, which no browser uses: it asks the port guard, which it sits behind, which port
 * the request is on. It is in the chain every path but the bundle's files goes through, and not in
 * theirs: an asset's answer must not clear the cache it fills.
 */
public class FrontendBuildCacheFilter extends OncePerRequestFilter {

  static final String COOKIE = "WEBCERT_BUILD";
  static final String HEADER = "Webcert-Build";

  private static final String CLEAR_SITE_DATA = "Clear-Site-Data";
  private static final String CACHE = "\"cache\"";
  private static final Duration A_YEAR = Duration.ofDays(365);

  private final String build;
  private final PortGuardFilter portGuard;

  /**
   * @param build the frontend's build, empty without one
   * @param portGuard the chain's port guard, which tells the application port
   */
  public FrontendBuildCacheFilter(String build, PortGuardFilter portGuard) {
    this.build = build;
    this.portGuard = portGuard;
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    return build.isEmpty() || !portGuard.isOnTheApplicationPort(request);
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    response.setHeader(HEADER, build);
    if (WebUtils.getCookie(request, COOKIE) == null) {
      response.setHeader(CLEAR_SITE_DATA, CACHE);
      response.addHeader(HttpHeaders.SET_COOKIE, cookie(request).toString());
    }
    filterChain.doFilter(request, response);
  }

  /**
   * The cookie by the session cookie's rule, in {@code IneraCookieSerializer}'s order: the excluded
   * user agent first, then the scheme.
   */
  private ResponseCookie cookie(HttpServletRequest request) {
    final ResponseCookie.ResponseCookieBuilder cookie =
        ResponseCookie.from(COOKIE, build)
            .path("/")
            .maxAge(A_YEAR)
            .httpOnly(true)
            .secure(request.isSecure());
    if (IneraCookieSerializer.isExcludedFromSameSiteNone(
        request.getHeader(HttpHeaders.USER_AGENT))) {
      return cookie.build();
    }
    return cookie.sameSite(request.isSecure() ? "None" : "Lax").build();
  }
}
