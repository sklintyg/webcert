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
package se.inera.intyg.webcert.application.print.cps.doi.v1_0;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import se.inera.intyg.common.db.v1.model.internal.DbUtlatandeV1;
import se.inera.intyg.common.doi.model.internal.Dodsorsak;
import se.inera.intyg.common.doi.model.internal.Dodsorsaksgrund;
import se.inera.intyg.common.doi.model.internal.ForgiftningOrsak;
import se.inera.intyg.common.doi.model.internal.OmOperation;
import se.inera.intyg.common.doi.model.internal.Specifikation;
import se.inera.intyg.common.doi.v1.model.internal.DoiUtlatandeV1;
import se.inera.intyg.common.sos_parent.model.internal.DodsplatsBoende;
import se.inera.intyg.common.support.common.enumerations.RelationKod;
import se.inera.intyg.common.support.model.CertificateState;
import se.inera.intyg.common.support.model.InternalDate;
import se.inera.intyg.common.support.model.Status;
import se.inera.intyg.common.support.model.UtkastStatus;
import se.inera.intyg.common.support.model.common.internal.GrundData;
import se.inera.intyg.common.support.model.common.internal.HoSPersonal;
import se.inera.intyg.common.support.model.common.internal.PaTitle;
import se.inera.intyg.common.support.model.common.internal.Patient;
import se.inera.intyg.common.support.model.common.internal.Relation;
import se.inera.intyg.common.support.model.common.internal.Utlatande;
import se.inera.intyg.common.support.model.common.internal.Vardenhet;
import se.inera.intyg.common.support.model.common.internal.Vardgivare;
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
class DoiCpsPrintTest {

  private static final LocalDateTime ACTIVE_FROM = LocalDateTime.of(2026, Month.DECEMBER, 1, 0, 0);
  private static final String JSON_MODEL = "{\"id\":\"certificate-id\"}";
  private static final String PERSONNUMMER = "191212121212";
  private static final byte[] PDF_DATA = {1, 2, 3};
  private static final String TEMPLATE = "/print/templates/doi/v1_0/doi_v1.0.pdf";
  private static final String MARGIN_TEXT =
      "Intygs-ID: certificate-id. Intyget är utskrivet från Webcert";
  // In the form's Läkarens namnteckning box, which is on page 2.
  private static final List<PdfText> ELECTRONIC_COPY =
      List.of(
          PdfText.builder()
              .value("Detta är en utskrift av ett elektroniskt intyg.")
              .x(286)
              .y(479)
              .appearance(new TextAppearance(8, TextStyle.BOLD))
              .pageIndex(1)
              .build(),
          PdfText.builder()
              .value("Intyget har signerats elektroniskt av intygsutfärdaren.")
              .x(286)
              .y(471)
              .appearance(new TextAppearance(8, TextStyle.BOLD))
              .pageIndex(1)
              .build());
  private static final LocalDateTime SIGNED_AT = LocalDateTime.of(2026, Month.NOVEMBER, 3, 14, 30);

  // The form's fields as common's DoiPdfGenerator names them, in the form's order.
  private static final String ERSATTER_TIDIGARE = "Ersätter tidigare";
  private static final String PERSON_NR = "Personnummer";
  private static final String EFTERNAMN = "Efternamn";
  private static final String FORNAMN = "Förnamn";
  private static final String BOSTADSADRESS = "Bostadsadress";
  private static final String POSTNUMMER = "Postnummer";
  private static final String POSTORT = "Postort";
  private static final String LAND = "Land om ej stadigvarande bosatt i Sverige";
  private static final String IDENTITETEN_STYRKT_GENOM = "Identiteten styrkt genom";
  private static final String DODSDATUM = "Dödsdatum år mån dag";
  private static final String DODSDATUM_SAKERT = "Säkert";
  private static final String DODSDATUM_EJ_SAKERT = "Ej Säkert";
  private static final String ANTRAFFAD_DOD = "Om dödsdatum ej säkert År mån dag anträffad död";
  private static final String KOMMUN = "Kommun om okänd dödsplats kommunen där kroppen påträffades";
  private static final String SJUKHUS = "Sjukhus";
  private static final String ORDINART_BOENDE = "Ordinärt boende";
  private static final String SARSKILT_BOENDE = "Särskilt boende";
  private static final String ANNAN_OKAND = "Annan/okänd";
  private static final String AVLIDET_INOM_28_DYGN = "Avlidet inom 28 dygn";
  private static final String OPERERAD_NEJ = "Opererad nej";
  private static final String OPERATION_UPPGIFT_SAKNAS = "Uppgift om operation saknas";
  private static final String OPERERAD_JA = "Opererad ja";
  private static final String OPERATIONSDATUM = "Operationsdatum år mån dag";
  private static final String OPERATION_ANLEDNING = "Tillstånd som föranledde ingreppet";
  private static final String OLYCKSFALL = "Olycksfall";
  private static final String AVSIKTLIGT_VALLAD = "Avsiktligt vållad av annan";
  private static final String SJALVMORD = "Självmord";
  private static final String OKLART = "Oklart om avsikt förelegat";
  private static final String FORGIFTNING_DATUM = "Datum för skadaförgiftning år mån dag";
  private static final String FORGIFTNING_UPPKOMMELSE =
      "Kort beskrivning av hur skadanförgiftningen uppkom utan att röja eventuellt andra"
          + " inblandades identiteter";
  private static final String UNDERSOKNING_FORE_DODEN = "Undersökning före döden";
  private static final String RATTSMEDICINSK_OBDUKTION = "Rättsmedicinsk obduktion";
  private static final String YTTRE_EFTER_DODEN = "Yttre efter döden";
  private static final String RATTSMEDICINSK_LIKBESIKTNING = "Rättsmedicinsk likbesiktning";
  private static final String KLINISK_OBDUKTION = "Klinisk obduktion";
  private static final String ORT_OCH_DATUM = "Ort och datum";
  private static final String LAKARENS_NAMN = "Läkarens efternamn och förnamn";
  private static final String BEFATTNING = "Befattning";
  private static final String TJANSTESTALLE = "Tjänsteställe";
  private static final String UTDELNINGSADRESS = "Utdelningsadress";
  private static final String POSTNUMMER_2 = "Postnummer_2";
  private static final String POSTORT_2 = "Postort_2";
  private static final String TELEFON = "Telefon inkl riktnummer";
  private static final String EPOST = "Epost";

