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
package se.inera.intyg.webcert.application.print.cps.fk7801.v1_2;

import static org.junit.jupiter.api.Assertions.assertAll;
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
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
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
import se.inera.intyg.common.luae_na.v1.model.internal.LuaenaUtlatandeV1;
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
class Fk7801CpsPrintTest {

  private static final LocalDateTime ACTIVE_FROM = LocalDateTime.of(2026, Month.DECEMBER, 1, 0, 0);
  private static final String JSON_MODEL = "{\"id\":\"certificate-id\"}";
  private static final String PERSONNUMMER = "191212121212";
  private static final byte[] PDF_DATA = {1, 2, 3};
  private static final String WITH_ADDRESS_TEMPLATE =
      "/print/templates/fk7801/v1_2/fk7801_v1.2.pdf";
  private static final String NO_ADDRESS_TEMPLATE =
      "/print/templates/fk7801/v1_2/fk7801_v1.2_no_address.pdf";
  private static final String MARGIN_TEXT =
      "Intygs-ID: certificate-id. Intyget är utskrivet från Webcert";
  private static final PdfText ELECTRONIC_COPY =
      PdfText.builder()
          .value(
              "Detta är en utskrift av ett elektroniskt intyg. Intyget har signerats"
                  + " elektroniskt av intygsutfärdaren.")
          .x(173)
          .y(275.6f)
          .appearance(new TextAppearance(8, TextStyle.BOLD))
          .pageIndex(3)
          .build();
  private static final LocalDateTime SIGNED_AT = LocalDateTime.of(2026, Month.SEPTEMBER, 1, 14, 30);
  private static final String PERSON_NR_PAGE_1 = "form1[0].#subform[0].flt_txtPersonNr[0]";
  private static final String PERSON_NR_PAGE_2 = "form1[0].Sida2[0].flt_txtPersonNr[0]";
  private static final String PERSON_NR_PAGE_3 = "form1[0].Sida3[0].flt_txtPersonNr[0]";
  private static final String PERSON_NR_PAGE_4 = "form1[0].Sida4[0].flt_txtPersonNr[0]";
  private static final String PERSON_NR_PAGE_5 = "form1[0].Sida5[0].flt_txtPersonNr[0]";
  private static final String PERSON_NR_PAGE_6 = "form1[0].Sida6[0].flt_txtPersonNr[0]";
  private static final String SIGNING_DATE = "form1[0].Sida4[0].flt_datumUnderskrift[0]";
  private static final String SIGNER_NAME = "form1[0].Sida4[0].flt_txtNamnfortydligande[0]";
  private static final String JOB_TITLES = "form1[0].Sida4[0].flt_txtBefattning[0]";
  private static final String SPECIALITIES =
      "form1[0].Sida4[0].flt_txtEventuellSpecialistkompetens[0]";
  private static final String HSA_ID = "form1[0].Sida4[0].flt_txtLakarensHSA-id[0]";
  private static final String WORKPLACE_CODE = "form1[0].Sida4[0].flt_txtArbetsplatskod[0]";
  private static final String CARE_UNIT =
      "form1[0].Sida4[0].flt_txtVardenhetensNamnAdressTelefon[0]";
  private static final String CARE_UNIT_TEXT =
      "Vårdenhet A\nStorgatan 1, 12345 Staden\nTelefon: 031-123456";
  // Section 1, the basis, on page 1; the form names the kännedom date flt_datU4.
  private static final String EXAMINATION = "form1[0].#subform[0].ksr_Patient[0]";
  private static final String EXAMINATION_DATE =
      "form1[0].#subform[0].flt_datumUndersokningPatienten[0]";
  private static final String RECORDS = "form1[0].#subform[0].ksr_Journaluppgift[0]";
  private static final String RECORDS_DATE = "form1[0].#subform[0].flt_datumJournaluppgifter[0]";
  private static final String RELATIVE = "form1[0].#subform[0].ksr_Anhorig[0]";
  private static final String RELATIVE_DATE = "form1[0].#subform[0].flt_datumAnhorig[0]";
  private static final String OTHER = "form1[0].#subform[0].ksr_Annat[0]";
  private static final String OTHER_DATE = "form1[0].#subform[0].flt_datumAnnat[0]";
  private static final String OTHER_DESCRIPTION = "form1[0].#subform[0].flt_txtAnnatAngeVad[0]";
  private static final String ACQUAINTED_SINCE = "form1[0].#subform[0].flt_datU4[0]";
  // Section 2, the underlag, on page 1.
  private static final String UNDERLAG_FINNS =
      "form1[0].#subform[0].radio2_1FyllNedan[0].RadioButtonList_Modul2[0]";
  private static final String ROW_1_TYPE = "form1[0].#subform[0].lbx_listVardeUnderlag[0]";
  private static final String ROW_1_DATE = "form1[0].#subform[0].flt_datUnderlag[0]";
  private static final String ROW_1_SOURCE = "form1[0].#subform[0].flt_txtVilkenVardgivare[0]";
  private static final String ROW_2_TYPE = "form1[0].#subform[0].lbx_listVardeUnderlag2[0]";
  private static final String ROW_2_DATE = "form1[0].#subform[0].flt_datUtredning[0]";
  private static final String ROW_2_SOURCE = "form1[0].#subform[0].flt_txtVilkenVardgivare2[0]";
  private static final String ROW_3_TYPE = "form1[0].#subform[0].lbx_listVardeUnderlag3[0]";
  private static final String ROW_3_DATE = "form1[0].#subform[0].flt_datUtredning2[0]";
  private static final String ROW_3_SOURCE = "form1[0].#subform[0].flt_txtVilkenVardgivare3[0]";
  // Section 3, the diagnoses, on page 2.
  private static final String DIAGNOSIS_1 = "form1[0].Sida2[0].flt_txtDiagnoser[0]";
  private static final String DIAGNOSIS_2 = "form1[0].Sida2[0].flt_txtDiagnoser[1]";
  private static final String DIAGNOSIS_3 = "form1[0].Sida2[0].flt_txtDiagnoser[2]";
  private static final String DIAGNOSIS_BASIS = "form1[0].Sida2[0].flt_txtStallaDiagnoser[0]";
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
  // Sections 5-7 on page 3; the form names both pågående and planerade
  // flt_txtPlaneradMedicinskBehandling, index 0 and 1.
  private static final String SENSES = "form1[0].Sida3[0].flt_txtSynHorselTal[0]";
  private static final String BALANCE = "form1[0].Sida3[0].flt_txtBalans[0]";
  private static final String OTHER_PHYSICAL_FUNCTION =
      "form1[0].Sida3[0].flt_txtKroppsligFunktion[0]";
  private static final String ACTIVITY_LIMITATION = "form1[0].Sida3[0].flt_txtExempel[0]";
  private static final String COMPLETED_TREATMENT =
      "form1[0].Sida3[0].flt_txtMedicinskBehandling[0]";
  private static final String ONGOING_TREATMENT =
      "form1[0].Sida3[0].flt_txtPlaneradMedicinskBehandling[0]";
  private static final String PLANNED_TREATMENT =
      "form1[0].Sida3[0].flt_txtPlaneradMedicinskBehandling[1]";
  private static final String SUBSTANCE_USE = "form1[0].Sida3[0].flt_txtSubstansintag[0]";
  // Sections 8-10 on page 4.
  private static final String WORK_PROSPECTS = "form1[0].Sida4[0].flt_txtPatientensMedicinska[0]";
  private static final String ABILITIES = "form1[0].Sida4[0].flt_txtPatientenKan[0]";
  private static final String SUGGESTIONS = "form1[0].Sida4[0].flt_txtUnderlatta[0]";
  private static final String OTHER_INFORMATION = "form1[0].Sida4[0].flt_txtOvrigt[0]";
  private static final String CONTACT = "form1[0].Sida4[0].ksr_ForsakringskassanKontakter[0]";
  private static final String CONTACT_REASON = "form1[0].Sida4[0].flt_txtKontakt[0]";
  // Page 6's continuation field, without the ä of FK7800's.
  private static final String CONTINUATION = "form1[0].Sida6[0].flt_txtFortsattningsblad[0]";
  private static final String MOTIVERING_PREFIX =
      "Motivering till varför det medicinska underlaget inte baseras på en undersökning av"
          + " patienten: ";

