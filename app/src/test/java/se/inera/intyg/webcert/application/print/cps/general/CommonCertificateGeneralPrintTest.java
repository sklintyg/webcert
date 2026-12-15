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
package se.inera.intyg.webcert.application.print.cps.general;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import se.inera.intyg.common.services.texts.CertificateTextProvider;
import se.inera.intyg.common.support.facade.model.Certificate;
import se.inera.intyg.common.support.facade.model.CertificateDataElement;
import se.inera.intyg.common.support.facade.model.Patient;
import se.inera.intyg.common.support.facade.model.PersonId;
import se.inera.intyg.common.support.facade.model.Staff;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigCategory;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigRadioBoolean;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigTextArea;
import se.inera.intyg.common.support.facade.model.metadata.CertificateMetadata;
import se.inera.intyg.common.support.facade.model.metadata.Unit;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValueBoolean;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValueText;
import se.inera.intyg.common.support.model.UtkastStatus;
import se.inera.intyg.common.support.model.common.internal.GrundData;
import se.inera.intyg.common.support.model.common.internal.HoSPersonal;
import se.inera.intyg.common.support.model.common.internal.PaTitle;
import se.inera.intyg.common.support.model.common.internal.Utlatande;
import se.inera.intyg.common.support.modules.registry.IntygModuleRegistry;
import se.inera.intyg.common.support.modules.registry.ModuleNotFoundException;
import se.inera.intyg.common.support.modules.support.ApplicationOrigin;
import se.inera.intyg.common.support.modules.support.api.ModuleApi;
import se.inera.intyg.common.support.modules.support.api.exception.ModuleException;
import se.inera.intyg.common.support.modules.support.facade.TypeAheadProvider;
import se.inera.intyg.webcert.application.config.dynamiclink.model.DynamicLink;
import se.inera.intyg.webcert.application.config.dynamiclink.service.DynamicLinkService;
import se.inera.intyg.webcert.application.print.api.PrintException;
import se.inera.intyg.webcert.application.print.api.PrintRequest;
import se.inera.intyg.webcert.application.print.cps.CertificateModelReader;
import se.inera.intyg.webcert.application.print.cps.general.CommonCertificateGeneralPrint.LastPageText;
import se.inera.intyg.webcert.application.print.cps.port.CpsIntegration;
import se.inera.intyg.webcert.application.print.cps.port.GeneralPrintJob;
import se.inera.intyg.webcert.application.print.cps.port.PrintCategory;
import se.inera.intyg.webcert.application.print.cps.port.PrintQuestion;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue.Text;
import se.inera.intyg.webcert.application.print.cps.tstrk1031.Tstrk1031Recipient;

@ExtendWith(MockitoExtension.class)
class CommonCertificateGeneralPrintTest {

  private static final String TYPE = "ts-diabetes";
  private static final String VERSION = "4.2";
  private static final String LAST_PAGE_TEXT_KEY = "FRM_1.RBK";
  private static final String LAST_PAGE_TEXT = "Texten på sista sidan";
  private static final String FIXED_LAST_PAGE_TEXT = "Den fasta texten på sista sidan";
  private static final Map<String, String> TEXTS =
      Map.of(LAST_PAGE_TEXT_KEY, LAST_PAGE_TEXT, "FRM_2.RBK", "Den detaljerade beskrivningen");
  private static final LocalDateTime ACTIVE_FROM = LocalDateTime.of(2026, Month.JANUARY, 1, 0, 0);
  private static final LocalDateTime SIGNING_DATE = LocalDateTime.of(2026, Month.OCTOBER, 1, 10, 0);
  private static final String JSON_MODEL = "{\"id\":\"certificate-id\"}";
  private static final byte[] PDF_DATA = {1, 2, 3};
  private static final String CATEGORY_ID = "KAT_1";
  private static final String QUESTION_ID = "1.1";
  private static final String DIAGNOSES_FIELD = "diagnoser";
  private static final String DIAGNOSES_ID = "4";
  private static final String WISHES_TO_SHARE_DIAGNOSIS_FIELD = "onskarFormedlaDiagnos";
  private static final String WISHES_TO_SHARE_DIAGNOSIS_ID = "3";
  private static final String OTHER_QUESTION_ID = "5";
  private static final String REPLACEMENT_TEXT = "På patientens begäran uppges inte diagnos";
  private static final GeneralPrintTexts EMPLOYER_COPY_TEXTS =
      new GeneralPrintTexts("%s %s %s - Fastställd av %s", "arbetsgivaren");

