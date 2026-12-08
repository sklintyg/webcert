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

import static se.inera.intyg.webcert.infrastructure.logging.MdcLogConstants.EVENT_CATEGORY;
import static se.inera.intyg.webcert.infrastructure.logging.MdcLogConstants.EVENT_DURATION;
import static se.inera.intyg.webcert.infrastructure.logging.MdcLogConstants.EVENT_OUTCOME;
import static se.inera.intyg.webcert.infrastructure.logging.MdcLogConstants.EVENT_OUTCOME_FAILURE;
import static se.inera.intyg.webcert.infrastructure.logging.MdcLogConstants.EVENT_OUTCOME_SUCCESS;
import static se.inera.intyg.webcert.infrastructure.logging.MdcLogConstants.EVENT_TYPE;
import static se.inera.intyg.webcert.infrastructure.logging.MdcLogConstants.EVENT_TYPE_ACCESS;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.LongSupplier;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.UriUtils;

/**
 * Writes one INFO line per request, the access log nginx wrote before the jar served the frontend
 * itself. Every key is an ECS 8.11 field with ECS's type: the method, HTTP version, path, status,
 * outcome, port, client address, user agent and duration in nanoseconds, and the event's kind,
 * category, type and dataset. The trace and session id are the MDC's, which {@link
 * MdcServletFilter} sets around this filter.
 *
 * <p>The query string and the referrer are never read: on {@code /visa/intyg/**} they carry
 * personal identity numbers, names and addresses. In the path, a segment that is a personal
 * identity or coordination number, and the segment after a leading {@code /create/}, the frontend
 * route whose parameter is a base64 identity number, are written as {@code *}. It masks segment by
 * segment rather than through {@link HashPatientIdHelper#fromUrl}, which other log lines use: a
 * segment is matched decoded, so an encoded or base64 number is caught as well, and it is written
 * as {@code *}, not as a pseudonym that would still tell the lines of one patient apart.
 *
 * <p>It runs on the request dispatch only, so a request whose status is set by {@code sendError}
 * leaves one line, with that status, and not a second for the error page's dispatch. A request the
 * chain throws on before its answer is sent is logged as a 500; one it throws on after, such as a
 * download the client dropped, with the status the client got.
 */
public class AccessLogFilter extends OncePerRequestFilter {

  private static final Logger LOG = LoggerFactory.getLogger(AccessLogFilter.class);

  private static final String HTTP_REQUEST_METHOD = "http.request.method";
  private static final String HTTP_VERSION = "http.version";
  private static final String URL_PATH = "url.path";
  private static final String HTTP_RESPONSE_STATUS_CODE = "http.response.status_code";
  private static final String SERVER_PORT = "server.port";
  private static final String CLIENT_IP = "client.ip";
  private static final String USER_AGENT_ORIGINAL = "user_agent.original";
  private static final String EVENT_KIND = "event.kind";
  private static final String EVENT_DATASET = "event.dataset";

  private static final String EVENT_KIND_EVENT = "event";
  private static final List<String> CATEGORIES = List.of("web");
  private static final List<String> TYPES = List.of(EVENT_TYPE_ACCESS);
  private static final String DATASET = "webcert.access";

  private static final String HTTP_PREFIX = "HTTP/";
  private static final String CREATE_ROUTE = "create";
  private static final String MASK = "*";
  private static final char PATH_PARAMETER = ';';

  /** A personal identity or coordination number: six or eight digits, a separator or none, four. */
  private static final Pattern IDENTITY_NUMBER = Pattern.compile("^(\\d{6}|\\d{8})[-+]?\\d{4}$");

  private static final int SERVER_ERROR = 500;
  private static final int FIRST_ERROR_STATUS = 400;

  private final LongSupplier nanoTime;

  public AccessLogFilter() {
    this(System::nanoTime);
  }

