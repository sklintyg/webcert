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
package se.inera.intyg.webcert.infrastructure.logging;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.slf4j.event.KeyValuePair;
import org.springframework.boot.logging.logback.StructuredLogEncoder;
import org.springframework.core.env.Environment;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import se.inera.intyg.webcert.infrastructure.config.WebFilterConfig;
import se.inera.intyg.webcert.infrastructure.web.filter.AllowCorsFilter;
import se.inera.intyg.webcert.infrastructure.web.filter.DefaultCharacterEncodingFilter;
import se.inera.intyg.webcert.infrastructure.web.filter.LaunchIdValidationFilter;
import se.inera.intyg.webcert.infrastructure.web.filter.UnitSelectedAssuranceFilter;

class AccessLogFilterTest {

  private static final String CLIENT_IP = "203.0.113.7";
  private static final int LOCAL_PORT = 8080;
  private static final String USER_AGENT = "Mozilla/5.0 (X11; Linux x86_64) Firefox/131.0";
  private static final long FIVE_MILLISECONDS_IN_NANOSECONDS = 5_000_000L;

  private final AccessLogFilter filter = new AccessLogFilter();

  private final Logger filterLogger = (Logger) LoggerFactory.getLogger(AccessLogFilter.class);

  private final ListAppender<ILoggingEvent> log = new MdcCapturingAppender();

  private Level levelBefore;

  @BeforeEach
  void attachLog() {
    levelBefore = filterLogger.getLevel();
    filterLogger.setLevel(Level.INFO);
    log.start();
    filterLogger.addAppender(log);
  }

  @AfterEach
  void detachLog() {
    filterLogger.detachAppender(log);
    filterLogger.setLevel(levelBefore);
    MDC.clear();
  }

  /** One INFO line, with every key, read after the chain ran, and the message names the request. */
  @Test
  void aRequestIsLoggedOnceAtInfoWithEveryKeyAndTheStatusTheChainSet()
      throws ServletException, IOException {
    final MockHttpServletRequest request = request("/api/x");
    request.addHeader("User-Agent", USER_AGENT);

    filter.doFilter(request, new MockHttpServletResponse(), settingStatus(201));

    final ILoggingEvent event = onlyEvent();
    assertThat(event.getLevel()).isEqualTo(Level.INFO);
    assertThat(event.getFormattedMessage()).isEqualTo("GET /api/x 201");
    assertThat(pairs(event))
        .containsOnlyKeys(
            "http.request.method",
            "http.version",
            "url.path",
            "http.response.status_code",
            "server.port",
            "client.ip",
            "user_agent.original",
            "event.duration",
            "event.kind",
            "event.category",
            "event.type",
            "event.outcome",
            "event.dataset")
        .containsAllEntriesOf(
            Map.ofEntries(
                Map.entry("http.request.method", "GET"),
                Map.entry("http.version", "1.1"),
                Map.entry("url.path", "/api/x"),
                Map.entry("http.response.status_code", 201L),
                Map.entry("server.port", (long) LOCAL_PORT),
                Map.entry("client.ip", CLIENT_IP),
                Map.entry("user_agent.original", USER_AGENT),
                Map.entry("event.kind", "event"),
                Map.entry("event.category", List.of("web")),
                Map.entry("event.type", List.of("access")),
                Map.entry("event.outcome", "success"),
                Map.entry("event.dataset", "webcert.access")));
    assertThat((Long) pairs(event).get("event.duration")).isNotNegative();
  }

  /**
   * The duration is the chain's time on the filter's clock, in nanoseconds, ECS's unit: a chain
   * that takes 5 ms logs 5,000,000.
   */
  @Test
  void theDurationIsInNanoseconds() throws ServletException, IOException {
    final AtomicLong now = new AtomicLong(1_000L);
    new AccessLogFilter(now::get)
        .doFilter(
            request("/api/x"),
            new MockHttpServletResponse(),
            (req, res) -> {
              now.addAndGet(FIVE_MILLISECONDS_IN_NANOSECONDS);
              ((HttpServletResponse) res).setStatus(200);
            });

    assertThat((Long) pairs(onlyEvent()).get("event.duration"))
        .isEqualTo(FIVE_MILLISECONDS_IN_NANOSECONDS);
  }

  /** A request without a user agent, or with an empty one, has no user agent key. */
  @ParameterizedTest
  @NullAndEmptySource
  void aRequestWithoutAUserAgentHasNoUserAgentKey(String userAgent)
      throws ServletException, IOException {
    final MockHttpServletRequest request = request("/api/x");
    if (userAgent != null) {
      request.addHeader("User-Agent", userAgent);
    }

    filter.doFilter(request, new MockHttpServletResponse(), settingStatus(201));

    assertThat(pairs(onlyEvent())).doesNotContainKey("user_agent.original");
  }

  /** A client or server error is a failure; a redirect and a not-modified are a success. */
  @ParameterizedTest
  @CsvSource({
    "400, failure",
    "404, failure",
    "500, failure",
    "399, success",
    "302, success",
    "304, success"
  })
  void theOutcomeIsAFailureFromStatus400(int status, String outcome)
      throws ServletException, IOException {
    filter.doFilter(request("/api/x"), new MockHttpServletResponse(), settingStatus(status));

    assertThat(pairs(onlyEvent())).containsEntry("event.outcome", outcome);
  }

