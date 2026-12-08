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
package se.inera.intyg.webcert.application.certificate.signed.config;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import se.inera.intyg.webcert.application.common.exception.WebCertServiceErrorCodeEnum;
import se.inera.intyg.webcert.application.common.exception.WebCertServiceException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Component
@RequiredArgsConstructor
public class IntygServiceConfigurationManagerImpl implements IntygServiceConfigurationManager {

  private static final Logger LOG =
      LoggerFactory.getLogger(IntygServiceConfigurationManagerImpl.class);

  private final JsonMapper objectMapper;

  @Override
  public <T> T unmarshallConfig(String configAsJson, Class<T> configClazz) {
    try {
      return objectMapper.readValue(configAsJson, configClazz);
    } catch (JacksonException e) {
      LOG.error("Module problems occured when trying to unmarshall configation.", e);
      throw new WebCertServiceException(WebCertServiceErrorCodeEnum.INTERNAL_PROBLEM, e);
    }
  }

  @Override
  public String marshallConfig(Object config) {
    try {
      return objectMapper.writeValueAsString(config);
    } catch (JacksonException e) {
      LOG.error("Module problems occured when trying to create and marshall configuration.", e);
      throw new WebCertServiceException(WebCertServiceErrorCodeEnum.INTERNAL_PROBLEM, e);
    }
  }
}