  // The form's on-states: each box takes its own, and CPS rejects the other.
  private static final String ON = "On";
  private static final String JA = "Ja";
  private static final String OFF = "Off";
  private static final String HELVETICA = "/Helv 9 Tf 0 g";

  // A cause row's three boxes, Akut, Kronisk and Uppgift saknas, with one specification ticked.
  private static final List<String> AKUT_TICKED = List.of(JA, OFF, OFF);
  private static final List<String> KRONISK_TICKED = List.of(OFF, JA, OFF);
  private static final List<String> SAKNAS_TICKED = List.of(OFF, OFF, JA);
  private static final List<String> NONE_TICKED = List.of(OFF, OFF, OFF);

  // The 60 cause-of-death fields in the form's order: the terminal cause and its följd in rows
  // 1-4 of one table, the contributing causes in rows 1-8 of the next, whose debut dates and boxes
  // go on at index 5.
  private static final List<String> CAUSE_DESCRIPTIONS =
      Stream.concat(
              IntStream.rangeClosed(1, 4).mapToObj(DoiCpsPrintTest::terminal),
              IntStream.rangeClosed(1, 8).mapToObj(DoiCpsPrintTest::contributing))
          .toList();
  private static final List<String> CAUSE_DEBUTS =
      IntStream.rangeClosed(1, 12).mapToObj(DoiCpsPrintTest::debut).toList();
  private static final List<String> CAUSE_BOXES =
      IntStream.rangeClosed(1, 12).boxed().flatMap(index -> boxesOf(index).stream()).toList();

  private static final List<String> TEXT_FIELDS =
      List.of(
          PERSON_NR,
          EFTERNAMN,
          FORNAMN,
          BOSTADSADRESS,
          POSTNUMMER,
          POSTORT,
          LAND,
          IDENTITETEN_STYRKT_GENOM,
          DODSDATUM,
          ANTRAFFAD_DOD,
          KOMMUN,
          OPERATIONSDATUM,
          OPERATION_ANLEDNING,
          FORGIFTNING_DATUM,
          FORGIFTNING_UPPKOMMELSE,
          ORT_OCH_DATUM,
          LAKARENS_NAMN,
          BEFATTNING,
          TJANSTESTALLE,
          UTDELNINGSADRESS,
          POSTNUMMER_2,
          POSTORT_2,
          TELEFON,
          EPOST);
  private static final List<String> CHECKBOXES =
      List.of(
          ERSATTER_TIDIGARE,
          DODSDATUM_SAKERT,
          DODSDATUM_EJ_SAKERT,
          SJUKHUS,
          ORDINART_BOENDE,
          SARSKILT_BOENDE,
          ANNAN_OKAND,
          AVLIDET_INOM_28_DYGN,
          OPERERAD_NEJ,
          OPERATION_UPPGIFT_SAKNAS,
          OPERERAD_JA,
          OLYCKSFALL,
          AVSIKTLIGT_VALLAD,
          SJALVMORD,
          OKLART,
          UNDERSOKNING_FORE_DODEN,
          RATTSMEDICINSK_OBDUKTION,
          YTTRE_EFTER_DODEN,
          RATTSMEDICINSK_LIKBESIKTNING,
          KLINISK_OBDUKTION);
  // The grounds in the form's order: two columns of two boxes, then a fifth.
  private static final List<String> GRUND_FIELDS =
      List.of(
          UNDERSOKNING_FORE_DODEN,
          RATTSMEDICINSK_OBDUKTION,
          YTTRE_EFTER_DODEN,
          RATTSMEDICINSK_LIKBESIKTNING,
          KLINISK_OBDUKTION);
  private static final List<String> SIGNER_FIELDS =
      List.of(ORT_OCH_DATUM, LAKARENS_NAMN, BEFATTNING);
  private static final List<String> UNIT_FIELDS =
      List.of(TJANSTESTALLE, UTDELNINGSADRESS, POSTNUMMER_2, POSTORT_2, TELEFON, EPOST);
  private static final List<String> UNIT_VALUES =
      List.of(
          "Vårdenhet A, Vårdgivare A",
          "Storgatan 1",
          "12345",
          "Staden",
          "08-123456",
          "enhet@example.org");

  @Mock private IntygModuleRegistry moduleRegistry;
  @Mock private ModuleApi moduleApi;
  @Mock private CpsIntegration cpsIntegration;

  private DoiCpsPrint print;

  @BeforeEach
  void setUp() {
    print =
        new DoiCpsPrint(
            new CertificateModelReader(moduleRegistry), new DoiFieldGenerator(), cpsIntegration);
    ReflectionTestUtils.setField(print, "activeFrom", ACTIVE_FROM);
  }

  private static PrintRequest request() {
    return request(UtkastStatus.SIGNED);
  }

  private static PrintRequest request(UtkastStatus utkastStatus) {
    return request(utkastStatus, List.of(), ApplicationOrigin.WEBCERT, false);
  }

