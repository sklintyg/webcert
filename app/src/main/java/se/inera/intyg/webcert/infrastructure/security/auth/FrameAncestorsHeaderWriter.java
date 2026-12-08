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

import jakarta.servlet.DispatcherType;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.header.HeaderWriter;
import org.springframework.stereotype.Component;
import se.inera.intyg.webcert.infrastructure.web.SpaPaths;

/**
 * Who may frame a response, by its path's class, as the {@code webcert-frontend} nginx said: the
 * Webcert frontend and its files may be framed by no one, the backend's paths by the same origin
 * only, which lets the app's print iframe frame a certificate's pdf. It writes both {@code
 * X-Frame-Options} and {@code Content-Security-Policy: frame-ancestors}, the one for older browsers
 * and the other for newer, one value each.
 *
 * <p>The class is {@link SpaPaths}'s, read from the servlet path and the path info as {@link
 * SpaPaths#isFrontendGet} reads it, on every port: the other ports' callers are no browsers. On an
 * error dispatch, whose servlet path is Spring Boot's error path, {@code /server-error}, the class
 * is the original request's, read from its URI without the context path.
 *
 * <p>A response that already carries {@code X-Frame-Options} is left as it is: a request's first
 * dispatch writes the headers on its commit, before its error dispatch, and the error dispatch's
 * writer then keeps them, so the two never disagree.
 */
@Component
public class FrameAncestorsHeaderWriter implements HeaderWriter {

  private static final String X_FRAME_OPTIONS = "X-Frame-Options";
  private static final String CONTENT_SECURITY_POLICY = "Content-Security-Policy";

  @Override
  public void writeHeaders(HttpServletRequest request, HttpServletResponse response) {
    if (response.containsHeader(X_FRAME_OPTIONS)) {
      return;
    }
    if (SpaPaths.isBackendPath(pathOf(request))) {
      response.setHeader(X_FRAME_OPTIONS, "SAMEORIGIN");
      response.setHeader(CONTENT_SECURITY_POLICY, "frame-ancestors 'self'");
    } else {
      response.setHeader(X_FRAME_OPTIONS, "DENY");
      response.setHeader(CONTENT_SECURITY_POLICY, "frame-ancestors 'none'");
    }
  }

  /** The path whose class the response takes: the original request's on an error dispatch. */
  private static String pathOf(HttpServletRequest request) {
    if (request.getDispatcherType() == DispatcherType.ERROR
        && request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI) instanceof String uri) {
      return uri.substring(request.getContextPath().length());
    }
    return SpaPaths.pathOf(request);
  }
}
