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
package se.inera.intyg.webcert.infrastructure.integration.fmb;

import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.belongToAnyOf;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import se.inera.intyg.webcert.infrastructure.integration.AdapterAnchor;
import se.inera.intyg.webcert.infrastructure.integration.AdapterMainClasses;
import se.inera.intyg.webcert.infrastructure.integration.fmb.consumer.FmbConsumerImpl;
import se.inera.intyg.webcert.infrastructure.integration.fmb.model.TidEnhet;
import se.inera.intyg.webcert.infrastructure.integration.fmb.services.FmbService;
import se.inera.intyg.webcert.infrastructure.integration.fmb.services.FmbServiceImpl;
import se.inera.intyg.webcert.infrastructure.logging.MdcHelper;
import se.inera.intyg.webcert.infrastructure.logging.MdcLogConstants;
import se.inera.intyg.webcert.infrastructure.logging.PerformanceLogging;

/**
 * What this adapter may use of Webcert: its own package, the logging classes it uses, and the FMB
 * entities and repositories. It compiles against {@code app}, which holds classes in the same
 * packages ({@code FmbService}, {@code TidEnhet}), so the classes are imported from the location of
 * the adapter's own main classes, not by package.
 *
 * <p>The persistence entry is {@code persistence.fmb}, not all of {@code persistence}: the adapter
 * writes the FMB tables and nothing else.
 *
 * <p>The logging classes are listed by name, not by the package {@code infrastructure.logging}:
 * {@code app} holds other classes there, its user-context converters and servlet filters among
 * them, which the adapter does not use.
 */
@AnalyzeClasses(locations = AdapterMainClasses.class)
@AdapterAnchor(FmbServiceImpl.class)
class FmbAdapterArchitectureTest {

  @ArchTest
  static final ArchRule adapterUsesNoWebcertClassesButItsOwnPackageLoggingAndFmbPersistence =
      noClasses()
          .should()
          .dependOnClassesThat(
              resideInAPackage("se.inera.intyg.webcert..")
                  .and(
                      not(
                          resideInAnyPackage(
                              "se.inera.intyg.webcert.infrastructure.integration.fmb..",
                              "se.inera.intyg.webcert.infrastructure.persistence.fmb..")))
                  .and(
                      not(
                          belongToAnyOf(
                              MdcHelper.class, MdcLogConstants.class, PerformanceLogging.class))))
          .because(
              "an adapter compiles against app, so the packages and classes listed here are all of"
                  + " app it may use (docs/module-structure/plan-module-structure.md, Rule 4)");

  @ArchTest
  static void importsTheAdaptersMainClassesOnly(JavaClasses classes) {
    assertAll(
        () ->
            assertTrue(
                classes.contain(FmbServiceImpl.class), "the adapter's FmbServiceImpl is imported"),
        () ->
            assertTrue(
                classes.contain(FmbConsumerImpl.class),
                "the adapter's FmbConsumerImpl is imported"),
        () -> assertFalse(classes.contain(FmbService.class), "app's FmbService is not imported"),
        () -> assertFalse(classes.contain(TidEnhet.class), "app's TidEnhet is not imported"),
        () ->
            assertFalse(
                classes.contain(AdapterMainClasses.class),
                "app's test fixture AdapterMainClasses is not imported"));
  }
}