  private static PrintRequest request(
      UtkastStatus utkastStatus,
      List<Status> statuses,
      ApplicationOrigin origin,
      boolean employerCopy) {
    return new PrintRequest(
        "doi", "1.0", JSON_MODEL, statuses, origin, utkastStatus, employerCopy, List.of());
  }

  private static List<Status> revoked() {
    return List.of(
        new Status(CertificateState.SENT, "SOS", LocalDateTime.of(2026, Month.DECEMBER, 2, 9, 0)),
        new Status(
            CertificateState.CANCELLED,
            "HSVARD",
            LocalDateTime.of(2026, Month.DECEMBER, 2, 10, 0)));
  }

  private static Patient patient() {
    final Patient patient = new Patient();
    patient.setPersonId(Personnummer.createPersonnummer(PERSONNUMMER).orElseThrow());
    return patient;
  }

  // The patient alone: enough for a model of another type, which is never printed.
  private static GrundData grundData() {
    final GrundData grundData = new GrundData();
    grundData.setPatient(patient());
    return grundData;
  }

  // The tracer's certificate: two answers, a signer with a unit, and no signing date.
  private static DoiUtlatandeV1 certificate() {
    return unsetCertificateBuilder()
        .setIdentitetStyrkt("Körkort")
        .setDodsplatsKommun("Stockholm")
        .build();
  }

  // No answer, relation, grund or signing date; a unit and a care provider without a name.
  private static DoiUtlatandeV1.Builder unsetCertificateBuilder() {
    final Vardenhet unit = new Vardenhet();
    unit.setVardgivare(new Vardgivare());
    final HoSPersonal signer = new HoSPersonal();
    signer.setVardenhet(unit);
    final GrundData grundData = grundData();
    grundData.setSkapadAv(signer);
    return DoiUtlatandeV1.builder()
        .setId("certificate-id")
        .setTextVersion("1.0")
        .setGrundData(grundData);
  }

  // Every answer the field generator prints, each with a value of its own, an ERSATT relation
  // and a signing date.
  private static DoiUtlatandeV1.Builder fullCertificateBuilder() {
    final Patient patient = patient();
    patient.setEfternamn("Tolvansson");
    patient.setFornamn("Tolvan");
    patient.setPostadress("Svensons väg 12");
    patient.setPostnummer("11111");
    patient.setPostort("Mellanby");
    final GrundData grundData = new GrundData();
    grundData.setPatient(patient);
    grundData.setSkapadAv(signer());
    grundData.setSigneringsdatum(SIGNED_AT);
    grundData.setRelation(relation(RelationKod.ERSATT));
    return DoiUtlatandeV1.builder()
        .setId("certificate-id")
        .setTextVersion("1.0")
        .setGrundData(grundData)
        .setIdentitetStyrkt("Körkort")
        .setLand("Norge")
        .setDodsdatumSakert(Boolean.TRUE)
        .setDodsdatum(new InternalDate("2026-10-30"))
        .setAntraffatDodDatum(new InternalDate("2026-11-01"))
        .setDodsplatsKommun("Stockholm")
        .setDodsplatsBoende(DodsplatsBoende.SJUKHUS)
        .setBarn(Boolean.TRUE)
        .setOperation(OmOperation.JA)
        .setOperationDatum(new InternalDate("2026-10-20"))
        .setOperationAnledning("Höftfraktur")
        .setForgiftning(Boolean.TRUE)
        .setForgiftningOrsak(ForgiftningOrsak.SJALVMORD)
        .setForgiftningDatum(new InternalDate("2026-10-28"))
        .setForgiftningUppkommelse("Intag av läkemedel")
        .setGrunder(
            List.of(Dodsorsaksgrund.KLINISK_OBDUKTION, Dodsorsaksgrund.RATTSMEDICINSK_BESIKTNING))
        .setTerminalDodsorsak(cause("Hjärtinfarkt", "2026-10-29", Specifikation.PLOTSLIG))
        .setFoljd(
            List.of(
                cause("Kranskärlsskleros", "2020-03-01", Specifikation.KRONISK),
                cause("Hypertoni", "2015-06", Specifikation.UPPGIFT_SAKNAS),
                cause("Fetma", "2010", Specifikation.PLOTSLIG)))
        .setBidragandeSjukdomar(
            List.of(
                cause("Diabetes mellitus typ 2", "2012-04-01", Specifikation.KRONISK),
                cause("Lunginflammation", "2026-10-15", Specifikation.PLOTSLIG),
                cause("KOL", "2016", Specifikation.UPPGIFT_SAKNAS),
                cause("Kronisk njursvikt", "2018-09", Specifikation.KRONISK),
                cause("Höftfraktur", "2026-10-19", Specifikation.PLOTSLIG),
                cause("Demens", "2019-11-02", Specifikation.UPPGIFT_SAKNAS),
                cause("Förmaksflimmer", "2021-02", Specifikation.KRONISK),
                cause("Urinvägsinfektion", "2026-10-25", Specifikation.PLOTSLIG)));
  }

  private static Dodsorsak cause(String description, String debut, Specifikation specifikation) {
    return Dodsorsak.create(
        description, debut == null ? null : new InternalDate(debut), specifikation);
  }

  private static String terminal(int row) {
    return "Den terminala dödsorsaken var_" + row;
  }

  // common's ID, with no separator before Row.
  private static String contributing(int row) {
    return "Andra sjukdomar eller skador som bidragit till dödsfalletRow" + row;
  }

  private static String debut(int index) {
    return "Ungefärlig debut år mån dag_" + index;
  }

  // Akut, Kronisk and Uppgift saknas at one index.
  private static List<String> boxesOf(int index) {
    return List.of("Akut_" + index, "Kronisk_" + index, "Uppgift saknas_" + index);
  }

