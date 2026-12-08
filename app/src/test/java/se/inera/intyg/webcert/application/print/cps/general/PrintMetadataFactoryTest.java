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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import se.inera.intyg.common.support.facade.model.Certificate;
import se.inera.intyg.common.support.facade.model.Patient;
import se.inera.intyg.common.support.facade.model.PersonId;
import se.inera.intyg.common.support.facade.model.Staff;
import se.inera.intyg.common.support.facade.model.metadata.CertificateMetadata;
import se.inera.intyg.common.support.facade.model.metadata.Unit;
import se.inera.intyg.common.support.model.CertificateState;
import se.inera.intyg.common.support.model.Status;
import se.inera.intyg.common.support.model.UtkastStatus;
import se.inera.intyg.common.support.model.common.internal.HoSPersonal;
import se.inera.intyg.common.support.model.common.internal.PaTitle;
import se.inera.intyg.common.support.modules.support.ApplicationOrigin;
import se.inera.intyg.webcert.application.print.api.PrintException;
import se.inera.intyg.webcert.application.print.api.PrintRequest;
import se.inera.intyg.webcert.application.print.cps.port.PrintMetadata;

class PrintMetadataFactoryTest {

  private static final String LOGO_PATH = "/pdf/transportstyrelsens_logotyp_rgb.png";
  private static final PrintRecipient RECIPIENT =
      new PrintRecipient("TRANSP", "Mottagaren", LOGO_PATH, "prefix", false);
  private static final String DESCRIPTION = "Texten på sista sidan";
  private static final String CERTIFICATE_DESCRIPTION = "Intygets beskrivning";
  private static final LocalDateTime SIGNING_DATE = LocalDateTime.of(2026, Month.OCTOBER, 1, 10, 0);
  private static final LocalDateTime SENT_TIME = LocalDateTime.of(2026, Month.OCTOBER, 2, 11, 30);
  private static final Unit UNIT =
      unit("Vårdgatan 1", "12345", "Ort", "010-123 45 67").unitName("Vårdenheten").build();
  private static final HoSPersonal ISSUER_WITHOUT_QUALIFICATIONS = new HoSPersonal();

  @Test
  void shallFillIdentityFromCertificateMetadata() {
    final var metadata = create(request(UtkastStatus.SIGNED, List.of()));

    assertAll(
        () -> assertEquals("Transportstyrelsens läkarintyg diabetes", metadata.name()),
        () -> assertEquals("TSTRK1031", metadata.typeId()),
        () -> assertEquals("4.1", metadata.version()),
        () -> assertEquals("certificate-id", metadata.certificateId()),
        () -> assertEquals("19121212-1212", metadata.personId()));
  }

  @ParameterizedTest
  @MethodSource("signedCases")
  void shallSetSignedOnlyWhenSigned(UtkastStatus utkastStatus, LocalDateTime expected) {
    assertEquals(expected, create(request(utkastStatus, List.of())).signed());
  }

  static Stream<Arguments> signedCases() {
    return Stream.of(
        Arguments.of(UtkastStatus.DRAFT_INCOMPLETE, null),
        Arguments.of(UtkastStatus.DRAFT_COMPLETE, null),
        Arguments.of(UtkastStatus.DRAFT_LOCKED, null),
        Arguments.of(UtkastStatus.SIGNED, SIGNING_DATE));
  }

  @ParameterizedTest
  @MethodSource("sentCases")
  void shallSetSentFromTheRecipientsSentStatus(List<Status> statuses, LocalDateTime expected) {
    assertEquals(expected, create(request(UtkastStatus.SIGNED, statuses)).sent());
  }

  static Stream<Arguments> sentCases() {
    return Stream.of(
        Arguments.of(
            Named.of("SENT to TRANSP", List.of(status(CertificateState.SENT, "TRANSP"))),
            SENT_TIME),
        Arguments.of(
            Named.of("SENT to FKASSA", List.of(status(CertificateState.SENT, "FKASSA"))), null),
        Arguments.of(
            Named.of("RECEIVED to TRANSP", List.of(status(CertificateState.RECEIVED, "TRANSP"))),
            null),
        Arguments.of(Named.of("null statuses", null), null));
  }

