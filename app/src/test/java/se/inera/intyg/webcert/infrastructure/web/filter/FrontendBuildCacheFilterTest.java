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

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockServletContext;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.GenericWebApplicationContext;
import se.inera.intyg.webcert.infrastructure.security.filter.PortGuardFilter;

class FrontendBuildCacheFilterTest {

  private static final int APPLICATION = 8080;
  private static final int INTERNAL = 8081;
  private static final int SOAP = 8083;

  private static final String BUILD = "7c0168f0e7e77642";
  private static final String CLEAR_SITE_DATA = "Clear-Site-Data";
  private static final String WEBCERT_BUILD = "Webcert-Build";

  /** A Chrome 6x, which the session cookie's rule gives no SameSite=None. */
  private static final String EXCLUDED_AGENT =
      "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) "
          + "Chrome/60.0.3112.78 Safari/537.36";

  private final FrontendBuildCacheFilter filter =
      new FrontendBuildCacheFilter(BUILD, new PortGuardFilter(SOAP, INTERNAL));
  private final MockHttpServletResponse response = new MockHttpServletResponse();
  private final MockFilterChain chain = new MockFilterChain();

  @Test
  void clearsAndSetsTheCookieWhenItIsMissing() throws ServletException, IOException {
    filter.doFilter(request(APPLICATION), response, chain);

    assertCleared();
    // The session cookie's SameSite on a plain request, and no Secure
    assertThat(response.getHeader(HttpHeaders.SET_COOKIE))
        .startsWith("WEBCERT_BUILD=" + BUILD + "; Path=/; Max-Age=31536000; Expires=")
        .endsWith("; HttpOnly; SameSite=Lax")
        .doesNotContain("Secure");
  }

  /** A browser told once is not told again on a new build: the build header reloads its tab. */
  @Test
  void sendsOnlyTheBuildWhenTheCookieNamesAnotherBuild() throws ServletException, IOException {
    final MockHttpServletRequest request = request(APPLICATION);
    request.setCookies(new Cookie("WEBCERT_BUILD", "0123456789abcdef"));

    filter.doFilter(request, response, chain);

    assertThat(chain.getRequest()).as("the request passed on").isNotNull();
    assertThat(response.getHeaderNames()).containsExactly(WEBCERT_BUILD);
    assertThat(response.getHeaders(WEBCERT_BUILD)).containsExactly(BUILD);
  }

  @Test
  void sendsTheBuildWhenItClears() throws ServletException, IOException {
    filter.doFilter(request(APPLICATION), response, chain);

    assertCleared();
    assertThat(response.getHeaders(WEBCERT_BUILD)).containsExactly(BUILD);
  }

  /** An open tab learns the deployed build from every answer, whatever the browser's cookie. */
  @Test
  void sendsOnlyTheBuildWhenTheCookieMatches() throws ServletException, IOException {
    final MockHttpServletRequest request = request(APPLICATION);
    request.setCookies(new Cookie("SESSION", "x"), new Cookie("WEBCERT_BUILD", BUILD));

    filter.doFilter(request, response, chain);

    assertThat(chain.getRequest()).as("the request passed on").isNotNull();
    assertThat(response.getHeaderNames()).containsExactly(WEBCERT_BUILD);
    assertThat(response.getHeaders(WEBCERT_BUILD)).containsExactly(BUILD);
  }

  @ParameterizedTest
  @ValueSource(ints = {SOAP, INTERNAL})
  void doesNothingOnTheSoapAndInternalPorts(int port) throws ServletException, IOException {
    filter.doFilter(request(port), response, chain);

    assertNothingSent();
  }

  @Test
  void doesNothingWithoutAnId() throws ServletException, IOException {
    new FrontendBuildCacheFilter("", new PortGuardFilter(SOAP, INTERNAL))
        .doFilter(request(APPLICATION), response, chain);

    assertNothingSent();
  }

  @Test
  void setsSameSiteNoneOnASecureRequest() throws ServletException, IOException {
    // No User-Agent on purpose: a missing one is not excluded from SameSite=None
    final MockHttpServletRequest request = request(APPLICATION);
    request.setSecure(true);

    filter.doFilter(request, response, chain);

    assertCleared();
    assertThat(response.getHeader(HttpHeaders.SET_COOKIE))
        .startsWith("WEBCERT_BUILD=" + BUILD + ";")
        .endsWith("; Secure; HttpOnly; SameSite=None");
  }

  /** An agent the session cookie's rule excludes gets no SameSite, as the session cookie. */
  @Test
  void setsNoSameSiteForAnExcludedAgentOnASecureRequest() throws ServletException, IOException {
    final MockHttpServletRequest request = request(APPLICATION);
    request.setSecure(true);
    request.addHeader(HttpHeaders.USER_AGENT, EXCLUDED_AGENT);

    filter.doFilter(request, response, chain);

    assertCleared();
    assertThat(response.getHeader(HttpHeaders.SET_COOKIE))
        .endsWith("; Secure; HttpOnly")
        .doesNotContain("SameSite");
  }

  /** The session cookie's rule excludes the agent before it looks at the scheme. */
  @Test
  void setsNoSameSiteForAnExcludedAgentOnAPlainRequest() throws ServletException, IOException {
    final MockHttpServletRequest request = request(APPLICATION);
    request.addHeader(HttpHeaders.USER_AGENT, EXCLUDED_AGENT);

    filter.doFilter(request, response, chain);

    assertCleared();
    assertThat(response.getHeader(HttpHeaders.SET_COOKIE))
        .endsWith("; HttpOnly")
        .doesNotContain("SameSite")
        .doesNotContain("Secure");
  }

  private void assertCleared() {
    assertThat(chain.getRequest()).as("the request passed on").isNotNull();
    assertThat(response.getHeaders(CLEAR_SITE_DATA)).containsExactly("\"cache\"");
    assertThat(response.getHeaders(HttpHeaders.SET_COOKIE)).hasSize(1);
  }

  /** Neither the clear, the cookie nor the build. */
  private void assertNothingSent() {
    assertThat(chain.getRequest()).as("the request passed on").isNotNull();
    assertThat(response.getHeaderNames()).isEmpty();
  }

  /** A GET of the web client's API on the port, in the application's own servlet context. */
  private static MockHttpServletRequest request(int port) {
    final MockServletContext servletContext = new MockServletContext();
    servletContext.setAttribute(
        WebApplicationContext.ROOT_WEB_APPLICATION_CONTEXT_ATTRIBUTE,
        new GenericWebApplicationContext(servletContext));
    final MockHttpServletRequest request =
        new MockHttpServletRequest(servletContext, "GET", "/api/user");
    request.setLocalPort(port);
    request.setServletPath("/api/user");
    return request;
  }
}