  // A cause row's five fields in the form's order: its description, its debut and its boxes.
  private static List<String> rowOf(String descriptionId, int index) {
    return Stream.concat(Stream.of(descriptionId, debut(index)), boxesOf(index).stream()).toList();
  }

  private static void putRow(
      Map<String, PdfField> expected,
      String descriptionId,
      int index,
      String description,
      String debut,
      List<String> boxes) {
    expected.put(descriptionId, text(description));
    expected.put(debut(index), text(debut));
    final List<String> boxIds = boxesOf(index);
    for (int box = 0; box < boxIds.size(); box++) {
      expected.put(boxIds.get(box), box(boxes.get(box)));
    }
  }

  private static HoSPersonal signer() {
    final Vardenhet unit = new Vardenhet();
    unit.setEnhetsnamn("Vårdenhet A");
    unit.setPostadress("Storgatan 1");
    unit.setPostnummer("12345");
    unit.setPostort("Staden");
    unit.setTelefonnummer("08-123456");
    unit.setEpost("enhet@example.org");
    unit.setVardgivare(careProvider("Vårdgivare A"));
    final HoSPersonal signer = new HoSPersonal();
    signer.setFullstandigtNamn("Ajla Doktor");
    // The codes differ from the descriptions, so only getBefattningarAsCode() yields the codes.
    signer.getBefattningsKoder().addAll(List.of(title("203090"), title("204010")));
    signer.getBefattningar().addAll(List.of("Befattning 203090", "Befattning 204010"));
    signer.setVardenhet(unit);
    return signer;
  }

  private static Vardgivare careProvider(String name) {
    final Vardgivare careProvider = new Vardgivare();
    careProvider.setVardgivarnamn(name);
    return careProvider;
  }

  private static PaTitle title(String code) {
    final PaTitle title = new PaTitle();
    title.setKod(code);
    title.setKlartext("Befattning " + code);
    return title;
  }

  private static Relation relation(RelationKod kod) {
    final Relation relation = new Relation();
    relation.setRelationKod(kod);
    return relation;
  }

  private static PdfField text(String value) {
    return new PdfField(value, -8, HELVETICA, null, false);
  }

  private static PdfField box(String state) {
    return new PdfField(state, null, null, null, false);
  }

  private void givenCertificate(Utlatande utlatande) throws Exception {
    when(moduleRegistry.getModuleApi("doi", "1.0")).thenReturn(moduleApi);
    when(moduleApi.getUtlatandeFromJson(JSON_MODEL)).thenReturn(utlatande);
  }

  private CpsPrintRequest printAndCaptureRequest() throws Exception {
    return printAndCaptureRequest(request());
  }

  private CpsPrintRequest printAndCaptureRequest(PrintRequest request) throws Exception {
    givenCertificate(certificate());
    return captureRequest(request);
  }

