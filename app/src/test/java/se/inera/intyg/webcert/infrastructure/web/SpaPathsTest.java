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
package se.inera.intyg.webcert.infrastructure.web;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.mock.web.MockHttpServletRequest;

class SpaPathsTest {

  @ParameterizedTest(name = "{0} is the backend''s: {1}")
  @CsvSource({
    "/api/user, true",
    "/api, true",
    "/apiary, false",
    "/, false",
    "/welcome.html, false",
    "api/x, true",
    "/webjars/swagger-ui/index.html, true",
    "/server-error, true"
  })
  void aPathIsTheBackendsWhenItsWholeFirstSegmentIsAPrefix(String path, boolean backend) {
    assertThat(SpaPaths.isBackendPath(path)).isEqualTo(backend);
  }

  @ParameterizedTest(name = "{0} of servlet path {1} and path info {2} is the frontend''s: {3}")
  @CsvSource({
    "GET, /certificate/abc, , true",
    "GET, /apiary, , true",
    "POST, /certificate/abc, , false",
    "HEAD, /, , true",
    "HEAD, /certificate/abc, , true",
    "HEAD, /api/user, , false",
    "OPTIONS, /, , false",
    "GET, /api/user, , false",
    "GET, '', /api/user, false",
    "GET, /api, /user, false",
    "GET, '', /certificate/abc, true"
  })
  void aGetOrHeadOutsideTheBackendIsTheFrontends(
      String method, String servletPath, String pathInfo, boolean frontend) {
    final var request = new MockHttpServletRequest(method, servletPath);
    request.setServletPath(servletPath);
    request.setPathInfo(pathInfo);

    assertThat(SpaPaths.isFrontendGet(request)).isEqualTo(frontend);
  }

  @ParameterizedTest(name = "{0} of servlet path {1} and path info {2} is a bundle file: {3}")
  @CsvSource({
    "GET, /assets/x.js, , true",
    "GET, /favicon.ico, , true",
    "GET, /logo192.png, , true",
    "GET, /logo512.png, , true",
    "GET, /manifest.json, , true",
    "GET, /robots.txt, , true",
    "GET, '', /assets/x.js, true",
    "GET, /index.html, , false",
    "GET, /, , false",
    "GET, /certificate/abc, , false",
    "GET, /assets, , false",
    "GET, /assets/, , false",
    "GET, /assetsx/y.js, , false",
    "GET, /api/manifest.json, , false",
    "GET, /sub/manifest.json, , false",
    "HEAD, /assets/x.js, , true",
    "HEAD, /manifest.json, , true",
    "HEAD, /index.html, , false",
    "OPTIONS, /assets/x.js, , false",
    "POST, /assets/x.js, , false"
  })
  void aGetOrHeadOfTheBundlesFileIsABundleFile(
      String method, String servletPath, String pathInfo, boolean bundleFile) {
    final var request = new MockHttpServletRequest(method, servletPath);
    request.setServletPath(servletPath);
    request.setPathInfo(pathInfo);

    assertThat(SpaPaths.isBundleFileGet(request)).isEqualTo(bundleFile);
  }

  @Test
  void everyBundleFilePathNamesABundleFile() {
    final var paths = SpaPaths.bundleFilePaths();

    assertThat(paths)
        .hasSize(6)
        .allSatisfy(
            path -> {
              final var file = path.endsWith("/") ? path + "index-x.js" : path;
              final var request = new MockHttpServletRequest("GET", file);
              request.setServletPath(file);

              assertThat(SpaPaths.isBundleFileGet(request))
                  .as("GET %s is a bundle file", file)
                  .isTrue();
            });
  }
}
