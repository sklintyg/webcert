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
package se.inera.intyg.webcert.application.print.cps.fk7802.v1_1;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.PERSON_NR_PAGE_3;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import se.inera.intyg.common.fkparent.model.internal.Diagnos;
import se.inera.intyg.common.fkparent.model.internal.Underlag;
import se.inera.intyg.common.fkparent.model.internal.Underlag.UnderlagsTyp;
import se.inera.intyg.common.luae_fs.v1.model.internal.LuaefsUtlatandeV1;
import se.inera.intyg.common.support.model.CertificateState;
import se.inera.intyg.common.support.model.InternalDate;
import se.inera.intyg.common.support.model.Status;
import se.inera.intyg.common.support.model.UtkastStatus;
import se.inera.intyg.common.support.model.common.internal.GrundData;
import se.inera.intyg.common.support.model.common.internal.HoSPersonal;
import se.inera.intyg.common.support.model.common.internal.Patient;
import se.inera.intyg.common.support.model.common.internal.Utlatande;
import se.inera.intyg.common.support.model.common.internal.Vardenhet;
import se.inera.intyg.common.support.modules.registry.IntygModuleRegistry;
import se.inera.intyg.common.support.modules.support.ApplicationOrigin;
import se.inera.intyg.common.support.modules.support.api.ModuleApi;
import se.inera.intyg.common.support.modules.support.api.exception.ModuleException;
import se.inera.intyg.schemas.contract.Personnummer;
import se.inera.intyg.webcert.application.print.api.PrintException;
import se.inera.intyg.webcert.application.print.api.PrintRequest;
import se.inera.intyg.webcert.application.print.api.PrintResult;
import se.inera.intyg.webcert.application.print.cps.CertificateModelReader;
import se.inera.intyg.webcert.application.print.cps.port.CpsIntegration;
import se.inera.intyg.webcert.application.print.cps.port.CpsPrintRequest;
import se.inera.intyg.webcert.application.print.cps.port.PdfField;
import se.inera.intyg.webcert.application.print.cps.port.PdfText;
import se.inera.intyg.webcert.application.print.cps.port.PdfWatermark;
import se.inera.intyg.webcert.application.print.cps.port.TextAppearance;
import se.inera.intyg.webcert.application.print.cps.port.TextStyle;

@ExtendWith(MockitoExtension.class)
class Fk7802CpsPrintTest {

  private static final LocalDateTime ACTIVE_FROM = LocalDateTime.of(2026, Month.OCTOBER, 15, 0, 0);
  private static final String JSON_MODEL = "{\"id\":\"certificate-id\"}";
  private static final String NAME = "Tolvan Tolvansson";
  private static final String PERSONNUMMER = "191212121212";
  private static final byte[] PDF_DATA = {1, 2, 3};
  private static final String WITH_ADDRESS_TEMPLATE =
      "/print/templates/fk7802/v1_1/fk7802_v1.1.pdf";
  private static final String NO_ADDRESS_TEMPLATE =
      "/print/templates/fk7802/v1_1/fk7802_v1.1_no_address.pdf";
  private static final String PERSON_NR_PAGE_1 = "form1[0].#subform[0].flt_txtPersonNr[0]";
  private static final String SIGNING_DATE = "form1[0].Sida2[0].flt_datumUnderskrift[0]";
  private static final String SIGNER_NAME = "form1[0].Sida2[0].flt_txtNamnfortydligande[0]";
  private static final String JOB_TITLES = "form1[0].Sida2[0].flt_txtBefattning[0]";
  private static final String SPECIALITIES =
      "form1[0].Sida2[0].flt_txtEventuellSpecialistkompetens[0]";
  private static final String HSA_ID = "form1[0].Sida2[0].flt_txtLakarensHSA-id[0]";
  private static final String WORKPLACE_CODE = "form1[0].Sida2[0].flt_txtArbetsplatskod[0]";
  private static final String CARE_UNIT =
      "form1[0].Sida2[0].flt_txtVardenhetensNamnAdressTelefon[0]";
  private static final String SECTION_1 = "form1[0].#subform[0].";
  private static final String EXAMINATION = SECTION_1 + "ksr_Patient[0]";
  private static final String EXAMINATION_DATE = SECTION_1 + "flt_datumPatient[0]";
  private static final String RECORDS = SECTION_1 + "ksr_Journaluppgifter[0]";
  private static final String RECORDS_DATE = SECTION_1 + "flt_datumJournaluppgifter[0]";
  private static final String RELATIVE = SECTION_1 + "ksr_AnhorigAnnansBeskrivning[0]";
  private static final String RELATIVE_DATE = SECTION_1 + "flt_datumAnhorig[0]";
  private static final String OTHER = SECTION_1 + "ksr_Annat[0]";
  private static final String OTHER_DATE = SECTION_1 + "flt_datumAnnat[0]";
  private static final String OTHER_DESCRIPTION = SECTION_1 + "flt_txtAnnatAngeVad[0]";
  private static final String ACQUAINTED_SINCE = SECTION_1 + "flt_datKantPatienten[0]";
  private static final String UNDERLAG_FINNS =
      SECTION_1 + "radio2_1_Modul1a[0].RadioButtonList_Modul2[0]";
  private static final String ROW_1_TYPE = SECTION_1 + "lbx_listVardeUnderlagUtredning[0]";
  private static final String ROW_1_DATE = SECTION_1 + "flt_datUnderlag[0]";
  private static final String ROW_1_SOURCE = SECTION_1 + "flt_txtVilkenVardgivare[0]";
  private static final String ROW_2_TYPE = SECTION_1 + "lbx_listVardeUnderlagUtredning2[0]";
  private static final String ROW_2_DATE = SECTION_1 + "flt_datUtredning[0]";
  private static final String ROW_2_SOURCE = SECTION_1 + "flt_txtVilkenVardgivare2[0]";
  private static final String ROW_3_TYPE = SECTION_1 + "lbx_listVardeUnderlagUtredning3[0]";
  private static final String ROW_3_DATE = SECTION_1 + "flt_datUtredning1[0]";
  private static final String ROW_3_SOURCE = SECTION_1 + "flt_txtVilkenVardgivare3[0]";
  private static final String SIDA_2 = "form1[0].Sida2[0].";
  private static final String DIAGNOSIS_1 = SIDA_2 + "flt_txtDiagnoser[0]";
  private static final String DIAGNOSIS_2 = SIDA_2 + "flt_txtDiagnoser2[0]";
  private static final String DIAGNOSIS_3 = SIDA_2 + "flt_txtDiagnoser3[0]";
  private static final String DEBUT = SIDA_2 + "flt_txtFunktionsnedsattningDebuterat[0]";
  private static final String PAVERKAN = SIDA_2 + "flt_txtFunktionsnedsattningPaverkat[0]";
  private static final String OVRIGT = SIDA_2 + "flt_txtOvrigaUpplysningar[0]";
  private static final String KONTAKT = SIDA_2 + "ksr_ForsakringskassanKontaktar[0]";
  private static final String ANLEDNING = SIDA_2 + "flt_txtkontakt[0]";
  private static final String CONTINUATION = "form1[0].#subform[7].flt_txtFortsättningsblad_2[0]";
  private static final String MOTIVERING_PREFIX =
      "Motivering till varför det medicinska underlaget inte baseras på en undersökning av"
          + " patienten: ";
  private static final String CARE_UNIT_TEXT =
      "Vårdenhet A\nStorgatan 1, 12345 Staden\nTelefon: 031-123456";

