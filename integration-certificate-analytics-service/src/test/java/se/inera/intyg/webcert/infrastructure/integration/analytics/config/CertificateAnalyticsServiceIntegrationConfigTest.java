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
package se.inera.intyg.webcert.infrastructure.integration.analytics.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.util.regex.Pattern;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ClassPathBeanDefinitionScanner;
import org.springframework.core.type.filter.RegexPatternTypeFilter;
import org.springframework.jms.core.JmsTemplate;
import se.inera.intyg.webcert.infrastructure.integration.analytics.service.PublishCertificateAnalyticsMessage;
import se.inera.intyg.webcert.infrastructure.integration.analytics.service.PublishCertificateAnalyticsMessageImpl;

/**
 * The publisher {@code app} injects is found as a component scan of its package finds it, here the
 * adapter's service package.
 *
 * <p>The config itself is not registered: its scan would also reach {@code app}'s {@code
 * CertificateAnalyticsMessageFactory}, which is in the same package on the test classpath and needs
 * a {@code LoggedInWebcertUserService} bean, which this context does not have. The factory is
 * excluded by name.
 *
 * <p>Two stand-in {@link JmsTemplate}s are registered, as {@code app} has several: one under the
 * name the publisher's constructor parameter has, and a decoy under one of {@code app}'s other
 * template names. The publisher's template therefore resolves by that name only, not by type.
 */
class CertificateAnalyticsServiceIntegrationConfigTest {

  private static final String SERVICE_PACKAGE =
      "se.inera.intyg.webcert.infrastructure.integration.analytics.service";

  private static AnnotationConfigApplicationContext context;

  @BeforeAll
  static void setUp() {
    context = new AnnotationConfigApplicationContext();
    final var beanFactory = context.getBeanFactory();
    beanFactory.registerSingleton("jmsTemplateForCertificateAnalyticsMessages", new JmsTemplate());
    beanFactory.registerSingleton("jmsPDLLogTemplate", new JmsTemplate());
    final var scanner = new ClassPathBeanDefinitionScanner(context);
    scanner.addExcludeFilter(
        new RegexPatternTypeFilter(Pattern.compile(".*\\.CertificateAnalyticsMessageFactory")));
    scanner.scan(SERVICE_PACKAGE);
    context.refresh();
  }

  @AfterAll
  static void tearDown() {
    context.close();
  }

  @Test
  void shallExposeTheAdaptersImplementationAsTheOnlyPublishCertificateAnalyticsMessage() {
    final var publishers =
        context.getBeansOfType(PublishCertificateAnalyticsMessage.class).values().stream().toList();

    assertEquals(1, publishers.size(), "beans of type PublishCertificateAnalyticsMessage");
    assertInstanceOf(PublishCertificateAnalyticsMessageImpl.class, publishers.getFirst());
  }
}