  @Mock private IntygModuleRegistry moduleRegistry;
  @Mock private ModuleApi moduleApi;
  @Mock private CertificateTextProvider textProvider;
  @Mock private TypeAheadProvider typeAheadProvider;
  @Mock private CertificateModelReader reader;
  @Mock private Utlatande utlatande;
  @Mock private CpsIntegration cpsIntegration;
  @Mock private DynamicLinkService dynamicLinkService;

  private CommonCertificateGeneralPrint print;

  @BeforeEach
  void setUp() {
    print =
        new CommonCertificateGeneralPrint(
            new CommonCertificateGeneralPrint.Definition(
                TYPE,
                VERSION,
                Tstrk1031Recipient.TRANSPORTSTYRELSEN,
                new LastPageText.Key(LAST_PAGE_TEXT_KEY),
                ACTIVE_FROM,
                GeneralPrintTexts.NONE,
                null),
            moduleRegistry,
            typeAheadProvider,
            reader,
            cpsIntegration,
            dynamicLinkService);
  }

  @Test
  void shallPrintTheCertificateThroughTheGeneralFlow() throws Exception {
    final var request = request(false);
    givenCertificate(request, TEXTS);
    when(cpsIntegration.printGeneral(any())).thenReturn(PDF_DATA);

    final var result = print.print(request);

    final var job = ArgumentCaptor.forClass(GeneralPrintJob.class);
    verify(cpsIntegration).printGeneral(job.capture());
    final ArgumentCaptor<LocalDateTime> created = ArgumentCaptor.forClass(LocalDateTime.class);
    verify(moduleApi)
        .getCertificateFromJson(eq(JSON_MODEL), eq(typeAheadProvider), created.capture());
    final var metadata = job.getValue().metadata();
    assertAll(
        () ->
            assertEquals(
                List.of(
                    new PrintCategory(
                        CATEGORY_ID,
                        "Kategorin",
                        List.of(
                            new PrintQuestion(
                                QUESTION_ID, null, "Frågan", new Text("Ja"), List.of())))),
                job.getValue().categories()),
        () -> assertEquals(LAST_PAGE_TEXT, metadata.description()),
        () -> assertEquals(SIGNING_DATE, metadata.signed()),
        () -> assertEquals(List.of("Överläkare", "Allmänmedicin"), metadata.issuerQualifications()),
        () -> assertEquals("Transportstyrelsen", metadata.recipientName()),
        () -> assertEquals(metadata.fileName(), result.filename()),
        () -> assertArrayEquals(PDF_DATA, result.pdfData()),
        () -> assertNull(created.getValue()));
  }

  @Test
  void shallPrintAFixedLastPageTextWithoutReadingTheTexts() throws Exception {
    final var fixedTextPrint =
        new CommonCertificateGeneralPrint(
            new CommonCertificateGeneralPrint.Definition(
                TYPE,
                VERSION,
                Tstrk1031Recipient.TRANSPORTSTYRELSEN,
                new LastPageText.Fixed(FIXED_LAST_PAGE_TEXT),
                ACTIVE_FROM,
                GeneralPrintTexts.NONE,
                null),
            moduleRegistry,
            typeAheadProvider,
            reader,
            cpsIntegration,
            dynamicLinkService);
    final var request = request(false);
    givenCertificateRead(request, certificate());
    when(cpsIntegration.printGeneral(any())).thenReturn(PDF_DATA);

    fixedTextPrint.print(request);

    final var job = ArgumentCaptor.forClass(GeneralPrintJob.class);
    verify(cpsIntegration).printGeneral(job.capture());
    assertEquals(FIXED_LAST_PAGE_TEXT, job.getValue().metadata().description());
    verify(moduleApi, never()).getTextProvider(any(), any());
  }

