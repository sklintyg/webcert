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
package se.inera.intyg.webcert.application.launch;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import se.inera.intyg.webcert.application.user.WebCertUserService;
import se.inera.intyg.webcert.infrastructure.logging.MdcLogConstants;
import se.inera.intyg.webcert.infrastructure.logging.PerformanceLogging;
import se.inera.intyg.webcert.infrastructure.security.model.AuthoritiesConstants;
import se.inera.intyg.webcert.infrastructure.security.model.UserOriginType;

@Controller
@RequestMapping({"/visa/anvandare", "/v2/visa/anvandare"})
public class UserIntegrationController extends BaseIntegrationController {

  private static final UserOriginType GRANTED_ORIGIN = UserOriginType.DJUPINTEGRATION;

  private static final String[] GRANTED_ROLES =
      new String[] {
        AuthoritiesConstants.ROLE_LAKARE,
        AuthoritiesConstants.ROLE_ADMIN,
        AuthoritiesConstants.ROLE_TANDLAKARE,
        AuthoritiesConstants.ROLE_BARNMORSKA,
        AuthoritiesConstants.ROLE_SJUKSKOTERSKA,
      };

  public UserIntegrationController(WebCertUserService webCertUserService) {
    super(webCertUserService);
  }

  @GetMapping("/logout/now")
  @PerformanceLogging(
      eventAction = "user-integration-logout-user-now",
      eventType = MdcLogConstants.EVENT_TYPE_USER)
  public ResponseEntity<Void> logoutUserNow(HttpServletRequest request) {
    super.validateAuthorities();
    HttpSession session = request.getSession();
    getWebCertUserService().removeSessionNow(session);
    return ResponseEntity.ok().build();
  }

  @Override
  protected String[] getGrantedRoles() {
    return GRANTED_ROLES;
  }

  @Override
  protected UserOriginType getGrantedRequestOrigin() {
    return GRANTED_ORIGIN;
  }
}
