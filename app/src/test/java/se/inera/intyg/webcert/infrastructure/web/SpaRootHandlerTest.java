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

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockHttpServletRequest;

class SpaRootHandlerTest {

  @TempDir private Path bundle;

  @Test
  void theRootIsTheBundlesIndexHtml() throws IOException {
    Files.writeString(bundle.resolve("index.html"), "<div id=\"root\"></div>");
    Files.writeString(bundle.resolve("manifest.json"), "{}");

    assertThat(rootOfTheBundle()).extracting(Resource::getFilename).isEqualTo("index.html");
  }

  @Test
  void withoutAnIndexHtmlTheRootIsNothing() throws IOException {
    Files.writeString(bundle.resolve("manifest.json"), "{}");

    assertThat(rootOfTheBundle()).isNull();
  }

  private Resource rootOfTheBundle() throws IOException {
    final SpaRootHandler handler = new SpaRootHandler();
    handler.setLocations(List.of(new FileSystemResource(bundle.toString() + "/")));
    return handler.getResource(new MockHttpServletRequest("GET", "/"));
  }
}
