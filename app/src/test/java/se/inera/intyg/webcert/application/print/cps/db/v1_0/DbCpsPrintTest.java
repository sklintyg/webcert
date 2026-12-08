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
package se.inera.intyg.webcert.application.print.cps.db.v1_0;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import se.inera.intyg.common.db.model.internal.Undersokning;
import se.inera.intyg.common.db.v1.model.internal.DbUtlatandeV1;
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
import se.inera.intyg.webcert.application.print.cps.port.PdfText;
import se.inera.intyg.webcert.application.print.cps.port.PdfWatermark;
import se.inera.intyg.webcert.application.print.cps.port.TextAppearance;
import se.inera.intyg.webcert.application.print.cps.port.TextStyle;

@ExtendWith(MockitoExtension.class)
class DbCpsPrintTest {

  private static final LocalDateTime ACTIVE_FROM = LocalDateTime.of(2026, Month.DECEMBER, 1, 0, 0);
  private static final String JSON_MODEL = "{\"id\":\"certificate-id\"}";
  private static final String PERSONNUMMER = "191212121212";
  private static final byte[] PDF_DATA = {1, 2, 3};
  private static final String TEMPLATE = "/print/templates/db/v1_0/db_v1.0.pdf";
  private static final String MARGIN_TEXT =
      "Intygs-ID: certificate-id. Intyget är utskrivet från Webcert";
  private static final List<PdfText> ELECTRONIC_COPY =
      List.of(
          PdfText.builder()
              .value("Detta är en utskrift av ett elektroniskt intyg.")
              .x(286)
              .y(165.5f)
              .appearance(new TextAppearance(8, TextStyle.BOLD))
              .pageIndex(0)
              .build(),
          PdfText.builder()
              .value("Intyget har signerats elektroniskt av intygsutfärdaren.")
              .x(286)
              .y(157.5f)
              .appearance(new TextAppearance(8, TextStyle.BOLD))
              .pageIndex(0)
              .build());
  private static final LocalDateTime SIGNED_AT = LocalDateTime.of(2026, Month.NOVEMBER, 3, 14, 30);

  // The form's fields as common's DbPdfGenerator names them, in the form's order.
  private static final String ERSATTER_TIDIGARE = "Ersätter tidigare";
  private static final String PERSON_NR = "Personnummersamordningsnummer 12 siffror";
  private static final String EFTERNAMN = "Efternamn";
  private static final String FORNAMN = "Förnamn";
  private static final String BOSTADSADRESS = "Bostadsadress";
  private static final String POSTNUMMER = "Postnummer";
  private static final String POSTORT = "Postort";
  private static final String IDENTITETEN_STYRKT_GENOM = "Identiteten styrkt genom";
  private static final String DODSDATUM = "År mån dag dödsdatum";
  private static final String DODSDATUM_SAKERT = "Säkert";
  private static final String DODSDATUM_EJ_SAKERT = "Ej säkert";
  private static final String ANTRAFFAD_DOD = "År mån dag Om dödsdatum";
  private static final String KOMMUN = "Kommun om okänd dödsplats kommunen där kroppen påträffades";
  private static final String SJUKHUS = "Sjukhus";
  private static final String ORDINART_BOENDE = "Ordinärt boende";
  private static final String SARSKILT_BOENDE = "Särskild boende";
  private static final String ANNAN_OKAND = "Annan/okänd";
  private static final String AVLIDIT = "Avlidit";
  private static final String JA_IMPLANTAT = "Ja";
  private static final String NEJ_IMPLANTAT = "Nej";
  private static final String JA_IMPLANTAT_AVLAGSNAT = "Ja implantat";
  private static final String NEJ_IMPLANTAT_AVLAGSNAT = "nej implantat";
  private static final String YTTRE_JA = "Yttre Ja";
  private static final String YTTRE_NEJ = "Yttre nej";
  private static final String YTTRE_DATUM = "År mån dag Yttre";
  private static final String YTTRE_SKA_GORAS = "Yttre Nej, rättsmedicinsk";
  private static final String POLISANMALAN_JA = "Polisanmälan Ja";
  private static final String POLISANMALAN_NEJ = "Polisanmälan_nej";
  private static final String ORT_OCH_DATUM = "Ort och datum";
  private static final String LAKARENS_NAMN = "Läkarens efternamn och förnamn";
  private static final String BEFATTNING = "Befattning";
  private static final String TJANSTESTALLE = "Tjänsteställe";
  private static final String UTDELNINGSADRESS = "Utdelningsadress";
  private static final String POSTNUMMER_2 = "Postnummer_2";
  private static final String POSTORT_2 = "Postort_2";
  private static final String TELEFON = "Telefon inkl riktnummer";
  private static final String EPOST = "Epost";