  @ParameterizedTest
  @MethodSource("revokedCases")
  void shallSetRevoked(UtkastStatus utkastStatus, List<Status> statuses, boolean expected) {
    assertEquals(expected, create(request(utkastStatus, statuses)).revoked());
  }

  static Stream<Arguments> revokedCases() {
    return Stream.of(
        Arguments.of(UtkastStatus.SIGNED, cancelled(), true),
        Arguments.of(UtkastStatus.SIGNED, none(), false),
        Arguments.of(UtkastStatus.DRAFT_LOCKED, cancelled(), true));
  }

  @ParameterizedTest
  @MethodSource("originCases")
  void shallSetApplicationOrigin(ApplicationOrigin origin, String expected) {
    assertEquals(
        expected, create(request(UtkastStatus.SIGNED, List.of(), origin)).applicationOrigin());
  }

  static Stream<Arguments> originCases() {
    return Stream.of(
        Arguments.of(ApplicationOrigin.WEBCERT, "Webcert"),
        Arguments.of(ApplicationOrigin.MINA_INTYG, "1177 intyg"));
  }

  @Test
  void shallFailOnUnknownOrigin() {
    final var request = request(UtkastStatus.SIGNED, List.of(), ApplicationOrigin.INTYGSTJANST);

    final var exception = assertThrows(PrintException.class, () -> create(request));

    assertTrue(exception.getMessage().contains("INTYGSTJANST"), exception.getMessage());
  }

  @Test
  void shallFillIssuerAndUnit() {
    final var metadata = create(request(UtkastStatus.SIGNED, List.of()));

    assertAll(
        () -> assertEquals("Ajla Doktor", metadata.issuerName()),
        () -> assertEquals("Vårdenheten", metadata.issuingUnit()),
        () ->
            assertEquals(
                List.of("Vårdgatan 1", "12345 Ort", "010-123 45 67"), metadata.unitInformation()));
  }

  @Test
  void shallFillIssuerQualificationsBefattningarThenSpecialiteter() {
    final var issuer = issuer(List.of("Överläkare"), List.of("Allmänmedicin"));

    assertEquals(
        List.of("Överläkare", "Allmänmedicin"),
        create(request(UtkastStatus.SIGNED, List.of()), issuer).issuerQualifications());
  }

  @Test
  void shallKeepTheIssuersOrderWithinEachKind() {
    final var issuer =
        issuer(List.of("Överläkare", "Läkare"), List.of("Geriatrik", "Allmänmedicin"));

    assertEquals(
        List.of("Överläkare", "Läkare", "Geriatrik", "Allmänmedicin"),
        create(request(UtkastStatus.SIGNED, List.of()), issuer).issuerQualifications());
  }

  @ParameterizedTest
  @MethodSource("blankQualificationCases")
  void shallLeaveOutBlankQualifications(HoSPersonal issuer, List<String> expected) {
    assertEquals(
        expected, create(request(UtkastStatus.SIGNED, List.of()), issuer).issuerQualifications());
  }

  static Stream<Arguments> blankQualificationCases() {
    return Stream.of(
        Arguments.of(
            Named.of("klartext null", issuer(Arrays.asList((String) null), List.of("Geriatrik"))),
            List.of("Geriatrik")),
        Arguments.of(
            Named.of("klartext blank", issuer(List.of(" "), List.of("Geriatrik"))),
            List.of("Geriatrik")),
        Arguments.of(
            Named.of("specialitet empty", issuer(List.of("Läkare"), List.of(""))),
            List.of("Läkare")));
  }

