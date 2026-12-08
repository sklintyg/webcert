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

import static se.inera.intyg.webcert.infrastructure.logging.MdcLogConstants.SESSION_ID_KEY;
import static se.inera.intyg.webcert.infrastructure.logging.MdcLogConstants.SPAN_ID_KEY;
import static se.inera.intyg.webcert.infrastructure.logging.MdcLogConstants.TRACE_ID_KEY;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@RequiredArgsConstructor
public class MdcServletFilter extends OncePerRequestFilter {

  private final MdcHelper mdcHelper;

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    try {
      MDC.put(SESSION_ID_KEY, mdcHelper.sessionId(request));
      MDC.put(TRACE_ID_KEY, mdcHelper.traceId(request));
      MDC.put(SPAN_ID_KEY, mdcHelper.spanId());
      filterChain.doFilter(request, response);
    } finally {
      MDC.clear();
    }
  }
}
