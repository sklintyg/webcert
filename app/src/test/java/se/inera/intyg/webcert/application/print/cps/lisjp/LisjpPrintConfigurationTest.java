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
package se.inera.intyg.webcert.application.print.cps.lisjp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.time.Month;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.convert.ApplicationConversionService;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import se.inera.intyg.common.support.facade.model.Certificate;
import se.inera.intyg.common.support.facade.model.CertificateDataElement;
import se.inera.intyg.common.support.facade.model.Patient;
import se.inera.intyg.common.support.facade.model.PersonId;
import se.inera.intyg.common.support.facade.model.Staff;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfig;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigCategory;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigDropdown;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigRadioMultipleCodeOptionalDropdown;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigTextArea;
import se.inera.intyg.common.support.facade.model.config.DropdownItem;
import se.inera.intyg.common.support.facade.model.config.RadioMultipleCodeOptionalDropdown;
import se.inera.intyg.common.support.facade.model.metadata.CertificateMetadata;
import se.inera.intyg.common.support.facade.model.metadata.Unit;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValue;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValueCode;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValueText;
import se.inera.intyg.common.support.model.UtkastStatus;
import se.inera.intyg.common.support.model.common.internal.GrundData;
import se.inera.intyg.common.support.model.common.internal.Utlatande;
import se.inera.intyg.common.support.modules.registry.IntygModuleRegistry;
import se.inera.intyg.common.support.modules.support.ApplicationOrigin;
import se.inera.intyg.common.support.modules.support.api.ModuleApi;
import se.inera.intyg.common.support.modules.support.facade.TypeAheadProvider;
import se.inera.intyg.webcert.application.config.dynamiclink.service.DynamicLinkService;
import se.inera.intyg.webcert.application.print.api.PrintRequest;
import se.inera.intyg.webcert.application.print.cps.CertificateModelReader;
import se.inera.intyg.webcert.application.print.cps.CpsCertificatePrint;
import se.inera.intyg.webcert.application.print.cps.port.CpsIntegration;
import se.inera.intyg.webcert.application.print.cps.port.GeneralPrintJob;
import se.inera.intyg.webcert.application.print.cps.port.PrintCategory;
import se.inera.intyg.webcert.application.print.cps.port.PrintQuestion;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue.LabeledList;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue.LabeledText;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue.Text;

class LisjpPrintConfigurationTest {

  private static final String JSON_MODEL = "{\"id\":\"certificate-id\"}";
  private static final String V1_0_KEY = "certificateprintservice.lisjp.v1_0.active.from";
  private static final String V1_1_KEY = "certificateprintservice.lisjp.v1_1.active.from";
  private static final String V1_2_KEY = "certificateprintservice.lisjp.v1_2.active.from";
  private static final String V1_3_KEY = "certificateprintservice.lisjp.v1_3.active.from";
  private static final Map<String, LocalDateTime> ACTIVE_FROM =
      Map.of(
          "1.0", LocalDateTime.of(2026, Month.JANUARY, 1, 0, 0),
          "1.1", LocalDateTime.of(2026, Month.FEBRUARY, 1, 0, 0),
          "1.2", LocalDateTime.of(2026, Month.MARCH, 1, 0, 0),
          "1.3", LocalDateTime.of(2026, Month.APRIL, 1, 0, 0));

  private final IntygModuleRegistry moduleRegistry = mock(IntygModuleRegistry.class);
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
          .withUserConfiguration(LisjpPrintConfiguration.class)
          .withBean(IntygModuleRegistry.class, () -> moduleRegistry)
          .withBean(TypeAheadProvider.class, () -> typeAheadProvider)
          .withBean(CertificateModelReader.class, () -> reader)
          .withBean(CpsIntegration.class, () -> cpsIntegration)
          .withBean(DynamicLinkService.class, () -> mock(DynamicLinkService.class));

