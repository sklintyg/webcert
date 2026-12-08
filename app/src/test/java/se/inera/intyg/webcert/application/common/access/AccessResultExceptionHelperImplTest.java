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
package se.inera.intyg.webcert.application.common.access;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import se.inera.intyg.webcert.application.certificate.access.AccessResult;
import se.inera.intyg.webcert.application.certificate.access.AccessResultCode;
import se.inera.intyg.webcert.application.common.exception.WebCertServiceException;
import se.inera.intyg.webcert.infrastructure.security.authorities.AuthoritiesException;

@ExtendWith(MockitoExtension.class)
class AccessResultExceptionHelperImplTest {

  @InjectMocks private AccessResultExceptionHelperImpl accessResultExceptionHelper;

  @Test
  void throwPUProblemException() {
    assertThrows(
        WebCertServiceException.class,
        () -> {
          accessResultExceptionHelper.throwException(
              AccessResult.create(AccessResultCode.PU_PROBLEM, ""));
        });
  }

  @Test
  void throwAuthoritiesException() {
    assertThrows(
        AuthoritiesException.class,
        () -> {
          accessResultExceptionHelper.throwException(
              AccessResult.create(AccessResultCode.AUTHORIZATION_VALIDATION, ""));
        });
  }

  @Test
  void throwAuthorizationSekretessException() {
    assertThrows(
        WebCertServiceException.class,
        () -> {
          accessResultExceptionHelper.throwException(
              AccessResult.create(AccessResultCode.AUTHORIZATION_SEKRETESS, ""));
        });
  }

  @Test
  void throwAuthorizationSekretessUnit() {
    assertThrows(
        WebCertServiceException.class,
        () -> {
          accessResultExceptionHelper.throwException(
              AccessResult.create(AccessResultCode.AUTHORIZATION_SEKRETESS_UNIT, ""));
        });
  }

  @Test
  void throwAnyOtherException() {
    assertThrows(
        WebCertServiceException.class,
        () -> {
          accessResultExceptionHelper.throwException(
              AccessResult.create(AccessResultCode.RENEW_FALSE, ""));
        });
  }

  @Test
  void throwIfAccessDenied() {
    assertThrows(
        WebCertServiceException.class,
        () -> {
          accessResultExceptionHelper.throwExceptionIfDenied(
              AccessResult.create(AccessResultCode.RENEW_FALSE, ""));
        });
  }

  @Test
  void dontThrowIfAccessNoProblem() {
    accessResultExceptionHelper.throwExceptionIfDenied(
        AccessResult.create(AccessResultCode.NO_PROBLEM, ""));
    assertTrue(true);
  }
}