  /**
   * A request the chain throws on before its answer is sent is logged as a 500, and the exception
   * goes on unchanged.
   */
  @Test
  void aRequestTheChainThrowsOnIsLoggedAs500AndTheExceptionPropagates() {
    final ServletException thrown = new ServletException("the handler failed");

    assertThatThrownBy(
            () ->
                filter.doFilter(
                    request("/api/x"),
                    new MockHttpServletResponse(),
                    (req, res) -> {
                      throw thrown;
                    }))
        .isSameAs(thrown);

    final ILoggingEvent event = onlyEvent();
    assertThat(pairs(event))
        .containsEntry("http.response.status_code", 500L)
        .containsEntry("event.outcome", "failure");
    assertThat(event.getFormattedMessage()).isEqualTo("GET /api/x 500");
  }

  /**
   * A request the chain throws on after its answer was committed, such as a download the client
   * dropped, is logged with the status the client got, and the exception goes on unchanged.
   */
  @Test
  void aRequestThatThrowsAfterItsAnswerWasCommittedIsLoggedWithTheCommittedStatus() {
    final IOException thrown = new IOException("the client went away");

    assertThatThrownBy(
            () ->
                filter.doFilter(
                    request("/api/x"),
                    new MockHttpServletResponse(),
                    (req, res) -> {
                      ((HttpServletResponse) res).setStatus(200);
                      res.flushBuffer();
                      throw thrown;
                    }))
        .isSameAs(thrown);

    final ILoggingEvent event = onlyEvent();
    assertThat(pairs(event))
        .containsEntry("http.response.status_code", 200L)
        .containsEntry("event.outcome", "success");
    assertThat(event.getFormattedMessage()).isEqualTo("GET /api/x 200");
  }

  /**
   * The error page's dispatch after a {@code sendError} goes through the chain and logs nothing.
   */
  @Test
  void theErrorDispatchRunsTheChainOnceAndLogsNothing() throws ServletException, IOException {
    final MockHttpServletRequest request = request("/error");
    request.setDispatcherType(DispatcherType.ERROR);
    request.setAttribute("jakarta.servlet.error.request_uri", "/assets/missing.js");
    final AtomicInteger chainRuns = new AtomicInteger();

    filter.doFilter(
        request, new MockHttpServletResponse(), (req, res) -> chainRuns.incrementAndGet());

    assertThat(chainRuns).hasValue(1);
    assertThat(log.list).isEmpty();
  }

  /**
   * A segment that is a personal identity or coordination number, with or without its separator,
   * encoded or not, and the SPA's {@code /create/} route's base64 identity number, are masked.
   */
  @ParameterizedTest
  @CsvSource({
    "/api/patient/191212121212, /api/patient/*",
    "/api/srs/i/19121212-1212/d, /api/srs/i/*/d",
    "/x/121212+1212, /x/*",
    "/x/121212%2B1212, /x/*",
    "/create/MTkxMjEyMTIxMjEy, /create/*",
    "/api/patient/191212121212;x, /api/patient/*",
    "//create/MTkxMjEyMTIxMjEy, //create/*",
    "/Create/MTkxMjEyMTIxMjEy, /Create/*"
  })
  void anIdentityNumberInThePathIsMasked(String uri, String logged)
      throws ServletException, IOException {
    filter.doFilter(request(uri), new MockHttpServletResponse(), settingStatus(200));

    final ILoggingEvent event = onlyEvent();
    assertThat(pairs(event)).containsEntry("url.path", logged);
    assertThat(event.getFormattedMessage()).isEqualTo("GET " + logged + " 200");
  }

  /**
   * An id that is not an identity number, a {@code create} segment not the route's or without a
   * parameter, and a segment that is not valid percent-encoding, stay.
   */
  @ParameterizedTest
  @ValueSource(
      strings = {
        "/api/certificate/0f6a5b0e-6f0e-4bb4-9b6e-2b1b0f0b1c1d",
        "/x/TSTNMT2321000156-1077",
        "/x/12345",
        "/create",
        "/create/",
        "/certificate/abc/create/x",
        "/x/%zz"
      })
  void aPathWithoutAnIdentityNumberIsLoggedUnchanged(String uri)
      throws ServletException, IOException {
    filter.doFilter(request(uri), new MockHttpServletResponse(), settingStatus(200));

    assertThat(pairs(onlyEvent())).containsEntry("url.path", uri);
  }

  /** Neither the query string nor the referrer, which carry patient data, reach the line. */
  @Test
  void neitherTheQueryNorTheReferrerIsLogged() throws ServletException, IOException {
    final String query = "alternatePatientSSn=191212121212&fornamn=Tolvan";
    final MockHttpServletRequest request = request("/visa/intyg/abc");
    request.setQueryString(query);
    request.addParameter("alternatePatientSSn", "191212121212");
    request.addParameter("fornamn", "Tolvan");
    request.addHeader("Referer", "https://webcert.example/visa/intyg/abc?" + query);

    filter.doFilter(request, new MockHttpServletResponse(), settingStatus(200));

    final ILoggingEvent event = onlyEvent();
    assertThat(event.getFormattedMessage()).doesNotContain("191212121212", "Tolvan", "?");
    assertThat(pairs(event).values())
        .allSatisfy(
            value ->
                assertThat(String.valueOf(value)).doesNotContain("191212121212", "Tolvan", "?"));
  }

