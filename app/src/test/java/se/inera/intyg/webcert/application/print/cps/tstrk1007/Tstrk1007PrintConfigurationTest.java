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
package se.inera.intyg.webcert.application.print.cps.tstrk1007;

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

class Tstrk1007PrintConfigurationTest {

  private static final String V6_7_KEY = "certificateprintservice.tstrk1007.v6_7.active.from";
  private static final String V6_8_KEY = "certificateprintservice.tstrk1007.v6_8.active.from";
  private static final String V7_0_KEY = "certificateprintservice.tstrk1007.v7_0.active.from";
  private static final Map<String, LocalDateTime> ACTIVE_FROM =
      Map.of(
          "6.7", LocalDateTime.of(2026, Month.JANUARY, 1, 0, 0),
          "6.8", LocalDateTime.of(2026, Month.FEBRUARY, 1, 0, 0),
          "7.0", LocalDateTime.of(2026, Month.MARCH, 1, 0, 0));

  // SpringApplication puts Boot's conversion service on the bean factory; the runner does not, and
  // without it a @Value LocalDateTime does not convert.
  private final ApplicationContextRunner runner =
      new ApplicationContextRunner()
          .withInitializer(
              context ->
                  context
                      .getBeanFactory()
                      .setConversionService(ApplicationConversionService.getSharedInstance()))
          .withUserConfiguration(Tstrk1007PrintConfiguration.class)
          .withBean(IntygModuleRegistry.class, () -> mock(IntygModuleRegistry.class))
          .withBean(TypeAheadProvider.class, () -> mock(TypeAheadProvider.class))
          .withBean(CertificateModelReader.class, () -> mock(CertificateModelReader.class))
          .withBean(CpsIntegration.class, () -> mock(CpsIntegration.class))
          .withBean(DynamicLinkService.class, () -> mock(DynamicLinkService.class));

  @Test
  void shallRegisterOnePrintPerVersionActiveFromItsOwnProperty() {
    runner
        .withPropertyValues(
            V6_7_KEY + "=2026-01-01T00:00:00",
            V6_8_KEY + "=2026-02-01T00:00:00",
            V7_0_KEY + "=2026-03-01T00:00:00")
        .run(
            context -> {
              assertThat(context).hasNotFailed();
              final var prints = context.getBeansOfType(CpsCertificatePrint.class).values();
              assertThat(prints)
                  .extracting(CpsCertificatePrint::certificateType, CpsCertificatePrint::version)
                  .containsExactlyInAnyOrder(
                      tuple("ts-bas", "6.7"), tuple("ts-bas", "6.8"), tuple("ts-bas", "7.0"));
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
    return Stream.of(V6_7_KEY, V6_8_KEY, V7_0_KEY);
  }
}
