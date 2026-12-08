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
package se.inera.intyg.webcert.application.print.cps.fk7800.v1_3;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import se.inera.intyg.common.fkparent.model.internal.Diagnos;
import se.inera.intyg.common.fkparent.model.internal.Underlag;
import se.inera.intyg.common.fkparent.model.internal.Underlag.UnderlagsTyp;
import se.inera.intyg.common.luse.v1.model.internal.LuseUtlatandeV1;
import se.inera.intyg.common.support.model.CertificateState;
import se.inera.intyg.common.support.model.InternalDate;
import se.inera.intyg.common.support.model.Status;
import se.inera.intyg.common.support.model.UtkastStatus;
import se.inera.intyg.common.support.model.common.internal.GrundData;
import se.inera.intyg.common.support.model.common.internal.HoSPersonal;
import se.inera.intyg.common.support.model.common.internal.PaTitle;
import se.inera.intyg.common.support.model.common.internal.Patient;
import se.inera.intyg.common.support.model.common.internal.Tillaggsfraga;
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
import se.inera.intyg.webcert.application.print.cps.port.PdfFieldOverflow;
import se.inera.intyg.webcert.application.print.cps.port.PdfText;
import se.inera.intyg.webcert.application.print.cps.port.PdfWatermark;
import se.inera.intyg.webcert.application.print.cps.port.PersonIdField;
import se.inera.intyg.webcert.application.print.cps.port.TextAppearance;
import se.inera.intyg.webcert.application.print.cps.port.TextStyle;

@ExtendWith(MockitoExtension.class)
class Fk7800CpsPrintTest {