  @Test
  void shallFailAnEmployerCopyWithoutReadingOrPrinting() {
    final var request = request(true);

    final var thrown = assertThrows(PrintException.class, () -> print.print(request));

    assertEquals(
        "Employer copy is not supported for certificate of type 'ts-diabetes' version '4.2'",
        thrown.getMessage());
    verifyNoInteractions(moduleRegistry, reader, cpsIntegration);
  }

  @Test
  void shallReplaceTheElementsAnEmployerCopyNames() throws Exception {
    final var request =
        request(true, List.of("!" + DIAGNOSES_FIELD, "!" + WISHES_TO_SHARE_DIAGNOSIS_FIELD));
    givenCertificate(request, TEXTS, employerCopyCertificate(true));
    when(cpsIntegration.printGeneral(any())).thenReturn(PDF_DATA);

    employerCopyPrint().print(request);

    final var job = ArgumentCaptor.forClass(GeneralPrintJob.class);
    verify(cpsIntegration).printGeneral(job.capture());
    final var metadata = job.getValue().metadata();
    assertAll(
        () ->
            assertEquals(
                employerCopyCategories(
                    new Text(REPLACEMENT_TEXT), new Text(REPLACEMENT_TEXT), new Text("Ja")),
                job.getValue().categories()),
        () -> assertEquals(EMPLOYER_COPY_TEXTS.leftMarginText(), metadata.leftMarginText()),
        () -> assertEquals(EMPLOYER_COPY_TEXTS.draftAlertText(), metadata.draftAlertText()));
  }

  @Test
  void shallPrintAnEmployerCopyWithoutOptionalFieldsInFull() throws Exception {
    final var request = request(true, List.of());
    givenCertificate(request, TEXTS, employerCopyCertificate(true));
    when(cpsIntegration.printGeneral(any())).thenReturn(PDF_DATA);

    employerCopyPrint().print(request);

    final var job = ArgumentCaptor.forClass(GeneralPrintJob.class);
    verify(cpsIntegration).printGeneral(job.capture());
    assertEquals(
        employerCopyCategories(new Text("Ja"), new Text("Diagnosen"), new Text("Ja")),
        job.getValue().categories());
  }

  @Test
  void shallReplaceNothingOnAFullCopy() throws Exception {
    final var request = request(false);
    givenCertificate(request, TEXTS, employerCopyCertificate(false));
    when(cpsIntegration.printGeneral(any())).thenReturn(PDF_DATA);

    employerCopyPrint().print(request);

    final var job = ArgumentCaptor.forClass(GeneralPrintJob.class);
    verify(cpsIntegration).printGeneral(job.capture());
    assertEquals(
        employerCopyCategories(new Text("Nej"), new Text("Diagnosen"), new Text("Ja")),
        job.getValue().categories());
  }

  @ParameterizedTest
  @ValueSource(strings = {"!okand", DIAGNOSES_FIELD})
  void shallFailAnEmployerCopyNamingAFieldTheDefinitionLacks(String optionalField) {
    final var request = request(true, List.of(optionalField));
    final var employerCopyPrint = employerCopyPrint();

    final var thrown = assertThrows(PrintException.class, () -> employerCopyPrint.print(request));

    assertEquals(
        "Unknown optional field '%s' in an employer copy of certificate of type 'ts-diabetes'"
                .formatted(optionalField)
            + " version '4.2'",
        thrown.getMessage());
    verifyNoInteractions(moduleRegistry, reader, cpsIntegration);
  }

  @Test
  void shallFailWithTheCauseWhenTheModuleIsNotFound() throws Exception {
    final var request = request(false);
    final var cause = new ModuleNotFoundException("not found");
    when(moduleRegistry.getModuleApi(TYPE, VERSION)).thenThrow(cause);

    final var thrown = assertThrows(PrintException.class, () -> print.print(request));

    assertSame(cause, thrown.getCause());
    assertEquals(
        "Could not print certificate of type 'ts-diabetes' version '4.2'", thrown.getMessage());
    verifyNoInteractions(cpsIntegration);
  }

