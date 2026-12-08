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
package se.inera.intyg.webcert.infrastructure.integration.cps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.BindException;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.ConfigurationPropertySources;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.SystemEnvironmentPropertySource;

class CpsPropertiesTest {

  @Test
  void shallBindTheBaseUrlAndCustomPrintEndpoint() {
    final var properties = bind(properties("http://cps", "/api/print/custom"));

    assertEquals("http://cps", properties.baseUrl());
    assertEquals("/api/print/custom", properties.customPrintEndpoint());
  }

  @Test
  void shallBindTheGeneralPrintEndpoint() {
    final var properties =
        bind(properties("http://cps", "/api/print/custom", "/api/print/general"));

    assertEquals("/api/print/general", properties.generalPrintEndpoint());
  }

  @Test
  void shallBindBaseUrlFromEnvironmentVariable() {
    final var environment = new StandardEnvironment();
    environment
        .getPropertySources()
        .replace(
            StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME,
            new SystemEnvironmentPropertySource(
                StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME,
                Map.of(
                    "CERTIFICATEPRINTSERVICE_BASEURL",
                    "http://cps",
                    "CERTIFICATEPRINTSERVICE_CUSTOMPRINTENDPOINT",
                    "/api/print/custom",
                    "CERTIFICATEPRINTSERVICE_GENERALPRINTENDPOINT",
                    "/api/print/general")));
    ConfigurationPropertySources.attach(environment);
    final var properties =
        Binder.get(environment).bind("certificateprintservice", CpsProperties.class).get();

    assertEquals("http://cps", properties.baseUrl());
  }

  @Test
  void shallRejectBlankBaseUrl() {
    final var source = properties(" ", "/api/print/custom");
    assertThrows(BindException.class, () -> bind(source));
  }

  @Test
  void shallRejectBlankCustomPrintEndpoint() {
    final var source = properties("http://cps", " ");
    assertThrows(BindException.class, () -> bind(source));
  }

  @Test
  void shallRejectBlankGeneralPrintEndpoint() {
    final var source = properties("http://cps", "/api/print/custom", " ");
    assertThrows(BindException.class, () -> bind(source));
  }

  private static CpsProperties bind(MapConfigurationPropertySource source) {
    return new Binder(source).bind("certificateprintservice", CpsProperties.class).get();
  }

  private static MapConfigurationPropertySource properties(String baseUrl, String endpoint) {
    return properties(baseUrl, endpoint, "/api/print/general");
  }

  private static MapConfigurationPropertySource properties(
      String baseUrl, String customEndpoint, String generalEndpoint) {
    return new MapConfigurationPropertySource(
        Map.of(
            "certificateprintservice.base-url",
            baseUrl,
            "certificateprintservice.custom-print-endpoint",
            customEndpoint,
            "certificateprintservice.general-print-endpoint",
            generalEndpoint));
  }
}
