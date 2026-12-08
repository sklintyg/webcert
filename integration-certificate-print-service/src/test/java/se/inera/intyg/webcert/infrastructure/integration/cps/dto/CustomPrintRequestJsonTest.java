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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class CustomPrintRequestJsonTest {

  private final JsonMapper mapper = JsonMapper.builder().build();

  @Test
  void shallSerializeWithCpsPropertyNames() throws IOException {
    final var request =
        CustomPrintRequest.builder()
            .template("fk7802")
            .metadata(
                CustomPdfMetadata.builder()
                    .customTexts(
                        List.of(
                            CustomText.builder()
                                .value("Utskriven")
                                .x(10.5f)
                                .y(20.0f)
                                .appearance(new Appearance(8.0f, FontStyle.BOLD))
                                .pageIndex(0)
                                .tagIndex(1)
                                .build()))
                    .accessibilityMetadata(new AccessibilityMetadata("Läkarintyg"))
                    .rightMarginText("Intyget är utskrivet från Webcert")
                    .watermark(new Watermark("UTKAST"))
                    .overflowPageIndex(2)
                    .personId(new PersonIdConfig("personnummer", "19121212-1212"))
                    .build())
            .fields(
                Map.of(
                    "diagnos",
                    CustomPdfField.builder()
                        .value("J20")
                        .offset(3)
                        .appearance("/Helv 9 Tf 0 g")
                        .overflow(new OverflowConfig("overflow", "Diagnos"))
                        .build()))
            .build();

    assertEquals(readFixture(), mapper.readTree(mapper.writeValueAsString(request)));
  }

  @Test
  void shallKeepFieldInsertionOrder() {
    final var fields = new LinkedHashMap<String, CustomPdfField>();
    for (final var id : List.of("z", "a", "m", "b")) {
      fields.put(id, CustomPdfField.builder().value(id).build());
    }
    final var request =
        CustomPrintRequest.builder()
            .template("t")
            .metadata(
                CustomPdfMetadata.builder()
                    .accessibilityMetadata(new AccessibilityMetadata("t"))
                    .build())
            .fields(fields)
            .build();

    final JsonNode node = mapper.valueToTree(request);

    assertEquals(List.of("z", "a", "m", "b"), List.copyOf(node.get("fields").propertyNames()));
  }

  @Test
  void shallOmitNullParts() {
    final var request =
        CustomPrintRequest.builder()
            .template("t")
            .metadata(
                CustomPdfMetadata.builder()
                    .accessibilityMetadata(new AccessibilityMetadata("t"))
                    .build())
            .fields(Map.of("f", CustomPdfField.builder().value("v").build()))
            .build();

    final JsonNode node = mapper.valueToTree(request);

    assertFalse(node.get("metadata").has("watermark"), "watermark");
    assertEquals(1, node.get("metadata").size(), node.get("metadata").toString());
    assertEquals(2, node.get("fields").get("f").size(), node.get("fields").toString());
    assertTrue(node.get("fields").get("f").has("skipTextFitting"), "skipTextFitting");
  }

  @Test
  void shallReadBase64PdfData() {
    final var response = mapper.readValue("{\"pdfData\":\"JVBERg==\"}", CustomPrintResponse.class);

    assertArrayEquals("%PDF".getBytes(StandardCharsets.US_ASCII), response.pdfData());
  }

  private JsonNode readFixture() throws IOException {
    try (InputStream in = getClass().getResourceAsStream("/cps/custom-print-request.json")) {
      return mapper.readTree(in);
    }
  }
}
