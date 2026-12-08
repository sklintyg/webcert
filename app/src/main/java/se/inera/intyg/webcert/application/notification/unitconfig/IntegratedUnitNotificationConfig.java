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
package se.inera.intyg.webcert.application.notification.unitconfig;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;
import lombok.Value;
import se.inera.intyg.webcert.application.notification.unitconfig.IntegratedUnitNotificationConfig.IntegratedUnitNotificationConfigBuilder;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonPOJOBuilder;

@JsonInclude
@JsonDeserialize(builder = IntegratedUnitNotificationConfigBuilder.class)
@Builder
@Value
public class IntegratedUnitNotificationConfig {

  @JsonProperty("careProviders")
  List<String> careProviders;

  @JsonProperty("issuedOnUnit")
  List<String> issuedOnUnit;

  @JsonProperty("datetime")
  LocalDateTime datetime;

  @JsonPOJOBuilder(withPrefix = "")
  public static class IntegratedUnitNotificationConfigBuilder {}
}