  private static final LocalDateTime ACTIVE_FROM = LocalDateTime.of(2026, Month.DECEMBER, 1, 0, 0);
  private static final String JSON_MODEL = "{\"id\":\"certificate-id\"}";
  private static final String PERSONNUMMER = "191212121212";
  private static final byte[] PDF_DATA = {1, 2, 3};
  private static final String WITH_ADDRESS_TEMPLATE =
      "/print/templates/fk7800/v1_3/fk7800_v1.3.pdf";
  private static final String NO_ADDRESS_TEMPLATE =
      "/print/templates/fk7800/v1_3/fk7800_v1.3_no_address.pdf";
  private static final String MARGIN_TEXT =
      "Intygs-ID: certificate-id. Intyget är utskrivet från Webcert";
  private static final PdfText ELECTRONIC_COPY =
      PdfText.builder()
          .value(
              "Detta är en utskrift av ett elektroniskt intyg. Intyget har signerats"
                  + " elektroniskt av intygsutfärdaren.")
          .x(173)
          .y(333)
          .appearance(new TextAppearance(8, TextStyle.BOLD))
          .pageIndex(3)
          .build();
  private static final LocalDateTime SIGNED_AT = LocalDateTime.of(2026, Month.SEPTEMBER, 1, 14, 30);
  private static final String SIGNING_DATE = "form1[0].Sida4[0].flt_datumUnderskrift[0]";
  private static final String SIGNER_NAME = "form1[0].Sida4[0].flt_txtNamnfortydligande[0]";
  private static final String JOB_TITLES = "form1[0].Sida4[0].flt_txtBefattning[0]";
  private static final String SPECIALITIES =
      "form1[0].Sida4[0].flt_txtEventuellSpecialistkompetens[0]";
  private static final String HSA_ID = "form1[0].Sida4[0].flt_txtLakarensHSA-ID[0]";
  private static final String WORKPLACE_CODE = "form1[0].Sida4[0].flt_txtArbetsplatskod[0]";
  private static final String CARE_UNIT =
      "form1[0].Sida4[0].flt_txtVardenhetensNamnAdressTelefon[0]";
  private static final String CARE_UNIT_TEXT =
      "Vårdenhet A\nStorgatan 1, 12345 Staden\nTelefon: 031-123456";
  private static final String EXAMINATION = "form1[0].#subform[0].ksr_UndersokningPatienten[0]";
  private static final String EXAMINATION_DATE =
      "form1[0].#subform[0].flt_datumUndersokningPatient[0]";
  private static final String RECORDS = "form1[0].#subform[0].ksr_Journaluppgifter[0]";
  private static final String RECORDS_DATE = "form1[0].#subform[0].flt_datumJournaluppgifter[0]";
  private static final String RELATIVE = "form1[0].#subform[0].ksr_Anhorig[0]";
  private static final String RELATIVE_DATE = "form1[0].#subform[0].flt_datumAnhorig[0]";
  private static final String OTHER = "form1[0].#subform[0].ksr_Annat[0]";
  private static final String OTHER_DATE = "form1[0].#subform[0].flt_datumAnnat[0]";
  private static final String OTHER_DESCRIPTION = "form1[0].#subform[0].flt_txtAnnatAngeVad[0]";
  private static final String ACQUAINTED_SINCE = "form1[0].#subform[0].flt_datumKantPatienten[0]";
  private static final String PERSON_NR_PAGE_6 = "form1[0].Sida6[0].flt_txtPersonNr[0]";
  private static final String CONTINUATION = "form1[0].Sida6[0].flt_txtFortsättningsblad[0]";
  // Section 2, the underlag, on page 1; the form spells its radio group Moudl and names the third
  // row's date flt_datumUnderlagUtredning2[1].
  private static final String UNDERLAG_FINNS =
      "form1[0].#subform[0].radio2_1_Modul1a[0].RadioButtonList_Moudl2_1[0]";
  private static final String ROW_1_TYPE = "form1[0].#subform[0].lbx_listVardeUtredningUnderlag[0]";
  private static final String ROW_1_DATE = "form1[0].#subform[0].flt_datumUnderlagUtredning[0]";
  private static final String ROW_1_SOURCE = "form1[0].#subform[0].flt_txtVilkenVardgivare[0]";
  private static final String ROW_2_TYPE =
      "form1[0].#subform[0].lbx_listVardeUnderlagUtredning2[0]";
  private static final String ROW_2_DATE = "form1[0].#subform[0].flt_datumUnderlagUtredning2[0]";
  private static final String ROW_2_SOURCE = "form1[0].#subform[0].flt_txtVilkenVardgivare2[0]";
  private static final String ROW_3_TYPE =
      "form1[0].#subform[0].lbx_listVardeUnderlagUtredning3[0]";
  private static final String ROW_3_DATE = "form1[0].#subform[0].flt_datumUnderlagUtredning2[1]";
  private static final String ROW_3_SOURCE = "form1[0].#subform[0].flt_txtVilkenVardgivare3[0]";
  // Section 3, the diagnoses, on page 2.
  private static final String DIAGNOSIS_1 = "form1[0].Sida2[0].flt_txtDiagnosArbetsformaga[0]";
  private static final String DIAGNOSIS_2 = "form1[0].Sida2[0].flt_txtDiagnosArbetsformaga2[0]";
  private static final String DIAGNOSIS_3 = "form1[0].Sida2[0].flt_txtDiagnosArbetsformaga3[0]";
  private static final String DIAGNOSIS_BASIS = "form1[0].Sida2[0].flt_txtDiagnoserStalla[0]";
  private static final String NEW_ASSESSMENT =
      "form1[0].Sida2[0].radio2_1_modul3[0].RadioButtonList_Modul3[0]";
  private static final String NEW_ASSESSMENT_DIAGNOSES =
      "form1[0].Sida2[0].flt_txtDiagnoserAvser[0]";
  // Sections 4-5 on page 2.
  private static final String MEDICAL_HISTORY = "form1[0].Sida2[0].flt_txtSjukdomsforlopp[0]";
  private static final String INTELLECTUAL_FUNCTION =
      "form1[0].Sida2[0].flt_txtIntellektuellFunktion[0]";
  private static final String COMMUNICATION = "form1[0].Sida2[0].flt_txtKommunikation[0]";
  private static final String CONCENTRATION = "form1[0].Sida2[0].flt_txtUppmärksamhet[0]";
  private static final String OTHER_MENTAL_FUNCTION = "form1[0].Sida2[0].flt_txtPsykiskFunktion[0]";
  // Sections 5-7 on page 3.
  private static final String SENSES = "form1[0].Sida3[0].flt_txtSynHorselTal[0]";
  private static final String BALANCE = "form1[0].Sida3[0].flt_txtBalans[0]";
  private static final String OTHER_PHYSICAL_FUNCTION =
      "form1[0].Sida3[0].flt_txtKroppsligFunktion[0]";
  private static final String ACTIVITY_LIMITATION = "form1[0].Sida3[0].flt_txtKonkretExempel[0]";
  private static final String COMPLETED_TREATMENT =
      "form1[0].Sida3[0].flt_txtMedicinskBehandling[0]";
  private static final String ONGOING_TREATMENT =
      "form1[0].Sida3[0].flt_txtPagandeMedicinskBehandling[0]";
  private static final String PLANNED_TREATMENT =
      "form1[0].Sida3[0].flt_txtPlaneradMedicinskBehandling[0]";
  private static final String SUBSTANCE_USE = "form1[0].Sida3[0].flt_txtSubstansintag[0]";
  // Sections 8-10 on page 4.
  private static final String WORK_PROSPECTS = "form1[0].Sida4[0].flt_txtPatientensMedicinska[0]";
  private static final String ABILITIES = "form1[0].Sida4[0].flt_txtPatientenKan[0]";
  private static final String OTHER_INFORMATION = "form1[0].Sida4[0].flt_txtOvrigaUpplysningar[0]";
  private static final String CONTACT = "form1[0].Sida4[0].ksr_ForsakringskassanKontakta[0]";
  private static final String CONTACT_REASON = "form1[0].Sida4[0].flt_txtKontakt[0]";
  private static final String MOTIVERING_PREFIX =
      "Motivering till varför utlåtandet inte baseras på undersökning av patienten:";
  // Every field the default certificate sends: 6 personnummer, section 1's 10, section 2's 10,
  // section 3's 21, sections 4-10's 18 and the signature's 7.
  private static final long FIELDS_SENT = 72;

  @Mock private IntygModuleRegistry moduleRegistry;
  @Mock private ModuleApi moduleApi;
  @Mock private CpsIntegration cpsIntegration;

  private Fk7800CpsPrint print;