  @Test
  void shallSendNoQualificationsForAnIssuerWithOnlyBefattningCodes() {
    final var issuer = new HoSPersonal();
    issuer.getBefattningar().add("201010");

    assertEquals(
        List.of(), create(request(UtkastStatus.SIGNED, List.of()), issuer).issuerQualifications());
  }

  @Test
  void shallSendNoQualificationsWithoutAnIssuer() {
    assertEquals(
        List.of(), create(request(UtkastStatus.SIGNED, List.of()), null).issuerQualifications());
  }

  @ParameterizedTest
  @MethodSource("blankUnitCases")
  void shallLeaveOutBlankUnitInformation(Unit unit, List<String> expected) {
    final var request = request(UtkastStatus.SIGNED, List.of());

    assertEquals(
        expected,
        PrintMetadataFactory.create(
                request,
                certificate(unit),
                SIGNING_DATE,
                ISSUER_WITHOUT_QUALIFICATIONS,
                DESCRIPTION,
                RECIPIENT,
                GeneralPrintTexts.NONE)
            .unitInformation());
  }

  static Stream<Arguments> blankUnitCases() {
    return Stream.of(
        Arguments.of(
            Named.of("address and phone null", unit(null, "12345", "Ort", null).build()),
            List.of("12345 Ort")),
        Arguments.of(
            Named.of("address empty and phone blank", unit("", "12345", "Ort", " ").build()),
            List.of("12345 Ort")),
        Arguments.of(
            Named.of("zipCode null", unit("Vårdgatan 1", null, "Ort", "010").build()),
            List.of("Vårdgatan 1", "Ort", "010")),
        Arguments.of(
            Named.of("city blank", unit("Vårdgatan 1", "12345", " ", "010").build()),
            List.of("Vårdgatan 1", "12345", "010")),
        Arguments.of(Named.of("all null", unit(null, null, null, null).build()), List.of()));
  }

  @Test
  void shallFillRecipientData() throws IOException {
    final byte[] logo;
    try (InputStream input = getClass().getResourceAsStream(LOGO_PATH)) {
      logo = input.readAllBytes();
    }

    final var metadata = create(request(UtkastStatus.SIGNED, List.of()));

    assertAll(
        () -> assertArrayEquals(logo, metadata.recipientLogo()),
        () -> assertEquals("Mottagaren", metadata.recipientName()),
        () -> assertEquals("TRANSP", metadata.recipientId()),
        () -> assertFalse(metadata.canSendElectronically()),
        () -> assertTrue(metadata.fileName().startsWith("prefix_"), metadata.fileName()),
        () -> assertTrue(metadata.fileName().endsWith(".pdf"), metadata.fileName()));
  }

