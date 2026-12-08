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
package se.inera.intyg.webcert.infrastructure.integration.cps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import se.inera.intyg.webcert.application.print.cps.port.AccessibilityInfo;
import se.inera.intyg.webcert.application.print.cps.port.CpsPrintRequest;
import se.inera.intyg.webcert.application.print.cps.port.PdfField;
import se.inera.intyg.webcert.application.print.cps.port.PdfFieldOverflow;
import se.inera.intyg.webcert.application.print.cps.port.PdfMetadata;
import se.inera.intyg.webcert.application.print.cps.port.PdfText;
import se.inera.intyg.webcert.application.print.cps.port.PdfWatermark;
import se.inera.intyg.webcert.application.print.cps.port.PersonIdField;
import se.inera.intyg.webcert.application.print.cps.port.TextAppearance;
import se.inera.intyg.webcert.application.print.cps.port.TextStyle;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.AccessibilityMetadata;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.Appearance;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.CustomPdfField;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.CustomPdfMetadata;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.CustomPrintRequest;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.CustomText;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.FontStyle;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.OverflowConfig;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.PersonIdConfig;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.Watermark;

class CustomPrintRequestMapperTest {

  @Nested
  class RequestMapping {

    @Test
    void shouldConvertTemplateMetadataAndFields() {
      final var request =
          CpsPrintRequest.builder()
              .template("dGVtcGxhdGU=")
              .metadata(PdfMetadata.builder().watermark(new PdfWatermark("UTKAST")).build())
              .fields(Map.of("field", PdfField.builder().value("value").build()))
              .build();

      final var expected =
          CustomPrintRequest.builder()
              .template("dGVtcGxhdGU=")
              .metadata(
                  CustomPdfMetadata.builder()
                      .customTexts(List.of())
                      .watermark(new Watermark("UTKAST"))
                      .build())
              .fields(Map.of("field", CustomPdfField.builder().value("value").build()))
              .build();

      assertEquals(expected, CustomPrintRequestMapper.toCustomPrintRequest(request));
    }

    @Test
    void shouldKeepTheOrderOfTheFields() {
      final var fields = new LinkedHashMap<String, PdfField>();
      fields.put("c", PdfField.builder().build());
      fields.put("a", PdfField.builder().build());
      fields.put("b", PdfField.builder().build());
      final var request =
          CpsPrintRequest.builder().metadata(PdfMetadata.builder().build()).fields(fields).build();

      final var result = CustomPrintRequestMapper.toCustomPrintRequest(request);

      assertEquals(List.of("c", "a", "b"), List.copyOf(result.fields().keySet()));
    }

    @Test
    void shouldSendEmptyFieldsWhenRequestHasNoFields() {
      final var request = CpsPrintRequest.builder().metadata(PdfMetadata.builder().build()).build();

      assertEquals(Map.of(), CustomPrintRequestMapper.toCustomPrintRequest(request).fields());
    }
  }

  @Nested
  class MetadataMapping {

    @Test
    void shouldConvertAllValues() {
      final var metadata =
          PdfMetadata.builder()
              .customTexts(
                  List.of(
                      PdfText.builder().value("first").build(),
                      PdfText.builder().value("second").build()))
              .accessibilityMetadata(new AccessibilityInfo("Läkarintyg"))
              .rightMarginText("Marginaltext")
              .watermark(new PdfWatermark("UTKAST"))
              .overflowPageIndex(4)
              .personId(new PersonIdField("personIdField", "191212121212"))
              .build();

      final var expected =
          CustomPdfMetadata.builder()
              .customTexts(
                  List.of(
                      CustomText.builder().value("first").build(),
                      CustomText.builder().value("second").build()))
              .accessibilityMetadata(new AccessibilityMetadata("Läkarintyg"))
              .rightMarginText("Marginaltext")
              .watermark(new Watermark("UTKAST"))
              .overflowPageIndex(4)
              .personId(new PersonIdConfig("personIdField", "191212121212"))
              .build();

      assertEquals(expected, mapMetadata(metadata));
    }

    @Test
    void shouldSendEmptyCustomTextsAndNoOptionalPartsWhenMetadataIsEmpty() {
      final var expected = CustomPdfMetadata.builder().customTexts(List.of()).build();

      assertEquals(expected, mapMetadata(PdfMetadata.builder().build()));
    }
  }

  @Nested
  class FieldMapping {

    @Test
    void shouldConvertAllValues() {
      final var field =
          PdfField.builder()
              .value("Lång text")
              .offset(3)
              .appearance("/Helv 9 Tf 0 g")
              .overflow(new PdfFieldOverflow("overflowField", "Fortsättning"))
              .skipTextFitting(true)
              .build();

      final var expected =
          CustomPdfField.builder()
              .value("Lång text")
              .offset(3)
              .appearance("/Helv 9 Tf 0 g")
              .overflow(new OverflowConfig("overflowField", "Fortsättning"))
              .skipTextFitting(true)
              .build();

      assertEquals(expected, mapField(field));
    }

    @Test
    void shouldLeaveOverflowNullWhenFieldHasNoOverflow() {
      final var field = PdfField.builder().value("Kort text").build();

      assertNull(mapField(field).overflow());
    }
  }

  @Nested
  class TextMapping {

    @Test
    void shouldConvertAllValues() {
      final var text =
          PdfText.builder()
              .value("Utkast")
              .x(10.5F)
              .y(20.5F)
              .appearance(new TextAppearance(9F, TextStyle.BOLD))
              .pageIndex(1)
              .tagIndex(2)
              .build();

      final var expected =
          CustomText.builder()
              .value("Utkast")
              .x(10.5F)
              .y(20.5F)
              .appearance(new Appearance(9F, FontStyle.BOLD))
              .pageIndex(1)
              .tagIndex(2)
              .build();

      assertEquals(expected, mapText(text));
    }

    @Test
    void shouldLeaveAppearanceNullWhenTextHasNoAppearance() {
      final var text = PdfText.builder().value("Utkast").build();

      assertNull(mapText(text).appearance());
    }

    @Test
    void shouldKeepFontSizeWhenAppearanceHasNoStyle() {
      final var text = PdfText.builder().appearance(new TextAppearance(9F, null)).build();

      assertEquals(new Appearance(9F, null), mapText(text).appearance());
    }

    @ParameterizedTest
    @EnumSource(TextStyle.class)
    void shouldConvertEveryTextStyleToTheFontStyleWithTheSameName(TextStyle style) {
      final var text = PdfText.builder().appearance(new TextAppearance(9F, style)).build();

      assertEquals(style.name(), mapText(text).appearance().style().name());
    }
  }

  private static CustomPdfMetadata mapMetadata(PdfMetadata metadata) {
    final var request = CpsPrintRequest.builder().metadata(metadata).build();
    return CustomPrintRequestMapper.toCustomPrintRequest(request).metadata();
  }

  private static CustomPdfField mapField(PdfField field) {
    final var request =
        CpsPrintRequest.builder()
            .metadata(PdfMetadata.builder().build())
            .fields(Map.of("field", field))
            .build();
    return CustomPrintRequestMapper.toCustomPrintRequest(request).fields().get("field");
  }

  private static CustomText mapText(PdfText text) {
    final var request =
        CpsPrintRequest.builder()
            .metadata(PdfMetadata.builder().customTexts(List.of(text)).build())
            .build();
    return CustomPrintRequestMapper.toCustomPrintRequest(request).metadata().customTexts().get(0);
  }
}
