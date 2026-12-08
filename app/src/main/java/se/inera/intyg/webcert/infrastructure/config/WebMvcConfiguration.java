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

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.CacheControl;
import org.springframework.http.converter.HttpMessageConverters;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.handler.SimpleUrlHandlerMapping;
import se.inera.intyg.webcert.infrastructure.web.SpaFallbackResourceResolver;
import se.inera.intyg.webcert.infrastructure.web.SpaRootHandler;
import tools.jackson.databind.json.JsonMapper;

/**
 * MVC configuration. All component scanning is handled by {@code @SpringBootApplication} on {@link
 * se.inera.intyg.webcert.WebcertApplication}.
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfiguration implements WebMvcConfigurer {
  /**
   * Replaces the default Spring Boot Jackson 3 converter with one built from our auto-configured
   * {@code JsonMapper} bean (which picks up any {@code JsonMapperBuilderCustomizer} beans and
   * handles LocalDateTime as ISO strings).
   *
   * <p>Uses {@code withJsonConverter} to replace only the default JSON converter while preserving
   * all other default converters — ByteArrayHttpMessageConverter (PDF), StringHttpMessageConverter
   * (raw strings), etc.
   */
  private final JsonMapper objectMapper;

  private final Environment environment;

  @Override
  public void configureMessageConverters(HttpMessageConverters.ServerBuilder builder) {
    builder.withJsonConverter(new JacksonJsonHttpMessageConverter(objectMapper));
  }

  /**
   * Serves the Webcert frontend's bundle, which the build puts under {@code static/}, by two
   * handlers in place of Spring Boot's own for {@code /**}; {@code /} itself is answered by {@link
   * #spaRootMapping}.
   *
   * <p>The {@code /**} handler serves every file of the bundle but its assets, and the app's {@code
   * index.html} for a path that no file and no controller answers. Its one location, {@code
   * classpath:/static/}, replaces Spring Boot's four default locations for {@code /**}. The
   * resource chain is not cached, so that an unknown path fills no cache.
   *
   * <p>The bundle's asset files, under {@code /assets/}, have a content hash in their names, so a
   * browser may keep each for a year: a new build names a changed file anew. Their handler, the
   * more specific pattern, answers them before {@code /**}, and has no fallback, so a missing asset
   * is a 404. Spring Security leaves a {@code Cache-Control} already set alone; every other file,
   * {@code index.html} and the public root files among them, keeps its {@code no-store}.
   *
   * <p>Spring Boot's {@code spring.web.resources.cache.cachecontrol.*} properties change neither
   * handler's {@code Cache-Control}: the assets' year and the other files' {@code no-store} above
   * stand.
   *
   * <p>Without {@code testability-api}, {@code /welcome} and {@code /welcome.html}, the fake login,
   * are a 404 and not the app. The page calls {@code /testability}, which production, without
   * {@code dev} as well, does not have.
   */
  @Override
  public void addResourceHandlers(ResourceHandlerRegistry registry) {
    final Set<String> withheldRoutes =
        environment.acceptsProfiles(Profiles.of("testability-api"))
            ? Set.of()
            : Set.of("welcome", "welcome.html");
    registry
        .addResourceHandler("/assets/**")
        .addResourceLocations("classpath:/static/assets/")
        .setCacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable())
        .resourceChain(false);
    registry
        .addResourceHandler("/**")
        .addResourceLocations("classpath:/static/")
        .resourceChain(false)
        .addResolver(new SpaFallbackResourceResolver(withheldRoutes));
  }

  /** Serves {@code /} from the bundle's {@code index.html}; see {@link #spaRootMapping}. */
  @Bean
  public SpaRootHandler spaRootHandler() {
    final SpaRootHandler handler = new SpaRootHandler();
    handler.setLocations(List.of(new ClassPathResource("static/")));
    return handler;
  }

  /**
   * Maps {@code /} alone to {@link SpaRootHandler}, so that {@code /} is answered as {@code
   * /index.html} is, by a resource handler, and not by Spring Boot's welcome page.
   *
   * <p>The welcome page forwards {@code /} to {@code index.html}. Through it, a HEAD's response was
   * committed before Spring Security wrote its headers, so the HEAD carried none of the {@code
   * X-Frame-Options}, {@code Content-Security-Policy}, {@code Cache-Control} and HSTS its GET
   * carries. The order, 1, is behind the controllers' 0 and ahead of the welcome page's 2, whose
   * beans stay but are never reached for {@code /}.
   */
  @Bean
  public SimpleUrlHandlerMapping spaRootMapping(SpaRootHandler spaRootHandler) {
    final SimpleUrlHandlerMapping mapping =
        new SimpleUrlHandlerMapping(Map.of("/", spaRootHandler));
    mapping.setOrder(1);
    return mapping;
  }
}
