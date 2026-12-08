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
package se.inera.intyg.webcert.application.print.cps.ag114;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.Mockito.mock;

import java.time.LocalDateTime;
import java.time.Month;
import java.util.Map;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.junit.jupiter.api.Test;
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

class Ag114PrintConfigurationTest {

  private static final String V1_0_KEY = "certificateprintservice.ag114.v1_0.active.from";
  private static final LocalDateTime ACTIVE_FROM = LocalDateTime.of(2026, Month.MARCH, 1, 0, 0);

  // SpringApplication puts Boot's conversion service on the bean factory; the runner does not, and
  // without it a @Value LocalDateTime does not convert.
  private final ApplicationContextRunner runner =
      new ApplicationContextRunner()
          .withInitializer(
              context ->
                  context
                      .getBeanFactory()
                      .setConversionService(ApplicationConversionService.getSharedInstance()))
          .withUserConfiguration(Ag114PrintConfiguration.class)
          .withBean(IntygModuleRegistry.class, () -> mock(IntygModuleRegistry.class))
          .withBean(TypeAheadProvider.class, () -> mock(TypeAheadProvider.class))
          .withBean(CertificateModelReader.class, () -> mock(CertificateModelReader.class))
          .withBean(CpsIntegration.class, () -> mock(CpsIntegration.class))
          .withBean(DynamicLinkService.class, () -> mock(DynamicLinkService.class));

  @Test
  void shallRegisterOnePrintForVersion10() {
    runner
        .withPropertyValues(V1_0_KEY + "=2026-03-01T00:00:00")
        .run(
            context -> {
              assertThat(context).hasNotFailed();
              final var prints = context.getBeansOfType(CpsCertificatePrint.class).values();
              assertThat(prints)
                  .extracting(CpsCertificatePrint::certificateType, CpsCertificatePrint::version)
                  .containsExactly(tuple("ag114", "1.0"));
              final var print = prints.iterator().next();
              assertThat(print.active(ACTIVE_FROM)).isTrue();
              assertThat(print.active(ACTIVE_FROM.minusSeconds(1))).isFalse();
            });
  }

  @Test
  void shallNotStartWithoutTheActivationDate() {
    runner.run(
        context -> {
          assertThat(context).hasFailed();
          assertThat(ExceptionUtils.getThrowableList(context.getStartupFailure()))
              .anySatisfy(failure -> assertThat(failure.getMessage()).contains(V1_0_KEY));
        });
  }

  @Test
  void shallDefineTheAg114Print() {
    assertThat(Ag114PrintConfiguration.definition(ACTIVE_FROM))
        .isEqualTo(
            new Definition(
                "ag114",
                "1.0",
                new PrintRecipient(
                    "SKR",
                    "Sveriges Kommuner och Regioner",
                    "/skr_logo.png",
                    "sjukloneintyg",
                    false),
                new LastPageText.Key("FRM_1.RBK"),
                ACTIVE_FROM,
                new GeneralPrintTexts("%s %s %s - Fastställd av %s", "arbetsgivaren"),
                new EmployerCopy(
                    Map.of("diagnoser", "4", "onskarFormedlaDiagnos", "3"),
                    "På patientens begäran uppges inte diagnos")));
  }
}
