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

import jakarta.servlet.DispatcherType;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import se.inera.intyg.webcert.infrastructure.security.auth.FrameAncestorsHeaderWriter;

class ErrorDispatchHeadersFilterTest {

  private static final String CACHE_CONTROL = "Cache-Control";

  private final ErrorDispatchHeadersFilter filter =
      new ErrorDispatchHeadersFilter(new FrameAncestorsHeaderWriter());

  /**
   * The firewall's rejection reaches the application only as an error dispatch, with nothing
   * written: the response gets the chain's headers, the frame headers by the original path's class.
   */
  @Test
  void anErrorDispatchGetsTheHeadersTheResponseLacks() throws ServletException, IOException {
    final MockHttpServletResponse response = filter(errorDispatchOf("/x"));

    assertThat(response.getHeaders("X-Content-Type-Options"))
        .as("X-Content-Type-Options")
        .containsExactly("nosniff");
    assertThat(response.getHeaders("X-XSS-Protection")).as("X-XSS-Protection").containsExactly("0");
    assertThat(response.getHeaders("Referrer-Policy"))
        .as("Referrer-Policy")
        .containsExactly("strict-origin-when-cross-origin");
    assertThat(response.getHeaders("Permissions-Policy"))
        .as("Permissions-Policy")
        .containsExactly("camera=(), geolocation=(), payment=(), usb=(), fullscreen=(self)");
    assertThat(response.getHeaders(CACHE_CONTROL))
        .as(CACHE_CONTROL)
        .containsExactly("no-cache, no-store, max-age=0, must-revalidate");
    assertThat(response.getHeaders("X-Frame-Options"))
        .as("X-Frame-Options")
        .containsExactly("DENY");
    assertThat(response.getHeaders("Content-Security-Policy"))
        .as("Content-Security-Policy")
        .containsExactly("frame-ancestors 'none'");
  }

  /** A first dispatch's headers are the chain's own writer's, which writes them on commit. */
  @Test
  void aFirstDispatchIsLeftToTheChainsWriter() throws ServletException, IOException {
    final MockHttpServletResponse response = filter(new MockHttpServletRequest("GET", "/x"));

    assertThat(response.getHeaderNames()).as("the headers of a first dispatch").isEmpty();
  }

  /** An asset's year, written on the first dispatch, is not replaced on the error dispatch. */
  @Test
  void aHeaderAlreadyWrittenIsKept() throws ServletException, IOException {
    final MockHttpServletResponse response = new MockHttpServletResponse();
    response.setHeader(CACHE_CONTROL, "max-age=31536000, public, immutable");

    filter.doFilter(errorDispatchOf("/assets/no-such.js"), response, new MockFilterChain());

    assertThat(response.getHeaders(CACHE_CONTROL))
        .as(CACHE_CONTROL)
        .containsExactly("max-age=31536000, public, immutable");
  }

  private MockHttpServletResponse filter(MockHttpServletRequest request)
      throws ServletException, IOException {
    final MockHttpServletResponse response = new MockHttpServletResponse();
    filter.doFilter(request, response, new MockFilterChain());
    return response;
  }

  /** An error dispatch to Spring Boot's error path of a request to the original URI. */
  private static MockHttpServletRequest errorDispatchOf(String originalUri) {
    final MockHttpServletRequest request = new MockHttpServletRequest("GET", "/server-error");
    request.setServletPath("/server-error");
    request.setDispatcherType(DispatcherType.ERROR);
    request.setAttribute(RequestDispatcher.ERROR_REQUEST_URI, originalUri);
    return request;
  }
}
