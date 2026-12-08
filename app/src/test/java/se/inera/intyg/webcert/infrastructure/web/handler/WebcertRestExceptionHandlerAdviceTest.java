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
package se.inera.intyg.webcert.infrastructure.web.handler;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.lang.reflect.Method;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.ExceptionHandlerMethodResolver;
import se.inera.intyg.webcert.application.common.exception.WebCertServiceErrorCodeEnum;

class WebcertRestExceptionHandlerAdviceTest {

  /** What Jackson's parser says of a malformed body, which names the character it choked on. */
  private static final String PARSER_TEXT =
      "JSON parse error: Unexpected character ('n' (code 110)): was expecting double-quote";

  /** What Spring says of a missing body, which names the controller method's signature. */
  private static final String MISSING_BODY_TEXT =
      "Required request body is missing: public org.springframework.http.ResponseEntity<java.lang.Void>"
          + " se.inera.intyg.webcert.application.clientlog.LogController.logError("
          + "se.inera.intyg.webcert.application.clientlog.dto.ErrorLogRequestDTO)";

  private final WebcertRestExceptionHandlerAdvice advice = new WebcertRestExceptionHandlerAdvice();

  private final Logger adviceLogger =
      (Logger) LoggerFactory.getLogger(WebcertRestExceptionHandlerAdvice.class);

  private final ListAppender<ILoggingEvent> log = new ListAppender<>();

  @BeforeEach
  void attachLog() {
    log.start();
    adviceLogger.addAppender(log);
  }

  @AfterEach
  void detachLog() {
    adviceLogger.detachAppender(log);
  }

  /** Spring picks a handler declared for the exception over the catch-all for RuntimeException. */
  @Test
  void anUnreadableBodyIsHandledByItsOwnHandlerNotTheRuntimeExceptionOne() {
    final Method handler =
        new ExceptionHandlerMethodResolver(WebcertRestExceptionHandlerAdvice.class)
            .resolveMethod(unreadable(PARSER_TEXT));

    assertThat(handler).isNotNull();
    assertThat(handler.getAnnotation(ExceptionHandler.class).value())
        .containsExactly(HttpMessageNotReadableException.class);
  }

  /** The caller is told its body could not be read, and not what the parser or Spring said. */
  @ParameterizedTest
  @ValueSource(strings = {PARSER_TEXT, MISSING_BODY_TEXT})
  void anUnreadableBodyIsABadRequestWithAFixedMessage(String exceptionMessage) {
    final var response =
        advice.handleHttpMessageNotReadable(
            unreadable(exceptionMessage), new MockHttpServletRequest("POST", "/api/log/error"));

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertThat(response.getBody())
        .extracting(
            WebcertRestExceptionResponse::getErrorCode, WebcertRestExceptionResponse::getMessage)
        .containsExactly(
            WebCertServiceErrorCodeEnum.UNKNOWN_INTERNAL_PROBLEM, "Request body could not be read");
  }

  /**
   * The log line, at WARN, names the exception's class and the path, and carries neither the
   * exception's message nor its stack trace.
   */
  @ParameterizedTest
  @ValueSource(strings = {PARSER_TEXT, MISSING_BODY_TEXT})
  void anUnreadableBodyIsLoggedOnOneLineWithoutItsMessageOrStackTrace(String exceptionMessage) {
    advice.handleHttpMessageNotReadable(
        unreadable(exceptionMessage), new MockHttpServletRequest("POST", "/api/log/error"));

    assertThat(log.list)
        .singleElement()
        .satisfies(
            event -> {
              assertThat(event.getLevel()).isEqualTo(Level.WARN);
              assertThat(event.getFormattedMessage())
                  .isEqualTo(
                      "Request body could not be read: HttpMessageNotReadableException on /api/log/error");
              assertThat(event.getThrowableProxy()).as("the stack trace").isNull();
            });
  }

  /** A personnummer in the path, as the SRS endpoints carry one, is not logged in clear text. */
  @Test
  void aPersonnummerInThePathIsNotLogged() {
    advice.handleHttpMessageNotReadable(
        unreadable(PARSER_TEXT),
        new MockHttpServletRequest("PUT", "/api/srs/consent/191212121212/x"));

    assertThat(log.list)
        .singleElement()
        .extracting(ILoggingEvent::getFormattedMessage)
        .asString()
        .startsWith(
            "Request body could not be read: HttpMessageNotReadableException on /api/srs/consent/")
        .doesNotContain("191212121212");
  }

  @Test
  void anyOtherRuntimeExceptionIsStillAnInternalErrorWithItsMessage() {
    final var response = advice.handleRuntimeException(new IllegalStateException("what failed"));

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    assertThat(response.getBody())
        .extracting(
            WebcertRestExceptionResponse::getErrorCode, WebcertRestExceptionResponse::getMessage)
        .containsExactly(WebCertServiceErrorCodeEnum.UNKNOWN_INTERNAL_PROBLEM, "what failed");
  }

  private static HttpMessageNotReadableException unreadable(String message) {
    return new HttpMessageNotReadableException(message, new MockHttpInputMessage(new byte[0]));
  }
}