  private static final List<String> PERSONNUMMER_FIELDS =
      List.of(
          PERSON_NR_PAGE_1,
          PERSON_NR_PAGE_2,
          PERSON_NR_PAGE_3,
          PERSON_NR_PAGE_4,
          PERSON_NR_PAGE_5,
          PERSON_NR_PAGE_6);
  private static final List<String> SIGNATURE_FIELDS =
      List.of(
          SIGNING_DATE, SIGNER_NAME, JOB_TITLES, SPECIALITIES, HSA_ID, WORKPLACE_CODE, CARE_UNIT);
  private static final List<String> BOXES_AND_RADIOS =
      List.of(EXAMINATION, RECORDS, RELATIVE, OTHER, UNDERLAG_FINNS, NEW_ASSESSMENT, CONTACT);
  private static final List<String> DATES =
      List.of(EXAMINATION_DATE, RECORDS_DATE, RELATIVE_DATE, OTHER_DATE, ACQUAINTED_SINCE);
  private static final List<String> UNDERLAG_ROWS =
      List.of(
          ROW_1_TYPE,
          ROW_1_DATE,
          ROW_1_SOURCE,
          ROW_2_TYPE,
          ROW_2_DATE,
          ROW_2_SOURCE,
          ROW_3_TYPE,
          ROW_3_DATE,
          ROW_3_SOURCE);
  private static final List<String> DIAGNOSIS_ROWS =
      List.of(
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
          codeBox(15));
  // Each free-text field and common's overflow label for it, luae_na 1.2's texts.
  private static final Map<String, String> FREE_TEXT_LABELS =
      Map.ofEntries(
          Map.entry(OTHER_DESCRIPTION, "Ange vad annat är:"),
          Map.entry(DIAGNOSIS_BASIS, "När och var ställdes diagnosen/diagnoserna?"),
          Map.entry(NEW_ASSESSMENT_DIAGNOSES, "Beskriv vilken eller vilka diagnoser som avses."),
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
          Map.entry(
              SUGGESTIONS,
              "Beskriv eller lämna förslag på vad som kan underlätta för patienten att komma ut"
                  + " i arbete"),
          Map.entry(OTHER_INFORMATION, "Övriga upplysningar"),
          Map.entry(CONTACT_REASON, "Ange gärna varför du vill ha kontakt"));