  @Test
  void shallFailWithTheCauseWhenTheCertificateCannotBeRead() throws Exception {
    final var request = request(false);
    final var cause = new ModuleException("cannot read");
    when(moduleRegistry.getModuleApi(TYPE, VERSION)).thenReturn(moduleApi);
    when(moduleApi.getCertificateFromJson(eq(JSON_MODEL), eq(typeAheadProvider), any()))
        .thenThrow(cause);

    final var thrown = assertThrows(PrintException.class, () -> print.print(request));

    assertInstanceOf(ModuleException.class, thrown.getCause());
    assertSame(cause, thrown.getCause());
    assertEquals(
        "Could not print certificate of type 'ts-diabetes' version '4.2'", thrown.getMessage());
    verifyNoInteractions(cpsIntegration);
  }

  @Test
  void shallFailBeforePrintingWhenTheLastPageTextIsMissing() throws Exception {
    final var request = request(false);
    givenCertificate(request, Map.of("FRM_2.RBK", "Den detaljerade beskrivningen"));

    final var thrown = assertThrows(PrintException.class, () -> print.print(request));

    assertEquals("Missing description for the print's last page", thrown.getMessage());
    verifyNoInteractions(cpsIntegration);
  }

  @Test
  void shallWriteOutALinkInTheLastPageTextAsTheLinksText() throws Exception {
    final var request = request(false);
    givenCertificate(
        request,
        Map.of(
            LAST_PAGE_TEXT_KEY,
            "Transportstyrelsens läkarintyg diabetes ska användas vid diabetessjukdom.\n\n"
                + "\tInformation om Transportstyrelsens föreskrifter finns på"
                + " <LINK:transportstyrelsen>."));
    when(dynamicLinkService.get("transportstyrelsen"))
        .thenReturn(
            new DynamicLink(
                "transportstyrelsen",
                "https://www.transportstyrelsen.se",
                "www.transportstyrelsen.se",
                null,
                "_blank"));
    when(cpsIntegration.printGeneral(any())).thenReturn(PDF_DATA);

    print.print(request);

    final var job = ArgumentCaptor.forClass(GeneralPrintJob.class);
    verify(cpsIntegration).printGeneral(job.capture());
    assertEquals(
        "Transportstyrelsens läkarintyg diabetes ska användas vid diabetessjukdom.\n\n"
            + "\tInformation om Transportstyrelsens föreskrifter finns på"
            + " www.transportstyrelsen.se.",
        job.getValue().metadata().description());
  }

  @Test
  void shallPassALastPageTextWithoutALinkUnchanged() throws Exception {
    final var request = request(false);
    givenCertificate(
        request,
        Map.of(
            LAST_PAGE_TEXT_KEY,
            "Transportstyrelsens läkarintyg diabetes ska användas vid diabetessjukdom.\n\t"));
    when(cpsIntegration.printGeneral(any())).thenReturn(PDF_DATA);

    print.print(request);

    final var job = ArgumentCaptor.forClass(GeneralPrintJob.class);
    verify(cpsIntegration).printGeneral(job.capture());
    assertEquals(
        "Transportstyrelsens läkarintyg diabetes ska användas vid diabetessjukdom.\n\t",
        job.getValue().metadata().description());
    verifyNoInteractions(dynamicLinkService);
  }

  @Test
  void shallFailBeforePrintingWhenTheLastPageTextLinksToAnUnknownKey() throws Exception {
    final var request = request(false);
    givenCertificate(request, Map.of(LAST_PAGE_TEXT_KEY, "Läs mer på <LINK:okand>."));
    when(dynamicLinkService.get("okand")).thenReturn(null);

    final var thrown = assertThrows(PrintException.class, () -> print.print(request));

    assertEquals(
        "Unknown link 'okand' in the last page's text of certificate of type 'ts-diabetes'"
            + " version '4.2'",
        thrown.getMessage());
    verifyNoInteractions(cpsIntegration);
  }

  @Test
  void shallFailBeforePrintingWhenTheLastPageTextLinksToALinkWithoutText() throws Exception {
    final var request = request(false);
    givenCertificate(request, Map.of(LAST_PAGE_TEXT_KEY, "Läs mer på <LINK:utantext>."));
    when(dynamicLinkService.get("utantext"))
        .thenReturn(new DynamicLink("utantext", "https://example.se", null, null, "_blank"));

    final var thrown = assertThrows(PrintException.class, () -> print.print(request));

    assertEquals(
        "Unknown link 'utantext' in the last page's text of certificate of type 'ts-diabetes'"
            + " version '4.2'",
        thrown.getMessage());
    verifyNoInteractions(cpsIntegration);
  }

