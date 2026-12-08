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
package se.inera.intyg.webcert.integrationtest.logging;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import java.io.IOException;
import java.io.InputStream;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ClassPathResource;
import se.inera.intyg.webcert.infrastructure.logging.AccessLogFilter;
import se.inera.intyg.webcert.integrationtest.support.IntegrationTest;
import se.inera.intyg.webcert.integrationtest.support.WebcertClient;

/**
 * The access log over real HTTP: one line from {@code AccessLogFilter} for every request the
 * application's servlet context answers on the application, SOAP and internal-API ports, the
 * frontend's own files and the rejections Spring Security and the port guard answer among them,
 * with the trace id the MDC carries and the client the ingress forwarded for; none for the
 * management server.
 *
 * <p>Each case sends its own {@code x-trace-id} and reads only the lines that carry it. A line is
 * written after the response is sent, so a case waits for it, a bounded while.
 */
@IntegrationTest
class AccessLogIT {

  private static final String TRACE_ID_HEADER = "x-trace-id";
  private static final String TRACE_ID = "trace.id";

  private static final Duration LINE_WAIT = Duration.ofSeconds(10);

  private static final Pattern SCRIPT_FROM_ASSETS =
      Pattern.compile("<script[^>]*\\ssrc=\"(/assets/[^\"]+)\"");

  private final WebcertClient anonymous = new WebcertClient();
  private final Environment environment;
  private final Logger accessLogger = (Logger) LoggerFactory.getLogger(AccessLogFilter.class);
  private final LinesByTraceId lines = new LinesByTraceId();

  private Level levelBefore;

  @LocalServerPort private int port;

  AccessLogIT(@Autowired Environment environment) {
    this.environment = environment;
  }

  @BeforeEach
  void attachLog() {
    levelBefore = accessLogger.getLevel();
    accessLogger.setLevel(Level.INFO);
    lines.start();
    accessLogger.addAppender(lines);
  }

  @AfterEach
  void detachLog() {
    accessLogger.detachAppender(lines);
    accessLogger.setLevel(levelBefore);
  }

  /** The line is inside {@code MdcServletFilter}'s scope: it carries the trace id sent. */
  @Test
  void theAppsRootIsLoggedWithTheTraceIdSent() throws IOException, InterruptedException {
    final String traceId = newTraceId();

    final HttpResponse<String> response = anonymous.get(port, "/", TRACE_ID_HEADER, traceId);

    assertThat(response.statusCode()).as("the status of GET /").isEqualTo(200);
    final ILoggingEvent line = theOneLine(traceId);
    assertThat(pairs(line))
        .containsEntry("http.response.status_code", 200L)
        .containsEntry("url.path", "/");
    assertThat(line.getMDCPropertyMap()).containsEntry(TRACE_ID, traceId);
  }

  /** The frontend's own files, which their own chain serves, each leave a line. */
  @Test
  void theFrontendsOwnFilesAreLogged() throws IOException, InterruptedException {
    for (String path : List.of(assetTheIndexNames(), "/favicon.ico")) {
      final String traceId = newTraceId();

      final HttpResponse<String> response = anonymous.get(port, path, TRACE_ID_HEADER, traceId);

      assertThat(response.statusCode()).as("the status of GET %s", path).isEqualTo(200);
      assertThat(pairs(theOneLine(traceId)))
          .as("the line of GET %s", path)
          .containsEntry("http.response.status_code", 200L)
          .containsEntry("url.path", path);
    }
  }

  @Test
  void aMissingAssetIsLoggedAsNotFound() throws IOException, InterruptedException {
    final String traceId = newTraceId();

    final HttpResponse<String> response =
        anonymous.get(port, "/assets/missing.js", TRACE_ID_HEADER, traceId);

    assertThat(response.statusCode()).as("the status of GET /assets/missing.js").isEqualTo(404);
    assertThat(pairs(theOneLine(traceId)))
        .containsEntry("http.response.status_code", 404L)
        .containsEntry("url.path", "/assets/missing.js");
  }

  /** A conditional GET of an unchanged asset is answered 304, and the line says 304. */
  @Test
  void aNotModifiedAssetIsLoggedAs304() throws IOException, InterruptedException {
    final String asset = assetTheIndexNames();
    final String lastModified =
        anonymous
            .get(port, asset)
            .headers()
            .firstValue("Last-Modified")
            .orElseThrow(() -> new AssertionError("GET " + asset + " carries no Last-Modified"));
    final String traceId = newTraceId();

    final HttpResponse<String> response =
        anonymous.get(port, asset, TRACE_ID_HEADER, traceId, "If-Modified-Since", lastModified);

    assertThat(response.statusCode())
        .as("the status of GET %s, If-Modified-Since its Last-Modified", asset)
        .isEqualTo(304);
    assertThat(pairs(theOneLine(traceId))).containsEntry("http.response.status_code", 304L);
  }

  /** The line is outside Spring Security: a request it rejects is logged with its answer. */
  @Test
  void aRequestSpringSecurityRejectsIsLoggedWithItsStatus()
      throws IOException, InterruptedException {
    final String traceId = newTraceId();

    final HttpResponse<String> response =
        anonymous.get(port, "/api/user", TRACE_ID_HEADER, traceId, "Accept", "text/html");

    assertThat(response.statusCode())
        .as("the status Spring Security answers an anonymous GET /api/user with, a page asked")
        .isEqualTo(302);
    assertThat(pairs(theOneLine(traceId)))
        .containsEntry("http.response.status_code", (long) response.statusCode())
        .containsEntry("url.path", "/api/user");
  }