  @Mock private IntygModuleRegistry moduleRegistry;
  @Mock private ModuleApi moduleApi;
  @Mock private CpsIntegration cpsIntegration;

  private Fk7802CpsPrint print;

  @BeforeEach
  void setUp() {
    print =
        new Fk7802CpsPrint(
            new CertificateModelReader(moduleRegistry), new Fk7802FieldGenerator(), cpsIntegration);
    ReflectionTestUtils.setField(print, "activeFrom", ACTIVE_FROM);
  }

  private static PrintRequest request() {
    return request(UtkastStatus.SIGNED);
  }

  private static PrintRequest request(UtkastStatus utkastStatus) {
    return request(utkastStatus, List.of(), ApplicationOrigin.WEBCERT);
  }

  private static PrintRequest request(
      UtkastStatus utkastStatus, List<Status> statuses, ApplicationOrigin origin) {
    return new PrintRequest(
        "luae_fs", "1.1", JSON_MODEL, statuses, origin, utkastStatus, false, List.of());
  }

  private static List<Status> sentTo(String target) {
    return List.of(
        new Status(
            CertificateState.SENT, target, LocalDateTime.of(2026, Month.SEPTEMBER, 2, 9, 0)));
  }

  private static List<Status> revoked() {
    return List.of(
        new Status(
            CertificateState.SENT, "FKASSA", LocalDateTime.of(2026, Month.SEPTEMBER, 2, 9, 0)),
        new Status(
            CertificateState.CANCELLED,
            "HSVARD",
            LocalDateTime.of(2026, Month.SEPTEMBER, 2, 10, 0)));
  }

  private static HoSPersonal signer() {
    final Vardenhet vardenhet = new Vardenhet();
    vardenhet.setEnhetsnamn("Vårdenhet A");
    vardenhet.setPostadress("Storgatan 1");
    vardenhet.setPostnummer("12345");
    vardenhet.setPostort("Staden");
    vardenhet.setTelefonnummer("031-123456");
    vardenhet.setArbetsplatsKod("1234567890");
    final HoSPersonal signer = new HoSPersonal();
    signer.setFullstandigtNamn("Ajla Doktor");
    signer.setPersonId("TSTNMT2321000156-1079");
    signer.getBefattningar().addAll(List.of("203090", "204010"));
    signer.getSpecialiteter().addAll(List.of("Allmänmedicin", "Barnmedicin"));
    signer.setVardenhet(vardenhet);
    return signer;
  }

