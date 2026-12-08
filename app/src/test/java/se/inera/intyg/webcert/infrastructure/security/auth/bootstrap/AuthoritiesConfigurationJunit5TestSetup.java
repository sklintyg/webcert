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
package se.inera.intyg.webcert.infrastructure.security.auth.bootstrap;

import org.junit.jupiter.api.BeforeAll;
import se.inera.intyg.webcert.infrastructure.security.authorities.CommonAuthoritiesResolver;
import se.inera.intyg.webcert.infrastructure.security.authorities.bootstrap.SecurityConfigurationLoader;

public abstract class AuthoritiesConfigurationJunit5TestSetup {

  public static final String AUTH_CONFIG_LOCATION =
      "classpath:AuthoritiesConfigurationLoaderTest/authorities-test.yaml";
  public static final String FEATURES_CONFIG_LOCATION =
      "classpath:AuthoritiesConfigurationLoaderTest/features-test.yaml";
  public static final Integer MAX_ALIASES_FOR_COLLECTIONS = 300;

  protected static final SecurityConfigurationLoader CONFIGURATION_LOADER =
      new SecurityConfigurationLoader(
          AUTH_CONFIG_LOCATION, FEATURES_CONFIG_LOCATION, MAX_ALIASES_FOR_COLLECTIONS);
  public static CommonAuthoritiesResolver AUTHORITIES_RESOLVER;

  @BeforeAll
  public static void setupAuthoritiesConfiguration() {
    CONFIGURATION_LOADER.afterPropertiesSet();
    AUTHORITIES_RESOLVER = new CommonAuthoritiesResolver(CONFIGURATION_LOADER);
  }
}