  private static final List<String> CHECKBOXES =
      List.of(
          ERSATTER_TIDIGARE,
          DODSDATUM_SAKERT,
          DODSDATUM_EJ_SAKERT,
          SJUKHUS,
          ORDINART_BOENDE,
          SARSKILT_BOENDE,
          ANNAN_OKAND,
          AVLIDIT,
          JA_IMPLANTAT,
          NEJ_IMPLANTAT,
          JA_IMPLANTAT_AVLAGSNAT,
          NEJ_IMPLANTAT_AVLAGSNAT,
          YTTRE_JA,
          YTTRE_NEJ,
          YTTRE_SKA_GORAS,
          POLISANMALAN_JA,
          POLISANMALAN_NEJ);
  // Each text field, in the form's order, and its offset: -8, the one CPS draws without stretching.
  private static final Map<String, Integer> TEXT_OFFSETS = textOffsets();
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

  private DbCpsPrint print;

  @BeforeEach
  void setUp() {
    print =
        new DbCpsPrint(
            new CertificateModelReader(moduleRegistry), new DbFieldGenerator(), cpsIntegration);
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
        "db", "1.0", JSON_MODEL, statuses, origin, utkastStatus, employerCopy, List.of());
  }

  private static List<Status> revoked() {
    return List.of(
        new Status(CertificateState.SENT, "SKV", LocalDateTime.of(2026, Month.DECEMBER, 2, 9, 0)),
        new Status(
            CertificateState.CANCELLED,
            "HSVARD",
            LocalDateTime.of(2026, Month.DECEMBER, 2, 10, 0)));
  }

  private static Map<String, Integer> textOffsets() {
    final Map<String, Integer> offsets = new LinkedHashMap<>();
    offsets.put(PERSON_NR, -8);
    offsets.put(EFTERNAMN, -8);
    offsets.put(FORNAMN, -8);
    offsets.put(BOSTADSADRESS, -8);
    offsets.put(POSTNUMMER, -8);
    offsets.put(POSTORT, -8);
    offsets.put(IDENTITETEN_STYRKT_GENOM, -8);
    offsets.put(DODSDATUM, -8);
    offsets.put(ANTRAFFAD_DOD, -8);
    offsets.put(KOMMUN, -8);
    offsets.put(YTTRE_DATUM, -8);
    offsets.put(ORT_OCH_DATUM, -8);
    offsets.put(LAKARENS_NAMN, -8);
    offsets.put(BEFATTNING, -8);
    offsets.put(TJANSTESTALLE, -8);
    offsets.put(UTDELNINGSADRESS, -8);
    offsets.put(POSTNUMMER_2, -8);
    offsets.put(POSTORT_2, -8);
    offsets.put(TELEFON, -8);
    offsets.put(EPOST, -8);
    return Collections.unmodifiableMap(offsets);
  }

  // The tracer's certificate: two answers, a signer with a unit, and no signing date.
  private static DbUtlatandeV1 certificate() {
    return unsetCertificateBuilder()
        .setIdentitetStyrkt("Körkort")
        .setDodsplatsKommun("Stockholm")
        .build();
  }

  // No answer, no signing date, and a unit with only its name and its care provider's.
  private static DbUtlatandeV1.Builder unsetCertificateBuilder() {
    final Patient patient = new Patient();
    patient.setPersonId(Personnummer.createPersonnummer(PERSONNUMMER).orElseThrow());
    final Vardenhet unit = new Vardenhet();
    unit.setEnhetsnamn("Vårdenhet A");
    unit.setVardgivare(careProvider("Vårdgivare A"));
    final HoSPersonal signer = new HoSPersonal();
    signer.setVardenhet(unit);
    final GrundData grundData = new GrundData();
    grundData.setPatient(patient);
    grundData.setSkapadAv(signer);
    return DbUtlatandeV1.builder()
        .setId("certificate-id")
        .setTextVersion("1.0")
        .setGrundData(grundData);
  }

  // Every answer, an ERSATT relation and a signing date.
  private static DbUtlatandeV1.Builder fullCertificateBuilder() {
    final Patient patient = new Patient();
    patient.setPersonId(Personnummer.createPersonnummer(PERSONNUMMER).orElseThrow());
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
    return DbUtlatandeV1.builder()
        .setId("certificate-id")
        .setTextVersion("1.0")
        .setGrundData(grundData)
        .setIdentitetStyrkt("Körkort")
        .setDodsdatumSakert(Boolean.FALSE)
        .setDodsdatum(new InternalDate("2026-10-30"))
        .setAntraffatDodDatum(new InternalDate("2026-11-01"))
        .setDodsplatsKommun("Stockholm")
        .setDodsplatsBoende(DodsplatsBoende.SARSKILT_BOENDE)
        .setBarn(Boolean.TRUE)
        .setExplosivImplantat(Boolean.TRUE)
        .setExplosivAvlagsnat(Boolean.FALSE)
        .setUndersokningYttre(Undersokning.UNDERSOKNING_SKA_GORAS)
        .setUndersokningDatum(new InternalDate("2026-11-02"))
        .setPolisanmalan(Boolean.TRUE);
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

  private void givenCertificate(Utlatande utlatande) throws Exception {
    when(moduleRegistry.getModuleApi("db", "1.0")).thenReturn(moduleApi);
    when(moduleApi.getUtlatandeFromJson(JSON_MODEL)).thenReturn(utlatande);
  }

  private CpsPrintRequest printAndCaptureRequest() throws Exception {
    return printAndCaptureRequest(request());
  }

  private CpsPrintRequest printAndCaptureRequest(PrintRequest request) throws Exception {
    givenCertificate(certificate());
    return captureRequest(request);
  }

  private CpsPrintRequest printAndCaptureRequest(DbUtlatandeV1 certificate) throws Exception {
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

  private static List<Integer> offsetsOf(CpsPrintRequest sent, List<String> fieldIds) {
    return fieldIds.stream().map(id -> sent.fields().get(id).offset()).toList();
  }

  private static List<String> appearancesOf(CpsPrintRequest sent, List<String> fieldIds) {
    return fieldIds.stream().map(id -> sent.fields().get(id).appearance()).toList();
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
  void shouldHandleDbVersion10() {
    assertEquals(List.of("db", "1.0"), List.of(print.certificateType(), print.version()));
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
  void shouldSendTheDbTemplateBase64Encoded() throws Exception {
    final byte[] template = resource(TEMPLATE);

    final CpsPrintRequest sent = printAndCaptureRequest();

    assertArrayEquals(template, Base64.getDecoder().decode(sent.template()));
  }

  @Test
  void shouldFillEveryFieldInFormOrder() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest(fullCertificateBuilder().build());

    assertEquals(
        List.of(
            Map.entry(ERSATTER_TIDIGARE, "Ja"),
            Map.entry(PERSON_NR, PERSONNUMMER),
            Map.entry(EFTERNAMN, "Tolvansson"),
            Map.entry(FORNAMN, "Tolvan"),
            Map.entry(BOSTADSADRESS, "Svensons väg 12"),
            Map.entry(POSTNUMMER, "11111"),
            Map.entry(POSTORT, "Mellanby"),
            Map.entry(IDENTITETEN_STYRKT_GENOM, "Körkort"),
            Map.entry(DODSDATUM, "2026-10-30"),
            Map.entry(DODSDATUM_SAKERT, "Off"),
            Map.entry(DODSDATUM_EJ_SAKERT, "Ja"),
            Map.entry(ANTRAFFAD_DOD, "2026-11-01"),
            Map.entry(KOMMUN, "Stockholm"),
            Map.entry(SJUKHUS, "Off"),
            Map.entry(ORDINART_BOENDE, "Off"),
            Map.entry(SARSKILT_BOENDE, "Ja"),
            Map.entry(ANNAN_OKAND, "Off"),
            Map.entry(AVLIDIT, "Ja"),
            Map.entry(JA_IMPLANTAT, "Ja"),
            Map.entry(NEJ_IMPLANTAT, "Off"),
            Map.entry(JA_IMPLANTAT_AVLAGSNAT, "Off"),
            Map.entry(NEJ_IMPLANTAT_AVLAGSNAT, "Ja"),
            Map.entry(YTTRE_JA, "Off"),
            Map.entry(YTTRE_NEJ, "Off"),
            Map.entry(YTTRE_DATUM, "2026-11-02"),
            Map.entry(YTTRE_SKA_GORAS, "Ja"),
            Map.entry(POLISANMALAN_JA, "Ja"),
            Map.entry(POLISANMALAN_NEJ, "Off"),
            Map.entry(ORT_OCH_DATUM, "2026-11-03"),
            Map.entry(LAKARENS_NAMN, "Ajla Doktor"),
            Map.entry(BEFATTNING, "203090, 204010"),
            Map.entry(TJANSTESTALLE, "Vårdenhet A, Vårdgivare A"),
            Map.entry(UTDELNINGSADRESS, "Storgatan 1"),
            Map.entry(POSTNUMMER_2, "12345"),
            Map.entry(POSTORT_2, "Staden"),
            Map.entry(TELEFON, "08-123456"),
            Map.entry(EPOST, "enhet@example.org")),
        sent.fields().entrySet().stream()
            .map(field -> Map.entry(field.getKey(), field.getValue().value()))
            .toList());
  }

  @Test
  void shouldSendEmptyValuesForAnUnsetCertificate() throws Exception {
    final List<String> emptyTextFields =
        TEXT_OFFSETS.keySet().stream()
            .filter(id -> !id.equals(PERSON_NR) && !id.equals(TJANSTESTALLE))
            .toList();

    final CpsPrintRequest sent = printAndCaptureRequest(unsetCertificateBuilder().build());

    assertEquals(
        List.of(
            Collections.nCopies(17, "Off"),
            List.of(PERSONNUMMER, "Vårdenhet A, Vårdgivare A"),
            Collections.nCopies(18, "")),
        List.of(
            valuesOf(sent, CHECKBOXES),
            valuesOf(sent, List.of(PERSON_NR, TJANSTESTALLE)),
            valuesOf(sent, emptyTextFields)));
  }

  @Test
  void shouldSendEachTextFieldTheOffsetThatKeepsItsSize() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest(fullCertificateBuilder().build());

    assertEquals(
        List.of(List.copyOf(TEXT_OFFSETS.values()), Collections.nCopies(17, (Integer) null)),
        List.of(offsetsOf(sent, List.copyOf(TEXT_OFFSETS.keySet())), offsetsOf(sent, CHECKBOXES)));
  }

  @Test
  void shouldSendEachTextFieldInHelveticaAndNoCheckboxAnAppearance() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest(fullCertificateBuilder().build());

    assertEquals(
        List.of(
            Collections.nCopies(TEXT_OFFSETS.size(), "/Helv 9 Tf 0 g"),
            Collections.nCopies(17, (String) null)),
        List.of(
            appearancesOf(sent, List.copyOf(TEXT_OFFSETS.keySet())),
            appearancesOf(sent, CHECKBOXES)));
  }

  static Stream<Arguments> yesNoAnswers() {
    return Stream.of(
            yesNoRows(
                "dodsdatumSakert",
                DbUtlatandeV1.Builder::setDodsdatumSakert,
                DODSDATUM_SAKERT,
                DODSDATUM_EJ_SAKERT),
            yesNoRows(
                "explosivImplantat",
                DbUtlatandeV1.Builder::setExplosivImplantat,
                JA_IMPLANTAT,
                NEJ_IMPLANTAT),
            yesNoRows(
                "explosivAvlagsnat",
                DbUtlatandeV1.Builder::setExplosivAvlagsnat,
                JA_IMPLANTAT_AVLAGSNAT,
                NEJ_IMPLANTAT_AVLAGSNAT),
            yesNoRows(
                "polisanmalan",
                DbUtlatandeV1.Builder::setPolisanmalan,
                POLISANMALAN_JA,
                POLISANMALAN_NEJ))
        .flatMap(rows -> rows);
  }

  private static Stream<Arguments> yesNoRows(
      String question,
      BiFunction<DbUtlatandeV1.Builder, Boolean, DbUtlatandeV1.Builder> answer,
      String jaField,
      String nejField) {
    final Named<BiFunction<DbUtlatandeV1.Builder, Boolean, DbUtlatandeV1.Builder>> named =
        Named.of(question, answer);
    final List<String> fields = List.of(jaField, nejField);
    return Stream.of(
        Arguments.of(named, Boolean.TRUE, fields, List.of("Ja", "Off")),
        Arguments.of(named, Boolean.FALSE, fields, List.of("Off", "Ja")),
        Arguments.of(named, null, fields, List.of("Off", "Off")));
  }

  @ParameterizedTest
  @MethodSource("yesNoAnswers")
  void shouldTickJaOrNejForAnAnswer(
      BiFunction<DbUtlatandeV1.Builder, Boolean, DbUtlatandeV1.Builder> question,
      Boolean answer,
      List<String> jaAndNejFields,
      List<String> expected)
      throws Exception {
    final CpsPrintRequest sent =
        printAndCaptureRequest(question.apply(unsetCertificateBuilder(), answer).build());

    assertEquals(expected, valuesOf(sent, jaAndNejFields));
  }

  @ParameterizedTest
  @CsvSource({
    "SJUKHUS, Ja, Off, Off, Off",
    "ORDINART_BOENDE, Off, Ja, Off, Off",
    "SARSKILT_BOENDE, Off, Off, Ja, Off",
    "ANNAN, Off, Off, Off, Ja",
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
  @CsvSource({
    "JA, Ja, Off, Off",
    "UNDERSOKNING_GJORT_KORT_FORE_DODEN, Off, Ja, Off",
    "UNDERSOKNING_SKA_GORAS, Off, Off, Ja",
    ", Off, Off, Off"
  })
  void shouldTickTheYttreUndersokning(
      Undersokning undersokning, String ja, String nej, String skaGoras) throws Exception {
    final CpsPrintRequest sent =
        printAndCaptureRequest(
            unsetCertificateBuilder().setUndersokningYttre(undersokning).build());

    assertEquals(
        List.of(ja, nej, skaGoras), valuesOf(sent, List.of(YTTRE_JA, YTTRE_NEJ, YTTRE_SKA_GORAS)));
  }

  @ParameterizedTest
  @CsvSource({"true, Ja", "false, Off", ", Off"})
  void shouldTickAvliditOnlyForABarn(Boolean barn, String avlidit) throws Exception {
    final CpsPrintRequest sent =
        printAndCaptureRequest(unsetCertificateBuilder().setBarn(barn).build());

    assertEquals(avlidit, valueOf(sent, AVLIDIT));
  }

  @ParameterizedTest
  @CsvSource({"ERSATT, Ja", "KOMPLT, Off", ", Off"})
  void shouldTickErsatterTidigareOnlyForAnErsattRelation(RelationKod kod, String ersatter)
      throws Exception {
    final DbUtlatandeV1 certificate = unsetCertificateBuilder().build();
    certificate.getGrundData().setRelation(kod == null ? null : relation(kod));

    final CpsPrintRequest sent = printAndCaptureRequest(certificate);

    assertEquals(ersatter, valueOf(sent, ERSATTER_TIDIGARE));
  }

  static Stream<Arguments> signingDates() {
    return Stream.of(
        Arguments.of(null, List.of("", "", "")),
        Arguments.of(SIGNED_AT, List.of("2026-11-03", "Ajla Doktor", "203090, 204010")));
  }

  @ParameterizedTest
  @MethodSource("signingDates")
  void shouldLeaveTheSignerBlankWithoutASigningDate(
      LocalDateTime signeringsdatum, List<String> signer) throws Exception {
    final DbUtlatandeV1 certificate = fullCertificateBuilder().build();
    certificate.getGrundData().setSigneringsdatum(signeringsdatum);

    final CpsPrintRequest sent = printAndCaptureRequest(certificate);

    assertEquals(
        List.of(signer, UNIT_VALUES),
        List.of(valuesOf(sent, SIGNER_FIELDS), valuesOf(sent, UNIT_FIELDS)));
  }

  @ParameterizedTest
  @CsvSource({"Vårdgivare A, 'Vårdenhet A, Vårdgivare A'", ", 'Vårdenhet A, '"})
  void shouldJoinTheCareUnitAndCareProviderInTjanstestalle(
      String vardgivarnamn, String tjanstestalle) throws Exception {
    final DbUtlatandeV1 certificate = unsetCertificateBuilder().build();
    certificate
        .getGrundData()
        .getSkapadAv()
        .getVardenhet()
        .getVardgivare()
        .setVardgivarnamn(vardgivarnamn);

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

    assertEquals("Dödsbevis", sent.metadata().accessibilityMetadata().title());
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
  void shouldPutTheElectronicCopyTextOnPageOneForASignedCertificate() throws Exception {
    final CpsPrintRequest sent = printAndCaptureRequest();

    assertEquals(ELECTRONIC_COPY, sent.metadata().customTexts());
  }

  @Test
  void shouldReturnTheCpsPdfWithTheDodsbevisFilename() throws Exception {
    givenCertificate(certificate());
    when(cpsIntegration.print(any())).thenReturn(PDF_DATA);

    final PrintResult result = print.print(request());

    assertArrayEquals(PDF_DATA, result.pdfData());
    assertTrue(
        result.filename().matches("dodsbevis_\\d{2}-\\d{2}-\\d{2}_\\d{4}\\.pdf"),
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
    when(moduleRegistry.getModuleApi("db", "1.0")).thenReturn(moduleApi);
    when(moduleApi.getUtlatandeFromJson(JSON_MODEL)).thenThrow(new ModuleException("broken model"));
    final PrintRequest request = request();

    final PrintException thrown = assertThrows(PrintException.class, () -> print.print(request));

    assertInstanceOf(ModuleException.class, thrown.getCause());
  }

  @Test
  void shouldFailForAModelOfAnotherType() throws Exception {
    givenCertificate(mock(Utlatande.class));
    final PrintRequest request = request();

    final PrintException thrown = assertThrows(PrintException.class, () -> print.print(request));

    assertInstanceOf(IllegalStateException.class, thrown.getCause());
  }
}
