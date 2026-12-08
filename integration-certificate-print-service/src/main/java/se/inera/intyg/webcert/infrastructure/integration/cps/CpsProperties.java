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

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("certificateprintservice")
record CpsProperties(String baseUrl, String customPrintEndpoint, String generalPrintEndpoint) {

  CpsProperties {
    if (baseUrl == null || baseUrl.isBlank()) {
      throw new IllegalArgumentException(
          "Property 'certificateprintservice.base-url' must not be blank");
    }
    if (customPrintEndpoint == null || customPrintEndpoint.isBlank()) {
      throw new IllegalArgumentException(
          "Property 'certificateprintservice.custom-print-endpoint' must not be blank");
    }
    if (generalPrintEndpoint == null || generalPrintEndpoint.isBlank()) {
      throw new IllegalArgumentException(
          "Property 'certificateprintservice.general-print-endpoint' must not be blank");
    }
  }
}
