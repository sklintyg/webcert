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
package se.inera.intyg.webcert.application.notification.sender;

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
import se.inera.intyg.webcert.application.certificate.sender.CertificateSenderServiceImpl;
import se.inera.intyg.webcert.application.certificate.sender.routes.CertificateRouteBuilder;
import se.inera.intyg.webcert.application.notification.sender.routes.NotificationRouteBuilder;
import se.inera.intyg.webcert.application.notification.sender.services.redelivery.NotificationRedeliveryService;
import se.inera.intyg.webcert.application.notification.sender.services.v3.CertificateStatusUpdateForCareCreator;
import se.inera.intyg.webcert.infrastructure.config.NotificationJmsConfig;
import se.inera.intyg.webcert.infrastructure.config.NotificationSenderConfig;
import se.inera.intyg.webcert.infrastructure.config.NotificationWsClientConfig;
import se.inera.intyg.webcert.infrastructure.integration.AdapterAnchor;
import se.inera.intyg.webcert.infrastructure.integration.AdapterMainClasses;
import se.inera.intyg.webcert.infrastructure.logging.HashUtility;
import se.inera.intyg.webcert.infrastructure.logging.LogMarkers;
import se.inera.intyg.webcert.infrastructure.logging.MdcCloseableMap;
import se.inera.intyg.webcert.infrastructure.logging.MdcHelper;
import se.inera.intyg.webcert.infrastructure.logging.MdcLogConstants;
import se.inera.intyg.webcert.infrastructure.logging.PerformanceLogging;

/**
 * What this adapter may use of Webcert: its own two sender packages, the notification enumerations,
 * the shared constants and exceptions, the PU service, the Intygstjänst clients, the logging
 * classes it uses, and the handelse and notification persistence. It compiles against {@code app},
 * which holds classes in the adapter's own packages ({@code NotificationRedeliveryService}, {@code
 * CertificateSenderServiceImpl} and the other classes {@code app} uses of the notification sender),
 * so the classes are imported from the location of the adapter's own main classes, not by package.
 *
 * <p>{@code application.common} and {@code application.common.exception} are exact packages, and
 * persistence is narrowed to the two subpackages the adapter uses. {@code infrastructure.config} is
 * {@code app}'s configuration package, so the adapter's own two configurations that another of its
 * classes imports, {@code NotificationJmsConfig} and {@code NotificationWsClientConfig}, are listed
 * by name instead of the package. The two sender entries also admit {@code app}'s classes there.
 *
 * <p>The logging classes are listed by name, not by the package {@code infrastructure.logging}:
 * {@code app} holds other classes there, its user-context converters and servlet filters among
 * them, which the adapter does not use.
 */
@AnalyzeClasses(locations = AdapterMainClasses.class)
@AdapterAnchor(NotificationRouteBuilder.class)
class NotificationSenderAdapterArchitectureTest {

  @ArchTest
  static final ArchRule adapterUsesNoWebcertClassesButTheListedPackagesAndClasses =
      noClasses()
          .should()
          .dependOnClassesThat(
              resideInAPackage("se.inera.intyg.webcert..")
                  .and(
                      not(
                          resideInAnyPackage(
                              "se.inera.intyg.webcert.application.notification.sender..",
                              "se.inera.intyg.webcert.application.certificate.sender..",
                              "se.inera.intyg.webcert.application.notification.enumerations..",
                              "se.inera.intyg.webcert.application.common",
                              "se.inera.intyg.webcert.application.common.exception",
                              "se.inera.intyg.webcert.infrastructure.integration.pu.api.services..",
                              "se.inera.intyg.webcert.infrastructure.intygstjanst.client..",
                              "se.inera.intyg.webcert.infrastructure.persistence.handelse..",
                              "se.inera.intyg.webcert.infrastructure.persistence.notification..")))
                  .and(
                      not(
                          belongToAnyOf(
                              NotificationJmsConfig.class,
                              NotificationWsClientConfig.class,
                              HashUtility.class,
                              LogMarkers.class,
                              MdcCloseableMap.class,
                              MdcHelper.class,
                              MdcLogConstants.class,
                              PerformanceLogging.class))))
          .because(
              "an adapter compiles against app, so the packages and classes listed here are all of"
                  + " app it may use (docs/module-structure/plan-module-structure.md, Rule 4)");

  @ArchTest
  static void importsTheAdaptersMainClassesOnly(JavaClasses classes) {
    assertAll(
        () ->
            assertTrue(
                classes.contain(NotificationRouteBuilder.class),
                "the adapter's NotificationRouteBuilder is imported"),
        () ->
            assertTrue(
                classes.contain(CertificateRouteBuilder.class),
                "the adapter's CertificateRouteBuilder is imported"),
        () ->
            assertTrue(
                classes.contain(NotificationSenderConfig.class),
                "the adapter's NotificationSenderConfig is imported"),
        () ->
            assertFalse(
                classes.contain(NotificationRedeliveryService.class),
                "app's NotificationRedeliveryService is not imported"),
        () ->
            assertFalse(
                classes.contain(CertificateStatusUpdateForCareCreator.class),
                "app's CertificateStatusUpdateForCareCreator is not imported"),
        () ->
            assertFalse(
                classes.contain(CertificateSenderServiceImpl.class),
                "app's CertificateSenderServiceImpl is not imported"),
        () ->
            assertFalse(
                classes.contain(AdapterMainClasses.class),
                "app's test fixture AdapterMainClasses is not imported"));
  }
}
