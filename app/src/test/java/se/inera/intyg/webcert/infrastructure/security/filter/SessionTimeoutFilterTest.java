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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static se.inera.intyg.webcert.infrastructure.security.filter.SessionTimeoutFilter.LAST_ACCESS_TIME_ATTRIBUTE_NAME;
import static se.inera.intyg.webcert.infrastructure.security.filter.SessionTimeoutFilter.TIME_TO_INVALIDATE_ATTRIBUTE_NAME;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockFilterConfig;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import se.inera.intyg.webcert.infrastructure.config.WebFilterConfig;
import se.inera.intyg.webcert.infrastructure.logging.MdcServletFilter;
import se.inera.intyg.webcert.infrastructure.logging.MdcUserServletFilter;
import se.inera.intyg.webcert.infrastructure.web.SpaPaths;
import se.inera.intyg.webcert.infrastructure.web.filter.AllowCorsFilter;
import se.inera.intyg.webcert.infrastructure.web.filter.DefaultCharacterEncodingFilter;
import se.inera.intyg.webcert.infrastructure.web.filter.LaunchIdValidationFilter;
import se.inera.intyg.webcert.infrastructure.web.filter.UnitSelectedAssuranceFilter;

/** Created by marced on 10/03/16. */
@ExtendWith(MockitoExtension.class)
class SessionTimeoutFilterTest {

  private static final String SKIP_RENEW_URL = "/test";
  private static final String OTHER_URL = "/any.html";
  private static final int FIVE_SECONDS_AGO = 5000;
  private static final int ONE_SECOND = 1;
  private static final int HALF_AN_HOUR = 1800;

  private SessionTimeoutFilter filter;

  @Mock HttpServletRequest request;

  @Mock HttpServletResponse response;

  @Mock FilterChain filterChain;

  @Mock HttpSession session;

  @BeforeEach
  void setupFilter() throws Exception {
    filter = new SessionTimeoutFilter();
    filter.setSkipRenewSessionUrls(SKIP_RENEW_URL);
    filter.initFilterBean();
  }

  @Test
  void testDoFilterInvalidSession() throws Exception {
    // Arrange
    setupMocks(ONE_SECOND, OTHER_URL);

    // Act
    filter.doFilterInternal(request, response, filterChain);

    // Assert
    verify(filterChain).doFilter(request, response);
    verify(session).invalidate();
    verify(session, never()).setAttribute(any(), any());
  }

  @Test
  void testDoFilterInvalidSessionWithSkipUrl() throws Exception {
    // Arrange
    setupMocks(ONE_SECOND, SKIP_RENEW_URL);

    // Act
    filter.doFilterInternal(request, response, filterChain);

    // Assert
    verify(filterChain).doFilter(request, response);
    verify(session).invalidate();
    verify(session, never()).setAttribute(any(), any());
  }

  @Test
  void testDoFilterValidSession() throws Exception {
    // Arrange
    setupMocks(HALF_AN_HOUR, OTHER_URL);

    // Act
    filter.doFilterInternal(request, response, filterChain);

    // Assert
    verify(filterChain).doFilter(request, response);
    verify(session, never()).invalidate();
    verify(session).setAttribute(eq(SessionTimeoutFilter.LAST_ACCESS_TIME_ATTRIBUTE_NAME), any());
  }

  @Test
  void testDoFilterValidSessionWithSkipUrl() throws Exception {
    // Arrange
    setupMocks(HALF_AN_HOUR, SKIP_RENEW_URL);

    // Act
    filter.doFilterInternal(request, response, filterChain);

    // Assert
    verify(filterChain).doFilter(request, response);
    verify(session, never()).invalidate();
    verify(session, never()).setAttribute(any(), any());
  }

  @Test
  void testInvalidateSessionIfTimeToInvalidateHasPassed() throws Exception {
    // Arrange
    setupMocks(HALF_AN_HOUR, SKIP_RENEW_URL, Instant.now().minusSeconds(1).toEpochMilli());

    // Act
    filter.doFilterInternal(request, response, filterChain);

    // Assert
    verify(filterChain).doFilter(request, response);
    verify(session, times(1)).invalidate();
    verify(session, never()).setAttribute(any(), any());
  }

  @Test
  void testDontInvalidateSessionIfTimeToInvalidateHasNotPassed() throws Exception {
    // Arrange
    setupMocks(HALF_AN_HOUR, SKIP_RENEW_URL, Instant.now().plusSeconds(2).toEpochMilli());

    // Act
    filter.doFilterInternal(request, response, filterChain);

    // Assert
    verify(filterChain).doFilter(request, response);
    verify(session, never()).invalidate();
    verify(session, never()).setAttribute(any(), any());
  }

  @Test
  void testDontInvalidateSessionIfTimeToInvalidateIsNull() throws Exception {
    // Arrange
    setupMocks(HALF_AN_HOUR, SKIP_RENEW_URL, null);

    // Act
    filter.doFilterInternal(request, response, filterChain);

    // Assert
    verify(filterChain).doFilter(request, response);
    verify(session, never()).invalidate();
    verify(session, never()).setAttribute(any(), any());
  }

