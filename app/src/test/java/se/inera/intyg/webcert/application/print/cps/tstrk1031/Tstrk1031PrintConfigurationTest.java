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
package se.inera.intyg.webcert.application.print.cps.tstrk1031;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.Mockito.mock;

import java.time.LocalDateTime;
import java.time.Month;
import java.util.Map;
import java.util.stream.Stream;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.boot.convert.ApplicationConversionService;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import se.inera.intyg.common.support.modules.registry.IntygModuleRegistry;
import se.inera.intyg.common.support.modules.support.facade.TypeAheadProvider;
import se.inera.intyg.webcert.application.config.dynamiclink.service.DynamicLinkService;
import se.inera.intyg.webcert.application.print.cps.CertificateModelReader;
import se.inera.intyg.webcert.application.print.cps.CpsCertificatePrint;
import se.inera.intyg.webcert.application.print.cps.port.CpsIntegration;

class Tstrk1031PrintConfigurationTest {

  private static final String V2_6_KEY = "certificateprintservice.tstrk1031.v2_6.active.from";
  private static final String V2_8_KEY = "certificateprintservice.tstrk1031.v2_8.active.from";
  private static final String V3_0_KEY = "certificateprintservice.tstrk1031.v3_0.active.from";
  private static final String V4_0_KEY = "certificateprintservice.tstrk1031.v4_0.active.from";
  private static final String V4_1_KEY = "certificateprintservice.tstrk1031.v4_1.active.from";
  private static final String V4_2_KEY = "certificateprintservice.tstrk1031.v4_2.active.from";
  private static final Map<String, LocalDateTime> ACTIVE_FROM =
      Map.of(
          "2.6", LocalDateTime.of(2025, Month.OCTOBER, 1, 0, 0),
          "2.8", LocalDateTime.of(2025, Month.NOVEMBER, 1, 0, 0),
          "3.0", LocalDateTime.of(2025, Month.DECEMBER, 1, 0, 0),
          "4.0", LocalDateTime.of(2026, Month.JANUARY, 1, 0, 0),
          "4.1", LocalDateTime.of(2026, Month.FEBRUARY, 1, 0, 0),
          "4.2", LocalDateTime.of(2026, Month.MARCH, 1, 0, 0));

  // SpringApplication puts Boot's conversion service on the bean factory; the runner does not, and
  // without it a @Value LocalDateTime does not convert.
  private final ApplicationContextRunner runner =
      new ApplicationContextRunner()
          .withInitializer(
              context ->
                  context
                      .getBeanFactory()
                      .setConversionService(ApplicationConversionService.getSharedInstance()))
          .withUserConfiguration(Tstrk1031PrintConfiguration.class)
          .withBean(IntygModuleRegistry.class, () -> mock(IntygModuleRegistry.class))
          .withBean(TypeAheadProvider.class, () -> mock(TypeAheadProvider.class))
          .withBean(CertificateModelReader.class, () -> mock(CertificateModelReader.class))
          .withBean(CpsIntegration.class, () -> mock(CpsIntegration.class))
          .withBean(DynamicLinkService.class, () -> mock(DynamicLinkService.class));

  @Test
  void shallRegisterOnePrintPerVersionActiveFromItsOwnProperty() {
    runner
        .withPropertyValues(
            V2_6_KEY + "=2025-10-01T00:00:00",
            V2_8_KEY + "=2025-11-01T00:00:00",
            V3_0_KEY + "=2025-12-01T00:00:00",
            V4_0_KEY + "=2026-01-01T00:00:00",
            V4_1_KEY + "=2026-02-01T00:00:00",
            V4_2_KEY + "=2026-03-01T00:00:00")
        .run(
            context -> {
              assertThat(context).hasNotFailed();
              final var prints = context.getBeansOfType(CpsCertificatePrint.class).values();
              assertThat(prints)
                  .extracting(CpsCertificatePrint::certificateType, CpsCertificatePrint::version)
                  .containsExactlyInAnyOrder(
                      tuple("ts-diabetes", "2.6"),
                      tuple("ts-diabetes", "2.8"),
                      tuple("ts-diabetes", "3.0"),
                      tuple("ts-diabetes", "4.0"),
                      tuple("ts-diabetes", "4.1"),
                      tuple("ts-diabetes", "4.2"));
              assertThat(prints)
                  .allSatisfy(
                      print -> {
                        final var activeFrom = ACTIVE_FROM.get(print.version());
                        assertThat(print.active(activeFrom)).as(print.version()).isTrue();
                        assertThat(print.active(activeFrom.minusSeconds(1)))
                            .as(print.version())
                            .isFalse();
                      });
            });
  }

  @ParameterizedTest
  @MethodSource("activationKeys")
  void shallFailToStartWithoutAVersionsActivationProperty(String omittedKey) {
    runner
        .withPropertyValues(
            activationKeys()
                .filter(key -> !key.equals(omittedKey))
                .map(key -> key + "=2026-01-01T00:00:00")
                .toArray(String[]::new))
        .run(
            context -> {
              assertThat(context).hasFailed();
              assertThat(ExceptionUtils.getThrowableList(context.getStartupFailure()))
                  .anySatisfy(failure -> assertThat(failure.getMessage()).contains(omittedKey));
            });
  }

  static Stream<String> activationKeys() {
    return Stream.of(V2_6_KEY, V2_8_KEY, V3_0_KEY, V4_0_KEY, V4_1_KEY, V4_2_KEY);
  }
}
