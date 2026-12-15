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
package se.inera.intyg.webcert.infrastructure.integration.cps.dto;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class GeneralPrintRequestJsonTest {

  private final JsonMapper mapper = JsonMapper.builder().build();

  @Test
  void shallSerializeWithCpsPropertyNames() throws IOException {
    final var request =
        GeneralPrintRequest.builder()
            .categories(
                List.of(
                    GeneralPrintCategory.builder()
                        .id("KAT_1")
                        .name("Grund för medicinskt underlag")
                        .questions(
                            List.of(
                                question(
                                    "1",
                                    "Intyget är baserat på",
                                    new GeneralPrintValue.Text("Undersökning av patienten"),
                                    List.of(
                                        question(
                                            "1.1",
                                            "Datum för undersökning",
                                            new GeneralPrintValue.Text("2026-11-04"),
                                            List.of()))),
                                question(
                                    "2",
                                    "Behörigheter",
                                    new GeneralPrintValue.ListValue(
                                        List.of("Gruppbehörighet I", "Gruppbehörighet II")),
                                    List.of()),
                                question(
                                    "3",
                                    "Perioder",
                                    new GeneralPrintValue.Table(
                                        List.of("Från", "Till"),
                                        List.of(List.of("2026-01-01", "2026-01-31"))),
                                    List.of()),
                                question(
                                    "4",
                                    "Funktionsnedsättningar",
                                    new GeneralPrintValue.LabeledList(
                                        List.of(
                                            new GeneralPrintValue.LabeledText(
                                                "Syn", "Inga anmärkningar"))),
                                    List.of()),
                                question(
                                    "5",
                                    "Övriga upplysningar",
                                    new GeneralPrintValue.LabeledText(
                                        "Kommentar", "Inget att tillägga"),
                                    List.of())))
                        .build()))
            .metadata(
                GeneralPrintMetadata.builder()
                    .name("Läkarintyg för körkortsinnehav")
                    .fileName("lakarintyg_for_korkortsinnehav")
                    .version("1.0")
                    .typeId("ts-trk1031")
                    .certificateId("9f3c2b1a-0000-4000-8000-000000000001")
                    .signingDate("2026-11-05T10:15:30")
                    .sentDate("2026-11-05T10:20:00")
                    .recipientLogo("logo".getBytes(StandardCharsets.US_ASCII))
                    .recipientName("Transportstyrelsen")
                    .recipientId("TRANSP")
                    .canSendElectronically(true)
                    .applicationOrigin("Webcert")
                    .personId("19121212-1212")
                    .description("Intyget används vid ansökan om körkortstillstånd.")
                    .issuerName("Ajla Doktor")
                    .issuingUnit("Alfa vårdcentral")
                    .unitInformation(
                        List.of("Alfa vårdcentral", "Storgatan 1", "12345 Staden", "0101234567890"))
                    .generalPrintText(
                        new GeneralPrintText(
                            "Intyget är utskrivet från Webcert",
                            "Detta är en utskrift av ett utkast"))
                    .revoked(false)
                    .watermarkText("UTKAST")
                    .build())
            .build();

    assertEquals(readFixture(), mapper.readTree(mapper.writeValueAsString(request)));
  }

  @Test
  void shallWriteMessageWithCpsTypeAndLevel() {
    final var question =
        question(
            "1",
            "Synskärpa",
            new GeneralPrintValue.Message("t", GeneralPrintValue.MessageLevel.OBSERVE),
            List.of());

    final JsonNode value = mapper.valueToTree(question).get("value");

    assertEquals(
        mapper.readTree("{\"type\":\"MESSAGE\",\"text\":\"t\",\"level\":\"OBSERVE\"}"), value);
  }

  @Test
  void shallWriteAQuestionsHeaderAsHeader() {
    final var question =
        GeneralPrintQuestion.builder()
            .id("1")
            .header("Rubrik")
            .name("Fråga")
            .value(new GeneralPrintValue.Text("Svar"))
            .subquestions(List.of())
            .build();

    final JsonNode node = mapper.valueToTree(question);

    assertEquals(mapper.readTree("\"Rubrik\""), node.get("header"), node.toString());
  }

  @Test
  void shallOmitANullHeader() {
    final JsonNode node =
        mapper.valueToTree(question("1", "Fråga", new GeneralPrintValue.Text("Svar"), List.of()));

    assertFalse(node.has("header"), node.toString());
  }

  @Test
  void shallOmitNullMetadataFields() {
    final var request =
        GeneralPrintRequest.builder()
            .categories(List.of())
            .metadata(GeneralPrintMetadata.builder().name("Läkarintyg").build())
            .build();

    final JsonNode metadata = mapper.valueToTree(request).get("metadata");

    assertFalse(metadata.has("watermarkText"), metadata.toString());
    assertFalse(metadata.has("sentDate"), metadata.toString());
    assertFalse(metadata.has("signingDate"), metadata.toString());
  }

  @Test
  void shallWriteEmptyListsAsEmptyArrays() {
    final var request =
        GeneralPrintRequest.builder()
            .categories(List.of())
            .metadata(GeneralPrintMetadata.builder().name("Läkarintyg").build())
            .build();
    final var question =
        question("1", "Fråga", new GeneralPrintValue.Text("Svar"), List.<GeneralPrintQuestion>of());

    final JsonNode requestNode = mapper.valueToTree(request);
    final JsonNode questionNode = mapper.valueToTree(question);

    assertTrue(requestNode.get("categories").isArray(), requestNode.toString());
    assertTrue(requestNode.get("categories").isEmpty(), requestNode.toString());
    assertTrue(questionNode.get("subquestions").isArray(), questionNode.toString());
    assertTrue(questionNode.get("subquestions").isEmpty(), questionNode.toString());
  }

  @Test
  void shallSerializeIssuerQualificationsAsAnArray() {
    final var request =
        GeneralPrintRequest.builder()
            .categories(List.of())
            .metadata(
                GeneralPrintMetadata.builder()
                    .issuerQualifications(List.of("Överläkare", "Allmänmedicin"))
                    .build())
            .build();

    final JsonNode metadata = mapper.valueToTree(request).get("metadata");

    assertEquals(
        mapper.readTree("[\"Överläkare\",\"Allmänmedicin\"]"),
        metadata.get("issuerQualifications"),
        metadata.toString());
  }

  @Test
  void shallReadPdfDataFromBase64() {
    final var pdf = "%PDF-1.7".getBytes(StandardCharsets.US_ASCII);
    final var json = "{\"pdfData\":\"" + Base64.getEncoder().encodeToString(pdf) + "\"}";

    final var response = mapper.readValue(json, GeneralPrintResponse.class);

    assertArrayEquals(pdf, response.pdfData());
  }

  private static GeneralPrintQuestion question(
      String id, String name, GeneralPrintValue value, List<GeneralPrintQuestion> subquestions) {
    return GeneralPrintQuestion.builder()
        .id(id)
        .name(name)
        .value(value)
        .subquestions(subquestions)
        .build();
  }

  private JsonNode readFixture() throws IOException {
    try (InputStream in = getClass().getResourceAsStream("/cps/general-print-request.json")) {
      return mapper.readTree(in);
    }
  }
}
