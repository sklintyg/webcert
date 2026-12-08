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
package se.inera.intyg.webcert.infrastructure.security.auth;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.RequestDispatcher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class FrameAncestorsHeaderWriterTest {

  private static final String X_FRAME_OPTIONS = "X-Frame-Options";
  private static final String CONTENT_SECURITY_POLICY = "Content-Security-Policy";

  private final FrameAncestorsHeaderWriter writer = new FrameAncestorsHeaderWriter();

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"/", "/certificate/x", "/index.html"})
  void anAppPathMayBeFramedByNoOne(String path) {
    final MockHttpServletResponse response = write(request(path, null));

    assertMayBeFramedByNoOne(response);
  }

  @Test
  void anAssetMayBeFramedByNoOne() {
    final MockHttpServletResponse response = write(request("/assets/index-x.js", null));

    assertMayBeFramedByNoOne(response);
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"/api/user", "/webcert/web/user/launch/x"})
  void aBackendPathMayBeFramedByTheSameOriginOnly(String path) {
    final MockHttpServletResponse response = write(request(path, null));

    assertMayBeFramedByTheSameOriginOnly(response);
  }

  /** The print iframe frames the backend's pdf from the same origin. */
  @Test
  void thePdfIsABackendPath() {
    final MockHttpServletResponse response = write(request("/moduleapi/intyg/lisjp/x/pdf", null));

    assertMayBeFramedByTheSameOriginOnly(response);
  }

  /**
   * The class is read from the servlet path and the path info, as the fallback and the security
   * rule read it, not from the request URI, which carries the context path.
   */
  @Test
  void theContextPathIsNotPartOfThePath() {
    final MockHttpServletRequest request = request("/api/user", null);
    request.setContextPath("/certificate");
    request.setRequestURI("/certificate/api/user");

    assertMayBeFramedByTheSameOriginOnly(write(request));
  }

  /** A servlet mapped on {@code /*} has an empty servlet path and the whole path as path info. */
  @Test
  void thePathInfoIsPartOfThePath() {
    final MockHttpServletRequest request = request("", "/api/user");

    assertMayBeFramedByTheSameOriginOnly(write(request));
  }

  /**
   * An error dispatch's servlet path is Spring Boot's error path, {@code /server-error}, a backend
   * prefix; the class is the original request's, here a missing asset's.
   */
  @Test
  void anErrorDispatchIsClassedByTheOriginalPath() {
    assertMayBeFramedByNoOne(write(errorDispatchOf("/assets/no-such.js")));
  }

  @Test
  void anErrorDispatchOfABackendPathMayBeFramedByTheSameOrigin() {
    assertMayBeFramedByTheSameOriginOnly(write(errorDispatchOf("/api/x")));
  }

  /** The original request's URI carries the context path, which is not part of the path. */
  @Test
  void anErrorDispatchsContextPathIsNotPartOfThePath() {
    final MockHttpServletRequest request = errorDispatchOf("/certificate/api/x");
    request.setContextPath("/certificate");

    assertMayBeFramedByTheSameOriginOnly(write(request));
  }

  /**
   * An error dispatch that does not carry the original request's URI is classed by its own path,
   * Spring Boot's error path, a backend prefix.
   */
  @Test
  void anErrorDispatchWithoutTheOriginalUriIsClassedByItsOwnPath() {
    final MockHttpServletRequest request = request("/server-error", null);
    request.setDispatcherType(DispatcherType.ERROR);

    assertMayBeFramedByTheSameOriginOnly(write(request));
  }

  /**
   * The first dispatch's frame headers, written on its commit, are not replaced on its error
   * dispatch, so the two never disagree.
   */
  @Test
  void aFrameHeaderAlreadyWrittenIsKept() {
    final MockHttpServletResponse response = new MockHttpServletResponse();
    response.setHeader(X_FRAME_OPTIONS, "DENY");
    response.setHeader(CONTENT_SECURITY_POLICY, "frame-ancestors 'none'");

    writer.writeHeaders(request("/api/user", null), response);

    assertMayBeFramedByNoOne(response);
  }

  private MockHttpServletResponse write(MockHttpServletRequest request) {
    final MockHttpServletResponse response = new MockHttpServletResponse();
    writer.writeHeaders(request, response);
    return response;
  }

  private static MockHttpServletRequest request(String servletPath, String pathInfo) {
    final MockHttpServletRequest request = new MockHttpServletRequest("GET", servletPath);
    request.setServletPath(servletPath);
    request.setPathInfo(pathInfo);
    return request;
  }

  /** An error dispatch to Spring Boot's error path of a request to the original URI. */
  private static MockHttpServletRequest errorDispatchOf(String originalUri) {
    final MockHttpServletRequest request = request("/server-error", null);
    request.setDispatcherType(DispatcherType.ERROR);
    request.setAttribute(RequestDispatcher.ERROR_REQUEST_URI, originalUri);
    return request;
  }

  private static void assertMayBeFramedByNoOne(MockHttpServletResponse response) {
    assertThat(response.getHeaders(X_FRAME_OPTIONS)).as(X_FRAME_OPTIONS).containsExactly("DENY");
    assertThat(response.getHeaders(CONTENT_SECURITY_POLICY))
        .as(CONTENT_SECURITY_POLICY)
        .containsExactly("frame-ancestors 'none'");
  }

  private static void assertMayBeFramedByTheSameOriginOnly(MockHttpServletResponse response) {
    assertThat(response.getHeaders(X_FRAME_OPTIONS))
        .as(X_FRAME_OPTIONS)
        .containsExactly("SAMEORIGIN");
    assertThat(response.getHeaders(CONTENT_SECURITY_POLICY))
        .as(CONTENT_SECURITY_POLICY)
        .containsExactly("frame-ancestors 'self'");
  }
}
