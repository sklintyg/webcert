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

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import se.inera.intyg.webcert.application.common.exception.WebCertServiceErrorCodeEnum;
import se.inera.intyg.webcert.application.common.exception.WebCertServiceException;
import se.inera.intyg.webcert.infrastructure.logging.HashPatientIdHelper;
import se.inera.intyg.webcert.infrastructure.security.authorities.AuthoritiesException;

@RestControllerAdvice(
    basePackages = {
      "se.inera.intyg.webcert.testability.auth",
      "se.inera.intyg.webcert.testability",
      "se.inera.intyg.webcert.application.certificate",
      "se.inera.intyg.webcert.application.message",
      "se.inera.intyg.webcert.application.list",
      "se.inera.intyg.webcert.application.user",
      "se.inera.intyg.webcert.application.patient",
      "se.inera.intyg.webcert.application.session",
      "se.inera.intyg.webcert.application.signing",
      "se.inera.intyg.webcert.application.notification",
      "se.inera.intyg.webcert.application.citizen",
      "se.inera.intyg.webcert.application.intyginfo",
      "se.inera.intyg.webcert.application.integratedunit",
      "se.inera.intyg.webcert.application.fmb",
      "se.inera.intyg.webcert.application.diagnosis",
      "se.inera.intyg.webcert.application.srs",
      "se.inera.intyg.webcert.application.statistics",
      "se.inera.intyg.webcert.application.privatepractitioner",
      "se.inera.intyg.webcert.application.erase",
      "se.inera.intyg.webcert.application.testcertificate",
      "se.inera.intyg.webcert.application.config",
      "se.inera.intyg.webcert.application.clientlog",
      "se.inera.intyg.webcert.testability.facade"
    })
public class WebcertRestExceptionHandlerAdvice {

  private static final Logger LOG =
      LoggerFactory.getLogger(WebcertRestExceptionHandlerAdvice.class);

  private static final String UNREADABLE_BODY = "Request body could not be read";

  @ExceptionHandler(WebCertServiceException.class)
  public ResponseEntity<WebcertRestExceptionResponse> handleWebCertServiceException(
      WebCertServiceException e) {
    if (e.getErrorCode() != WebCertServiceErrorCodeEnum.CONCURRENT_MODIFICATION) {
      LOG.warn(
          "Internal exception occured! Internal error code: {} Error message: {}",
          e.getErrorCode(),
          e.getMessage(),
          e);
    }
    return ResponseEntity.internalServerError()
        .body(new WebcertRestExceptionResponse(e.getErrorCode(), e.getMessage()));
  }

  @ExceptionHandler(AuthoritiesException.class)
  public ResponseEntity<WebcertRestExceptionResponse> handleAuthoritiesException(
      AuthoritiesException e) {
    LOG.warn("AuthValidation occured: ", e);
    return ResponseEntity.internalServerError()
        .body(
            new WebcertRestExceptionResponse(
                WebCertServiceErrorCodeEnum.AUTHORIZATION_PROBLEM, e.getMessage()));
  }

  @ExceptionHandler(RuntimeException.class)
  public ResponseEntity<WebcertRestExceptionResponse> handleRuntimeException(RuntimeException e) {
    LOG.error("Unhandled RuntimeException occured!", e);
    return ResponseEntity.internalServerError()
        .body(
            new WebcertRestExceptionResponse(
                WebCertServiceErrorCodeEnum.UNKNOWN_INTERNAL_PROBLEM, e.getMessage()));
  }

  /**
   * A request body no controller can read, malformed, missing or of the wrong shape, is the
   * caller's error: a 400 that says so and no more. The exception's message is the parser's text,
   * or for a missing body the controller method's signature, so neither the answer nor the log
   * carries it. The path is logged with a personnummer in it hashed, as SRS's paths carry one.
   */
  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<WebcertRestExceptionResponse> handleHttpMessageNotReadable(
      HttpMessageNotReadableException e, HttpServletRequest request) {
    if (LOG.isWarnEnabled()) {
      LOG.warn(
          UNREADABLE_BODY + ": {} on {}",
          e.getClass().getSimpleName(),
          HashPatientIdHelper.fromUrl(request.getRequestURI()));
    }
    return ResponseEntity.badRequest()
        .body(
            new WebcertRestExceptionResponse(
                WebCertServiceErrorCodeEnum.UNKNOWN_INTERNAL_PROBLEM, UNREADABLE_BODY));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<WebcertRestExceptionResponse> handleMethodArgumentNotValid(
      MethodArgumentNotValidException ex) {

    List<String> errors =
        ex.getBindingResult().getFieldErrors().stream().map(FieldError::getDefaultMessage).toList();

    return ResponseEntity.badRequest()
        .body(
            new WebcertRestExceptionResponse(
                WebCertServiceErrorCodeEnum.INTERNAL_PROBLEM, String.join("", errors)));
  }
}
