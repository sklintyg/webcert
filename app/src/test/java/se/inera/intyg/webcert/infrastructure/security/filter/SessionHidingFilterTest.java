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
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;

class SessionHidingFilterTest {

  private final MockFilterChain chain = new MockFilterChain();
  private HttpServletRequest passedOn;

  @BeforeEach
  void filterARequestWithASession() throws ServletException, IOException {
    final MockHttpServletRequest request = new MockHttpServletRequest("GET", "/assets/x.js");
    request.setSession(new MockHttpSession());
    request.setRequestedSessionId("a-session-id");
    request.setRequestedSessionIdValid(true);

    new SessionHidingFilter().doFilter(request, new MockHttpServletResponse(), chain);

    passedOn = (HttpServletRequest) chain.getRequest();
  }

  @Test
  void theRestOfTheChainSeesNoSession() {
    assertThat(passedOn.getSession(false)).as("getSession(false)").isNull();
    assertThat(passedOn.getRequestedSessionId()).as("the requested session id").isNull();
    assertThat(passedOn.isRequestedSessionIdValid()).as("the requested id is valid").isFalse();
  }

  @Test
  void theRestOfTheChainCannotCreateASession() {
    assertThatIllegalStateException().as("getSession()").isThrownBy(passedOn::getSession);
    assertThatIllegalStateException()
        .as("getSession(true)")
        .isThrownBy(() -> passedOn.getSession(true));
  }
}
