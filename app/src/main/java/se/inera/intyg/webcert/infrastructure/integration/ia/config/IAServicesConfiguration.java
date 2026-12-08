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
package se.inera.intyg.webcert.infrastructure.integration.ia.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.Cache;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.client.RestTemplate;
import se.inera.intyg.webcert.infrastructure.integration.ia.services.IABannerService;
import se.inera.intyg.webcert.infrastructure.integration.ia.services.IABannerServiceImpl;
import se.inera.intyg.webcert.infrastructure.integration.ia.stub.IABannerServiceStub;

@Configuration
public class IAServicesConfiguration {

  @Bean
  @Profile("ia-stub")
  public IABannerService iaBannerServiceStub(
      @Qualifier("iaRestTemplate") RestTemplate restTemplate, Cache iaCache) {
    return new IABannerServiceStub(restTemplate, iaCache);
  }

  @Bean
  @Profile("!ia-stub")
  public IABannerService iaBannerService(
      @Qualifier("iaRestTemplate") RestTemplate restTemplate, Cache iaCache) {
    return new IABannerServiceImpl(restTemplate, iaCache);
  }
}