  @BeforeEach
  void setUp() {
    print =
        new Fk7800CpsPrint(
            new CertificateModelReader(moduleRegistry), new Fk7800FieldGenerator(), cpsIntegration);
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
        "luse", "1.3", JSON_MODEL, statuses, origin, utkastStatus, false, List.of());
  }

  private static List<Status> sentTo(String target) {
    return List.of(
        new Status(CertificateState.SENT, target, LocalDateTime.of(2026, Month.DECEMBER, 2, 9, 0)));
  }

  private static List<Status> revoked() {
    return List.of(
        new Status(
            CertificateState.SENT, "FKASSA", LocalDateTime.of(2026, Month.DECEMBER, 2, 9, 0)),
        new Status(
            CertificateState.CANCELLED,
            "HSVARD",
            LocalDateTime.of(2026, Month.DECEMBER, 2, 10, 0)));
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
    // The codes differ from the descriptions, so only getBefattningarAsCode() yields the codes.
    signer.getBefattningsKoder().addAll(List.of(title("203090"), title("204010")));
    signer.getBefattningar().addAll(List.of("Befattning 203090", "Befattning 204010"));
    signer.getSpecialiteter().addAll(List.of("Allmänmedicin", "Barnmedicin"));
    signer.setVardenhet(vardenhet);
    return signer;
  }

  private static PaTitle title(String code) {
    final PaTitle title = new PaTitle();
    title.setKod(code);
    title.setKlartext("Befattning " + code);
    return title;
  }

  private static LuseUtlatandeV1 certificate() {
    return certificate(signer(), SIGNED_AT);
  }

  private static LuseUtlatandeV1 certificate(HoSPersonal signer, LocalDateTime signingDate) {
    return certificateBuilder(signer, signingDate).build();
  }

  private static LuseUtlatandeV1.Builder certificateBuilder(
      HoSPersonal signer, LocalDateTime signingDate) {
    final Patient patient = new Patient();
    patient.setPersonId(Personnummer.createPersonnummer(PERSONNUMMER).orElseThrow());
    final GrundData grundData = new GrundData();
    grundData.setPatient(patient);
    grundData.setSkapadAv(signer);
    grundData.setSigneringsdatum(signingDate);
    return LuseUtlatandeV1.builder()
        .setId("certificate-id")
        .setTextVersion("1.3")
        .setGrundData(grundData)
        .setUndersokningAvPatienten(new InternalDate("2026-08-01"))
        .setJournaluppgifter(new InternalDate("2026-08-02"))
        .setAnhorigsBeskrivningAvPatienten(new InternalDate("2026-08-03"))
        .setAnnatGrundForMU(new InternalDate("2026-08-04"))
        .setAnnatGrundForMUBeskrivning("Remiss från skolan")
        .setKannedomOmPatient(new InternalDate("2020-01-15"))
        .setUnderlagFinns(true)
        .setUnderlag(
            List.of(
                Underlag.create(
                    UnderlagsTyp.NEUROPSYKIATRISKT_UTLATANDE,
                    new InternalDate("2026-07-01"),
                    "BUP Staden"),
                Underlag.create(
                    UnderlagsTyp.UNDERLAG_FRANPSYKOLOG,
                    new InternalDate("2026-07-02"),
                    "Psykologmottagningen Staden")))
        .setDiagnoser(
            List.of(
                Diagnos.create("F500", "ICD_10_SE", "Anorexia nervosa", "Anorexia nervosa"),
                Diagnos.create("F32", "ICD_10_SE", "Depression", "Depressiv episod")))
        .setDiagnosgrund("Vid utredning på BUP Staden 2025")
        .setNyBedomningDiagnosgrund(true)
        .setDiagnosForNyBedomning("Anorexia nervosa ska omprövas")
        .setSjukdomsforlopp("Debut 2019, försämrad 2024")
        .setFunktionsnedsattningIntellektuell("Normalbegåvad")
        .setFunktionsnedsattningKommunikation("Undviker sociala sammanhang")
        .setFunktionsnedsattningKoncentration("Tappar fokus efter tio minuter")
        .setFunktionsnedsattningPsykisk("Uttalad ångest")
        .setFunktionsnedsattningSynHorselTal("Ljudkänslig")
        .setFunktionsnedsattningBalansKoordination("Ostadig gång")
        .setFunktionsnedsattningAnnan("Uttalad trötthet")
        .setAktivitetsbegransning("Klarar inte att handla själv")
        .setAvslutadBehandling("KBT 2023, utan effekt")
        .setPagaendeBehandling("Samtalsstöd varannan vecka")
        .setPlaneradBehandling("Nutritionsbehandling hösten 2026")
        .setSubstansintag("Sertralin 50 mg")
        .setMedicinskaForutsattningarForArbete("Kan förbättras på sikt")
        .setFormagaTrotsBegransning("Kan arbeta två timmar om dagen")
        .setMotiveringTillInteBaseratPaUndersokning("Patienten kunde inte komma")
        .setOvrigt("Inga fler upplysningar")
        .setKontaktMedFk(true)
        .setAnledningTillKontakt("Vill diskutera rehabilitering")
        .setTillaggsfragor(List.of(Tillaggsfraga.create("9001", "Svar på tilläggsfrågan")));
  }

  private void givenCertificate(Utlatande utlatande) throws Exception {
    when(moduleRegistry.getModuleApi("luse", "1.3")).thenReturn(moduleApi);
    when(moduleApi.getUtlatandeFromJson(JSON_MODEL)).thenReturn(utlatande);
  }

  private CpsPrintRequest printAndCaptureRequest() throws Exception {
    return printAndCaptureRequest(request());
  }

  private CpsPrintRequest printAndCaptureRequest(PrintRequest request) throws Exception {
    givenCertificate(certificate());
    return captureRequest(request);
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

  private static String codeBox(int box) {
    return "form1[0].Sida2[0].flt_txtDiaKod" + box + "[0]";
  }

  private static List<String> codeBoxes(CpsPrintRequest sent, int first) {
    return List.of(
        valueOf(sent, codeBox(first)),
        valueOf(sent, codeBox(first + 1)),
        valueOf(sent, codeBox(first + 2)),
        valueOf(sent, codeBox(first + 3)),
        valueOf(sent, codeBox(first + 4)));
  }

  private byte[] resource(String path) throws IOException {
    try (InputStream in = getClass().getResourceAsStream(path)) {
      if (in == null) {
        throw new IOException(path + " missing from classpath");
      }
      return in.readAllBytes();
    }
  }

  @Test
  void shouldHandleLuseVersion13() {
    assertEquals(List.of("luse", "1.3"), List.of(print.certificateType(), print.version()));
  }

  @Test
  void shouldBeInactiveBeforeActiveFrom() {
    assertFalse(print.active(LocalDateTime.of(2026, Month.NOVEMBER, 30, 23, 59, 59)));
  }

  @Test
  void shouldBeActiveAtActiveFrom() {
    assertTrue(print.active(LocalDateTime.of(2026, Month.DECEMBER, 1, 0, 0)));
  }

  @Test
  void shouldBeActiveAfterActiveFrom() {
    assertTrue(print.active(LocalDateTime.of(2026, Month.DECEMBER, 15, 12, 0)));
  }

  @Test
  void shouldSendTheFk7800TemplateBase64Encoded() throws Exception {
    final byte[] template = resource(WITH_ADDRESS_TEMPLATE);

    final CpsPrintRequest sent = printAndCaptureRequest();

    assertArrayEquals(template, Base64.getDecoder().decode(sent.template()));
  }

  @Test
  void shouldSendTheNoAddressTemplateBase64EncodedWhenSentToFk() throws Exception {
    final byte[] template = resource(NO_ADDRESS_TEMPLATE);

    final CpsPrintRequest sent =
        printAndCaptureRequest(
            request(UtkastStatus.SIGNED, sentTo("FKASSA"), ApplicationOrigin.WEBCERT));

    assertArrayEquals(template, Base64.getDecoder().decode(sent.template()));
  }

  @Test
  void shouldChooseTheNoAddressTemplateWhenSentToFk() {
    assertEquals(
        NO_ADDRESS_TEMPLATE,
        Fk7800CpsPrint.templatePath(
            request(UtkastStatus.SIGNED, sentTo("FKASSA"), ApplicationOrigin.WEBCERT)));
  }

  @Test
  void shouldChooseTheNoAddressTemplateForMinaIntygWhenNotSent() {
    assertEquals(
        NO_ADDRESS_TEMPLATE,
        Fk7800CpsPrint.templatePath(
            request(UtkastStatus.SIGNED, List.of(), ApplicationOrigin.MINA_INTYG)));
  }

  @Test
  void shouldChooseTheWithAddressTemplateForWebcertWhenNotSent() {
    assertEquals(
        WITH_ADDRESS_TEMPLATE,
        Fk7800CpsPrint.templatePath(
            request(UtkastStatus.SIGNED, List.of(), ApplicationOrigin.WEBCERT)));
  }

  @Test
  void shouldChooseTheWithAddressTemplateWhenSentToAnotherRecipient() {
    assertEquals(
        WITH_ADDRESS_TEMPLATE,
        Fk7800CpsPrint.templatePath(
            request(UtkastStatus.SIGNED, sentTo("TRANSP"), ApplicationOrigin.WEBCERT)));
  }

  @Test
  void shouldFillEveryFieldInFormOrder() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(
        List.of(
            Map.entry("form1[0].#subform[0].flt_txtPersonNr[0]", PERSONNUMMER),
            Map.entry("form1[0].Sida2[0].flt_txtPersonNr[0]", PERSONNUMMER),
            Map.entry("form1[0].Sida3[0].flt_txtPersonNr[0]", PERSONNUMMER),
            Map.entry("form1[0].Sida4[0].flt_txtPersonNr[0]", PERSONNUMMER),
            Map.entry("form1[0].Sida5[0].flt_txtPersonNr[0]", PERSONNUMMER),
            Map.entry(PERSON_NR_PAGE_6, PERSONNUMMER),
            Map.entry(EXAMINATION, "1"),
            Map.entry(EXAMINATION_DATE, "2026-08-01"),
            Map.entry(RECORDS, "1"),
            Map.entry(RECORDS_DATE, "2026-08-02"),
            Map.entry(RELATIVE, "1"),
            Map.entry(RELATIVE_DATE, "2026-08-03"),
            Map.entry(OTHER, "1"),
            Map.entry(OTHER_DATE, "2026-08-04"),
            Map.entry(OTHER_DESCRIPTION, "Remiss från skolan"),
            Map.entry(ACQUAINTED_SINCE, "2020-01-15"),
            Map.entry(UNDERLAG_FINNS, "1"),
            Map.entry(ROW_1_TYPE, "Neuropsykiatriskt utlåtande"),
            Map.entry(ROW_1_DATE, "2026-07-01"),
            Map.entry(ROW_1_SOURCE, "BUP Staden"),
            Map.entry(ROW_2_TYPE, "Underlag från psykolog"),
            Map.entry(ROW_2_DATE, "2026-07-02"),
            Map.entry(ROW_2_SOURCE, "Psykologmottagningen Staden"),
            Map.entry(ROW_3_TYPE, ""),
            Map.entry(ROW_3_DATE, ""),
            Map.entry(ROW_3_SOURCE, ""),
            Map.entry(DIAGNOSIS_1, "Anorexia nervosa"),
            Map.entry(codeBox(1), "F"),
            Map.entry(codeBox(2), "5"),
            Map.entry(codeBox(3), "0"),
            Map.entry(codeBox(4), "0"),
            Map.entry(codeBox(5), ""),
            Map.entry(DIAGNOSIS_2, "Depression"),
            Map.entry(codeBox(6), "F"),
            Map.entry(codeBox(7), "3"),
            Map.entry(codeBox(8), "2"),
            Map.entry(codeBox(9), ""),
            Map.entry(codeBox(10), ""),
            Map.entry(DIAGNOSIS_3, ""),
            Map.entry(codeBox(11), ""),
            Map.entry(codeBox(12), ""),
            Map.entry(codeBox(13), ""),
            Map.entry(codeBox(14), ""),
            Map.entry(codeBox(15), ""),
            Map.entry(DIAGNOSIS_BASIS, "Vid utredning på BUP Staden 2025"),
            Map.entry(NEW_ASSESSMENT, "1"),
            Map.entry(NEW_ASSESSMENT_DIAGNOSES, "Anorexia nervosa ska omprövas"),
            Map.entry(MEDICAL_HISTORY, "Debut 2019, försämrad 2024"),
            Map.entry(INTELLECTUAL_FUNCTION, "Normalbegåvad"),
            Map.entry(COMMUNICATION, "Undviker sociala sammanhang"),
            Map.entry(CONCENTRATION, "Tappar fokus efter tio minuter"),
            Map.entry(OTHER_MENTAL_FUNCTION, "Uttalad ångest"),
            Map.entry(SENSES, "Ljudkänslig"),
            Map.entry(BALANCE, "Ostadig gång"),
            Map.entry(OTHER_PHYSICAL_FUNCTION, "Uttalad trötthet"),
            Map.entry(ACTIVITY_LIMITATION, "Klarar inte att handla själv"),
            Map.entry(COMPLETED_TREATMENT, "KBT 2023, utan effekt"),
            Map.entry(ONGOING_TREATMENT, "Samtalsstöd varannan vecka"),
            Map.entry(PLANNED_TREATMENT, "Nutritionsbehandling hösten 2026"),
            Map.entry(SUBSTANCE_USE, "Sertralin 50 mg"),
            Map.entry(WORK_PROSPECTS, "Kan förbättras på sikt"),
            Map.entry(ABILITIES, "Kan arbeta två timmar om dagen"),
            Map.entry(
                OTHER_INFORMATION,
                MOTIVERING_PREFIX + "Patienten kunde inte komma\nInga fler upplysningar"),
            Map.entry(CONTACT, "1"),
            Map.entry(CONTACT_REASON, "Vill diskutera rehabilitering"),
            Map.entry(SIGNING_DATE, "2026-09-01"),
            Map.entry(SIGNER_NAME, "Ajla Doktor"),
            Map.entry(JOB_TITLES, "203090, 204010"),
            Map.entry(SPECIALITIES, "Allmänmedicin, Barnmedicin"),
            Map.entry(HSA_ID, "TSTNMT2321000156-1079"),
            Map.entry(WORKPLACE_CODE, "1234567890"),
            Map.entry(CARE_UNIT, CARE_UNIT_TEXT)),
        sent.fields().entrySet().stream()
            .map(field -> Map.entry(field.getKey(), field.getValue().value()))
            .toList());
  }

  @Test
  void shouldLeaveAnUnsetBasisUncheckedAndUndated() throws Exception {
    givenCertificate(certificateBuilder(signer(), SIGNED_AT).setJournaluppgifter(null).build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals(List.of("Off", ""), List.of(valueOf(sent, RECORDS), valueOf(sent, RECORDS_DATE)));
  }

  @Test
  void shouldSendEmptyTextsForAnUnsetOtherDescriptionAndAcquaintanceDate() throws Exception {
    givenCertificate(
        certificateBuilder(signer(), SIGNED_AT)
            .setAnnatGrundForMUBeskrivning(null)
            .setKannedomOmPatient(null)
            .build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals(
        List.of("", ""),
        List.of(valueOf(sent, OTHER_DESCRIPTION), valueOf(sent, ACQUAINTED_SINCE)));
  }

  @ParameterizedTest
  @EnumSource(
      value = UtkastStatus.class,
      names = {"DRAFT_INCOMPLETE", "DRAFT_COMPLETE", "DRAFT_LOCKED"})
  void shouldFillSectionOneForADraft(UtkastStatus draft) throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest(request(draft));

    assertEquals(
        List.of(
            "1",
            "2026-08-01",
            "1",
            "2026-08-02",
            "1",
            "2026-08-03",
            "1",
            "2026-08-04",
            "Remiss från skolan",
            "2020-01-15"),
        List.of(
            valueOf(sent, EXAMINATION),
            valueOf(sent, EXAMINATION_DATE),
            valueOf(sent, RECORDS),
            valueOf(sent, RECORDS_DATE),
            valueOf(sent, RELATIVE),
            valueOf(sent, RELATIVE_DATE),
            valueOf(sent, OTHER),
            valueOf(sent, OTHER_DATE),
            valueOf(sent, OTHER_DESCRIPTION),
            valueOf(sent, ACQUAINTED_SINCE)));
  }

  @Test
  void shouldOverflowTheOtherDescriptionToPageSixsContinuationFieldUnderItsQuestion()
      throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(
        new PdfFieldOverflow(CONTINUATION, "Ange vad annat är:"),
        sent.fields().get(OTHER_DESCRIPTION).overflow());
  }

  @Test
  void shouldNotOverflowSectionOnesCheckboxesOrDates() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(
        Collections.nCopies(9, null),
        List.of(
                EXAMINATION,
                EXAMINATION_DATE,
                RECORDS,
                RECORDS_DATE,
                RELATIVE,
                RELATIVE_DATE,
                OTHER,
                OTHER_DATE,
                ACQUAINTED_SINCE)
            .stream()
            .map(id -> sent.fields().get(id).overflow())
            .toList());
  }

  @Test
  void shouldSendNejWhenThereIsNoUnderlag() throws Exception {
    givenCertificate(
        certificateBuilder(signer(), SIGNED_AT)
            .setUnderlagFinns(false)
            .setUnderlag(List.of())
            .build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals("2", valueOf(sent, UNDERLAG_FINNS));
  }

  @Test
  void shouldTickNeitherUnderlagBoxWhenUnanswered() throws Exception {
    givenCertificate(certificateBuilder(signer(), SIGNED_AT).setUnderlagFinns(null).build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals("Off", valueOf(sent, UNDERLAG_FINNS));
  }

  @Test
  void shouldPrintOnlyTheFirstThreeUnderlagRows() throws Exception {
    givenCertificate(
        certificateBuilder(signer(), SIGNED_AT)
            .setUnderlag(
                List.of(
                    Underlag.create(UnderlagsTyp.OVRIGT, new InternalDate("2026-06-01"), "A"),
                    Underlag.create(UnderlagsTyp.OVRIGT, new InternalDate("2026-06-02"), "B"),
                    Underlag.create(UnderlagsTyp.OVRIGT, new InternalDate("2026-06-03"), "C"),
                    Underlag.create(UnderlagsTyp.OVRIGT, new InternalDate("2026-06-04"), "D")))
            .build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals(
        List.of("A", "B", "C", FIELDS_SENT),
        List.of(
            valueOf(sent, ROW_1_SOURCE),
            valueOf(sent, ROW_2_SOURCE),
            valueOf(sent, ROW_3_SOURCE),
            (long) sent.fields().size()));
  }

  @Test
  void shouldSendEmptyFieldsForAnUnderlagRowWithNoTypeDateOrSource() throws Exception {
    givenCertificate(
        certificateBuilder(signer(), SIGNED_AT)
            .setUnderlag(List.of(Underlag.create(null, null, null)))
            .build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals(
        List.of("", "", ""),
        List.of(valueOf(sent, ROW_1_TYPE), valueOf(sent, ROW_1_DATE), valueOf(sent, ROW_1_SOURCE)));
  }

  @Test
  void shouldPrintOnlyTheFirstThreeDiagnoses() throws Exception {
    givenCertificate(
        certificateBuilder(signer(), SIGNED_AT)
            .setDiagnoser(
                List.of(
                    Diagnos.create("A01", "ICD_10_SE", "A", "a"),
                    Diagnos.create("B01", "ICD_10_SE", "B", "b"),
                    Diagnos.create("C01", "ICD_10_SE", "C", "c"),
                    Diagnos.create("D01", "ICD_10_SE", "D", "d")))
            .build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals(
        List.of("C", List.of("C", "0", "1", "", ""), FIELDS_SENT),
        List.of(valueOf(sent, DIAGNOSIS_3), codeBoxes(sent, 11), (long) sent.fields().size()));
  }

  @Test
  void shouldLeaveTheBoxesPastAShortCodesEndEmpty() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(List.of("F", "3", "2", "", ""), codeBoxes(sent, 6));
  }

  @Test
  void shouldThrowAPrintExceptionForACodeLongerThanFiveCharacters() throws Exception {
    givenCertificate(
        certificateBuilder(signer(), SIGNED_AT)
            .setDiagnoser(List.of(Diagnos.create("F32100", "ICD_10_SE", "Depression", "d")))
            .build());
    final PrintRequest request = request();

    final PrintException thrown = assertThrows(PrintException.class, () -> print.print(request));

    assertTrue(thrown.getMessage().contains("length 6"), thrown.getMessage());
  }

  @ParameterizedTest
  @CsvSource({"false, 2", ", Off"})
  void shouldSendNejAndOffForNyBedomning(Boolean nyBedomning, String value) throws Exception {
    givenCertificate(
        certificateBuilder(signer(), SIGNED_AT).setNyBedomningDiagnosgrund(nyBedomning).build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals(value, valueOf(sent, NEW_ASSESSMENT));
  }

  @Test
  void shouldStartOvrigtWithTheMotiveringAndOneLineBreak() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(
        "Motivering till varför utlåtandet inte baseras på undersökning av patienten:"
            + "Patienten kunde inte komma\nInga fler upplysningar",
        valueOf(sent, OTHER_INFORMATION));
  }

  @Test
  void shouldEndOvrigtWithALineBreakWhenOnlyTheMotiveringIsSet() throws Exception {
    givenCertificate(certificateBuilder(signer(), SIGNED_AT).setOvrigt(null).build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals(
        MOTIVERING_PREFIX + "Patienten kunde inte komma\n", valueOf(sent, OTHER_INFORMATION));
  }

  @Test
  void shouldKeepTheMotiveringPrefixForABlankMotivering() throws Exception {
    givenCertificate(
        certificateBuilder(signer(), SIGNED_AT)
            .setMotiveringTillInteBaseratPaUndersokning(" ")
            .setOvrigt(null)
            .build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals(MOTIVERING_PREFIX + " \n", valueOf(sent, OTHER_INFORMATION));
  }

  @Test
  void shouldSendOnlyOvrigtWhenThereIsNoMotivering() throws Exception {
    givenCertificate(
        certificateBuilder(signer(), SIGNED_AT)
            .setMotiveringTillInteBaseratPaUndersokning("")
            .build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals("Inga fler upplysningar", valueOf(sent, OTHER_INFORMATION));
  }

  @Test
  void shouldSendAnEmptyOvrigtWhenNeitherIsSet() throws Exception {
    givenCertificate(
        certificateBuilder(signer(), SIGNED_AT)
            .setMotiveringTillInteBaseratPaUndersokning(null)
            .setOvrigt(null)
            .build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals("", valueOf(sent, OTHER_INFORMATION));
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(booleans = false)
  void shouldLeaveTheContactBoxUncheckedUnlessTrue(Boolean kontaktMedFk) throws Exception {
    givenCertificate(certificateBuilder(signer(), SIGNED_AT).setKontaktMedFk(kontaktMedFk).build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals("Off", valueOf(sent, CONTACT));
  }

  @Test
  void shouldOverflowEveryFreeTextFieldToPageSixsContinuationFieldUnderItsQuestion()
      throws Exception {
    final Map<String, String> labels =
        Map.ofEntries(
            Map.entry(OTHER_DESCRIPTION, "Ange vad annat är:"),
            Map.entry(DIAGNOSIS_BASIS, "När och var ställdes diagnosen/diagnoserna?"),
            Map.entry(NEW_ASSESSMENT_DIAGNOSES, "Beskriv vilken eller vilka diagnoser som avses"),
            Map.entry(
                MEDICAL_HISTORY, "Bakgrund - beskriv kortfattat förloppet för aktuella sjukdomar"),
            Map.entry(INTELLECTUAL_FUNCTION, "Intellektuell funktion"),
            Map.entry(COMMUNICATION, "Övergripande psykosociala funktioner"),
            Map.entry(CONCENTRATION, "Uppmärksamhet, koncentration och exekutiv funktion"),
            Map.entry(OTHER_MENTAL_FUNCTION, "Annan psykisk funktion"),
            Map.entry(SENSES, "Sinnesfunktioner och smärta"),
            Map.entry(BALANCE, "Balans, koordination och motorik"),
            Map.entry(OTHER_PHYSICAL_FUNCTION, "Annan kroppslig funktion"),
            Map.entry(ACTIVITY_LIMITATION, "Ge konkreta exempel"),
            Map.entry(
                COMPLETED_TREATMENT,
                "Avslutade medicinska behandlingar/åtgärder. Ange under vilka perioder de pågick"
                    + " och vilka resultat de gav. Ange även erbjudna men inte"
                    + " genomförda/avböjda behandlingar/åtgärder."),
            Map.entry(
                ONGOING_TREATMENT,
                "Pågående medicinska behandlingar/åtgärder. Ange vad syftet är och om möjligt"
                    + " tidplan samt ansvarig vårdenhet"),
            Map.entry(
                PLANNED_TREATMENT,
                "Planerade medicinska behandlingar/åtgärder. Ange vad syftet är och om möjligt"
                    + " tidplan samt ansvarig vårdenhet"),
            Map.entry(
                SUBSTANCE_USE,
                "Substansintag (Substansintag (ordinerade läkemedel och övriga eventuella"
                    + " substansintag, exempelvis narkotika eller överkonsumtion av alkohol))"),
            Map.entry(
                WORK_PROSPECTS,
                "Hur bedömer du att patientens medicinska förutsättningar för arbete, helt eller"
                    + " delvis, kan utvecklas över tid? Beskriv även om det finns medicinska skäl"
                    + " till särskilda arbetstider."),
            Map.entry(
                ABILITIES,
                "Beskriv vad patienten kan göra trots sin sjukdom eller sina begränsningar"),
            Map.entry(OTHER_INFORMATION, "Övriga upplysningar"),
            Map.entry(CONTACT_REASON, "Ange gärna varför du vill ha kontakt"));

    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(
        labels.keySet().stream()
            .collect(
                Collectors.toMap(
                    Function.identity(), id -> new PdfFieldOverflow(CONTINUATION, labels.get(id)))),
        labels.keySet().stream()
            .collect(
                Collectors.toMap(Function.identity(), id -> sent.fields().get(id).overflow())));
  }

  @Test
  void shouldNotOverflowTheRadiosRowsDiagnosesOrContactBox() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();
    final List<String> ids =
        List.of(
            UNDERLAG_FINNS,
            ROW_1_TYPE,
            ROW_1_DATE,
            ROW_1_SOURCE,
            ROW_2_TYPE,
            ROW_2_DATE,
            ROW_2_SOURCE,
            ROW_3_TYPE,
            ROW_3_DATE,
            ROW_3_SOURCE,
            DIAGNOSIS_1,
            codeBox(1),
            codeBox(2),
            codeBox(3),
            codeBox(4),
            codeBox(5),
            DIAGNOSIS_2,
            codeBox(6),
            codeBox(7),
            codeBox(8),
            codeBox(9),
            codeBox(10),
            DIAGNOSIS_3,
            codeBox(11),
            codeBox(12),
            codeBox(13),
            codeBox(14),
            codeBox(15),
            NEW_ASSESSMENT,
            CONTACT);

    assertEquals(
        Collections.nCopies(30, null),
        ids.stream().map(id -> sent.fields().get(id).overflow()).toList());
  }

  @ParameterizedTest
  @EnumSource(
      value = UtkastStatus.class,
      names = {"DRAFT_INCOMPLETE", "DRAFT_COMPLETE", "DRAFT_LOCKED"})
  void shouldFillSectionsTwoToTenForADraft(UtkastStatus draft) throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest(request(draft));

    assertEquals(
        List.of(
            "1",
            "Vid utredning på BUP Staden 2025",
            "Debut 2019, försämrad 2024",
            "Normalbegåvad",
            "Klarar inte att handla själv",
            "Sertralin 50 mg",
            "Kan förbättras på sikt",
            MOTIVERING_PREFIX + "Patienten kunde inte komma\nInga fler upplysningar",
            "1"),
        List.of(
            valueOf(sent, UNDERLAG_FINNS),
            valueOf(sent, DIAGNOSIS_BASIS),
            valueOf(sent, MEDICAL_HISTORY),
            valueOf(sent, INTELLECTUAL_FUNCTION),
            valueOf(sent, ACTIVITY_LIMITATION),
            valueOf(sent, SUBSTANCE_USE),
            valueOf(sent, WORK_PROSPECTS),
            valueOf(sent, OTHER_INFORMATION),
            valueOf(sent, CONTACT)));
  }

  @Test
  void shouldKeepLineBreaksInFreeText() throws Exception {
    givenCertificate(
        certificateBuilder(signer(), SIGNED_AT)
            .setSjukdomsforlopp("rad 1\nrad 2\r\nrad 3")
            .setAnledningTillKontakt("rad 1\n\nrad 2")
            .build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals(
        List.of("rad 1\nrad 2\r\nrad 3", "rad 1\n\nrad 2"),
        List.of(valueOf(sent, MEDICAL_HISTORY), valueOf(sent, CONTACT_REASON)));
  }

  @ParameterizedTest
  @EnumSource(
      value = UtkastStatus.class,
      names = {"DRAFT_INCOMPLETE", "DRAFT_COMPLETE", "DRAFT_LOCKED"})
  void shouldBlankTheSignerButKeepTheSigningDateAndCareUnitForADraft(UtkastStatus draft)
      throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest(request(draft));

    assertEquals(
        List.of("2026-09-01", "", "", "", "", "", CARE_UNIT_TEXT),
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
    givenCertificate(certificate(signer(), null));

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals("", valueOf(sent, SIGNING_DATE));
  }

  @Test
  void shouldWriteTheCareUnitWithTheFormattedAddressAndPhone() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(CARE_UNIT_TEXT, valueOf(sent, CARE_UNIT));
  }

  @Test
  void shouldLeaveOutThePhoneLineWhenTheCareUnitHasNoPhoneNumber() throws Exception {
    final HoSPersonal signer = signer();
    signer.getVardenhet().setTelefonnummer(null);
    givenCertificate(certificate(signer, SIGNED_AT));

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals("Vårdenhet A\nStorgatan 1, 12345 Staden", valueOf(sent, CARE_UNIT));
  }

  @Test
  void shouldAskThePrintServiceNotToFitTheCareUnitText() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertTrue(sent.fields().get(CARE_UNIT).skipTextFitting());
  }

  @Test
  void shouldPaginateOverflowFromPageSixAndPutThePersonIdOnItsPersonnummerField() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(
        List.of(5, new PersonIdField(PERSON_NR_PAGE_6, PERSONNUMMER)),
        Arrays.asList(sent.metadata().overflowPageIndex(), sent.metadata().personId()));
  }

  @Test
  void shouldSetTheAccessibilityTitleCpsRequires() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(
        "Läkarutlåtande för sjukersättning", sent.metadata().accessibilityMetadata().title());
  }

  @ParameterizedTest
  @CsvSource({"DRAFT_INCOMPLETE, UTKAST", "DRAFT_COMPLETE, UTKAST", "DRAFT_LOCKED, LÅST UTKAST"})
  void shouldWatermarkADraftAndSendNoMarginTextOrElectronicCopy(
      UtkastStatus draft, String watermark) throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest(request(draft));

    assertEquals(
        Arrays.asList(new PdfWatermark(watermark), null, List.of()),
        Arrays.asList(
            sent.metadata().watermark(),
            sent.metadata().rightMarginText(),
            sent.metadata().customTexts()));
  }

  @Test
  void shouldWatermarkARevokedCertificateMakuleratAndKeepItsSignedTexts() throws Exception {
    final CpsPrintRequest sent =
        printAndCaptureRequest(request(UtkastStatus.SIGNED, revoked(), ApplicationOrigin.WEBCERT));

    assertEquals(
        List.of(new PdfWatermark("MAKULERAT"), MARGIN_TEXT, List.of(ELECTRONIC_COPY)),
        Arrays.asList(
            sent.metadata().watermark(),
            sent.metadata().rightMarginText(),
            sent.metadata().customTexts()));
  }

  @Test
  void shouldWriteTheIntygsIdInTheMarginAndNoWatermarkForASignedWebcertPrint() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(
        Arrays.asList(MARGIN_TEXT, null),
        Arrays.asList(sent.metadata().rightMarginText(), sent.metadata().watermark()));
  }

  @Test
  void shouldPutTheElectronicCopyTextInTheSignatureBoxOnPageFourForASignedCertificate()
      throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(List.of(ELECTRONIC_COPY), sent.metadata().customTexts());
  }

  @Test
  void shouldReturnTheCpsPdfWithTheLuseFilename() throws Exception {
    givenCertificate(certificate());
    when(cpsIntegration.print(any())).thenReturn(PDF_DATA);

    final PrintResult result = print.print(request());

    assertArrayEquals(PDF_DATA, result.pdfData());
    assertTrue(
        result
            .filename()
            .matches("lakarutlatande_sjukersattning_\\d{2}-\\d{2}-\\d{2}_\\d{4}\\.pdf"),
        result.filename());
  }

  @Test
  void shouldWrapAModuleExceptionInAPrintException() throws Exception {
    when(moduleRegistry.getModuleApi("luse", "1.3")).thenReturn(moduleApi);
    when(moduleApi.getUtlatandeFromJson(JSON_MODEL)).thenThrow(new ModuleException("broken model"));
    final PrintRequest request = request();

    final PrintException thrown = assertThrows(PrintException.class, () -> print.print(request));

    assertInstanceOf(ModuleException.class, thrown.getCause());
  }

  @Test
  void shouldWrapAModelOfAnotherTypeInAPrintException() throws Exception {
    givenCertificate(mock(Utlatande.class));
    final PrintRequest request = request();

    final PrintException thrown = assertThrows(PrintException.class, () -> print.print(request));

    assertInstanceOf(IllegalStateException.class, thrown.getCause());
  }
}
