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
package se.inera.intyg.webcert.infrastructure.integration.cps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.core.env.MapPropertySource;
import org.springframework.web.client.RestClient;
import se.inera.intyg.webcert.application.print.cps.port.CpsIntegration;
import se.inera.intyg.webcert.infrastructure.logging.PerformanceLoggingAdvice;

class CpsWiringTest {

  private static AnnotationConfigApplicationContext context;

  @BeforeAll
  static void setUp() {
    context = new AnnotationConfigApplicationContext();
    context
        .getEnvironment()
        .getPropertySources()
        .addFirst(
            new MapPropertySource(
                "test",
                Map.of(
                    "certificateprintservice.base-url", "http://cps",
                    "certificateprintservice.custom-print-endpoint", "/api/print/custom",
                    "certificateprintservice.general-print-endpoint", "/api/print/general")));
    context.register(PerformanceLoggingTestConfiguration.class);
    final Supplier<RestClient.Builder> restClientBuilderSupplier = RestClient::builder;
    context.registerBean(RestClient.Builder.class, restClientBuilderSupplier);
    context.scan("se.inera.intyg.webcert.infrastructure.integration.cps");
    context.refresh();
  }

  @AfterAll
  static void tearDown() {
    context.close();
  }

  @Test
  void shallExposeExactlyOneCpsIntegrationAdapter() {
    final var integrations =
        context.getBeansOfType(CpsIntegration.class).values().stream().toList();

    assertEquals(1, integrations.size());
    assertInstanceOf(CpsPrintAdapter.class, integrations.getFirst());
  }

  @Test
  void shallApplyPerformanceLoggingToThePackagePrivateClient() {
    assertTrue(AopUtils.isAopProxy(context.getBean(CpsClient.class)));
  }

  @Configuration
  @EnableAspectJAutoProxy
  static class PerformanceLoggingTestConfiguration {

    @Bean
    PerformanceLoggingAdvice performanceLoggingAdvice() {
      return new PerformanceLoggingAdvice();
    }
  }
}