  @Test
  void shallNotRenewTheSessionOnARequestForTheBundlesFiles() throws Exception {
    final var registeredFilter = registeredFilter();

    assertThat(
            List.of(
                "/assets/index-x.js",
                "/index.html",
                "/manifest.json",
                "/logo192.png",
                "/logo512.png",
                "/robots.txt",
                "/favicon.ico"))
        .allSatisfy(
            path ->
                assertThat(renewsTheSession(registeredFilter, path))
                    .as("GET %s renews the session", path)
                    .isFalse());
    assertThat(renewsTheSession(registeredFilter, "HEAD", "/assets/index-x.js"))
        .as("HEAD /assets/index-x.js renews the session")
        .isFalse();
  }

  @Test
  void shallNotReadTheSessionOnAGetOfTheBundlesFiles() throws Exception {
    final var registeredFilter = registeredFilter();

    assertThat(
            List.of(
                "/assets/index-x.js",
                "/manifest.json",
                "/logo192.png",
                "/logo512.png",
                "/robots.txt",
                "/favicon.ico"))
        .allSatisfy(
            path ->
                assertThat(readsTheSession(registeredFilter, path))
                    .as("GET %s reads the session", path)
                    .isFalse());
    assertThat(readsTheSession(registeredFilter, "/index.html"))
        .as("GET /index.html reads the session")
        .isTrue();
  }

  @Test
  void shallNotRenewTheSessionOnAnotherMethodOfAFileSpaPathsNames() throws Exception {
    final var registeredFilter = registeredFilter();

    assertThat(SpaPaths.bundleFilePaths())
        .isNotEmpty()
        .allSatisfy(
            path -> {
              final var file = path.endsWith("/") ? path + "index-x.js" : path;

              assertThat(renewsTheSession(registeredFilter, "POST", file))
                  .as("POST %s renews the session", file)
                  .isFalse();
            });
  }

  @Test
  void shallRenewTheSessionOnAPageLoad() throws Exception {
    final var registeredFilter = registeredFilter();

    assertThat(List.of("/certificate/abc", "/webcert/web/user/launch/certificate/abc"))
        .allSatisfy(
            path ->
                assertThat(renewsTheSession(registeredFilter, path))
                    .as("GET %s renews the session", path)
                    .isTrue());
  }

  /** The filter as the application registers it, with its skip list, initialised as a filter. */
  private static SessionTimeoutFilter registeredFilter() throws ServletException {
    final var registration =
        new WebFilterConfig(
                mock(MdcServletFilter.class),
                mock(MdcUserServletFilter.class),
                mock(DefaultCharacterEncodingFilter.class),
                mock(UnitSelectedAssuranceFilter.class),
                mock(LaunchIdValidationFilter.class),
                mock(AllowCorsFilter.class))
            .sessionTimeoutFilterRegistration();
    final var registeredFilter = registration.getFilter();
    registeredFilter.init(new MockFilterConfig());
    return registeredFilter;
  }

  /** Whether a GET of the path, in a session last used five seconds ago, renews that session. */
  private static boolean renewsTheSession(SessionTimeoutFilter registeredFilter, String path)
      throws ServletException, IOException {
    return renewsTheSession(registeredFilter, "GET", path);
  }

  /**
   * Whether a request of the method and the path, in a session last used five seconds ago, renews
   * that session. The request URI alone is set, which the skip list reads.
   */
  private static boolean renewsTheSession(
      SessionTimeoutFilter registeredFilter, String method, String path)
      throws ServletException, IOException {
    final Long lastAccess = System.currentTimeMillis() - FIVE_SECONDS_AGO;
    final var session = new MockHttpSession();
    session.setMaxInactiveInterval(HALF_AN_HOUR);
    session.setAttribute(LAST_ACCESS_TIME_ATTRIBUTE_NAME, lastAccess);
    final var request = new MockHttpServletRequest(method, path);
    request.setSession(session);

    registeredFilter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

    return !lastAccess.equals(session.getAttribute(LAST_ACCESS_TIME_ATTRIBUTE_NAME));
  }

  /**
   * Whether a GET of the path, in a session, asks the request for its session. The servlet path is
   * set, as the servlet container maps it.
   */
  private static boolean readsTheSession(SessionTimeoutFilter registeredFilter, String path)
      throws ServletException, IOException {
    final var sessionReads = new AtomicInteger();
    final var request =
        new MockHttpServletRequest("GET", path) {
          @Override
          public HttpSession getSession(boolean create) {
            sessionReads.incrementAndGet();
            return super.getSession(create);
          }
        };
    request.setServletPath(path);
    request.setSession(new MockHttpSession());

    registeredFilter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

    return sessionReads.get() > 0;
  }

  private void setupMocks(
      int sessionLengthInSeconds, String reportedRequestURI, Long timeToInvalidate) {
    setupMocks(sessionLengthInSeconds, reportedRequestURI);
    doReturn(timeToInvalidate).when(session).getAttribute(TIME_TO_INVALIDATE_ATTRIBUTE_NAME);
  }

  private void setupMocks(int sessionLengthInSeconds, String reportedRequestURI) {

    when(request.getSession(false)).thenReturn(session);
    when(request.getRequestURI()).thenReturn(reportedRequestURI);
    when(session.getAttribute(SessionTimeoutFilter.LAST_ACCESS_TIME_ATTRIBUTE_NAME))
        .thenReturn(System.currentTimeMillis() - FIVE_SECONDS_AGO);
    lenient().when(session.getMaxInactiveInterval()).thenReturn(sessionLengthInSeconds);
  }
}