  private void givenCertificateForPatient() throws Exception {
    givenCertificate(signer(), LocalDateTime.of(2026, Month.SEPTEMBER, 1, 14, 30));
  }

  private void givenCertificate(HoSPersonal signer, LocalDateTime signingDate) throws Exception {
    givenCertificate(certificate(signer, signingDate).build());
  }

  private static LuaefsUtlatandeV1.Builder certificate(
      HoSPersonal signer, LocalDateTime signingDate) {
    final Patient patient = new Patient();
    patient.setFullstandigtNamn(NAME);
    patient.setPersonId(Personnummer.createPersonnummer(PERSONNUMMER).orElseThrow());
    final GrundData grundData = new GrundData();
    grundData.setPatient(patient);
    grundData.setSkapadAv(signer);
    grundData.setSigneringsdatum(signingDate);
    return LuaefsUtlatandeV1.builder()
        .setId("certificate-id")
        .setTextVersion("1.1")
        .setGrundData(grundData)
        .setUndersokningAvPatienten(new InternalDate("2026-08-01"))
        .setJournaluppgifter(new InternalDate("2026-08-02"))
        .setAnhorigsBeskrivningAvPatienten(new InternalDate("2026-08-03"))
        .setAnnatGrundForMU(new InternalDate("2026-08-04"))
        .setAnnatGrundForMUBeskrivning("Skolans utredning")
        .setKannedomOmPatient(new InternalDate("2020-01-15"))
        .setUnderlagFinns(true)
        .setUnderlag(
            List.of(
                Underlag.create(
                    UnderlagsTyp.NEUROPSYKIATRISKT_UTLATANDE,
                    new InternalDate("2026-07-01"),
                    "BUP Staden"),
                Underlag.create(
                    UnderlagsTyp.UNDERLAG_FRAN_HABILITERINGEN,
                    new InternalDate("2026-07-02"),
                    "Habiliteringen Staden")))
        .setDiagnoser(
            List.of(
                Diagnos.create("F321", "ICD_10_SE", "Depression", "Medelsvår depressiv episod"),
                Diagnos.create("F90", "ICD_10_SE", "ADHD", "Hyperaktivitetsstörningar")))
        .setFunktionsnedsattningDebut("Debuterade i lågstadiet")
        .setFunktionsnedsattningPaverkan("Klarar inte helklass")
        .setOvrigt("Övrig upplysning")
        .setMotiveringTillInteBaseratPaUndersokning("Känd sedan tidigare")
        .setKontaktMedFk(true)
        .setAnledningTillKontakt("Vill diskutera");
  }

  private static String codeBox(int box) {
    return SIDA_2 + "flt_txtDiaKod" + box + "[0]";
  }

  private static List<String> codeBoxes(CpsPrintRequest sent, int first) {
    return List.of(
        valueOf(sent, codeBox(first)),
        valueOf(sent, codeBox(first + 1)),
        valueOf(sent, codeBox(first + 2)),
        valueOf(sent, codeBox(first + 3)),
        valueOf(sent, codeBox(first + 4)));
  }

  private void givenCertificate(Utlatande utlatande) throws Exception {
    when(moduleRegistry.getModuleApi("luae_fs", "1.1")).thenReturn(moduleApi);
    when(moduleApi.getUtlatandeFromJson(JSON_MODEL)).thenReturn(utlatande);
  }

  private CpsPrintRequest printAndCaptureRequest() throws Exception {
    givenCertificateForPatient();
    return captureRequest(request());
  }

  private CpsPrintRequest captureRequest(PrintRequest request) {
    final ArgumentCaptor<CpsPrintRequest> captor = ArgumentCaptor.forClass(CpsPrintRequest.class);
    when(cpsIntegration.print(captor.capture())).thenReturn(PDF_DATA);
    print.print(request);
    return captor.getValue();
  }

  private static String valueOf(CpsPrintRequest sent, String fieldId) {
    return sent.fields().get(fieldId).value();
  }

  @Test
  void shouldHandleLuaeFsVersion11() {
    assertEquals(List.of("luae_fs", "1.1"), List.of(print.certificateType(), print.version()));
  }

  @Test
  void shouldBeInactiveBeforeActiveFrom() {
    assertFalse(print.active(LocalDateTime.of(2026, Month.OCTOBER, 14, 23, 59, 59)));
  }

  @Test
  void shouldBeActiveAtActiveFrom() {
    assertTrue(print.active(LocalDateTime.of(2026, Month.OCTOBER, 15, 0, 0)));
  }

  @Test
  void shouldBeActiveAfterActiveFrom() {
    assertTrue(print.active(LocalDateTime.of(2026, Month.NOVEMBER, 1, 12, 0)));
  }

  @Test
  void shouldSendTheFk7802TemplateBase64Encoded() throws Exception {
    final byte[] template;
    try (InputStream in =
        getClass().getResourceAsStream("/print/templates/fk7802/v1_1/fk7802_v1.1.pdf")) {
      if (in == null) {
        throw new IOException("template missing from classpath");
      }
      template = in.readAllBytes();
    }

    final CpsPrintRequest sent = printAndCaptureRequest();

    assertArrayEquals(template, Base64.getDecoder().decode(sent.template()));
  }