  @ParameterizedTest
  @MethodSource("activationCases")
  void shallBeActiveFromActiveFromInclusive(LocalDateTime now, boolean expected) {
    assertEquals(expected, print.active(now));
  }

  static Stream<Arguments> activationCases() {
    return Stream.of(
        Arguments.of(ACTIVE_FROM.minusSeconds(1), false),
        Arguments.of(ACTIVE_FROM, true),
        Arguments.of(ACTIVE_FROM.plusSeconds(1), true));
  }

  @Test
  void shallPassOnThePrintServicesException() throws Exception {
    final var request = request(false);
    givenCertificate(request, TEXTS);
    final var failure = new PrintException("CPS is down", null);
    when(cpsIntegration.printGeneral(any())).thenThrow(failure);

    final var thrown = assertThrows(PrintException.class, () -> print.print(request));

    assertSame(failure, thrown);
  }

  private void givenCertificate(PrintRequest request, Map<String, String> texts)
      throws ModuleNotFoundException, ModuleException, IOException {
    givenCertificate(request, texts, certificate());
  }

  private void givenCertificate(
      PrintRequest request, Map<String, String> texts, Certificate certificate)
      throws ModuleNotFoundException, ModuleException, IOException {
    givenCertificateRead(request, certificate);
    when(moduleApi.getTextProvider(TYPE, VERSION)).thenReturn(textProvider);
    when(textProvider.getOrNull(anyString()))
        .thenAnswer(invocation -> texts.get(invocation.<String>getArgument(0)));
  }

  private void givenCertificateRead(PrintRequest request, Certificate certificate)
      throws ModuleNotFoundException, ModuleException, IOException {
    when(moduleRegistry.getModuleApi(TYPE, VERSION)).thenReturn(moduleApi);
    when(moduleApi.getCertificateFromJson(eq(JSON_MODEL), eq(typeAheadProvider), any()))
        .thenReturn(certificate);
    final var grundData = new GrundData();
    grundData.setSigneringsdatum(SIGNING_DATE);
    grundData.setSkapadAv(issuer());
    when(utlatande.getGrundData()).thenReturn(grundData);
    when(reader.read(request, Utlatande.class)).thenReturn(utlatande);
  }

  private static HoSPersonal issuer() {
    final var befattning = new PaTitle();
    befattning.setKod("201010");
    befattning.setKlartext("Överläkare");
    final var issuer = new HoSPersonal();
    issuer.getBefattningsKoder().add(befattning);
    issuer.getSpecialiteter().add("Allmänmedicin");
    return issuer;
  }

  private static PrintRequest request(boolean employerCopy) {
    return request(employerCopy, List.of());
  }

  private static PrintRequest request(boolean employerCopy, List<String> optionalFields) {
    return new PrintRequest(
        TYPE,
        VERSION,
        JSON_MODEL,
        List.of(),
        ApplicationOrigin.WEBCERT,
        UtkastStatus.SIGNED,
        employerCopy,
        optionalFields);
  }

  /** A print defined as AG1-14's: its print texts and its employer copy's two fields. */
  private CommonCertificateGeneralPrint employerCopyPrint() {
    return new CommonCertificateGeneralPrint(
        new CommonCertificateGeneralPrint.Definition(
            TYPE,
            VERSION,
            Tstrk1031Recipient.TRANSPORTSTYRELSEN,
            new LastPageText.Key(LAST_PAGE_TEXT_KEY),
            ACTIVE_FROM,
            EMPLOYER_COPY_TEXTS,
            new CommonCertificateGeneralPrint.EmployerCopy(
                Map.of(
                    DIAGNOSES_FIELD,
                    DIAGNOSES_ID,
                    WISHES_TO_SHARE_DIAGNOSIS_FIELD,
                    WISHES_TO_SHARE_DIAGNOSIS_ID),
                REPLACEMENT_TEXT)),
        moduleRegistry,
        typeAheadProvider,
        reader,
        cpsIntegration,
        dynamicLinkService);
  }