  /** A filter that measures the duration on {@code nanoTime}, read in nanoseconds. */
  AccessLogFilter(LongSupplier nanoTime) {
    this.nanoTime = nanoTime;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    final long start = nanoTime.getAsLong();
    boolean chainReturned = false;
    try {
      filterChain.doFilter(request, response);
      chainReturned = true;
    } finally {
      if (LOG.isInfoEnabled()) {
        final int status =
            chainReturned || response.isCommitted() ? response.getStatus() : SERVER_ERROR;
        log(request, status, nanoTime.getAsLong() - start);
      }
    }
  }

  private static void log(HttpServletRequest request, int status, long durationNanos) {
    final String method = request.getMethod();
    final String path = maskedPath(request.getRequestURI());
    final String userAgent = request.getHeader("User-Agent");
    final Map<String, Object> pairs = new LinkedHashMap<>();
    pairs.put(HTTP_REQUEST_METHOD, method);
    pairs.put(HTTP_VERSION, version(request.getProtocol()));
    pairs.put(URL_PATH, path);
    pairs.put(HTTP_RESPONSE_STATUS_CODE, (long) status);
    pairs.put(SERVER_PORT, (long) request.getLocalPort());
    pairs.put(CLIENT_IP, request.getRemoteAddr());
    if (StringUtils.hasLength(userAgent)) {
      pairs.put(USER_AGENT_ORIGINAL, userAgent);
    }
    pairs.put(EVENT_DURATION, durationNanos);
    pairs.put(EVENT_KIND, EVENT_KIND_EVENT);
    pairs.put(EVENT_CATEGORY, CATEGORIES);
    pairs.put(EVENT_TYPE, TYPES);
    pairs.put(
        EVENT_OUTCOME,
        status >= FIRST_ERROR_STATUS ? EVENT_OUTCOME_FAILURE : EVENT_OUTCOME_SUCCESS);
    pairs.put(EVENT_DATASET, DATASET);

    // Boot's ECS format drops a line whose key is in the MDC as well.
    pairs.keySet().forEach(MDC::remove);
    final var line = LOG.atInfo();
    pairs.forEach(line::addKeyValue);
    line.log("{} {} {}", method, path, status);
  }

  /** {@code HTTP/1.1} as ECS writes it, {@code 1.1}. */
  private static String version(String protocol) {
    return protocol != null && protocol.startsWith(HTTP_PREFIX)
        ? protocol.substring(HTTP_PREFIX.length())
        : protocol;
  }

  /**
   * The request URI as sent, but its segments that carry an identity number written as {@code *}:
   * one that, without its {@code ;} path parameter and decoded, is an identity number, and the one
   * after a first segment {@code create} in any case, as the frontend's router matches it.
   */
  private static String maskedPath(String requestUri) {
    final String[] segments = requestUri.split("/", -1);
    final int createRouteParameter = createRouteParameter(segments);
    for (int i = 0; i < segments.length; i++) {
      if ((i == createRouteParameter && !segments[i].isEmpty())
          || IDENTITY_NUMBER.matcher(decoded(withoutPathParameter(segments[i]))).matches()) {
        segments[i] = MASK;
      }
    }
    return String.join("/", segments);
  }

  /** The index of the segment after a first non-empty segment {@code create}, or -1. */
  private static int createRouteParameter(String[] segments) {
    for (int i = 0; i < segments.length; i++) {
      if (!segments[i].isEmpty()) {
        return CREATE_ROUTE.equalsIgnoreCase(withoutPathParameter(segments[i])) ? i + 1 : -1;
      }
    }
    return -1;
  }

  /** The segment without its {@code ;} path parameter, which Tomcat strips before it maps. */
  private static String withoutPathParameter(String segment) {
    final int parameter = segment.indexOf(PATH_PARAMETER);
    return parameter < 0 ? segment : segment.substring(0, parameter);
  }

  /** The segment URL-decoded, a {@code +} kept as itself; as sent when it is not valid encoding. */
  private static String decoded(String segment) {
    try {
      return UriUtils.decode(segment, StandardCharsets.UTF_8);
    } catch (IllegalArgumentException _) {
      return segment;
    }
  }
}
