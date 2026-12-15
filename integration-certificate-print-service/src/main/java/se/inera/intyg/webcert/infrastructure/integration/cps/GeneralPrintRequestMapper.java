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

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import se.inera.intyg.webcert.application.print.cps.port.GeneralPrintJob;
import se.inera.intyg.webcert.application.print.cps.port.PrintCategory;
import se.inera.intyg.webcert.application.print.cps.port.PrintMetadata;
import se.inera.intyg.webcert.application.print.cps.port.PrintQuestion;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.GeneralPrintCategory;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.GeneralPrintMetadata;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.GeneralPrintQuestion;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.GeneralPrintRequest;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.GeneralPrintText;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.GeneralPrintValue;

final class GeneralPrintRequestMapper {

  private GeneralPrintRequestMapper() {}

  static GeneralPrintRequest toGeneralPrintRequest(GeneralPrintJob job) {
    return GeneralPrintRequest.builder()
        .categories(toGeneralPrintCategories(job.categories()))
        .metadata(toGeneralPrintMetadata(job.metadata()))
        .build();
  }

  private static List<GeneralPrintCategory> toGeneralPrintCategories(
      List<PrintCategory> categories) {
    if (categories == null) {
      return Collections.emptyList();
    }
    return categories.stream().map(GeneralPrintRequestMapper::toGeneralPrintCategory).toList();
  }

  private static GeneralPrintCategory toGeneralPrintCategory(PrintCategory category) {
    return GeneralPrintCategory.builder()
        .id(category.id())
        .name(category.name())
        .questions(toGeneralPrintQuestions(category.questions()))
        .build();
  }

  private static List<GeneralPrintQuestion> toGeneralPrintQuestions(List<PrintQuestion> questions) {
    if (questions == null) {
      return Collections.emptyList();
    }
    return questions.stream().map(GeneralPrintRequestMapper::toGeneralPrintQuestion).toList();
  }

  private static GeneralPrintQuestion toGeneralPrintQuestion(PrintQuestion question) {
    return GeneralPrintQuestion.builder()
        .id(question.id())
        .header(question.header())
        .name(question.name())
        .value(toGeneralPrintValue(question.value()))
        .subquestions(toGeneralPrintQuestions(question.subquestions()))
        .build();
  }

  private static GeneralPrintValue toGeneralPrintValue(PrintValue value) {
    return switch (value) {
      case null -> null;
      case PrintValue.Text(var text) -> new GeneralPrintValue.Text(text);
      case PrintValue.TextList(var list) -> new GeneralPrintValue.ListValue(list);
      case PrintValue.Table(var headings, var values) ->
          new GeneralPrintValue.Table(headings, values);
      case PrintValue.LabeledList(var list) ->
          new GeneralPrintValue.LabeledList(toGeneralPrintLabeledTexts(list));
      case PrintValue.LabeledText text -> toGeneralPrintLabeledText(text);
      case PrintValue.Message(var text, var level) ->
          new GeneralPrintValue.Message(text, toGeneralPrintMessageLevel(level));
    };
  }

  private static GeneralPrintValue.MessageLevel toGeneralPrintMessageLevel(
      PrintValue.MessageLevel level) {
    return switch (level) {
      case INFO -> GeneralPrintValue.MessageLevel.INFO;
      case OBSERVE -> GeneralPrintValue.MessageLevel.OBSERVE;
    };
  }

  private static List<GeneralPrintValue.LabeledText> toGeneralPrintLabeledTexts(
      List<PrintValue.LabeledText> texts) {
    if (texts == null) {
      return Collections.emptyList();
    }
    return texts.stream().map(GeneralPrintRequestMapper::toGeneralPrintLabeledText).toList();
  }

  private static GeneralPrintValue.LabeledText toGeneralPrintLabeledText(
      PrintValue.LabeledText text) {
    return new GeneralPrintValue.LabeledText(text.label(), text.text());
  }

  private static GeneralPrintMetadata toGeneralPrintMetadata(PrintMetadata metadata) {
    return GeneralPrintMetadata.builder()
        .name(metadata.name())
        .fileName(metadata.fileName())
        .version(metadata.version())
        .typeId(metadata.typeId())
        .certificateId(metadata.certificateId())
        .signingDate(toSigningDate(metadata.signed()))
        .sentDate(toSentDate(metadata.sent()))
        .recipientLogo(metadata.recipientLogo())
        .recipientName(metadata.recipientName())
        .recipientId(metadata.recipientId())
        .canSendElectronically(metadata.canSendElectronically())
        .applicationOrigin(metadata.applicationOrigin())
        .personId(metadata.personId())
        .description(metadata.description())
        .issuerName(metadata.issuerName())
        .issuerQualifications(metadata.issuerQualifications())
        .issuingUnit(metadata.issuingUnit())
        .unitInformation(metadata.unitInformation())
        .generalPrintText(toGeneralPrintText(metadata.leftMarginText(), metadata.draftAlertText()))
        .revoked(metadata.revoked())
        .watermarkText(metadata.watermarkText())
        .build();
  }

  private static String toSigningDate(LocalDateTime signed) {
    return signed == null ? null : signed.format(DateTimeFormatter.ISO_DATE);
  }

  private static String toSentDate(LocalDateTime sent) {
    return sent == null ? null : sent.toString();
  }

  private static GeneralPrintText toGeneralPrintText(String leftMarginText, String draftAlertText) {
    if (leftMarginText == null && draftAlertText == null) {
      return null;
    }
    return new GeneralPrintText(leftMarginText, draftAlertText);
  }
}