  /**
   * The categories {@link #employerCopyCertificate} prints as, with the value of {@code 3}, of
   * {@code 4} and of the third question.
   */
  private static List<PrintCategory> employerCopyCategories(
      Text wishesToShareDiagnosis, Text diagnoses, Text otherQuestion) {
    return List.of(
        new PrintCategory(
            CATEGORY_ID,
            "Kategorin",
            List.of(
                new PrintQuestion(
                    WISHES_TO_SHARE_DIAGNOSIS_ID,
                    null,
                    "Önskar patienten förmedla diagnos?",
                    wishesToShareDiagnosis,
                    List.of()),
                new PrintQuestion(DIAGNOSES_ID, null, "Diagnoser", diagnoses, List.of()),
                new PrintQuestion(
                    OTHER_QUESTION_ID, null, "Övrig fråga", otherQuestion, List.of()))));
  }

  /**
   * A certificate shaped as AG1-14's diagnosis questions: {@code 3} answered as given, {@code 4}
   * answered, and a third question answered Ja.
   */
  private static Certificate employerCopyCertificate(boolean wishesToShareDiagnosis) {
    final var data = new LinkedHashMap<String, CertificateDataElement>();
    data.put(CATEGORY_ID, category());
    data.put(
        WISHES_TO_SHARE_DIAGNOSIS_ID,
        radioBoolean(
            WISHES_TO_SHARE_DIAGNOSIS_ID,
            1,
            "Önskar patienten förmedla diagnos?",
            wishesToShareDiagnosis));
    data.put(
        DIAGNOSES_ID,
        CertificateDataElement.builder()
            .id(DIAGNOSES_ID)
            .parent(CATEGORY_ID)
            .index(2)
            .config(CertificateDataConfigTextArea.builder().text("Diagnoser").build())
            .value(CertificateDataValueText.builder().text("Diagnosen").build())
            .build());
    data.put(OTHER_QUESTION_ID, radioBoolean(OTHER_QUESTION_ID, 3, "Övrig fråga", true));
    return withMetadata(data);
  }

  private static Certificate certificate() {
    final var data = new LinkedHashMap<String, CertificateDataElement>();
    data.put(CATEGORY_ID, category());
    data.put(QUESTION_ID, radioBoolean(QUESTION_ID, 1, "Frågan", true));
    return withMetadata(data);
  }

  private static CertificateDataElement category() {
    return CertificateDataElement.builder()
        .id(CATEGORY_ID)
        .index(0)
        .config(CertificateDataConfigCategory.builder().text("Kategorin").build())
        .build();
  }

  private static CertificateDataElement radioBoolean(
      String id, int index, String text, boolean selected) {
    return CertificateDataElement.builder()
        .id(id)
        .parent(CATEGORY_ID)
        .index(index)
        .config(
            CertificateDataConfigRadioBoolean.builder()
                .text(text)
                .selectedText("Ja")
                .unselectedText("Nej")
                .build())
        .value(CertificateDataValueBoolean.builder().selected(selected).build())
        .build();
  }

  private static Certificate withMetadata(Map<String, CertificateDataElement> data) {
    final var certificate = new Certificate();
    certificate.setData(data);
    certificate.setMetadata(
        CertificateMetadata.builder()
            .id("certificate-id")
            .type(TYPE)
            .typeName("TSTRK1031")
            .typeVersion(VERSION)
            .name("Transportstyrelsens läkarintyg diabetes")
            .description("Den detaljerade beskrivningen")
            .unit(
                Unit.builder()
                    .unitName("Vårdenheten")
                    .address("Vårdgatan 1")
                    .zipCode("12345")
                    .city("Ort")
                    .phoneNumber("010-123 45 67")
                    .build())
            .issuedBy(
                Staff.builder().personId("TSTNMT2321000156-1079").fullName("Ajla Doktor").build())
            .patient(
                Patient.builder()
                    .personId(PersonId.builder().type("PERSON_NUMMER").id("19121212-1212").build())
                    .build())
            .build());
    return certificate;
  }
}