  /** With the logger above INFO the request still goes through the chain, and nothing is logged. */
  @Test
  void aLoggerAboveInfoLogsNothingAndTheChainStillRunsOnce() throws ServletException, IOException {
    filterLogger.setLevel(Level.WARN);
    final AtomicInteger chainRuns = new AtomicInteger();

    filter.doFilter(
        request("/api/x"),
        new MockHttpServletResponse(),
        (req, res) -> chainRuns.incrementAndGet());

    assertThat(chainRuns).hasValue(1);
    assertThat(log.list).isEmpty();
  }

  /**
   * A key the line writes that is also in the MDC would make Boot's ECS encoder refuse the line, so
   * the filter takes it out of the MDC; and each value is the Java type the encoder writes as ECS's
   * type, a number for a long and an array for a list.
   */
  @Test
  void theLineSurvivesAKeyOfItsOwnInTheMdcAndEncodesWithEcsTypes()
      throws ServletException, IOException {
    MDC.put("event.duration", "12");

    filter.doFilter(request("/api/x"), new MockHttpServletResponse(), settingStatus(200));

    final ILoggingEvent event = onlyEvent();
    final Map<String, Object> pairs = pairs(event);
    assertThat(event.getMDCPropertyMap().keySet()).doesNotContainAnyElementsOf(pairs.keySet());
    assertThat(pairs.get("event.duration")).isInstanceOf(Long.class);
    assertThat(pairs.get("http.response.status_code")).isInstanceOf(Long.class);
    assertThat(pairs.get("server.port")).isInstanceOf(Long.class);
    assertThat(pairs.get("event.category")).isInstanceOf(List.class);
    assertThat(pairs.get("event.type")).isInstanceOf(List.class);
    assertThat(ecsLine(event))
        .containsPattern("\"event\":\\{\"duration\":\\d+,")
        .contains(
            "\"http\":{\"request\":{\"method\":\"GET\"},\"version\":\"1.1\",\"response\":{\"status_code\":200}}",
            "\"server\":{\"port\":8080}",
            "\"category\":[\"web\"]",
            "\"type\":[\"access\"]");
  }

  /** The application registers the filter on every path at order 45, inside the MDC filter. */
  @Test
  void theApplicationRegistersTheFilterOnEveryPathAtOrder45() {
    final var registration =
        new WebFilterConfig(
                mock(MdcServletFilter.class),
                mock(MdcUserServletFilter.class),
                mock(DefaultCharacterEncodingFilter.class),
                mock(UnitSelectedAssuranceFilter.class),
                mock(LaunchIdValidationFilter.class),
                mock(AllowCorsFilter.class))
            .accessLogFilterRegistration();

    assertThat(registration.getOrder()).isEqualTo(45);
    assertThat(registration.getUrlPatterns()).containsExactly("/*");
    assertThat(registration.getFilter()).isInstanceOf(AccessLogFilter.class);
  }

  private static MockHttpServletRequest request(String uri) {
    final MockHttpServletRequest request = new MockHttpServletRequest("GET", uri);
    request.setRemoteAddr(CLIENT_IP);
    request.setLocalPort(LOCAL_PORT);
    return request;
  }

  private static FilterChain settingStatus(int status) {
    return (req, res) -> ((HttpServletResponse) res).setStatus(status);
  }

  private ILoggingEvent onlyEvent() {
    assertThat(log.list).as("the events logged").hasSize(1);
    return log.list.getFirst();
  }

  private static Map<String, Object> pairs(ILoggingEvent event) {
    final Map<String, Object> pairs = new LinkedHashMap<>();
    final List<KeyValuePair> keyValuePairs = event.getKeyValuePairs();
    if (keyValuePairs != null) {
      keyValuePairs.forEach(pair -> pairs.put(pair.key, pair.value));
    }
    return pairs;
  }

  /** The event as Boot's ECS console format writes it, as the application's log does. */
  private static String ecsLine(ILoggingEvent event) {
    final LoggerContext context = new LoggerContext();
    context.putObject(Environment.class.getName(), new MockEnvironment());
    final StructuredLogEncoder encoder = new StructuredLogEncoder();
    encoder.setContext(context);
    encoder.setFormat("ecs");
    encoder.start();
    try {
      return new String(encoder.encode(event), UTF_8);
    } finally {
      encoder.stop();
    }
  }

  /** Takes the MDC as it is when the line is logged, not when a test reads it. */
  private static final class MdcCapturingAppender extends ListAppender<ILoggingEvent> {

    @Override
    protected void append(ILoggingEvent event) {
      event.prepareForDeferredProcessing();
      super.append(event);
    }
  }
}
