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
package se.inera.intyg.webcert.application.user;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import se.inera.intyg.webcert.application.message.arende.ArendeService;
import se.inera.intyg.webcert.application.user.csintegration.CertificateServiceStatisticService;
import se.inera.intyg.webcert.application.user.dto.WebCertUser;
import se.inera.intyg.webcert.infrastructure.integration.hsatk.model.legacy.Mottagning;
import se.inera.intyg.webcert.infrastructure.integration.hsatk.model.legacy.SelectableVardenhet;
import se.inera.intyg.webcert.infrastructure.integration.hsatk.model.legacy.Vardenhet;
import se.inera.intyg.webcert.infrastructure.security.authorities.AuthoritiesHelper;
import se.inera.intyg.webcert.infrastructure.security.model.AuthoritiesConstants;

@Service
@RequiredArgsConstructor
public class CalculateQuestionsForUnitService {

  private final AuthoritiesHelper authoritiesHelper;
  private final ArendeService arendeService;
  private final CertificateServiceStatisticService certificateServiceStatisticService;

  public UserStatisticsDTO calculate(WebCertUser user, List<SelectableVardenhet> units) {
    final var unitIds = units.stream().map(SelectableVardenhet::getId).toList();

    final var statistics = new UserStatisticsDTO();
    final var certificateTypes = getCertificateTypesAllowedForUser(user);
    final var questionsMap =
        arendeService.getNbrOfUnhandledArendenForCareUnits(unitIds, certificateTypes);

    for (SelectableVardenhet unit : units) {
      final var subUnitIds = getSubUnits(unit);
      final var unitId = unit.getId();

      final var questionsOnSubUnits = sumStatisticsForUnits(subUnitIds, questionsMap);
      final var questionsOnUnit = getFromMap(unitId, questionsMap);
      statistics.addUnitStatistics(
          unitId, new UnitStatisticsDTO(0L, questionsOnUnit, 0L, questionsOnSubUnits));
    }

    certificateServiceStatisticService.add(statistics, unitIds, user, false);
    return statistics;
  }

  private List<String> getSubUnits(SelectableVardenhet unit) {
    if (unit instanceof Vardenhet careUnit) {
      return careUnit.getMottagningar().stream().map(Mottagning::getId).toList();
    }

    return Collections.emptyList();
  }

  private long sumStatisticsForUnits(Iterable<String> unitIds, Map<String, Long> statistics) {
    long sum = 0;
    for (String unitId : unitIds) {
      sum += getFromMap(unitId, statistics);
    }
    return sum;
  }

  private long getFromMap(String id, Map<String, Long> statistics) {
    return statistics.getOrDefault(id, 0L);
  }

  private Set<String> getCertificateTypesAllowedForUser(WebCertUser user) {
    return authoritiesHelper.getIntygstyperForPrivilege(
        user, AuthoritiesConstants.PRIVILEGE_VISA_INTYG);
  }
}
