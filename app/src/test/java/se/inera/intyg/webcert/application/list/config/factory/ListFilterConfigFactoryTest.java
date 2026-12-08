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
package se.inera.intyg.webcert.application.list.config.factory;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.time.Month;
import org.junit.jupiter.api.Test;

class ListFilterConfigFactoryTest {

  @Test
  void shouldCapitaliseTheTitleOfTheToDate() {
    assertEquals("Till", ListFilterConfigFactory.toDate().getTitle());
  }

  @Test
  void shouldCapitaliseTheTitleOfTheToDateWithLimitsAndPassTheLimitsThrough() {
    final var max = LocalDateTime.of(2026, Month.OCTOBER, 24, 0, 0);
    final var min = LocalDateTime.of(2026, Month.JULY, 24, 0, 0);

    final var config = ListFilterConfigFactory.toDateWithLimits(max, min);

    assertAll(
        () -> assertEquals("Till", config.getTitle()),
        () -> assertEquals(max, config.getMax()),
        () -> assertEquals(min, config.getMin()));
  }
}
