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
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;

class SpaFallbackResourceResolverTest {

  private final SpaFallbackResourceResolver resolver =
      new SpaFallbackResourceResolver(Set.of("welcome"));

  @TempDir private Path bundle;

  @BeforeEach
  void writeTheBundle() throws IOException {
    Files.writeString(bundle.resolve("index.html"), "<div id=\"root\"></div>");
    Files.writeString(bundle.resolve("manifest.json"), "{}");
    Files.createDirectory(bundle.resolve("assets"));
  }

  @Test
  void aFileInTheBundleIsItself() {
    assertThat(resolve("manifest.json"))
        .extracting(Resource::getFilename)
        .isEqualTo("manifest.json");
  }

  @Test
  void aMissingAssetIsNothing() {
    assertThat(resolve("assets/missing.js")).isNull();
  }

  @Test
  void theAssetsDirectoryItselfIsNothing() {
    assertThat(resolve("assets")).isNull();
  }

  @Test
  void aMissingBackendPathIsNothing() {
    assertThat(resolve("api/no-such-endpoint")).isNull();
  }

  @Test
  void aWithheldRouteIsNothing() {
    assertThat(resolve("welcome")).isNull();
  }

  @Test
  void aPathBelowAWithheldRouteIsNothing() {
    assertThat(resolve("welcome/x")).isNull();
  }

  @Test
  void aRouteThatOnlyStartsLikeAWithheldOneIsTheApp() {
    assertThat(resolve("welcomer")).extracting(Resource::getFilename).isEqualTo("index.html");
  }

  @Test
  void anyOtherPathIsTheApp() {
    assertThat(resolve("certificate/abc"))
        .extracting(Resource::getFilename)
        .isEqualTo("index.html");
  }

  private Resource resolve(String path) {
    return resolver.resolveResource(
        null, path, List.of(new FileSystemResource(bundle.toString() + "/")), null);
  }
}