  @Test
  void shallRegisterOnePrintPerVersionActiveFromItsOwnProperty() {
    runner
        .withPropertyValues(
            V1_0_KEY + "=2026-01-01T00:00:00",
            V1_1_KEY + "=2026-02-01T00:00:00",
            V1_2_KEY + "=2026-03-01T00:00:00",
            V1_3_KEY + "=2026-04-01T00:00:00")
        .run(
            context -> {
              assertThat(context).hasNotFailed();
              final var prints = context.getBeansOfType(CpsCertificatePrint.class).values();
              assertThat(prints)
                  .extracting(CpsCertificatePrint::certificateType, CpsCertificatePrint::version)
                  .containsExactlyInAnyOrder(
                      tuple("lisjp", "1.0"),
                      tuple("lisjp", "1.1"),
                      tuple("lisjp", "1.2"),
                      tuple("lisjp", "1.3"));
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

  @Test
  void shallPrintToForsakringskassanWithItsLastPageText() throws Exception {
    final var request =
        new PrintRequest(
            "lisjp",
            "1.3",
            JSON_MODEL,
            List.of(),
            ApplicationOrigin.WEBCERT,
            UtkastStatus.SIGNED,
            false,
            List.of());
    final var moduleApi = mock(ModuleApi.class);
    when(moduleRegistry.getModuleApi("lisjp", "1.3")).thenReturn(moduleApi);
    when(moduleApi.getCertificateFromJson(eq(JSON_MODEL), eq(typeAheadProvider), any()))
        .thenReturn(certificate());
    final var utlatande = mock(Utlatande.class);
    when(utlatande.getGrundData()).thenReturn(new GrundData());
    when(reader.read(request, Utlatande.class)).thenReturn(utlatande);

    runner
        .withPropertyValues(
            V1_0_KEY + "=2026-01-01T00:00:00",
            V1_1_KEY + "=2026-01-01T00:00:00",
            V1_2_KEY + "=2026-01-01T00:00:00",
            V1_3_KEY + "=2026-01-01T00:00:00")
        .run(
            context -> {
              context.getBean("lisjpV13Print", CpsCertificatePrint.class).print(request);

              final var job = ArgumentCaptor.forClass(GeneralPrintJob.class);
              verify(cpsIntegration).printGeneral(job.capture());
              final var metadata = job.getValue().metadata();
              assertThat(metadata.description())
                  .isEqualTo(
                      "Vad är sjukpenning?\n"
                          + "Sjukpenning är en ersättning för personer som arbetar i Sverige och har"
                          + " en nedsatt arbetsförmåga på grund av sjukdom. Beroende på hur mycket"
                          + " arbetsförmågan är nedsatt kan man få en fjärdedels, halv, tre"
                          + " fjärdedels eller hel sjukpenning.");
              assertThat(metadata.recipientId()).isEqualTo("FKASSA");
              assertThat(metadata.leftMarginText()).isNull();
              assertThat(metadata.draftAlertText()).isNull();
              verify(moduleApi, never()).getTextProvider(any(), any());
            });
  }

  @ParameterizedTest
  @ValueSource(strings = {"1.0", "1.1", "1.2", "1.3"})
  void shallPrintTheMotivationsInOtherInformationAndTheTimePeriodInDays(String version)
      throws Exception {
    final var categories = printedCategories(version, lisjpCertificate(version));

    assertThat(categories)
        .extracting(PrintCategory::id)
        .containsExactly("grundformu", "bedomning", "ovrigt");
    assertThat(questions(categories).map(PrintQuestion::id)).doesNotContain("1.2", "32.1");
    assertThat(question(categories, "25").value())
        .isEqualTo(
            new LabeledList(
                List.of(
                    new LabeledText("", "Övrigt"),
                    new LabeledText("", ""),
                    new LabeledText(
                        "",
                        "Motivering till varför utlåtandet inte baseras på undersökning av"
                            + " patienten: Telefonkontakt"),
                    new LabeledText("", ""),
                    new LabeledText(
                        "",
                        "Orsak för att starta perioden mer än 7 dagar bakåt i tiden: Sent"
                            + " besök"))));
    assertThat(question(categories, "39.1").value()).isEqualTo(new Text("30 dagar"));
  }

  static Stream<String> activationKeys() {
    return Stream.of(V1_0_KEY, V1_1_KEY, V1_2_KEY, V1_3_KEY);
  }

  /** The categories the version's bean sends CPS for the certificate, read by a mocked module. */
  private List<PrintCategory> printedCategories(String version, Certificate certificate)
      throws Exception {
    final var request =
        new PrintRequest(
            "lisjp",
            version,
            JSON_MODEL,
            List.of(),
            ApplicationOrigin.WEBCERT,
            UtkastStatus.SIGNED,
            false,
            List.of());
    final var moduleApi = mock(ModuleApi.class);
    when(moduleRegistry.getModuleApi("lisjp", version)).thenReturn(moduleApi);
    when(moduleApi.getCertificateFromJson(eq(JSON_MODEL), eq(typeAheadProvider), any()))
        .thenReturn(certificate);
    final var utlatande = mock(Utlatande.class);
    when(utlatande.getGrundData()).thenReturn(new GrundData());
    when(reader.read(request, Utlatande.class)).thenReturn(utlatande);
    final var categories = new AtomicReference<List<PrintCategory>>();

    runner
        .withPropertyValues(
            V1_0_KEY + "=2026-01-01T00:00:00",
            V1_1_KEY + "=2026-01-01T00:00:00",
            V1_2_KEY + "=2026-01-01T00:00:00",
            V1_3_KEY + "=2026-01-01T00:00:00")
        .run(
            context -> {
              context
                  .getBean("lisjpV" + version.replace(".", "") + "Print", CpsCertificatePrint.class)
                  .print(request);
              final var job = ArgumentCaptor.forClass(GeneralPrintJob.class);
              verify(cpsIntegration).printGeneral(job.capture());
              categories.set(job.getValue().categories());
            });
    return categories.get();
  }

  private static Stream<PrintQuestion> questions(List<PrintCategory> categories) {
    return categories.stream()
        .flatMap(category -> category.questions().stream())
        .flatMap(LisjpPrintConfigurationTest::withSubquestions);
  }

  private static Stream<PrintQuestion> withSubquestions(PrintQuestion question) {
    return Stream.concat(
        Stream.of(question),
        question.subquestions().stream().flatMap(LisjpPrintConfigurationTest::withSubquestions));
  }

  private static PrintQuestion question(List<PrintCategory> categories, String id) {
    return questions(categories)
        .filter(question -> question.id().equals(id))
        .findFirst()
        .orElseThrow();
  }

  /**
   * A facade certificate shaped as LISJP's where its print differs from the converter's: {@code
   * 1.2} below question {@code 1} in {@code grundformu}; {@code 32.1} and the prognosis {@code 39}
   * in {@code bedomning}, the time period {@code 39.1} below it chosen as 30 days and labelled as
   * LISJP's texts label it; Övriga upplysningar {@code 25} in {@code ovrigt}; every text answered.
   * Every element without a parent is a category, as the converter requires. Question {@code 1} is
   * a text here: its type does not matter to the rewrite.
   */
  private static Certificate lisjpCertificate(String version) {
    final var certificate = certificate(version);
    final var data = certificate.getData();
    put(data, element("grundformu", null, 1, category("Grund för medicinskt underlag"), null));
    put(data, element("1", "grundformu", 2, textArea("Intyget är baserat på"), text("Journal")));
    put(data, element("1.2", "1", 3, textArea("Motivering"), text("Telefonkontakt")));
    put(data, element("bedomning", null, 4, category("Bedömning"), null));
    put(data, element("32.1", "bedomning", 5, textArea("Ange orsak"), text("Sent besök")));
    put(data, element("39", "bedomning", 6, prognosisConfig(), code("ATER_X_ANTAL_DGR")));
    put(data, element("39.1", "39", 7, timePeriodConfig(), code("TRETTIO_DGR")));
    put(data, element("ovrigt", null, 8, category("Övriga upplysningar"), null));
    put(data, element("25", "ovrigt", 9, textArea("Övriga upplysningar"), text("Övrigt")));
    return certificate;
  }

  private static void put(
      Map<String, CertificateDataElement> data, CertificateDataElement element) {
    data.put(element.getId(), element);
  }

  private static CertificateDataElement element(
      String id,
      String parent,
      int index,
      CertificateDataConfig config,
      CertificateDataValue value) {
    return CertificateDataElement.builder()
        .id(id)
        .parent(parent)
        .index(index)
        .config(config)
        .value(value)
        .build();
  }

  private static CertificateDataConfigCategory category(String text) {
    return CertificateDataConfigCategory.builder().text(text).build();
  }

  private static CertificateDataConfigTextArea textArea(String text) {
    return CertificateDataConfigTextArea.builder().text(text).build();
  }

  private static CertificateDataValueText text(String text) {
    return CertificateDataValueText.builder().text(text).build();
  }

  private static CertificateDataValueCode code(String id) {
    return CertificateDataValueCode.builder().id(id).code(id).build();
  }

  private static CertificateDataConfigRadioMultipleCodeOptionalDropdown prognosisConfig() {
    return CertificateDataConfigRadioMultipleCodeOptionalDropdown.builder()
        .text("Prognos")
        .list(
            List.of(
                RadioMultipleCodeOptionalDropdown.builder()
                    .id("ATER_X_ANTAL_DGR")
                    .label("Patienten kommer med stor sannolikhet att återgå helt efter")
                    .dropdownQuestionId("39.1")
                    .build()))
        .build();
  }

  /** 39.1's items as LISJP's texts label them ({@code KV_FKMU_0007.<id>.RBK}). */
  private static CertificateDataConfigDropdown timePeriodConfig() {
    return CertificateDataConfigDropdown.builder()
        .list(
            List.of(
                DropdownItem.builder().id("").label("Välj tidsperiod").build(),
                DropdownItem.builder().id("TRETTIO_DGR").label("1 månad.").build(),
                DropdownItem.builder().id("SEXTIO_DGR").label("2 månader.").build(),
                DropdownItem.builder().id("NITTIO_DGR").label("3 månader.").build(),
                DropdownItem.builder().id("HUNDRAATTIO_DAGAR").label("6 månader.").build(),
                DropdownItem.builder().id("TREHUNDRASEXTIOFEM_DAGAR").label("12 månader.").build()))
        .build();
  }

  private static Certificate certificate() {
    return certificate("1.3");
  }

  private static Certificate certificate(String version) {
    final var certificate = new Certificate();
    certificate.setData(new LinkedHashMap<>());
    certificate.setMetadata(
        CertificateMetadata.builder()
            .id("certificate-id")
            .type("lisjp")
            .typeName("FK 7804")
            .typeVersion(version)
            .name("Läkarintyg för sjukpenning")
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
