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

import com.tngtech.archunit.core.importer.Location;
import com.tngtech.archunit.junit.LocationProvider;
import java.util.Set;

/**
 * The location of an adapter's own main classes, for its ArchUnit test, which names this class in
 * {@code AnalyzeClasses.locations} and its anchor in {@link AdapterAnchor}. An adapter compiles
 * against {@code app}, which holds classes in the adapter's packages, so its classes are imported
 * from where its anchor class was loaded, not by package.
 *
 * <p>A test class without the annotation fails with a message naming it, rather than importing some
 * other set of classes.
 */
public final class AdapterMainClasses implements LocationProvider {

  @Override
  public Set<Location> get(Class<?> testClass) {
    final var anchor = testClass.getAnnotation(AdapterAnchor.class);
    if (anchor == null) {
      throw new IllegalStateException(
          testClass.getName()
              + " uses AdapterMainClasses without @AdapterAnchor naming a main class of its"
              + " adapter");
    }
    return Set.of(Location.of(anchor.value().getProtectionDomain().getCodeSource().getLocation()));
  }
}