  @Test
  void shouldSendTheNoAddressTemplateBase64EncodedWhenSentToFk() throws Exception {
    final byte[] template;
    try (InputStream in =
        getClass().getResourceAsStream("/print/templates/fk7802/v1_1/fk7802_v1.1_no_address.pdf")) {
      if (in == null) {
        throw new IOException("no-address template missing from classpath");
      }
      template = in.readAllBytes();
    }
    givenCertificateForPatient();

    final CpsPrintRequest sent =
        captureRequest(request(UtkastStatus.SIGNED, sentTo("FKASSA"), ApplicationOrigin.WEBCERT));

    assertArrayEquals(template, Base64.getDecoder().decode(sent.template()));
  }

  @Test
  void shouldChooseTheNoAddressTemplateWhenSentToFk() {
    assertEquals(
        NO_ADDRESS_TEMPLATE,
        Fk7802CpsPrint.templatePath(
            request(UtkastStatus.SIGNED, sentTo("FKASSA"), ApplicationOrigin.WEBCERT)));
  }

  @Test
  void shouldChooseTheWithAddressTemplateForMinaIntygWhenNotSent() {
    assertEquals(
        WITH_ADDRESS_TEMPLATE,
        Fk7802CpsPrint.templatePath(
            request(UtkastStatus.SIGNED, List.of(), ApplicationOrigin.MINA_INTYG)));
  }

  @Test
  void shouldChooseTheWithAddressTemplateWhenNotSent() {
    assertEquals(
        WITH_ADDRESS_TEMPLATE,
        Fk7802CpsPrint.templatePath(
            request(UtkastStatus.SIGNED, List.of(), ApplicationOrigin.WEBCERT)));
  }

  @Test
  void shouldChooseTheWithAddressTemplateWhenSentToAnotherRecipient() {
    assertEquals(
        WITH_ADDRESS_TEMPLATE,
        Fk7802CpsPrint.templatePath(
            request(UtkastStatus.SIGNED, sentTo("TRANSP"), ApplicationOrigin.WEBCERT)));
  }

