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
package se.inera.intyg.webcert.infrastructure.integration.analytics;

import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.belongToAnyOf;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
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
import se.inera.intyg.webcert.infrastructure.integration.analytics.config.CertificateAnalyticsServiceIntegrationConfig;
import se.inera.intyg.webcert.infrastructure.integration.analytics.service.CertificateAnalyticsMessageFactory;
import se.inera.intyg.webcert.infrastructure.integration.analytics.service.PublishCertificateAnalyticsMessage;
import se.inera.intyg.webcert.infrastructure.integration.analytics.service.PublishCertificateAnalyticsMessageImpl;
import se.inera.intyg.webcert.infrastructure.logging.MdcLogConstants;

/**
 * What this adapter may use of Webcert: its own package and the logging class it uses. It compiles
 * against {@code app}, which holds classes in the same packages ({@code
 * PublishCertificateAnalyticsMessage}, the message model, {@code
 * CertificateAnalyticsMessageFactory}), so the classes are imported from the location of the
 * adapter's own main classes, not by package.
 *
 * <p>The logging classes are listed by name, not by the package {@code infrastructure.logging}:
 * {@code app} holds other classes there, its user-context converters and servlet filters among
 * them, which the adapter does not use.
 */
@AnalyzeClasses(locations = AdapterMainClasses.class)
@AdapterAnchor(PublishCertificateAnalyticsMessageImpl.class)
class AnalyticsAdapterArchitectureTest {

  @ArchTest
  static final ArchRule adapterUsesNoWebcertClassesButItsOwnPackageAndLogging =
      noClasses()
          .should()
          .dependOnClassesThat(
              resideInAPackage("se.inera.intyg.webcert..")
                  .and(
                      not(
                          resideInAPackage(
                              "se.inera.intyg.webcert.infrastructure.integration.analytics..")))
                  .and(not(belongToAnyOf(MdcLogConstants.class))))
          .because(
              "an adapter compiles against app, so the packages and classes listed here are all of"
                  + " app it may use (docs/module-structure/plan-module-structure.md, Rule 4)");

  @ArchTest
  static void importsTheAdaptersMainClassesOnly(JavaClasses classes) {
    assertAll(
        () ->
            assertTrue(
                classes.contain(PublishCertificateAnalyticsMessageImpl.class),
                "the adapter's PublishCertificateAnalyticsMessageImpl is imported"),
        () ->
            assertTrue(
                classes.contain(CertificateAnalyticsServiceIntegrationConfig.class),
                "the adapter's CertificateAnalyticsServiceIntegrationConfig is imported"),
        () ->
            assertFalse(
                classes.contain(PublishCertificateAnalyticsMessage.class),
                "app's PublishCertificateAnalyticsMessage is not imported"),
        () ->
            assertFalse(
                classes.contain(CertificateAnalyticsMessageFactory.class),
                "app's CertificateAnalyticsMessageFactory is not imported"),
        () ->
            assertFalse(
                classes.contain(AdapterMainClasses.class),
                "app's test fixture AdapterMainClasses is not imported"));
  }
}
