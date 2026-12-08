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

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import se.inera.intyg.webcert.application.print.cps.port.CpsPrintRequest;
import se.inera.intyg.webcert.application.print.cps.port.PdfField;
import se.inera.intyg.webcert.application.print.cps.port.PdfMetadata;
import se.inera.intyg.webcert.application.print.cps.port.PdfText;
import se.inera.intyg.webcert.application.print.cps.port.TextAppearance;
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

final class CustomPrintRequestMapper {

  private CustomPrintRequestMapper() {}

  static CustomPrintRequest toCustomPrintRequest(CpsPrintRequest request) {
    return CustomPrintRequest.builder()
        .template(request.template())
        .metadata(toCustomPdfMetadata(request.metadata()))
        .fields(toCustomPdfFields(request.fields()))
        .build();
  }

  private static CustomPdfMetadata toCustomPdfMetadata(PdfMetadata metadata) {
    final var accessibility = metadata.accessibilityMetadata();
    final var watermark = metadata.watermark();
    final var personId = metadata.personId();
    return CustomPdfMetadata.builder()
        .customTexts(toCustomTexts(metadata.customTexts()))
        .accessibilityMetadata(
            accessibility == null ? null : new AccessibilityMetadata(accessibility.title()))
        .rightMarginText(metadata.rightMarginText())
        .watermark(watermark == null ? null : new Watermark(watermark.text()))
        .overflowPageIndex(metadata.overflowPageIndex())
        .personId(
            personId == null ? null : new PersonIdConfig(personId.fieldId(), personId.value()))
        .build();
  }

  private static List<CustomText> toCustomTexts(List<PdfText> texts) {
    if (texts == null) {
      return Collections.emptyList();
    }
    return texts.stream().map(CustomPrintRequestMapper::toCustomText).toList();
  }

  private static CustomText toCustomText(PdfText text) {
    return CustomText.builder()
        .value(text.value())
        .x(text.x())
        .y(text.y())
        .appearance(toAppearance(text.appearance()))
        .pageIndex(text.pageIndex())
        .tagIndex(text.tagIndex())
        .build();
  }

  private static Appearance toAppearance(TextAppearance appearance) {
    if (appearance == null) {
      return null;
    }
    final var style =
        appearance.style() == null ? null : FontStyle.valueOf(appearance.style().name());
    return new Appearance(appearance.fontSize(), style);
  }

  private static Map<String, CustomPdfField> toCustomPdfFields(Map<String, PdfField> fields) {
    if (fields == null) {
      return Collections.emptyMap();
    }
    final Map<String, CustomPdfField> result = new LinkedHashMap<>();
    fields.forEach((id, field) -> result.put(id, toCustomPdfField(field)));
    return result;
  }

  private static CustomPdfField toCustomPdfField(PdfField field) {
    final var overflow = field.overflow();
    return CustomPdfField.builder()
        .value(field.value())
        .offset(field.offset())
        .appearance(field.appearance())
        .overflow(
            overflow == null
                ? null
                : new OverflowConfig(overflow.overflowFieldId(), overflow.overflowLabel()))
        .skipTextFitting(field.skipTextFitting())
        .build();
  }
}