  /** The port guard's 404 on the SOAP port is logged, with the SOAP port. */
  @Test
  void theSoapPortIsLoggedWithItsPort() throws IOException, InterruptedException {
    assertThePortGuardsAnswerIsLogged(environment.getRequiredProperty("soap.port", Integer.class));
  }

  /** The port guard's 404 on the internal-API port is logged, with the internal-API port. */
  @Test
  void theInternalApiPortIsLoggedWithItsPort() throws IOException, InterruptedException {
    assertThePortGuardsAnswerIsLogged(
        environment.getRequiredProperty("internal.api.port", Integer.class));
  }

  /**
   * The management server takes none of the application's filters, so a probe leaves no line: none
   * with its trace id, and none on the management port, which a line written without {@code
   * MdcServletFilter}'s trace id would still name. A request on the application port after it is
   * waited for, so the probe's line, had there been one, has had the same time to arrive.
   */
  @Test
  void theManagementServerIsNotLogged() throws IOException, InterruptedException {
    final int managementPort =
        environment.getRequiredProperty("local.management.port", Integer.class);
    final String probeTraceId = newTraceId();
    final String afterTraceId = newTraceId();

    final HttpResponse<String> probe =
        anonymous.get(managementPort, "/actuator/health", TRACE_ID_HEADER, probeTraceId);
    anonymous.get(port, "/", TRACE_ID_HEADER, afterTraceId);
    theOneLine(afterTraceId);

    assertThat(lines.carrying(probeTraceId)).as("the lines of GET /actuator/health").isEmpty();
    assertThat(lines.all())
        .as("the lines on the management port")
        .noneSatisfy(
            line -> assertThat(pairs(line)).containsEntry("server.port", (long) managementPort));
    assertThat(probe.statusCode()).as("the status of GET /actuator/health").isEqualTo(200);
  }

  /**
   * The remote-IP valve runs before the filter: the client is the one the ingress forwarded for.
   */
  @Test
  void theClientIsTheAddressTheIngressForwardedFor() throws IOException, InterruptedException {
    final String traceId = newTraceId();

    anonymous.get(port, "/", TRACE_ID_HEADER, traceId, "X-Forwarded-For", "203.0.113.7");

    assertThat(pairs(theOneLine(traceId))).containsEntry("client.ip", "203.0.113.7");
  }

  private void assertThePortGuardsAnswerIsLogged(int otherPort)
      throws IOException, InterruptedException {
    final String traceId = newTraceId();

    final HttpResponse<String> response =
        anonymous.get(otherPort, "/api/user", TRACE_ID_HEADER, traceId);

    assertThat(response.statusCode())
        .as("the status of GET /api/user on port %s", otherPort)
        .isEqualTo(404);
    assertThat(pairs(theOneLine(traceId)))
        .containsEntry("http.response.status_code", 404L)
        .containsEntry("server.port", (long) otherPort);
  }

  /** The one line that carries the trace id, waited for. */
  private ILoggingEvent theOneLine(String traceId) throws InterruptedException {
    final List<ILoggingEvent> carrying = lines.awaitCarrying(traceId, LINE_WAIT);
    assertThat(carrying).as("the access-log lines with trace id %s", traceId).hasSize(1);
    return carrying.getFirst();
  }

  private static String newTraceId() {
    return UUID.randomUUID().toString();
  }

  private static Map<String, Object> pairs(ILoggingEvent event) {
    final Map<String, Object> pairs = new LinkedHashMap<>();
    if (event.getKeyValuePairs() != null) {
      event.getKeyValuePairs().forEach(pair -> pairs.put(pair.key, pair.value));
    }
    return pairs;
  }

  /** The first script under {@code /assets/} that the bundle's {@code index.html} loads. */
  private static String assetTheIndexNames() throws IOException {
    try (InputStream index = new ClassPathResource("static/index.html").getInputStream()) {
      final Matcher script = SCRIPT_FROM_ASSETS.matcher(new String(index.readAllBytes(), UTF_8));
      assertThat(script.find()).as("index.html loads a script from /assets/").isTrue();
      return script.group(1);
    }
  }

  /**
   * The lines logged while attached, each with the MDC as it was when it was logged, which {@code
   * MdcServletFilter} clears right after. Tomcat's threads append; the test's thread reads.
   */
  private static final class LinesByTraceId extends AppenderBase<ILoggingEvent> {

    private final List<ILoggingEvent> events = new ArrayList<>();

    @Override
    protected void append(ILoggingEvent event) {
      event.prepareForDeferredProcessing();
      synchronized (events) {
        events.add(event);
        events.notifyAll();
      }
    }

    List<ILoggingEvent> all() {
      synchronized (events) {
        return List.copyOf(events);
      }
    }

    List<ILoggingEvent> carrying(String traceId) {
      synchronized (events) {
        return events.stream()
            .filter(event -> traceId.equals(event.getMDCPropertyMap().get(TRACE_ID)))
            .toList();
      }
    }

    /** The lines that carry the trace id, once there is one or the wait is over. */
    List<ILoggingEvent> awaitCarrying(String traceId, Duration wait) throws InterruptedException {
      final long deadline = System.nanoTime() + wait.toNanos();
      synchronized (events) {
        List<ILoggingEvent> carrying = carrying(traceId);
        long left = deadline - System.nanoTime();
        while (carrying.isEmpty() && left > 0) {
          events.wait(Math.max(1, left / 1_000_000));
          carrying = carrying(traceId);
          left = deadline - System.nanoTime();
        }
        return carrying;
      }
    }
  }
}