  private CpsPrintRequest printAndCaptureRequest(DoiUtlatandeV1 certificate) throws Exception {
    givenCertificate(certificate);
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

  private static List<String> valuesOf(CpsPrintRequest sent, List<String> fieldIds) {
    return fieldIds.stream().map(id -> valueOf(sent, id)).toList();
  }

  // Each field's offset and appearance, one pair per field.
  private static List<List<Object>> layoutsOf(CpsPrintRequest sent, List<String> fieldIds) {
    return fieldIds.stream()
        .map(id -> sent.fields().get(id))
        .map(field -> Arrays.<Object>asList(field.offset(), field.appearance()))
        .toList();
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
  void shouldHandleDoiVersion10() {
    assertEquals(List.of("doi", "1.0"), List.of(print.certificateType(), print.version()));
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
  void shouldSendTheDoiTemplateBase64Encoded() throws Exception {
    final byte[] template = resource(TEMPLATE);

    final CpsPrintRequest sent = printAndCaptureRequest();

    assertArrayEquals(template, Base64.getDecoder().decode(sent.template()));
  }

  // The 104 fields of common's DoiPdfGenerator, in the form's order. The personnummer is one
  // field, whose widgets on pages 1 and 2 both show the value.
  @Test
  void shouldFillEveryFieldInFormOrder() throws Exception {
    final Map<String, PdfField> expected = new LinkedHashMap<>();
    expected.put(ERSATTER_TIDIGARE, box(ON));
    expected.put(PERSON_NR, text(PERSONNUMMER));
    expected.put(EFTERNAMN, text("Tolvansson"));
    expected.put(FORNAMN, text("Tolvan"));
    expected.put(BOSTADSADRESS, text("Svensons väg 12"));
    expected.put(POSTNUMMER, text("11111"));
    expected.put(POSTORT, text("Mellanby"));
    expected.put(LAND, text("Norge"));
    expected.put(IDENTITETEN_STYRKT_GENOM, text("Körkort"));
    expected.put(DODSDATUM, text("2026-10-30"));
    expected.put(DODSDATUM_SAKERT, box(ON));
    expected.put(DODSDATUM_EJ_SAKERT, box(OFF));
    expected.put(ANTRAFFAD_DOD, text("2026-11-01"));
    expected.put(KOMMUN, text("Stockholm"));
    expected.put(SJUKHUS, box(JA));
    expected.put(ORDINART_BOENDE, box(OFF));
    expected.put(SARSKILT_BOENDE, box(OFF));
    expected.put(ANNAN_OKAND, box(OFF));
    expected.put(AVLIDET_INOM_28_DYGN, box(ON));
    putRow(expected, terminal(1), 1, "Hjärtinfarkt", "2026-10-29", AKUT_TICKED);
    putRow(expected, terminal(2), 2, "Kranskärlsskleros", "2020-03-01", KRONISK_TICKED);
    putRow(expected, terminal(3), 3, "Hypertoni", "2015-06", SAKNAS_TICKED);
    putRow(expected, terminal(4), 4, "Fetma", "2010", AKUT_TICKED);
    putRow(expected, contributing(1), 5, "Diabetes mellitus typ 2", "2012-04-01", KRONISK_TICKED);
    putRow(expected, contributing(2), 6, "Lunginflammation", "2026-10-15", AKUT_TICKED);
    putRow(expected, contributing(3), 7, "KOL", "2016", SAKNAS_TICKED);
    putRow(expected, contributing(4), 8, "Kronisk njursvikt", "2018-09", KRONISK_TICKED);
    putRow(expected, contributing(5), 9, "Höftfraktur", "2026-10-19", AKUT_TICKED);
    putRow(expected, contributing(6), 10, "Demens", "2019-11-02", SAKNAS_TICKED);
    putRow(expected, contributing(7), 11, "Förmaksflimmer", "2021-02", KRONISK_TICKED);
    putRow(expected, contributing(8), 12, "Urinvägsinfektion", "2026-10-25", AKUT_TICKED);
    expected.put(OPERERAD_NEJ, box(OFF));
    expected.put(OPERATION_UPPGIFT_SAKNAS, box(OFF));
    expected.put(OPERERAD_JA, box(ON));
    expected.put(OPERATIONSDATUM, text("2026-10-20"));
    expected.put(OPERATION_ANLEDNING, text("Höftfraktur"));
    expected.put(OLYCKSFALL, box(OFF));
    expected.put(AVSIKTLIGT_VALLAD, box(OFF));
    expected.put(SJALVMORD, box(JA));
    expected.put(OKLART, box(OFF));
    expected.put(FORGIFTNING_DATUM, text("2026-10-28"));
    expected.put(FORGIFTNING_UPPKOMMELSE, text("Intag av läkemedel"));
    expected.put(UNDERSOKNING_FORE_DODEN, box(OFF));
    expected.put(RATTSMEDICINSK_OBDUKTION, box(OFF));
    expected.put(YTTRE_EFTER_DODEN, box(OFF));
    expected.put(RATTSMEDICINSK_LIKBESIKTNING, box(JA));
    expected.put(KLINISK_OBDUKTION, box(JA));
    expected.put(ORT_OCH_DATUM, text("2026-11-03"));
    expected.put(LAKARENS_NAMN, text("Ajla Doktor"));
    expected.put(BEFATTNING, text("203090, 204010"));
    expected.put(TJANSTESTALLE, text("Vårdenhet A, Vårdgivare A"));
    expected.put(UTDELNINGSADRESS, text("Storgatan 1"));
    expected.put(POSTNUMMER_2, text("12345"));
    expected.put(POSTORT_2, text("Staden"));
    expected.put(TELEFON, text("08-123456"));
    expected.put(EPOST, text("enhet@example.org"));

    final CpsPrintRequest sent = printAndCaptureRequest(fullCertificateBuilder().build());

    // Map.equals ignores the order, so the keys are compared as lists as well: the expected
    // map is built in the form's order.
    assertEquals(expected, sent.fields());
    assertEquals(new ArrayList<>(expected.keySet()), new ArrayList<>(sent.fields().keySet()));
  }

  // The personnummer cannot be unset, and Tjänsteställe joins two empty names. Every cause row is
  // sent, empty, though the certificate has no cause.
  @Test
  void shouldSendEmptyValuesForAnUnsetCertificate() throws Exception {
    final List<String> emptyTextFields =
        Stream.of(
                TEXT_FIELDS.stream()
                    .filter(id -> !id.equals(PERSON_NR) && !id.equals(TJANSTESTALLE)),
                CAUSE_DESCRIPTIONS.stream(),
                CAUSE_DEBUTS.stream())
            .flatMap(ids -> ids)
            .toList();
    final List<String> checkboxes =
        Stream.concat(CHECKBOXES.stream(), CAUSE_BOXES.stream()).toList();

    final CpsPrintRequest sent = printAndCaptureRequest(unsetCertificateBuilder().build());

    assertEquals(
        List.of(
            104,
            Collections.nCopies(56, OFF),
            List.of(PERSONNUMMER, ", "),
            Collections.nCopies(46, "")),
        List.of(
            sent.fields().size(),
            valuesOf(sent, checkboxes),
            valuesOf(sent, List.of(PERSON_NR, TJANSTESTALLE)),
            valuesOf(sent, emptyTextFields)));
  }

  // A description up to its row's length at the appearance of every other text field.
  @Test
  void shouldSendEachTextFieldAtItsAppearanceAndNoCheckboxAnAppearance() throws Exception {
    final List<String> textFields =
        Stream.of(TEXT_FIELDS, CAUSE_DEBUTS, CAUSE_DESCRIPTIONS).flatMap(List::stream).toList();
    final List<String> checkboxes =
        Stream.concat(CHECKBOXES.stream(), CAUSE_BOXES.stream()).toList();

    final CpsPrintRequest sent = printAndCaptureRequest(fullCertificateBuilder().build());

    assertEquals(
        List.of(
            Collections.nCopies(48, Arrays.<Object>asList(-8, HELVETICA)),
            Collections.nCopies(56, Arrays.<Object>asList(null, null))),
        List.of(layoutsOf(sent, textFields), layoutsOf(sent, checkboxes)));
  }

  @ParameterizedTest
  @CsvSource({
    "PLOTSLIG, Ja, Off, Off",
    "KRONISK, Off, Ja, Off",
    "UPPGIFT_SAKNAS, Off, Off, Ja",
    ", Off, Off, Off"
  })
  void shouldTickTheSpecification(
      Specifikation specifikation, String akut, String kronisk, String saknas) throws Exception {
    final CpsPrintRequest sent =
        printAndCaptureRequest(
            unsetCertificateBuilder()
                .setTerminalDodsorsak(cause("Hjärtinfarkt", "2026-10-29", specifikation))
                .build());

    assertEquals(List.of(akut, kronisk, saknas), valuesOf(sent, boxesOf(1)));
  }

  // Contributing row 3 is index 7. The rows before it have no specification, so a box read from
  // or ticked at a neighbouring row shows.
  @ParameterizedTest
  @CsvSource({
    "PLOTSLIG, Ja, Off, Off",
    "KRONISK, Off, Ja, Off",
    "UPPGIFT_SAKNAS, Off, Off, Ja",
    ", Off, Off, Off"
  })
  void shouldTickTheSpecificationOfAContributingCause(
      Specifikation specifikation, String akut, String kronisk, String saknas) throws Exception {
    final CpsPrintRequest sent =
        printAndCaptureRequest(
            unsetCertificateBuilder()
                .setBidragandeSjukdomar(
                    List.of(
                        cause("Diabetes mellitus typ 2", "2012-04-01", null),
                        cause("Lunginflammation", "2026-10-15", null),
                        cause("KOL", "2016", specifikation)))
                .build());

    assertEquals(
        List.of(NONE_TICKED, List.of(akut, kronisk, saknas), NONE_TICKED),
        List.of(
            valuesOf(sent, boxesOf(6)), valuesOf(sent, boxesOf(7)), valuesOf(sent, boxesOf(8))));
  }

  @Test
  void shouldFillAShortFoljdListAndLeaveTheOtherRowsEmpty() throws Exception {
    final CpsPrintRequest sent =
        printAndCaptureRequest(
            unsetCertificateBuilder()
                .setFoljd(List.of(cause("Kranskärlsskleros", "2020-03-01", Specifikation.KRONISK)))
                .build());

    assertEquals(
        List.of(
            List.of("Kranskärlsskleros", "2020-03-01", OFF, JA, OFF),
            List.of("", "", OFF, OFF, OFF),
            List.of("", "", OFF, OFF, OFF)),
        List.of(
            valuesOf(sent, rowOf(terminal(2), 2)),
            valuesOf(sent, rowOf(terminal(3), 3)),
            valuesOf(sent, rowOf(terminal(4), 4))));
  }

  @Test
  void shouldSendACauseWithoutDescriptionOrDateEmpty() throws Exception {
    final CpsPrintRequest sent =
        printAndCaptureRequest(
            unsetCertificateBuilder()
                .setTerminalDodsorsak(cause(null, null, Specifikation.UPPGIFT_SAKNAS))
                .build());

    assertEquals(List.of("", "", OFF, OFF, JA), valuesOf(sent, rowOf(terminal(1), 1)));
  }

  // The validator flags a draft with more than 3 följd or 8 contributing causes, but the draft
  // holds them, and the form has no row for the rest.
  @Test
  void shouldPrintOnlyTheFormsRowsOfALongerList() throws Exception {
    final CpsPrintRequest sent =
        printAndCaptureRequest(
            unsetCertificateBuilder()
                .setFoljd(
                    IntStream.rangeClosed(1, 4)
                        .mapToObj(n -> cause("Följd " + n, null, null))
                        .toList())
                .setBidragandeSjukdomar(
                    IntStream.rangeClosed(1, 9)
                        .mapToObj(n -> cause("Bidragande " + n, null, null))
                        .toList())
                .build());

    assertEquals(
        List.of(104, "Följd 3", "Bidragande 8"),
        List.of(sent.fields().size(), valueOf(sent, terminal(4)), valueOf(sent, contributing(8))));
  }

  // The last length of a kind's first two sizes and the first length above each, each size with
  // the offset that keeps the box's height, 1 - round(size).
  @ParameterizedTest
  @CsvSource({
    "TERMINAL, 48, Den terminala dödsorsaken var_1, -8, /Helv 9 Tf 0 g",
    "TERMINAL, 49, Den terminala dödsorsaken var_1, -7, /Helv 8 Tf 0 g",
    "TERMINAL, 81, Den terminala dödsorsaken var_1, -7, /Helv 8 Tf 0 g",
    "TERMINAL, 82, Den terminala dödsorsaken var_1, -5, /Helv 6 Tf 0 g",
    "FOLJD, 24, Den terminala dödsorsaken var_2, -8, /Helv 9 Tf 0 g",
    "FOLJD, 25, Den terminala dödsorsaken var_2, -5, /Helv 6 Tf 0 g",
    "FOLJD, 74, Den terminala dödsorsaken var_2, -5, /Helv 6 Tf 0 g",
    "FOLJD, 75, Den terminala dödsorsaken var_2, -5, /Helv 5.5 Tf 0 g",
    "CONTRIBUTING, 28, Andra sjukdomar eller skador som bidragit till dödsfalletRow1, -8,"
        + " /Helv 9 Tf 0 g",
    "CONTRIBUTING, 29, Andra sjukdomar eller skador som bidragit till dödsfalletRow1, -7,"
        + " /Helv 8 Tf 0 g",
    "CONTRIBUTING, 31, Andra sjukdomar eller skador som bidragit till dödsfalletRow1, -7,"
        + " /Helv 8 Tf 0 g",
    "CONTRIBUTING, 32, Andra sjukdomar eller skador som bidragit till dödsfalletRow1, -6,"
        + " /Helv 6.75 Tf 0 g"
  })
  void shouldSizeADescriptionByItsLength(
      String rowKind, int length, String fieldId, int offset, String appearance) throws Exception {
    final String description = "A".repeat(length);

    final CpsPrintRequest sent =
        printAndCaptureRequest(certificateWithDescription(rowKind, description));

    assertEquals(
        List.of(description, offset, appearance),
        Arrays.asList(
            valueOf(sent, fieldId),
            sent.fields().get(fieldId).offset(),
            sent.fields().get(fieldId).appearance()));
  }

  private static DoiUtlatandeV1 certificateWithDescription(String rowKind, String description) {
    final Dodsorsak cause = cause(description, null, null);
    final DoiUtlatandeV1.Builder builder = unsetCertificateBuilder();
    return switch (rowKind) {
      case "TERMINAL" -> builder.setTerminalDodsorsak(cause).build();
      case "FOLJD" -> builder.setFoljd(List.of(cause)).build();
      default -> builder.setBidragandeSjukdomar(List.of(cause)).build();
    };
  }

  // common prints InternalDate.getDate() as written, a partial date included.
  @ParameterizedTest
  @ValueSource(strings = {"2020-01-15", "2020-01", "2020"})
  void shouldSendTheDebutDateAsWritten(String debut) throws Exception {
    final CpsPrintRequest sent =
        printAndCaptureRequest(
            unsetCertificateBuilder()
                .setTerminalDodsorsak(cause("Hjärtinfarkt", debut, null))
                .build());

    assertEquals(debut, valueOf(sent, debut(1)));
  }

  @ParameterizedTest
  @CsvSource({"true, On, Off", "false, Off, On", ", Off, Off"})
  void shouldTickSakertOrEjSakert(Boolean sakert, String sakertBox, String ejSakertBox)
      throws Exception {
    final CpsPrintRequest sent =
        printAndCaptureRequest(unsetCertificateBuilder().setDodsdatumSakert(sakert).build());

    assertEquals(
        List.of(sakertBox, ejSakertBox),
        valuesOf(sent, List.of(DODSDATUM_SAKERT, DODSDATUM_EJ_SAKERT)));
  }

  @ParameterizedTest
  @CsvSource({
    "SJUKHUS, Ja, Off, Off, Off",
    "ORDINART_BOENDE, Off, Ja, Off, Off",
    "SARSKILT_BOENDE, Off, Off, On, Off",
    "ANNAN, Off, Off, Off, On",
    ", Off, Off, Off, Off"
  })
  void shouldTickTheDodsplatsBoende(
      DodsplatsBoende boende, String sjukhus, String ordinart, String sarskilt, String annan)
      throws Exception {
    final CpsPrintRequest sent =
        printAndCaptureRequest(unsetCertificateBuilder().setDodsplatsBoende(boende).build());

    assertEquals(
        List.of(sjukhus, ordinart, sarskilt, annan),
        valuesOf(sent, List.of(SJUKHUS, ORDINART_BOENDE, SARSKILT_BOENDE, ANNAN_OKAND)));
  }

  @ParameterizedTest
  @CsvSource({"true, On", "false, Off", ", Off"})
  void shouldTickAvlidetInom28DygnOnlyForABarn(Boolean barn, String avlidet) throws Exception {
    final CpsPrintRequest sent =
        printAndCaptureRequest(unsetCertificateBuilder().setBarn(barn).build());

    assertEquals(avlidet, valueOf(sent, AVLIDET_INOM_28_DYGN));
  }

  @ParameterizedTest
  @CsvSource({"ERSATT, On", "KOMPLT, Off", ", Off"})
  void shouldTickErsatterTidigareOnlyForAnErsattRelation(RelationKod kod, String ersatter)
      throws Exception {
    final DoiUtlatandeV1 certificate = unsetCertificateBuilder().build();
    certificate.getGrundData().setRelation(kod == null ? null : relation(kod));

    final CpsPrintRequest sent = printAndCaptureRequest(certificate);

    assertEquals(ersatter, valueOf(sent, ERSATTER_TIDIGARE));
  }

  @ParameterizedTest
  @CsvSource({
    "JA, On, Off, Off",
    "NEJ, Off, On, Off",
    "UPPGIFT_SAKNAS, Off, Off, On",
    ", Off, Off, Off"
  })
  void shouldTickTheOperation(OmOperation operation, String ja, String nej, String saknas)
      throws Exception {
    final CpsPrintRequest sent =
        printAndCaptureRequest(unsetCertificateBuilder().setOperation(operation).build());

    assertEquals(
        List.of(ja, nej, saknas),
        valuesOf(sent, List.of(OPERERAD_JA, OPERERAD_NEJ, OPERATION_UPPGIFT_SAKNAS)));
  }

  @ParameterizedTest
  @CsvSource({
    "OLYCKSFALL, Ja, Off, Off, Off",
    "SJALVMORD, Off, Ja, Off, Off",
    "AVSIKTLIGT_VALLAD, Off, Off, Ja, Off",
    "OKLART, Off, Off, Off, Ja",
    ", Off, Off, Off, Off"
  })
  void shouldTickTheForgiftningOrsak(
      ForgiftningOrsak orsak, String olycksfall, String sjalvmord, String vallad, String oklart)
      throws Exception {
    final CpsPrintRequest sent =
        printAndCaptureRequest(unsetCertificateBuilder().setForgiftningOrsak(orsak).build());

    assertEquals(
        List.of(olycksfall, sjalvmord, vallad, oklart),
        valuesOf(sent, List.of(OLYCKSFALL, SJALVMORD, AVSIKTLIGT_VALLAD, OKLART)));
  }

  // The columns follow GRUND_FIELDS: före döden, rättsmedicinsk obduktion, yttre efter döden,
  // rättsmedicinsk likbesiktning, klinisk obduktion.
  @ParameterizedTest
  @CsvSource({
    "UNDERSOKNING_FORE_DODEN, Ja, Off, Off, Off, Off",
    "RATTSMEDICINSK_OBDUKTION, Off, Ja, Off, Off, Off",
    "UNDERSOKNING_EFTER_DODEN, Off, Off, Ja, Off, Off",
    "RATTSMEDICINSK_BESIKTNING, Off, Off, Off, Ja, Off",
    "KLINISK_OBDUKTION, Off, Off, Off, Off, Ja"
  })
  void shouldTickEachGrundAlone(
      Dodsorsaksgrund grund,
      String foreDoden,
      String rattsmedicinskObduktion,
      String efterDoden,
      String likbesiktning,
      String kliniskObduktion)
      throws Exception {
    final CpsPrintRequest sent =
        printAndCaptureRequest(unsetCertificateBuilder().setGrunder(List.of(grund)).build());

    assertEquals(
        List.of(foreDoden, rattsmedicinskObduktion, efterDoden, likbesiktning, kliniskObduktion),
        valuesOf(sent, GRUND_FIELDS));
  }

  @Test
  void shouldTickEveryGrundOfTheList() throws Exception {
    final CpsPrintRequest sent =
        printAndCaptureRequest(
            unsetCertificateBuilder().setGrunder(List.of(Dodsorsaksgrund.values())).build());

    assertEquals(Collections.nCopies(5, JA), valuesOf(sent, GRUND_FIELDS));
  }

  @Test
  void shouldLeaveTheSignerBlankWithoutASigningDate() throws Exception {
    final DoiUtlatandeV1 certificate = fullCertificateBuilder().build();
    certificate.getGrundData().setSigneringsdatum(null);

    final CpsPrintRequest sent = printAndCaptureRequest(certificate);

    assertEquals(
        List.of(List.of("", "", ""), UNIT_VALUES),
        List.of(valuesOf(sent, SIGNER_FIELDS), valuesOf(sent, UNIT_FIELDS)));
  }

  @ParameterizedTest
  @CsvSource({
    "Vårdenhet A, Vårdgivare A, 'Vårdenhet A, Vårdgivare A'",
    ", Vårdgivare A, ', Vårdgivare A'",
    "Vårdenhet A, , 'Vårdenhet A, '"
  })
  void shouldJoinTheCareUnitAndCareProviderInTjanstestalle(
      String enhetsnamn, String vardgivarnamn, String tjanstestalle) throws Exception {
    final DoiUtlatandeV1 certificate = unsetCertificateBuilder().build();
    final Vardenhet unit = certificate.getGrundData().getSkapadAv().getVardenhet();
    unit.setEnhetsnamn(enhetsnamn);
    unit.getVardgivare().setVardgivarnamn(vardgivarnamn);

    final CpsPrintRequest sent = printAndCaptureRequest(certificate);

    assertEquals(tjanstestalle, valueOf(sent, TJANSTESTALLE));
  }

  @Test
  void shouldSendNeitherPersonIdNorOverflowPageIndex() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(
        Arrays.asList(null, null),
        Arrays.asList(sent.metadata().personId(), sent.metadata().overflowPageIndex()));
  }

  @Test
  void shouldSetTheAccessibilityTitleCpsRequires() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals("Dödsorsaksintyg", sent.metadata().accessibilityMetadata().title());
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
        printAndCaptureRequest(
            request(UtkastStatus.SIGNED, revoked(), ApplicationOrigin.WEBCERT, false));

    assertEquals(
        List.of(new PdfWatermark("MAKULERAT"), MARGIN_TEXT, ELECTRONIC_COPY),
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
  void shouldPutTheElectronicCopyTextInTheSignatureBoxForASignedCertificate() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(ELECTRONIC_COPY, sent.metadata().customTexts());
  }

  @Test
  void shouldReturnTheCpsPdfWithTheDodsorsaksintygFilename() throws Exception {
    givenCertificate(certificate());
    when(cpsIntegration.print(any())).thenReturn(PDF_DATA);

    final PrintResult result = print.print(request());

    assertArrayEquals(PDF_DATA, result.pdfData());
    assertTrue(
        result.filename().matches("dodsorsaksintyg_\\d{2}-\\d{2}-\\d{2}_\\d{4}\\.pdf"),
        result.filename());
  }

  @ParameterizedTest
  @EnumSource(value = ApplicationOrigin.class, mode = EnumSource.Mode.EXCLUDE, names = "WEBCERT")
  void shouldNotPrintForAnOriginOtherThanWebcert(ApplicationOrigin origin) {
    final PrintRequest request = request(UtkastStatus.SIGNED, List.of(), origin, false);

    assertThrows(PrintException.class, () -> print.print(request));
    verifyNoInteractions(moduleRegistry, cpsIntegration);
  }

  @Test
  void shouldNotPrintAnEmployerCopy() {
    final PrintRequest request =
        request(UtkastStatus.SIGNED, List.of(), ApplicationOrigin.WEBCERT, true);

    assertThrows(PrintException.class, () -> print.print(request));
    verifyNoInteractions(moduleRegistry, cpsIntegration);
  }

  @Test
  void shouldWrapAModuleExceptionInAPrintException() throws Exception {
    when(moduleRegistry.getModuleApi("doi", "1.0")).thenReturn(moduleApi);
    when(moduleApi.getUtlatandeFromJson(JSON_MODEL)).thenThrow(new ModuleException("broken model"));
    final PrintRequest request = request();

    final PrintException thrown = assertThrows(PrintException.class, () -> print.print(request));

    assertInstanceOf(ModuleException.class, thrown.getCause());
  }

  // A dödsbevis, the other SoS type, where a dödsorsaksintyg is expected.
  @Test
  void shouldFailForAModelOfAnotherType() throws Exception {
    givenCertificate(
        DbUtlatandeV1.builder()
            .setId("certificate-id")
            .setTextVersion("1.0")
            .setGrundData(grundData())
            .build());
    final PrintRequest request = request();

    final PrintException thrown = assertThrows(PrintException.class, () -> print.print(request));

    assertInstanceOf(IllegalStateException.class, thrown.getCause());
  }
}
