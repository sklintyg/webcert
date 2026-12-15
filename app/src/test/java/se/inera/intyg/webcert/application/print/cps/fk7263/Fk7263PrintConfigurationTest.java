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
package se.inera.intyg.webcert.application.print.cps.fk7263;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.time.Month;
import java.util.LinkedHashMap;
import java.util.List;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.convert.ApplicationConversionService;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import se.inera.intyg.common.fk7263.model.internal.Fk7263Utlatande;
import se.inera.intyg.common.fk7263.support.Fk7263EntryPoint;
import se.inera.intyg.common.support.facade.model.Certificate;
import se.inera.intyg.common.support.facade.model.Patient;
import se.inera.intyg.common.support.facade.model.PersonId;
import se.inera.intyg.common.support.facade.model.Staff;
import se.inera.intyg.common.support.facade.model.metadata.CertificateMetadata;
import se.inera.intyg.common.support.facade.model.metadata.Unit;
import se.inera.intyg.common.support.model.UtkastStatus;
import se.inera.intyg.common.support.model.common.internal.GrundData;
import se.inera.intyg.common.support.model.common.internal.HoSPersonal;
import se.inera.intyg.common.support.model.common.internal.Utlatande;
import se.inera.intyg.common.support.model.common.internal.Vardenhet;
import se.inera.intyg.common.support.modules.registry.IntygModuleRegistry;
import se.inera.intyg.common.support.modules.support.ApplicationOrigin;
import se.inera.intyg.common.support.modules.support.api.ModuleApi;
import se.inera.intyg.common.support.modules.support.facade.TypeAheadProvider;
import se.inera.intyg.common.util.integration.json.CustomObjectMapper;
import se.inera.intyg.schemas.contract.Personnummer;
import se.inera.intyg.webcert.application.config.dynamiclink.service.DynamicLinkService;
import se.inera.intyg.webcert.application.print.api.PrintRequest;
import se.inera.intyg.webcert.application.print.cps.CertificateModelReader;
import se.inera.intyg.webcert.application.print.cps.CpsCertificatePrint;
import se.inera.intyg.webcert.application.print.cps.port.CpsIntegration;
import se.inera.intyg.webcert.application.print.cps.port.GeneralPrintJob;

class Fk7263PrintConfigurationTest {

  private static final String V1_0_KEY = "certificateprintservice.fk7263.v1_0.active.from";
  private static final LocalDateTime ACTIVE_FROM = LocalDateTime.of(2026, Month.FEBRUARY, 1, 0, 0);
  private static final String JSON_MODEL = jsonModel();

  private final IntygModuleRegistry moduleRegistry = mock(IntygModuleRegistry.class);
  private final ModuleApi moduleApi = mock(ModuleApi.class);
  private final TypeAheadProvider typeAheadProvider = mock(TypeAheadProvider.class);
  private final CertificateModelReader reader = mock(CertificateModelReader.class);
  private final CpsIntegration cpsIntegration = mock(CpsIntegration.class);

  // SpringApplication puts Boot's conversion service on the bean factory; the runner does not, and
  // without it a @Value LocalDateTime does not convert.
  private final ApplicationContextRunner runner =
      new ApplicationContextRunner()
          .withInitializer(
              context ->
                  context
                      .getBeanFactory()
                      .setConversionService(ApplicationConversionService.getSharedInstance()))
          .withUserConfiguration(Fk7263PrintConfiguration.class)
          .withBean(IntygModuleRegistry.class, () -> moduleRegistry)
          .withBean(TypeAheadProvider.class, () -> typeAheadProvider)
          .withBean(CertificateModelReader.class, () -> reader)
          .withBean(CpsIntegration.class, () -> cpsIntegration)
          .withBean(DynamicLinkService.class, () -> mock(DynamicLinkService.class));

  @Test
  void shallRegisterThePrintForFk7263V10ActiveFromItsProperty() {
    runner
        .withPropertyValues(V1_0_KEY + "=2026-02-01T00:00:00")
        .run(
            context -> {
              assertThat(context).hasNotFailed();
              final var prints = context.getBeansOfType(CpsCertificatePrint.class).values();
              assertThat(prints)
                  .extracting(CpsCertificatePrint::certificateType, CpsCertificatePrint::version)
                  .containsExactly(tuple("fk7263", "1.0"));
              final var print = prints.iterator().next();
              assertThat(print.active(ACTIVE_FROM)).isTrue();
              assertThat(print.active(ACTIVE_FROM.minusSeconds(1))).isFalse();
            });
  }

