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
package se.inera.intyg.webcert.application.print.cps.ag7804;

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
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.convert.ApplicationConversionService;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import se.inera.intyg.common.support.modules.registry.IntygModuleRegistry;
import se.inera.intyg.common.support.modules.support.facade.TypeAheadProvider;
import se.inera.intyg.webcert.application.config.dynamiclink.service.DynamicLinkService;
import se.inera.intyg.webcert.application.print.cps.CertificateModelReader;
import se.inera.intyg.webcert.application.print.cps.CpsCertificatePrint;
import se.inera.intyg.webcert.application.print.cps.general.CommonCertificateGeneralPrint.Definition;
import se.inera.intyg.webcert.application.print.cps.general.CommonCertificateGeneralPrint.EmployerCopy;
import se.inera.intyg.webcert.application.print.cps.general.CommonCertificateGeneralPrint.LastPageText;
import se.inera.intyg.webcert.application.print.cps.general.GeneralPrintTexts;
import se.inera.intyg.webcert.application.print.cps.general.PrintRecipient;
import se.inera.intyg.webcert.application.print.cps.port.CpsIntegration;

class Ag7804PrintConfigurationTest {

  private static final String V1_0_KEY = "certificateprintservice.ag7804.v1_0.active.from";
  private static final String V1_1_KEY = "certificateprintservice.ag7804.v1_1.active.from";
  private static final String V1_2_KEY = "certificateprintservice.ag7804.v1_2.active.from";
  private static final Map<String, LocalDateTime> ACTIVE_FROM =
      Map.of(
          "1.0", LocalDateTime.of(2026, Month.JANUARY, 1, 0, 0),
          "1.1", LocalDateTime.of(2026, Month.FEBRUARY, 1, 0, 0),
          "1.2", LocalDateTime.of(2026, Month.MARCH, 1, 0, 0));

  // SpringApplication puts Boot's conversion service on the bean factory; the runner does not, and
  // without it a @Value LocalDateTime does not convert.
  private final ApplicationContextRunner runner =
      new ApplicationContextRunner()
          .withInitializer(
              context ->
                  context
                      .getBeanFactory()
                      .setConversionService(ApplicationConversionService.getSharedInstance()))
          .withUserConfiguration(Ag7804PrintConfiguration.class)
          .withBean(IntygModuleRegistry.class, () -> mock(IntygModuleRegistry.class))
          .withBean(TypeAheadProvider.class, () -> mock(TypeAheadProvider.class))
          .withBean(CertificateModelReader.class, () -> mock(CertificateModelReader.class))
          .withBean(CpsIntegration.class, () -> mock(CpsIntegration.class))
          .withBean(DynamicLinkService.class, () -> mock(DynamicLinkService.class));

  @Test
  void shallRegisterOnePrintPerVersionActiveFromItsOwnProperty() {
    runner
        .withPropertyValues(
            V1_0_KEY + "=2026-01-01T00:00:00",
            V1_1_KEY + "=2026-02-01T00:00:00",
            V1_2_KEY + "=2026-03-01T00:00:00")
        .run(
            context -> {
              assertThat(context).hasNotFailed();
              final var prints = context.getBeansOfType(CpsCertificatePrint.class).values();
              assertThat(prints)
                  .extracting(CpsCertificatePrint::certificateType, CpsCertificatePrint::version)
                  .containsExactlyInAnyOrder(
                      tuple("ag7804", "1.0"), tuple("ag7804", "1.1"), tuple("ag7804", "1.2"));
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

  @ParameterizedTest
  @ValueSource(strings = {"1.0", "1.1", "1.2"})
  void shallDefineTheAg7804Print(String version) {
    final var activeFrom = ACTIVE_FROM.get(version);

    assertThat(Ag7804PrintConfiguration.definition(version, activeFrom))
        .isEqualTo(
            new Definition(
                "ag7804",
                version,
                new PrintRecipient(
                    "SKR",
                    "Sveriges Kommuner och Regioner",
                    "/skr_logo.png",
                    "arbetsgivarintyg",
                    false),
                new LastPageText.Key("FRM_1.RBK"),
                activeFrom,
                new GeneralPrintTexts("%s %s %s - Fastställd av %s", "arbetsgivaren"),
                new EmployerCopy(
                    Map.of("diagnoser", "6", "onskarFormedlaDiagnos", "100"),
                    "På patientens begäran uppges inte diagnos")));
  }

  static Stream<String> activationKeys() {
    return Stream.of(V1_0_KEY, V1_1_KEY, V1_2_KEY);
  }
}