  @Test
  void shallUseGivenDescriptionNotTheCertificates() {
    assertEquals(DESCRIPTION, create(request(UtkastStatus.SIGNED, List.of())).description());
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(strings = {"", " "})
  void shallFailOnMissingDescription(String description) {
    final var request = request(UtkastStatus.SIGNED, List.of());
    final var certificate = certificate(UNIT);

    assertThrows(
        PrintException.class,
        () ->
            PrintMetadataFactory.create(
                request,
                certificate,
                SIGNING_DATE,
                ISSUER_WITHOUT_QUALIFICATIONS,
                description,
                RECIPIENT,
                GeneralPrintTexts.NONE));
  }

  @ParameterizedTest
  @MethodSource("watermarkCases")
  void shallSetWatermarkText(UtkastStatus utkastStatus, List<Status> statuses, String expected) {
    assertEquals(expected, create(request(utkastStatus, statuses)).watermarkText());
  }

  static Stream<Arguments> watermarkCases() {
    return Stream.of(
        Arguments.of(UtkastStatus.DRAFT_INCOMPLETE, none(), "UTKAST"),
        Arguments.of(UtkastStatus.DRAFT_LOCKED, none(), "LÅST UTKAST"),
        Arguments.of(UtkastStatus.SIGNED, cancelled(), "MAKULERAT"),
        Arguments.of(UtkastStatus.SIGNED, none(), null),
        Arguments.of(UtkastStatus.DRAFT_LOCKED, cancelled(), "LÅST UTKAST"));
  }

  @ParameterizedTest
  @MethodSource("printTextCases")
  void shallSetTheDefinitionsPrintTexts(
      GeneralPrintTexts texts, String expectedLeftMarginText, String expectedDraftAlertText) {
    final var metadata =
        create(request(UtkastStatus.SIGNED, List.of()), ISSUER_WITHOUT_QUALIFICATIONS, texts);

    assertAll(
        () -> assertEquals(expectedLeftMarginText, metadata.leftMarginText()),
        () -> assertEquals(expectedDraftAlertText, metadata.draftAlertText()));
  }

  static Stream<Arguments> printTextCases() {
    return Stream.of(
        Arguments.of(
            new GeneralPrintTexts("Vänstermarginalen", "Utkastvarningen"),
            "Vänstermarginalen",
            "Utkastvarningen"),
        Arguments.of(GeneralPrintTexts.NONE, null, null));
  }

  private static PrintMetadata create(PrintRequest request) {
    return create(request, ISSUER_WITHOUT_QUALIFICATIONS);
  }

  private static PrintMetadata create(PrintRequest request, HoSPersonal issuer) {
    return create(request, issuer, GeneralPrintTexts.NONE);
  }

  private static PrintMetadata create(
      PrintRequest request, HoSPersonal issuer, GeneralPrintTexts texts) {
    return PrintMetadataFactory.create(
        request, certificate(UNIT), SIGNING_DATE, issuer, DESCRIPTION, RECIPIENT, texts);
  }

  private static HoSPersonal issuer(List<String> befattningar, List<String> specialiteter) {
    final var issuer = new HoSPersonal();
    befattningar.forEach(klartext -> issuer.getBefattningsKoder().add(paTitle(klartext)));
    issuer.getSpecialiteter().addAll(specialiteter);
    return issuer;
  }

  private static PaTitle paTitle(String klartext) {
    final var title = new PaTitle();
    title.setKod("201010");
    title.setKlartext(klartext);
    return title;
  }

  private static PrintRequest request(UtkastStatus utkastStatus, List<Status> statuses) {
    return request(utkastStatus, statuses, ApplicationOrigin.WEBCERT);
  }

  private static PrintRequest request(
      UtkastStatus utkastStatus, List<Status> statuses, ApplicationOrigin origin) {
    return new PrintRequest(
        "ts-diabetes", "4.0", "{}", statuses, origin, utkastStatus, false, List.of());
  }

  private static Certificate certificate(Unit unit) {
    final var certificate = new Certificate();
    certificate.setMetadata(
        CertificateMetadata.builder()
            .id("certificate-id")
            .type("ts-diabetes")
            .typeName("TSTRK1031")
            .typeVersion("4.1")
            .name("Transportstyrelsens läkarintyg diabetes")
            .description(CERTIFICATE_DESCRIPTION)
            .unit(unit)
            .issuedBy(
                Staff.builder().personId("TSTNMT2321000156-1079").fullName("Ajla Doktor").build())
            .patient(
                Patient.builder()
                    .personId(PersonId.builder().type("PERSON_NUMMER").id("19121212-1212").build())
                    .build())
            .build());
    return certificate;
  }

  private static Unit.UnitBuilder unit(
      String address, String zipCode, String city, String phoneNumber) {
    return Unit.builder().address(address).zipCode(zipCode).city(city).phoneNumber(phoneNumber);
  }

  private static Named<List<Status>> cancelled() {
    return Named.of("CANCELLED", List.of(status(CertificateState.CANCELLED, "TRANSP")));
  }

  private static Named<List<Status>> none() {
    return Named.of("no statuses", List.of());
  }

  private static Status status(CertificateState state, String target) {
    return new Status(state, target, SENT_TIME);
  }
}