  @Mock private IntygModuleRegistry moduleRegistry;
  @Mock private ModuleApi moduleApi;
  @Mock private CpsIntegration cpsIntegration;

  private Fk7801CpsPrint print;

  @BeforeEach
  void setUp() {
    print =
        new Fk7801CpsPrint(
            new CertificateModelReader(moduleRegistry), new Fk7801FieldGenerator(), cpsIntegration);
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
        "luae_na", "1.2", JSON_MODEL, statuses, origin, utkastStatus, false, List.of());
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

  private static LuaenaUtlatandeV1 certificate() {
    return certificateBuilder().build();
  }

  // Only the patient and the signer: every section 1-10 getter is null.
  private static LuaenaUtlatandeV1.Builder unsetCertificateBuilder() {
    final Patient patient = new Patient();
    patient.setPersonId(Personnummer.createPersonnummer(PERSONNUMMER).orElseThrow());
    final GrundData grundData = new GrundData();
    grundData.setPatient(patient);
    grundData.setSkapadAv(signer());
    grundData.setSigneringsdatum(SIGNED_AT);
    return LuaenaUtlatandeV1.builder()
        .setId("certificate-id")
        .setTextVersion("1.2")
        .setGrundData(grundData)
        .setTillaggsfragor(List.of(Tillaggsfraga.create("9001", "Svar på tilläggsfrågan")));
  }