  @Test
  void shallPrintWithTheFixedLastPageTextToForsakringskassanWithoutReadingTheTexts() {
    runner
        .withPropertyValues(V1_0_KEY + "=2026-02-01T00:00:00")
        .run(
            context -> {
              final var request = givenFk7263CertificateWhoseModuleHasNoTexts();

              context.getBean("fk7263V10Print", CpsCertificatePrint.class).print(request);

              final var job = ArgumentCaptor.forClass(GeneralPrintJob.class);
              verify(cpsIntegration).printGeneral(job.capture());
              final var metadata = job.getValue().metadata();
              assertThat(metadata.description())
                  .isEqualTo(Fk7263EntryPoint.MODULE_DETAILED_DESCRIPTION);
              assertThat(metadata.recipientId()).isEqualTo("FKASSA");
              assertThat(metadata.recipientName()).isEqualTo("Försäkringskassan");
              assertThat(metadata.fileName()).startsWith("lakarintyg_fk7263_");
              assertThat(metadata.canSendElectronically()).isFalse();
            });
  }

  @Test
  void shallReadTheModelWithItsFieldsFolded() {
    runner
        .withPropertyValues(V1_0_KEY + "=2026-02-01T00:00:00")
        .run(
            context -> {
              final var request = givenFk7263CertificateWhoseModuleHasNoTexts();

              context.getBean("fk7263V10Print", CpsCertificatePrint.class).print(request);

              final var json = ArgumentCaptor.forClass(String.class);
              verify(moduleApi)
                  .getCertificateFromJson(json.capture(), eq(typeAheadProvider), any());
              final var read =
                  new CustomObjectMapper().readValue(json.getValue(), Fk7263Utlatande.class);
              assertThat(read.getKommentar()).isEqualTo("4b: Annan referens. Övrigt");
              assertThat(read.getAnnanReferensBeskrivning()).isNull();
            });
  }

  @Test
  void shallFailToStartWithoutTheActivationProperty() {
    runner.run(
        context -> {
          assertThat(context).hasFailed();
          assertThat(ExceptionUtils.getThrowableList(context.getStartupFailure()))
              .anySatisfy(failure -> assertThat(failure.getMessage()).contains(V1_0_KEY));
        });
  }

  /** fk7263's module has no texts: its {@code getTextProvider} throws, as common's does. */
  private PrintRequest givenFk7263CertificateWhoseModuleHasNoTexts() throws Exception {
    final var request =
        new PrintRequest(
            "fk7263",
            "1.0",
            JSON_MODEL,
            List.of(),
            ApplicationOrigin.WEBCERT,
            UtkastStatus.SIGNED,
            false,
            List.of());
    when(moduleRegistry.getModuleApi("fk7263", "1.0")).thenReturn(moduleApi);
    when(moduleApi.getCertificateFromJson(any(), eq(typeAheadProvider), any()))
        .thenReturn(certificate());
    when(moduleApi.getTextProvider(any(), any()))
        .thenThrow(new UnsupportedOperationException("fk7263 has no texts"));
    final var utlatande = mock(Utlatande.class);
    when(utlatande.getGrundData()).thenReturn(new GrundData());
    when(reader.read(any(), eq(Utlatande.class))).thenReturn(utlatande);
    return request;
  }

  /** An FK7263 with a 4b description, which the print folds into field 13. */
  private static String jsonModel() {
    final var issuer = new HoSPersonal();
    issuer.setPersonId("issuer-id");
    issuer.setVardenhet(new Vardenhet());
    final var patient = new se.inera.intyg.common.support.model.common.internal.Patient();
    patient.setPersonId(Personnummer.createPersonnummer("19121212-1212").orElseThrow());
    final var grundData = new GrundData();
    grundData.setSkapadAv(issuer);
    grundData.setPatient(patient);
    final var utlatande = new Fk7263Utlatande();
    utlatande.setId("certificate-id");
    utlatande.setGrundData(grundData);
    utlatande.setAnnanReferensBeskrivning("Annan referens");
    utlatande.setKommentar("Övrigt");
    return new CustomObjectMapper().writeValueAsString(utlatande);
  }

  private static Certificate certificate() {
    final var certificate = new Certificate();
    certificate.setData(new LinkedHashMap<>());
    certificate.setMetadata(
        CertificateMetadata.builder()
            .id("certificate-id")
            .type("fk7263")
            .typeName("FK7263")
            .typeVersion("1.0")
            .name("Läkarintyg FK 7263")
            .unit(Unit.builder().unitName("Vårdenheten").build())
            .issuedBy(Staff.builder().fullName("Ajla Doktor").build())
            .patient(
                Patient.builder()
                    .personId(PersonId.builder().type("PERSON_NUMMER").id("19121212-1212").build())
                    .build())
            .build());
    return certificate;
  }
}
