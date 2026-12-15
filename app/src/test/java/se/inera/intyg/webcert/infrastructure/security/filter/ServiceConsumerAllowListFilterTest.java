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

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import jakarta.servlet.ServletException;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class ServiceConsumerAllowListFilterTest {

  private static final int APPLICATION = 8080;
  private static final int SOAP = 8083;
  private static final String PATH = "/services/create-draft-certificate/v3.0";
  private static final String ALLOWED = "HSASERVICES-106J";
  private static final String OTHER = "T-OTHER";

  private final MockHttpServletResponse response = new MockHttpServletResponse();
  private final MockFilterChain chain = new MockFilterChain();

  private final Logger filterLogger =
      (Logger) LoggerFactory.getLogger(ServiceConsumerAllowListFilter.class);
  private final ListAppender<ILoggingEvent> log = new ListAppender<>();
  private Level levelBefore;

  @BeforeEach
  void attachLog() {
    levelBefore = filterLogger.getLevel();
    filterLogger.setLevel(Level.WARN);
    log.start();
    filterLogger.addAppender(log);
  }

  @AfterEach
  void detachLog() {
    filterLogger.detachAppender(log);
    filterLogger.setLevel(levelBefore);
  }

  @Test
  void shallPassSoapRequestWithoutVerifyHeaderWhenEnabled() throws ServletException, IOException {
    final MockHttpServletRequest request = request(SOAP);

    enabled(List.of(ALLOWED)).doFilter(request, response, chain);

    assertPassed(request);
  }

  @Test
  void shallPassListedHsaId() throws ServletException, IOException {
    final MockHttpServletRequest request = fromTheProxy(SOAP, ALLOWED);

    enabled(List.of(OTHER + "-2", ALLOWED)).doFilter(request, response, chain);

    assertPassed(request);
  }

  @Test
  void shallRejectUnlistedHsaId() throws ServletException, IOException {
    enabled(List.of(ALLOWED)).doFilter(fromTheProxy(SOAP, OTHER), response, chain);

    assertRejected();
  }

  @Test
  void shallRejectMissingHsaIdWhenVerifyHeaderPresent() throws ServletException, IOException {
    enabled(List.of(ALLOWED)).doFilter(fromTheProxy(SOAP, null), response, chain);

    assertRejected();
    assertThat(log.list)
        .singleElement()
        .extracting(ILoggingEvent::getFormattedMessage)
        .asString()
        .contains("hsaId=missing");
  }

  @Test
  void shallRejectBlankHsaIdEvenWhenListHoldsBlank() throws ServletException, IOException {
    enabled(List.of(ALLOWED, " ")).doFilter(fromTheProxy(SOAP, " "), response, chain);

    assertRejected();
    assertThat(log.list)
        .singleElement()
        .extracting(ILoggingEvent::getFormattedMessage)
        .asString()
        .contains("hsaId=missing");
  }

  @Test
  void shallRejectEveryoneWhenEnabledWithEmptyList() throws ServletException, IOException {
    enabled(List.of()).doFilter(fromTheProxy(SOAP, ALLOWED), response, chain);

    assertRejected();
  }

  @Test
  void shallRejectEveryoneWhenEnabledWithNullList() throws ServletException, IOException {
    enabled(null).doFilter(fromTheProxy(SOAP, ALLOWED), response, chain);

    assertRejected();
  }

  @Test
  void shallPassUnlistedHsaIdWhenDisabled() throws ServletException, IOException {
    final MockHttpServletRequest request = fromTheProxy(SOAP, OTHER);

    new ServiceConsumerAllowListFilter(SOAP, false, List.of(ALLOWED))
        .doFilter(request, response, chain);

    assertPassed(request);
  }

  @Test
  void shallRejectCaseVariantOfListedHsaId() throws ServletException, IOException {
    enabled(List.of(ALLOWED)).doFilter(fromTheProxy(SOAP, "hsaservices-106j"), response, chain);

    assertRejected();
  }

  @Test
  void shallRejectPrefixOfListedHsaId() throws ServletException, IOException {
    enabled(List.of(ALLOWED)).doFilter(fromTheProxy(SOAP, "HSASERVICES-106"), response, chain);

    assertRejected();
  }

  @Test
  void shallPassUnlistedHsaIdOnApplicationPort() throws ServletException, IOException {
    final MockHttpServletRequest request = fromTheProxy(APPLICATION, OTHER);

    enabled(List.of(ALLOWED)).doFilter(request, response, chain);

    assertPassed(request);
  }

  @Test
  void shallLogHsaIdAndPathWhenRejected() throws ServletException, IOException {
    enabled(List.of(ALLOWED)).doFilter(fromTheProxy(SOAP, OTHER), response, chain);

    assertThat(log.list)
        .singleElement()
        .satisfies(
            event -> {
              assertThat(event.getLevel()).isEqualTo(Level.WARN);
              assertThat(event.getFormattedMessage())
                  .isEqualTo(
                      "Request was BLOCKED for service consumer hsaId=" + OTHER + " path=" + PATH);
            });
  }

  @Test
  void shallLogHsaIdOnOneLineWhenItHoldsLineBreaks() throws ServletException, IOException {
    enabled(List.of(ALLOWED)).doFilter(fromTheProxy(SOAP, OTHER + "\r\nFAKE"), response, chain);

    assertThat(log.list)
        .singleElement()
        .extracting(ILoggingEvent::getFormattedMessage)
        .isEqualTo(
            "Request was BLOCKED for service consumer hsaId=" + OTHER + "__FAKE path=" + PATH);
  }

  private static ServiceConsumerAllowListFilter enabled(List<String> hsaIds) {
    return new ServiceConsumerAllowListFilter(SOAP, true, hsaIds);
  }

  /** A SOAP call on the port, as an application inside the cluster sends it. */
  private static MockHttpServletRequest request(int port) {
    final MockHttpServletRequest request = new MockHttpServletRequest("POST", PATH);
    request.setLocalPort(port);
    return request;
  }

  /**
   * A SOAP call on the port as the mTLS proxy forwards it: the verification header and, unless
   * {@code null}, the HSA-ID header.
   */
  private static MockHttpServletRequest fromTheProxy(int port, String hsaId) {
    final MockHttpServletRequest request = request(port);
    request.addHeader("X-SSL-Client-Verify", "SUCCESS");
    if (hsaId != null) {
      request.addHeader("X-SSL-Client-HSAID", hsaId);
    }
    return request;
  }

  private void assertPassed(MockHttpServletRequest request) {
    assertThat(chain.getRequest()).as("the request passed on").isSameAs(request);
    assertThat(response.getStatus()).isEqualTo(200);
  }

  private void assertRejected() throws IOException {
    assertThat(chain.getRequest()).as("the request passed on").isNull();
    assertThat(response.getStatus()).isEqualTo(403);
    assertThat(response.getContentAsString()).isEmpty();
    assertThat(response.isCommitted()).as("sent as a status, not an error").isFalse();
  }
}