  // Every getter set, each to a value of its own; three underlag and three diagnoses.
  private static LuaenaUtlatandeV1.Builder certificateBuilder() {
    return unsetCertificateBuilder()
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
                    "Psykologmottagningen Staden"),
                Underlag.create(
                    UnderlagsTyp.UTREDNING_AV_ANNAN_SPECIALISTKLINIK,
                    new InternalDate("2026-07-03"),
                    "Neurologkliniken Staden")))
        .setDiagnoser(
            List.of(
                Diagnos.create("F500", "ICD_10_SE", "Anorexia nervosa", "Anorexia nervosa"),
                Diagnos.create("F32", "ICD_10_SE", "Depression", "Depressiv episod"),
                Diagnos.create("G430", "ICD_10_SE", "Migrän", "Migrän utan aura")))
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
        .setForslagTillAtgard("Arbetsträning i lugn miljö")
        .setMotiveringTillInteBaseratPaUndersokning("Patienten kunde inte komma")
        .setOvrigt("Inga fler upplysningar")
        .setKontaktMedFk(true)
        .setAnledningTillKontakt("Vill diskutera rehabilitering");
  }

  private void givenCertificate(Utlatande utlatande) throws Exception {
    when(moduleRegistry.getModuleApi("luae_na", "1.2")).thenReturn(moduleApi);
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

  private static List<String> valuesOf(CpsPrintRequest sent, List<String> fieldIds) {
    return fieldIds.stream().map(id -> valueOf(sent, id)).toList();
  }

  private static String codeBox(int box) {
    return "form1[0].Sida2[0].flt_txtDiaKod" + box + "[0]";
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
  void shouldHandleLuaeNaVersion12() {
    assertEquals(List.of("luae_na", "1.2"), List.of(print.certificateType(), print.version()));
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
  void shouldSendTheFk7801TemplateBase64Encoded() throws Exception {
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
        Fk7801CpsPrint.templatePath(
            request(UtkastStatus.SIGNED, sentTo("FKASSA"), ApplicationOrigin.WEBCERT)));
  }

  @Test
  void shouldChooseTheNoAddressTemplateForMinaIntygWhenNotSent() {
    assertEquals(
        NO_ADDRESS_TEMPLATE,
        Fk7801CpsPrint.templatePath(
            request(UtkastStatus.SIGNED, List.of(), ApplicationOrigin.MINA_INTYG)));
  }

  @Test
  void shouldChooseTheWithAddressTemplateForWebcertWhenNotSent() {
    assertEquals(
        WITH_ADDRESS_TEMPLATE,
        Fk7801CpsPrint.templatePath(
            request(UtkastStatus.SIGNED, List.of(), ApplicationOrigin.WEBCERT)));
  }

  @Test
  void shouldChooseTheWithAddressTemplateWhenSentToAnotherRecipient() {
    assertEquals(
        WITH_ADDRESS_TEMPLATE,
        Fk7801CpsPrint.templatePath(
            request(UtkastStatus.SIGNED, sentTo("TRANSP"), ApplicationOrigin.WEBCERT)));
  }

  @Test
  void shouldFillThePersonnummerOnAllSixPagesThenTheSignatureInPageOrder() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();
    final List<String> ids = List.copyOf(sent.fields().keySet());

    assertEquals(
        List.of(PERSONNUMMER_FIELDS, SIGNATURE_FIELDS),
        List.of(ids.subList(0, 6), ids.subList(ids.size() - 7, ids.size())));
  }

  @Test
  void shouldFillEveryFieldInFormOrder() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(
        List.of(
            Map.entry(PERSON_NR_PAGE_1, PERSONNUMMER),
            Map.entry(PERSON_NR_PAGE_2, PERSONNUMMER),
            Map.entry(PERSON_NR_PAGE_3, PERSONNUMMER),
            Map.entry(PERSON_NR_PAGE_4, PERSONNUMMER),
            Map.entry(PERSON_NR_PAGE_5, PERSONNUMMER),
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
            Map.entry(ROW_3_TYPE, "Utredning av annan specialistklinik"),
            Map.entry(ROW_3_DATE, "2026-07-03"),
            Map.entry(ROW_3_SOURCE, "Neurologkliniken Staden"),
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
            Map.entry(DIAGNOSIS_3, "Migrän"),
            Map.entry(codeBox(11), "G"),
            Map.entry(codeBox(12), "4"),
            Map.entry(codeBox(13), "3"),
            Map.entry(codeBox(14), "0"),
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
            Map.entry(SUGGESTIONS, "Arbetsträning i lugn miljö"),
            Map.entry(
                OTHER_INFORMATION,
                "Inga fler upplysningar\n\n" + MOTIVERING_PREFIX + "Patienten kunde inte komma"),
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

  @ParameterizedTest
  @CsvSource({
    "true, true, 1, 1",
    "false, true, 2, 1",
    ", true, Off, 1",
    "true, false, 1, 2",
    "true, , 1, Off"
  })
  void shouldSendJaAndNejAsTheFormsExportValues(
      Boolean underlagFinns, Boolean nyBedomning, String underlagValue, String nyBedomningValue)
      throws Exception {
    givenCertificate(
        certificateBuilder()
            .setUnderlagFinns(underlagFinns)
            .setNyBedomningDiagnosgrund(nyBedomning)
            .build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals(
        List.of(underlagValue, nyBedomningValue),
        List.of(valueOf(sent, UNDERLAG_FINNS), valueOf(sent, NEW_ASSESSMENT)));
  }

  @Test
  void shouldPrintTheDiagnosesToReviseWhateverTheAnswer() throws Exception {
    givenCertificate(certificateBuilder().setNyBedomningDiagnosgrund(false).build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals(
        List.of("2", "Anorexia nervosa ska omprövas"),
        List.of(valueOf(sent, NEW_ASSESSMENT), valueOf(sent, NEW_ASSESSMENT_DIAGNOSES)));
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(booleans = false)
  void shouldLeaveTheContactBoxUncheckedUnlessTrue(Boolean kontaktMedFk) throws Exception {
    givenCertificate(certificateBuilder().setKontaktMedFk(kontaktMedFk).build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals("Off", valueOf(sent, CONTACT));
  }

  @Test
  void shouldSendEmptyValuesForAnUnsetCertificate() throws Exception {
    givenCertificate(unsetCertificateBuilder().build());
    final List<String> emptyFields =
        Stream.of(DATES, UNDERLAG_ROWS, DIAGNOSIS_ROWS, List.copyOf(FREE_TEXT_LABELS.keySet()))
            .flatMap(List::stream)
            .toList();

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals(
        List.of(Collections.nCopies(7, "Off"), Collections.nCopies(53, "")),
        List.of(valuesOf(sent, BOXES_AND_RADIOS), valuesOf(sent, emptyFields)));
  }

  @Test
  void shouldJoinOvrigtAndMotiveringWithABlankLine() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(
        "Inga fler upplysningar\n\n"
            + "Motivering till varför det medicinska underlaget inte baseras på en undersökning"
            + " av patienten: Patienten kunde inte komma",
        valueOf(sent, OTHER_INFORMATION));
  }

  @Test
  void shouldEndOvrigtWithABlankLineWhenThereIsNoMotivering() throws Exception {
    givenCertificate(certificateBuilder().setMotiveringTillInteBaseratPaUndersokning(null).build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals("Inga fler upplysningar\n\n", valueOf(sent, OTHER_INFORMATION));
  }

  @Test
  void shouldSendOnlyTheMotiveringWithItsPrefixWhenThereIsNoOvrigt() throws Exception {
    givenCertificate(certificateBuilder().setOvrigt(null).build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals(
        MOTIVERING_PREFIX + "Patienten kunde inte komma", valueOf(sent, OTHER_INFORMATION));
  }

  @Test
  void shouldOverflowEveryFreeTextFieldToPageSixsContinuationFieldUnderItsQuestion()
      throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertAll(
        FREE_TEXT_LABELS.entrySet().stream()
            .<Executable>map(
                field ->
                    () ->
                        assertEquals(
                            new PdfFieldOverflow(CONTINUATION, field.getValue()),
                            sent.fields().get(field.getKey()).overflow(),
                            field.getKey())));
  }

  @Test
  void shouldNotOverflowCheckboxesDatesRadiosRowsOrDiagnoses() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();
    final List<String> ids =
        Stream.of(
                PERSONNUMMER_FIELDS,
                BOXES_AND_RADIOS,
                DATES,
                UNDERLAG_ROWS,
                DIAGNOSIS_ROWS,
                SIGNATURE_FIELDS)
            .flatMap(List::stream)
            .toList();

    assertEquals(
        Collections.nCopies(52, null),
        ids.stream().map(id -> sent.fields().get(id).overflow()).toList());
  }

  @ParameterizedTest
  @EnumSource(
      value = UtkastStatus.class,
      names = {"DRAFT_INCOMPLETE", "DRAFT_COMPLETE", "DRAFT_LOCKED"})
  void shouldFillSectionsOneToTenForADraft(UtkastStatus draft) throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest(request(draft));

    assertEquals(
        List.of(
            "1",
            "2020-01-15",
            "1",
            "BUP Staden",
            "Anorexia nervosa",
            "Vid utredning på BUP Staden 2025",
            "1",
            "Debut 2019, försämrad 2024",
            "Klarar inte att handla själv",
            "Nutritionsbehandling hösten 2026",
            "Arbetsträning i lugn miljö",
            "Inga fler upplysningar\n\n" + MOTIVERING_PREFIX + "Patienten kunde inte komma",
            "1",
            "Vill diskutera rehabilitering"),
        valuesOf(
            sent,
            List.of(
                EXAMINATION,
                ACQUAINTED_SINCE,
                UNDERLAG_FINNS,
                ROW_1_SOURCE,
                DIAGNOSIS_1,
                DIAGNOSIS_BASIS,
                NEW_ASSESSMENT,
                MEDICAL_HISTORY,
                ACTIVITY_LIMITATION,
                PLANNED_TREATMENT,
                SUGGESTIONS,
                OTHER_INFORMATION,
                CONTACT,
                CONTACT_REASON)));
  }

  @Test
  void shouldKeepLineBreaksInFreeText() throws Exception {
    givenCertificate(
        certificateBuilder()
            .setSjukdomsforlopp("rad 1\nrad 2\r\nrad 3")
            .setForslagTillAtgard("rad 1\n\nrad 2")
            .build());

    final CpsPrintRequest sent = captureRequest(request());

    assertEquals(
        List.of("rad 1\nrad 2\r\nrad 3", "rad 1\n\nrad 2"),
        List.of(valueOf(sent, MEDICAL_HISTORY), valueOf(sent, SUGGESTIONS)));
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
        valuesOf(sent, SIGNATURE_FIELDS));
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
        "Läkarutlåtande för aktivitetsersättning vid nedsatt arbetsförmåga",
        sent.metadata().accessibilityMetadata().title());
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
  void shouldReturnTheCpsPdfWithTheLuaeNaFilename() throws Exception {
    givenCertificate(certificate());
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
    when(moduleRegistry.getModuleApi("luae_na", "1.2")).thenReturn(moduleApi);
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
