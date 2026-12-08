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
package se.inera.intyg.webcert.infrastructure.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.tngtech.archunit.core.importer.Location;
import com.tngtech.archunit.junit.LocationProvider;
import java.util.Set;
import org.junit.jupiter.api.Test;

class AdapterMainClassesTest {

  private final AdapterMainClasses provider = new AdapterMainClasses();

  @Test
  void returnsTheLocationOfTheAnchorClassNotOfTheTestClass() {
    final var expected =
        Location.of(LocationProvider.class.getProtectionDomain().getCodeSource().getLocation());

    assertEquals(Set.of(expected), provider.get(AnchoredOnAClassFromAJar.class));
  }

  @Test
  void failsNamingTheTestClassWhenItHasNoAnchor() {
    final var exception =
        assertThrows(IllegalStateException.class, () -> provider.get(NotAnchored.class));

    assertTrue(
        exception.getMessage().contains(NotAnchored.class.getName()),
        () -> "the message names the test class: " + exception.getMessage());
  }

  @AdapterAnchor(LocationProvider.class)
  private static final class AnchoredOnAClassFromAJar {}

  private static final class NotAnchored {}
}