  @Test
  void shouldFillThePersonnummerSectionsOneTwoAndSignatureFieldsInFormOrder() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    final Map<String, String> values =
        sent.fields().entrySet().stream()
            .collect(
                Collectors.toMap(
                    Map.Entry::getKey,
                    e -> e.getValue().value(),
                    (a, b) -> a,
                    java.util.LinkedHashMap::new));
    assertEquals(
        List.of(
            Map.entry(PERSON_NR_PAGE_1, PERSONNUMMER),
            Map.entry("form1[0].Sida2[0].flt_txtPersonNr[0]", PERSONNUMMER),
            Map.entry("form1[0].#subform[6].flt_txtPersonNr[1]", PERSONNUMMER),
            Map.entry("form1[0].#subform[7].flt_txtPersonNr[2]", PERSONNUMMER),
            Map.entry(EXAMINATION, "1"),
            Map.entry(EXAMINATION_DATE, "2026-08-01"),
            Map.entry(RECORDS, "1"),
            Map.entry(RECORDS_DATE, "2026-08-02"),
            Map.entry(RELATIVE, "1"),
            Map.entry(RELATIVE_DATE, "2026-08-03"),
            Map.entry(OTHER, "1"),
            Map.entry(OTHER_DATE, "2026-08-04"),
            Map.entry(OTHER_DESCRIPTION, "Skolans utredning"),
            Map.entry(ACQUAINTED_SINCE, "2020-01-15"),
            Map.entry(UNDERLAG_FINNS, "1"),
            Map.entry(ROW_1_TYPE, "Neuropsykiatriskt utlåtande"),
            Map.entry(ROW_1_DATE, "2026-07-01"),
            Map.entry(ROW_1_SOURCE, "BUP Staden"),
            Map.entry(ROW_2_TYPE, "Underlag från habiliteringen"),
            Map.entry(ROW_2_DATE, "2026-07-02"),
            Map.entry(ROW_2_SOURCE, "Habiliteringen Staden"),
            Map.entry(ROW_3_TYPE, ""),
            Map.entry(ROW_3_DATE, ""),
            Map.entry(ROW_3_SOURCE, ""),
            Map.entry(DIAGNOSIS_1, "Depression"),
            Map.entry(codeBox(1), "F"),
            Map.entry(codeBox(2), "3"),
            Map.entry(codeBox(3), "2"),
            Map.entry(codeBox(4), "1"),
            Map.entry(codeBox(5), ""),
            Map.entry(DIAGNOSIS_2, "ADHD"),
            Map.entry(codeBox(6), "F"),
            Map.entry(codeBox(7), "9"),
            Map.entry(codeBox(8), "0"),
            Map.entry(codeBox(9), ""),
            Map.entry(codeBox(10), ""),
            Map.entry(DIAGNOSIS_3, ""),
            Map.entry(codeBox(11), ""),
            Map.entry(codeBox(12), ""),
            Map.entry(codeBox(13), ""),
            Map.entry(codeBox(14), ""),
            Map.entry(codeBox(15), ""),
            Map.entry(DEBUT, "Debuterade i lågstadiet"),
            Map.entry(PAVERKAN, "Klarar inte helklass"),
            Map.entry(OVRIGT, "Övrig upplysning\n\n" + MOTIVERING_PREFIX + "Känd sedan tidigare"),
            Map.entry(KONTAKT, "1"),
            Map.entry(ANLEDNING, "Vill diskutera"),
            Map.entry(SIGNING_DATE, "2026-09-01"),
            Map.entry(SIGNER_NAME, "Ajla Doktor"),
            Map.entry(JOB_TITLES, "203090, 204010"),
            Map.entry(SPECIALITIES, "Allmänmedicin, Barnmedicin"),
            Map.entry(HSA_ID, "TSTNMT2321000156-1079"),
            Map.entry(WORKPLACE_CODE, "1234567890"),
            Map.entry(CARE_UNIT, CARE_UNIT_TEXT)),
        List.copyOf(values.entrySet()));
  }

  @Test
  void shouldSetThePersonIdMetadataOnPageOnesPersonnummerField() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(
        List.of(PERSON_NR_PAGE_3, PERSONNUMMER),
        List.of(sent.metadata().personId().fieldId(), sent.metadata().personId().value()));
  }

  @Test
  void shouldSetTheAccessibilityTitleCpsRequires() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(
        "Läkarutlåtande för aktivitetsersättning vid förlängd skolgång",
        sent.metadata().accessibilityMetadata().title());
  }

  @ParameterizedTest
  @EnumSource(
      value = UtkastStatus.class,
      names = {"DRAFT_INCOMPLETE", "DRAFT_COMPLETE"})
  void shouldWatermarkADraftUtkast(UtkastStatus draft) throws Exception {
    givenCertificateForPatient();

    final CpsPrintRequest sent = captureRequest(request(draft));

    assertEquals(new PdfWatermark("UTKAST"), sent.metadata().watermark());
  }

  @Test
  void shouldWatermarkALockedDraftLastUtkast() throws Exception {
    givenCertificateForPatient();

    final CpsPrintRequest sent = captureRequest(request(UtkastStatus.DRAFT_LOCKED));

    assertEquals(new PdfWatermark("LÅST UTKAST"), sent.metadata().watermark());
  }

  @Test
  void shouldWatermarkALockedRevokedDraftLastUtkast() throws Exception {
    givenCertificateForPatient();

    final CpsPrintRequest sent =
        captureRequest(request(UtkastStatus.DRAFT_LOCKED, revoked(), ApplicationOrigin.WEBCERT));

    assertEquals(new PdfWatermark("LÅST UTKAST"), sent.metadata().watermark());
  }

  @Test
  void shouldWatermarkARevokedCertificateMakuleratAndKeepItsSignedTexts() throws Exception {
    givenCertificateForPatient();

    final CpsPrintRequest sent =
        captureRequest(request(UtkastStatus.SIGNED, revoked(), ApplicationOrigin.WEBCERT));

    assertEquals(
        List.of(
            new PdfWatermark("MAKULERAT"),
            "Intygs-ID: certificate-id. Intyget är utskrivet från Webcert",
            1),
        List.of(
            sent.metadata().watermark(),
            sent.metadata().rightMarginText(),
            sent.metadata().customTexts().size()));
  }

  @Test
  void shouldSendNoWatermarkWhenStatusesAreNull() throws Exception {
    givenCertificateForPatient();

    final CpsPrintRequest sent =
        captureRequest(request(UtkastStatus.SIGNED, null, ApplicationOrigin.WEBCERT));

    assertNull(sent.metadata().watermark());
  }

  @Test
  void shouldSendNoWatermarkForASignedCertificate() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertNull(sent.metadata().watermark());
  }

  @ParameterizedTest
  @EnumSource(
      value = UtkastStatus.class,
      names = {"DRAFT_INCOMPLETE", "DRAFT_COMPLETE", "DRAFT_LOCKED"})
  void shouldSendNoMarginTextOrElectronicCopyForADraft(UtkastStatus draft) throws Exception {
    givenCertificateForPatient();

    final CpsPrintRequest sent = captureRequest(request(draft));

    assertEquals(
        Arrays.asList(null, List.of()),
        Arrays.asList(sent.metadata().rightMarginText(), sent.metadata().customTexts()));
  }

  @Test
  void shouldWriteTheIntygsIdAndWebcertInTheMarginForASignedCertificate() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(
        "Intygs-ID: certificate-id. Intyget är utskrivet från Webcert",
        sent.metadata().rightMarginText());
  }

  @Test
  void shouldWrite1177IntygInTheMarginForMinaIntyg() throws Exception {
    givenCertificateForPatient();

    final CpsPrintRequest sent =
        captureRequest(request(UtkastStatus.SIGNED, List.of(), ApplicationOrigin.MINA_INTYG));

    assertEquals(
        "Intygs-ID: certificate-id. Intyget är utskrivet från 1177 intyg",
        sent.metadata().rightMarginText());
  }

  @Test
  void shouldThrowAPrintExceptionForAnUnknownOrigin() throws Exception {
    givenCertificateForPatient();
    final PrintRequest unknownOrigin = request(UtkastStatus.SIGNED, List.of(), null);

    final PrintException thrown =
        assertThrows(PrintException.class, () -> print.print(unknownOrigin));

    assertTrue(thrown.getMessage().contains("origin"), thrown.getMessage());
  }

  @Test
  void shouldPutTheElectronicCopyTextInTheSignatureBoxForASignedCertificate() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(
        List.of(
            PdfText.builder()
                .value(
                    "Detta är en utskrift av ett elektroniskt intyg. Intyget har signerats"
                        + " elektroniskt av intygsutfärdaren.")
                .x(173)
                .y(244)
                .appearance(new TextAppearance(8, TextStyle.BOLD))
                .pageIndex(1)
                .build()),
        sent.metadata().customTexts());
  }

  @Test
  void shouldReturnTheCpsPdfWithTheLuaeFsFilename() throws Exception {
    givenCertificateForPatient();
    when(cpsIntegration.print(any())).thenReturn(PDF_DATA);

    final PrintResult result = print.print(request());

    assertArrayEquals(PDF_DATA, result.pdfData());
    assertTrue(
        result
            .filename()
            .matches("lakarutlatande_aktivitetsersattning_\\d{2}-\\d{2}-\\d{2}_\\d{4}\\.pdf"),
        result.filename());
  }

  @Test
  void shouldWrapAModuleExceptionInAPrintException() throws Exception {
    final ModuleException cause = new ModuleException("broken model");
    when(moduleRegistry.getModuleApi("luae_fs", "1.1")).thenReturn(moduleApi);
    when(moduleApi.getUtlatandeFromJson(JSON_MODEL)).thenThrow(cause);

    final PrintRequest request = request();

    final PrintException thrown = assertThrows(PrintException.class, () -> print.print(request));

    assertInstanceOf(ModuleException.class, thrown.getCause());
  }

  @Test
  void shouldKeepPdfFieldsFreeOfFormatting() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(
        List.of(PdfField.builder().value(PERSONNUMMER).build()),
        List.of(sent.fields().get(PERSON_NR_PAGE_1)));
  }

  @Test
  void shouldWriteTheCareUnitWithTheFormattedAddressAndPhone() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(CARE_UNIT_TEXT, valueOf(sent, CARE_UNIT));
  }

  @Test
  void shouldAskThePrintServiceNotToFitTheCareUnitText() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertTrue(sent.fields().get(CARE_UNIT).skipTextFitting());
  }

  @Test
  void shouldLeaveOutThePhoneLineWhenTheCareUnitHasNoPhoneNumber() throws Exception {
    final HoSPersonal signer = signer();
    signer.getVardenhet().setTelefonnummer(null);
    givenCertificate(signer, LocalDateTime.of(2026, Month.SEPTEMBER, 1, 14, 30));

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals("Vårdenhet A\nStorgatan 1, 12345 Staden", valueOf(sent, CARE_UNIT));
  }

  @Test
  void shouldBlankTheSignerButKeepTheCareUnitForADraft() throws Exception {
    givenCertificate(signer(), null);

    final CpsPrintRequest sent = captureRequest(request(UtkastStatus.DRAFT_COMPLETE));

    assertEquals(
        List.of("", "", "", "", "", "", CARE_UNIT_TEXT),
        List.of(
            valueOf(sent, SIGNING_DATE),
            valueOf(sent, SIGNER_NAME),
            valueOf(sent, JOB_TITLES),
            valueOf(sent, SPECIALITIES),
            valueOf(sent, HSA_ID),
            valueOf(sent, WORKPLACE_CODE),
            valueOf(sent, CARE_UNIT)));
  }

  @Test
  void shouldSendAnEmptySigningDateWhenTheCertificateIsUnsigned() throws Exception {
    givenCertificate(signer(), null);

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals("", valueOf(sent, SIGNING_DATE));
  }

  @Test
  void shouldLeaveAnUnsetBasisUncheckedAndUndated() throws Exception {
    givenCertificate(
        certificate(signer(), LocalDateTime.of(2026, Month.SEPTEMBER, 1, 14, 30))
            .setJournaluppgifter(null)
            .build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals(List.of("Off", ""), List.of(valueOf(sent, RECORDS), valueOf(sent, RECORDS_DATE)));
  }

  @Test
  void shouldSendAnEmptyOtherDescriptionWhenThereIsNone() throws Exception {
    givenCertificate(
        certificate(signer(), LocalDateTime.of(2026, Month.SEPTEMBER, 1, 14, 30))
            .setAnnatGrundForMU(null)
            .setAnnatGrundForMUBeskrivning(null)
            .build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals("", valueOf(sent, OTHER_DESCRIPTION));
  }

  @Test
  void shouldFillSectionOneForADraft() throws Exception {
    givenCertificate(signer(), null);

    final CpsPrintRequest sent = captureRequest(request(UtkastStatus.DRAFT_COMPLETE));

    assertEquals(
        List.of("1", "2026-08-01", "2020-01-15"),
        List.of(
            valueOf(sent, EXAMINATION),
            valueOf(sent, EXAMINATION_DATE),
            valueOf(sent, ACQUAINTED_SINCE)));
  }

  @Test
  void shouldWrapAModelOfAnotherTypeInAPrintException() throws Exception {
    final Utlatande utlatande = mock(Utlatande.class);
    givenCertificate(utlatande);

    final PrintRequest request = request();

    final PrintException thrown = assertThrows(PrintException.class, () -> print.print(request));

    assertInstanceOf(IllegalStateException.class, thrown.getCause());
  }

  @Test
  void shouldSendNejWhenThereIsNoUnderlag() throws Exception {
    givenCertificate(
        certificate(signer(), LocalDateTime.of(2026, Month.SEPTEMBER, 1, 14, 30))
            .setUnderlagFinns(false)
            .setUnderlag(List.of())
            .build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals("2", valueOf(sent, UNDERLAG_FINNS));
  }

  @Test
  void shouldTickNeitherBoxWhenUnderlagFinnsIsUnanswered() throws Exception {
    givenCertificate(
        certificate(signer(), LocalDateTime.of(2026, Month.SEPTEMBER, 1, 14, 30))
            .setUnderlagFinns(null)
            .build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals("Off", valueOf(sent, UNDERLAG_FINNS));
  }

  @Test
  void shouldSendEmptyFieldsForAMissingThirdRow() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(
        List.of("", "", ""),
        List.of(valueOf(sent, ROW_3_TYPE), valueOf(sent, ROW_3_DATE), valueOf(sent, ROW_3_SOURCE)));
  }

  @Test
  void shouldSendEmptyFieldsForARowWithNoTypeDateOrSource() throws Exception {
    givenCertificate(
        certificate(signer(), LocalDateTime.of(2026, Month.SEPTEMBER, 1, 14, 30))
            .setUnderlag(List.of(Underlag.create(null, null, null)))
            .build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals(
        List.of("", "", ""),
        List.of(valueOf(sent, ROW_1_TYPE), valueOf(sent, ROW_1_DATE), valueOf(sent, ROW_1_SOURCE)));
  }

  @Test
  void shouldPrintOnlyTheFirstThreeRows() throws Exception {
    givenCertificate(
        certificate(signer(), LocalDateTime.of(2026, Month.SEPTEMBER, 1, 14, 30))
            .setUnderlag(
                List.of(
                    Underlag.create(UnderlagsTyp.OVRIGT, new InternalDate("2026-06-01"), "A"),
                    Underlag.create(UnderlagsTyp.OVRIGT, new InternalDate("2026-06-02"), "B"),
                    Underlag.create(UnderlagsTyp.OVRIGT, new InternalDate("2026-06-03"), "C"),
                    Underlag.create(UnderlagsTyp.OVRIGT, new InternalDate("2026-06-04"), "D")))
            .build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals(
        List.of("A", "B", "C", 54L),
        List.of(
            valueOf(sent, ROW_1_SOURCE),
            valueOf(sent, ROW_2_SOURCE),
            valueOf(sent, ROW_3_SOURCE),
            (long) sent.fields().size()));
  }

  @Test
  void shouldLeaveTheBoxesPastAShortCodesEndEmpty() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(List.of("F", "9", "0", "", ""), codeBoxes(sent, 6));
  }

  @Test
  void shouldSendEmptyFieldsForAMissingThirdDiagnosis() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(
        List.of("", List.of("", "", "", "", "")),
        List.of(valueOf(sent, DIAGNOSIS_3), codeBoxes(sent, 11)));
  }

  @Test
  void shouldSendEmptyFieldsForADiagnosisWithNoCodeOrDescription() throws Exception {
    givenCertificate(
        certificate(signer(), LocalDateTime.of(2026, Month.SEPTEMBER, 1, 14, 30))
            .setDiagnoser(List.of(Diagnos.create(null, null, null, null)))
            .build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals(
        List.of("", List.of("", "", "", "", "")),
        List.of(valueOf(sent, DIAGNOSIS_1), codeBoxes(sent, 1)));
  }

  @Test
  void shouldPrintOnlyTheFirstThreeDiagnoses() throws Exception {
    givenCertificate(
        certificate(signer(), LocalDateTime.of(2026, Month.SEPTEMBER, 1, 14, 30))
            .setDiagnoser(
                List.of(
                    Diagnos.create("A01", "ICD_10_SE", "A", "a"),
                    Diagnos.create("B01", "ICD_10_SE", "B", "b"),
                    Diagnos.create("C01", "ICD_10_SE", "C", "c"),
                    Diagnos.create("D01", "ICD_10_SE", "D", "d")))
            .build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals(
        List.of("C", "C", 54L),
        List.of(
            valueOf(sent, DIAGNOSIS_3), valueOf(sent, codeBox(11)), (long) sent.fields().size()));
  }

  @Test
  void shouldFillAllFiveBoxesForAFiveCharacterCode() throws Exception {
    givenCertificate(
        certificate(signer(), LocalDateTime.of(2026, Month.SEPTEMBER, 1, 14, 30))
            .setDiagnoser(List.of(Diagnos.create("F3210", "ICD_10_SE", "Depression", "d")))
            .build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals(List.of("F", "3", "2", "1", "0"), codeBoxes(sent, 1));
  }

  @Test
  void shouldThrowAPrintExceptionForACodeLongerThanFiveCharacters() throws Exception {
    givenCertificate(
        certificate(signer(), LocalDateTime.of(2026, Month.SEPTEMBER, 1, 14, 30))
            .setDiagnoser(List.of(Diagnos.create("F32100", "ICD_10_SE", "Depression", "d")))
            .build());

    final PrintRequest request = request();

    final PrintException thrown = assertThrows(PrintException.class, () -> print.print(request));

    assertTrue(thrown.getMessage().contains("length 6"), thrown.getMessage());
  }

  private Map<String, PdfField> generate(LuaefsUtlatandeV1.Builder certificate) {
    return new Fk7802FieldGenerator().generate(certificate.build(), UtkastStatus.SIGNED);
  }

  private static LuaefsUtlatandeV1.Builder certificate() {
    return certificate(signer(), LocalDateTime.of(2026, Month.SEPTEMBER, 1, 14, 30));
  }

  @Test
  void shouldJoinOvrigtAndMotiveringWithABlankLine() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(
        "Övrig upplysning\n\n" + MOTIVERING_PREFIX + "Känd sedan tidigare", valueOf(sent, OVRIGT));
  }

  @Test
  void shouldSeparateOvrigtAndMotiveringOnlyAfterAnOvrigt() {
    assertEquals(
        List.of(MOTIVERING_PREFIX + "Känd sedan tidigare", "Övrig upplysning\n\n"),
        List.of(
            generate(certificate().setOvrigt(null)).get(OVRIGT).value(),
            generate(certificate().setMotiveringTillInteBaseratPaUndersokning(""))
                .get(OVRIGT)
                .value()));
  }

  @Test
  void shouldCheckKontaktMedFkOnlyWhenItIsTrue() {
    assertEquals(
        List.of("Off", "Off", "1"),
        List.of(
            generate(certificate().setKontaktMedFk(null)).get(KONTAKT).value(),
            generate(certificate().setKontaktMedFk(false)).get(KONTAKT).value(),
            generate(certificate().setKontaktMedFk(true)).get(KONTAKT).value()));
  }

  @Test
  void shouldSendEmptyFreeTextFieldsWhenThereIsNoText() {
    final Map<String, PdfField> fields =
        generate(
            certificate()
                .setFunktionsnedsattningDebut(null)
                .setFunktionsnedsattningPaverkan(null)
                .setOvrigt(null)
                .setMotiveringTillInteBaseratPaUndersokning(null)
                .setAnledningTillKontakt(null));

    assertEquals(
        List.of("", "", "", ""),
        List.of(
            fields.get(DEBUT).value(),
            fields.get(PAVERKAN).value(),
            fields.get(OVRIGT).value(),
            fields.get(ANLEDNING).value()));
  }

  @Test
  void shouldOverflowEveryFreeTextFieldToTheContinuationPageUnderItsQuestion() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(
        List.of(
            List.of(OTHER_DESCRIPTION, CONTINUATION, "Ange vad annat är:"),
            List.of(
                DEBUT,
                CONTINUATION,
                "Beskriv när och hur patientens funktionsnedsättning debuterat, utvecklats och"
                    + " visar sig för närvarande"),
            List.of(
                PAVERKAN,
                CONTINUATION,
                "Beskriv på vilket sätt funktionsnedsättningen påverkar eller har påverkat"
                    + " patientens förmåga att klara sin skolgång"),
            List.of(OVRIGT, CONTINUATION, "Övriga upplysningar"),
            List.of(ANLEDNING, CONTINUATION, "Ange gärna varför du vill ha kontakt")),
        List.of(OTHER_DESCRIPTION, DEBUT, PAVERKAN, OVRIGT, ANLEDNING).stream()
            .map(
                id -> {
                  final PdfField field = sent.fields().get(id);
                  return List.<Object>of(
                      id, field.overflow().overflowFieldId(), field.overflow().overflowLabel());
                })
            .toList());
  }

  @Test
  void shouldPaginateOverflowFromTheLastContinuationPageAndKeepThePersonId() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(
        List.of(3, PERSONNUMMER),
        List.of(sent.metadata().overflowPageIndex(), sent.metadata().personId().value()));
  }
}
