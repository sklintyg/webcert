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
package se.inera.intyg.webcert.infrastructure.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.web.servlet.handler.SimpleUrlHandlerMapping;
import se.inera.intyg.webcert.infrastructure.web.SpaRootHandler;
import tools.jackson.databind.json.JsonMapper;

class WebMvcConfigurationTest {

  private final WebMvcConfiguration configuration =
      new WebMvcConfiguration(JsonMapper.builder().build(), new MockEnvironment());

  /**
   * Spring Boot's welcome page mapping has order 2 and the controllers' order 0: at 1 the root's
   * mapping answers {@code /} before the welcome page's forward and after every controller.
   */
  @Test
  void theRootAloneIsMappedAheadOfTheWelcomePage() {
    final SpaRootHandler handler = new SpaRootHandler();

    final SimpleUrlHandlerMapping mapping = configuration.spaRootMapping(handler);

    assertThat(mapping.getUrlMap()).containsOnlyKeys("/");
    assertThat(mapping.getUrlMap().get("/")).isSameAs(handler);
    assertThat(mapping.getOrder()).isEqualTo(1);
  }

  /**
   * The bundle's directory on the classpath, with its trailing slash: without it, {@code
   * index.html} would resolve against the classpath's root and {@code /} would be a 404.
   */
  @Test
  void theRootHandlerServesTheBundleOnTheClasspath() throws IOException {
    final List<Resource> locations = configuration.spaRootHandler().getLocations();

    assertThat(locations).singleElement().isInstanceOf(ClassPathResource.class);
    assertThat(((ClassPathResource) locations.getFirst()).getPath()).isEqualTo("static/");
    assertThat(((ClassPathResource) locations.getFirst().createRelative("index.html")).getPath())
        .isEqualTo("static/index.html");
  }
}
