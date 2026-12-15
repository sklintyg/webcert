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

import static se.inera.intyg.webcert.application.print.cps.PrintConstants.NOT_ANSWERED;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.apache.commons.lang3.StringUtils;
import se.inera.intyg.common.support.facade.model.CertificateDataElement;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigCheckboxBoolean;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigCheckboxDateRangeList;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigCheckboxMultipleCode;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigCheckboxMultipleDate;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigDateRange;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigDropdown;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigMessage;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigRadioBoolean;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigRadioMultipleCode;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigRadioMultipleCodeOptionalDropdown;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigViewTable;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigVisualAcuity;
import se.inera.intyg.common.support.facade.model.config.CheckboxDateRange;
import se.inera.intyg.common.support.facade.model.config.CheckboxMultipleCode;
import se.inera.intyg.common.support.facade.model.config.CheckboxMultipleDate;
import se.inera.intyg.common.support.facade.model.config.DropdownItem;
import se.inera.intyg.common.support.facade.model.config.RadioMultipleCode;
import se.inera.intyg.common.support.facade.model.config.RadioMultipleCodeOptionalDropdown;
import se.inera.intyg.common.support.facade.model.config.ViewColumn;
import se.inera.intyg.common.support.facade.model.config.VisualAcuity;
import se.inera.intyg.common.support.facade.model.value.CertificateDataIcfValue;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValueBoolean;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValueCode;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValueCodeList;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValueDate;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValueDateList;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValueDateRange;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValueDateRangeList;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValueDiagnosis;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValueDiagnosisList;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValueDouble;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValueInteger;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValueText;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValueViewList;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValueViewRow;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValueViewTable;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValueViewText;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValueVisualAcuities;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValueVisualAcuity;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValueYear;
import se.inera.intyg.webcert.application.print.api.PrintException;
import se.inera.intyg.webcert.application.print.cps.PrintConstants;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue.LabeledList;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue.LabeledText;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue.Table;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue.Text;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue.TextList;

/**
 * Converts a {@code common} facade element's answer into the text it prints for {@link
 * PrintCategoryConverter}, an unanswered one as {@link PrintConstants#NOT_ANSWERED}. An element
 * type it does not know fails the print.
 *
 * <p>The view elements print as the frontend shows them: a {@code ViewText} as its text; a {@code
 * ViewTable} as a table whose headings are its config columns' texts and whose cells are matched to
 * them by column id, an empty heading or cell as an empty text; a {@code Header} as an empty text;
 * a {@code Message} as a {@link PrintValue.Message}, its message's content with its level. A {@code
 * ViewList} prints as a {@link TextList} of its non-blank texts in its order. A blank {@code
 * ViewText}, a {@code ViewList} without a non-blank text and a {@code ViewTable} without rows print
 * as {@link PrintConstants#NOT_ANSWERED}. A {@code Message} whose level is neither {@code INFO} nor
 * {@code OBSERVE}, or that has no message, fails the print: the general print takes no other level.
 *
 * <p>A {@code CheckboxBoolean} prints as its label before its selected or unselected text. A {@code
 * VisualAcuity} prints as a table with a row per eye, right, left and binocular, each led by its
 * label: its values without and with correction to one decimal in the JVM default locale, as
 * certificate-service prints them ("0,8" under Swedish), and, when the config has a contact lenses
 * label, Ja for each eye's contact lenses when selected and Nej otherwise; a missing value and
 * binocular contact lenses print as "-". One without an answer prints as that table: every value
 * "-" and each eye's contact lenses Nej.
 *
 * <p>A {@code Diagnoses} list, a {@code CheckboxMultipleDate}, a {@code DateRange} and an {@code
 * Integer} print as certificate-service's general print prints them. A {@code Diagnoses} list
 * prints as a table headed "Diagnoskod enligt ICD-10 SE" and an empty heading, a row of code and
 * description per diagnosis in the answer's order, a missing one as an empty text; one whose every
 * diagnosis lacks its code or its description is not answered. A {@code CheckboxMultipleDate}
 * prints as a labeled list of its config options in config order, whatever order the answer holds
 * them in: an option the answer names with its date, a missing date as a null text, and an option
 * the answer does not name as not answered; a date the config does not list fails the print. A
 * {@code DateRange} prints as a table headed by its text and its from and to labels, its one row
 * the two dates, an open end as an empty text; one with neither date is not answered. An {@code
 * Integer} prints as its number and, when it has one, a space and its unit, as common's print does
 * ("100 %"); certificate-service's prints the number alone. An {@code Icf}, which LISJP 1.x has,
 * prints as its codes joined by " - ", a blank line and its text, or as its text alone without
 * codes; one with a blank text is not answered.
 *
 * <p>A {@code CheckboxDateRangeList} and a {@code RadioMultipleCodeOptionalDropdown}, which AG7804
 * 1.x has, print as certificate-service's general print prints them. A {@code
 * CheckboxDateRangeList} prints as a table headed "Nedsättningsgrad", "Från och med" and "Till och
 * med", a row per period in its grade's config order, whatever order the answer holds them in: the
 * grade's config label and the two dates, an open end as an empty text; one without a period that
 * has both dates is not answered. A {@code RadioMultipleCodeOptionalDropdown} prints as the chosen
 * option's label, as a {@code RadioMultipleCode} does; one without a chosen option is not answered.
 * A {@code Dropdown} prints as the chosen item's label, as certificate-service's general print
 * prints its dropdown; one without a chosen item is not answered, though {@link
 * PrintCategoryConverter} leaves such a {@code Dropdown} out of the print. A grade or a code the
 * config does not list fails the print.
 */
final class PrintValueConverter {

  private static final String NO_VALUE = "-";
  private static final String YES = "Ja";
  private static final String NO = "Nej";
  private static final String DIAGNOSIS_CODE_HEADING = "Diagnoskod enligt ICD-10 SE";
  private static final List<String> SICK_LEAVE_HEADINGS =
      List.of("Nedsättningsgrad", "Från och med", "Till och med");

  private PrintValueConverter() {}

  static PrintValue convert(CertificateDataElement element) {
    final var config = element.getConfig();
    final var value = element.getValue();
    return switch (config.getType()) {
      case UE_RADIO_BOOLEAN ->
          radioBoolean(
              (CertificateDataConfigRadioBoolean) config, (CertificateDataValueBoolean) value);
      case UE_RADIO_MULTIPLE_CODE ->
          radioMultipleCode(
              element.getId(),
              (CertificateDataConfigRadioMultipleCode) config,
              (CertificateDataValueCode) value);
      case UE_CHECKBOX_BOOLEAN ->
          checkboxBoolean(
              (CertificateDataConfigCheckboxBoolean) config, (CertificateDataValueBoolean) value);
      case UE_CHECKBOX_MULTIPLE_CODE ->
          checkboxMultipleCode(
              element.getId(),
              (CertificateDataConfigCheckboxMultipleCode) config,
              (CertificateDataValueCodeList) value);
      case UE_DATE -> date((CertificateDataValueDate) value);
      case UE_YEAR -> year((CertificateDataValueYear) value);
      case UE_TEXTFIELD, UE_TEXTAREA -> text((CertificateDataValueText) value);
      case UE_VIEW_TEXT -> viewText((CertificateDataValueViewText) value);
      case UE_VIEW_LIST -> viewList((CertificateDataValueViewList) value);
      case UE_VIEW_TABLE ->
          viewTable((CertificateDataConfigViewTable) config, (CertificateDataValueViewTable) value);
      case UE_VISUAL_ACUITY ->
          visualAcuity(
              (CertificateDataConfigVisualAcuity) config,
              (CertificateDataValueVisualAcuities) value);
      case UE_HEADER -> new Text("");
      case UE_MESSAGE -> message(element.getId(), (CertificateDataConfigMessage) config);
      case UE_DIAGNOSES -> diagnoses((CertificateDataValueDiagnosisList) value);
      case UE_CHECKBOX_MULTIPLE_DATE ->
          checkboxMultipleDate(
              element.getId(),
              (CertificateDataConfigCheckboxMultipleDate) config,
              (CertificateDataValueDateList) value);
      case UE_DATE_RANGE ->
          dateRange((CertificateDataConfigDateRange) config, (CertificateDataValueDateRange) value);
      case UE_INTEGER -> integer((CertificateDataValueInteger) value);
      case UE_ICF -> icf((CertificateDataIcfValue) value);
      case UE_CHECKBOX_DATE_RANGE_LIST ->
          checkboxDateRangeList(
              element.getId(),
              (CertificateDataConfigCheckboxDateRangeList) config,
              (CertificateDataValueDateRangeList) value);
      case UE_RADIO_MULTIPLE_CODE_OPTIONAL_DROPDOWN ->
          radioMultipleCodeOptionalDropdown(
              element.getId(),
              (CertificateDataConfigRadioMultipleCodeOptionalDropdown) config,
              (CertificateDataValueCode) value);
      case UE_DROPDOWN ->
          dropdown(
              element.getId(),
              (CertificateDataConfigDropdown) config,
              (CertificateDataValueCode) value);
      default ->
          throw new PrintException(
              "Unsupported element type %s for element %s"
                  .formatted(config.getType(), element.getId()),
              null);
    };
  }

  private static PrintValue radioBoolean(
      CertificateDataConfigRadioBoolean config, CertificateDataValueBoolean value) {
    if (value == null || value.getSelected() == null) {
      return notAnswered();
    }
    return new Text(
        Boolean.TRUE.equals(value.getSelected())
            ? config.getSelectedText()
            : config.getUnselectedText());
  }

  private static PrintValue checkboxBoolean(
      CertificateDataConfigCheckboxBoolean config, CertificateDataValueBoolean value) {
    if (value == null || value.getSelected() == null) {
      return new LabeledText(config.getLabel(), NOT_ANSWERED);
    }
    return new LabeledText(
        config.getLabel(),
        Boolean.TRUE.equals(value.getSelected())
            ? config.getSelectedText()
            : config.getUnselectedText());
  }

  private static PrintValue radioMultipleCode(
      String elementId,
      CertificateDataConfigRadioMultipleCode config,
      CertificateDataValueCode value) {
    return chosenOptionText(
        elementId, value, config.getList(), RadioMultipleCode::getId, RadioMultipleCode::getLabel);
  }

  private static PrintValue radioMultipleCodeOptionalDropdown(
      String elementId,
      CertificateDataConfigRadioMultipleCodeOptionalDropdown config,
      CertificateDataValueCode value) {
    return chosenOptionText(
        elementId,
        value,
        config.getList(),
        RadioMultipleCodeOptionalDropdown::getId,
        RadioMultipleCodeOptionalDropdown::getLabel);
  }

  private static PrintValue dropdown(
      String elementId, CertificateDataConfigDropdown config, CertificateDataValueCode value) {
    return chosenOptionText(
        elementId, value, config.getList(), DropdownItem::getId, DropdownItem::getLabel);
  }

  /**
   * Whether a code value names a chosen option: a value with a non-blank id. Both the not-answered
   * text of the code answers and {@link PrintCategoryConverter}'s leaving out of an unanswered
   * {@code Dropdown} ask this, so the two agree.
   */
  static boolean isChosen(CertificateDataValueCode value) {
    return value != null && StringUtils.isNotBlank(value.getId());
  }

  private static <T> PrintValue chosenOptionText(
      String elementId,
      CertificateDataValueCode value,
      List<T> options,
      Function<T, String> optionId,
      Function<T, String> optionLabel) {
    if (!isChosen(value)) {
      return notAnswered();
    }
    return new Text(label(elementId, value.getId(), options, optionId, optionLabel));
  }

  private static <T> String label(
      String elementId,
      String id,
      List<T> options,
      Function<T, String> optionId,
      Function<T, String> optionLabel) {
    return options.stream()
        .filter(option -> Objects.equals(id, optionId.apply(option)))
        .findFirst()
        .map(optionLabel)
        .orElseThrow(() -> codeNotInConfig(id, elementId));
  }

  private static PrintValue checkboxMultipleCode(
      String elementId,
      CertificateDataConfigCheckboxMultipleCode config,
      CertificateDataValueCodeList value) {
    if (value == null || value.getList() == null || value.getList().isEmpty()) {
      return notAnswered();
    }
    final Set<String> configIds =
        config.getList().stream().map(CheckboxMultipleCode::getId).collect(Collectors.toSet());
    final Set<String> selectedIds =
        value.getList().stream().map(CertificateDataValueCode::getId).collect(Collectors.toSet());
    final var unknownId = selectedIds.stream().filter(id -> !configIds.contains(id)).findFirst();
    if (unknownId.isPresent()) {
      throw codeNotInConfig(unknownId.get(), elementId);
    }
    return new TextList(
        config.getList().stream()
            .filter(code -> selectedIds.contains(code.getId()))
            .map(CheckboxMultipleCode::getLabel)
            .toList());
  }

  private static PrintValue date(CertificateDataValueDate value) {
    if (value == null || value.getDate() == null) {
      return notAnswered();
    }
    return new Text(value.getDate().toString());
  }

  private static PrintValue year(CertificateDataValueYear value) {
    if (value == null || value.getYear() == null) {
      return notAnswered();
    }
    return new Text(value.getYear().toString());
  }

  private static PrintValue text(CertificateDataValueText value) {
    if (value == null || StringUtils.isBlank(value.getText())) {
      return notAnswered();
    }
    return new Text(value.getText());
  }

  private static PrintValue viewText(CertificateDataValueViewText value) {
    if (value == null || StringUtils.isBlank(value.getText())) {
      return notAnswered();
    }
    return new Text(value.getText());
  }

  private static PrintValue viewList(CertificateDataValueViewList value) {
    final var texts =
        value == null || value.getList() == null
            ? List.<String>of()
            : value.getList().stream()
                .filter(Objects::nonNull)
                .map(CertificateDataValueViewText::getText)
                .filter(StringUtils::isNotBlank)
                .toList();
    return texts.isEmpty() ? notAnswered() : new TextList(texts);
  }

  private static PrintValue viewTable(
      CertificateDataConfigViewTable config, CertificateDataValueViewTable value) {
    if (value == null || value.getRows() == null || value.getRows().isEmpty()) {
      return notAnswered();
    }
    final var columnIds = config.getColumns().stream().map(ViewColumn::getId).toList();
    return new Table(
        config.getColumns().stream()
            .map(column -> Objects.requireNonNullElse(column.getText(), ""))
            .toList(),
        value.getRows().stream().map(row -> cells(columnIds, row)).toList());
  }

  private static List<String> cells(List<String> columnIds, CertificateDataValueViewRow row) {
    final List<CertificateDataValueText> cells =
        row.getColumns() == null ? List.of() : row.getColumns();
    return columnIds.stream()
        .map(
            columnId ->
                cells.stream()
                    .filter(cell -> Objects.equals(columnId, cell.getId()))
                    .findFirst()
                    .map(CertificateDataValueText::getText)
                    .orElse(""))
        .toList();
  }

  private static PrintValue visualAcuity(
      CertificateDataConfigVisualAcuity config, CertificateDataValueVisualAcuities value) {
    final var rightEyeValue = value == null ? null : value.getRightEye();
    final var leftEyeValue = value == null ? null : value.getLeftEye();
    final var rightEye = eye(config.getRightEye(), rightEyeValue);
    final var leftEye = eye(config.getLeftEye(), leftEyeValue);
    final var binocular = eye(config.getBinocular(), value == null ? null : value.getBinocular());
    if (config.getContactLensesLabel() == null) {
      return new Table(
          List.of(config.getWithoutCorrectionLabel(), config.getWithCorrectionLabel()),
          List.of(rightEye, leftEye, binocular));
    }
    return new Table(
        List.of(
            config.getWithoutCorrectionLabel(),
            config.getWithCorrectionLabel(),
            config.getContactLensesLabel()),
        List.of(
            withCell(rightEye, contactLenses(rightEyeValue)),
            withCell(leftEye, contactLenses(leftEyeValue)),
            withCell(binocular, NO_VALUE)));
  }

  private static List<String> eye(VisualAcuity config, CertificateDataValueVisualAcuity value) {
    return value == null
        ? List.of(config.getLabel(), NO_VALUE, NO_VALUE)
        : List.of(
            config.getLabel(),
            acuity(value.getWithoutCorrection()),
            acuity(value.getWithCorrection()));
  }

  private static String acuity(CertificateDataValueDouble value) {
    return value == null || value.getValue() == null
        ? NO_VALUE
        : String.format("%.1f", value.getValue());
  }

  private static String contactLenses(CertificateDataValueVisualAcuity eye) {
    return eye != null
            && eye.getContactLenses() != null
            && Boolean.TRUE.equals(eye.getContactLenses().getSelected())
        ? YES
        : NO;
  }

  private static List<String> withCell(List<String> row, String cell) {
    return Stream.concat(row.stream(), Stream.of(cell)).toList();
  }

  private static PrintValue diagnoses(CertificateDataValueDiagnosisList value) {
    if (value == null
        || value.getList() == null
        || value.getList().isEmpty()
        || value.getList().stream().allMatch(PrintValueConverter::lacksCodeOrDescription)) {
      return notAnswered();
    }
    return new Table(
        List.of(DIAGNOSIS_CODE_HEADING, ""),
        value.getList().stream()
            .map(
                diagnosis ->
                    List.of(
                        Objects.requireNonNullElse(diagnosis.getCode(), ""),
                        Objects.requireNonNullElse(diagnosis.getDescription(), "")))
            .toList());
  }

  private static boolean lacksCodeOrDescription(CertificateDataValueDiagnosis diagnosis) {
    return StringUtils.isBlank(diagnosis.getCode())
        || StringUtils.isBlank(diagnosis.getDescription());
  }

  private static PrintValue checkboxMultipleDate(
      String elementId,
      CertificateDataConfigCheckboxMultipleDate config,
      CertificateDataValueDateList value) {
    if (value == null || value.getList() == null || value.getList().isEmpty()) {
      return notAnswered();
    }
    final Set<String> configIds =
        config.getList().stream().map(CheckboxMultipleDate::getId).collect(Collectors.toSet());
    final var unknownId =
        value.getList().stream()
            .map(CertificateDataValueDate::getId)
            .filter(id -> !configIds.contains(id))
            .findFirst();
    if (unknownId.isPresent()) {
      throw codeNotInConfig(unknownId.get(), elementId);
    }
    return new LabeledList(
        config.getList().stream()
            .flatMap(checkbox -> checkboxDates(checkbox, value.getList()))
            .toList());
  }

  /**
   * The rows of one config option: its label with each date the answer gives it, a missing date as
   * a null text, or its label with {@link PrintConstants#NOT_ANSWERED} when the answer does not
   * name it.
   */
  private static Stream<LabeledText> checkboxDates(
      CheckboxMultipleDate checkbox, List<CertificateDataValueDate> dates) {
    final var checked =
        dates.stream().filter(date -> Objects.equals(checkbox.getId(), date.getId())).toList();
    if (checked.isEmpty()) {
      return Stream.of(new LabeledText(checkbox.getLabel(), NOT_ANSWERED));
    }
    return checked.stream()
        .map(date -> new LabeledText(checkbox.getLabel(), Objects.toString(date.getDate(), null)));
  }

  private static PrintValue dateRange(
      CertificateDataConfigDateRange config, CertificateDataValueDateRange value) {
    if (value == null || (value.getFrom() == null && value.getTo() == null)) {
      return notAnswered();
    }
    return new Table(
        List.of(
            Objects.requireNonNullElse(config.getText(), ""),
            Objects.requireNonNullElse(config.getFromLabel(), ""),
            Objects.requireNonNullElse(config.getToLabel(), "")),
        List.of(
            List.of(Objects.toString(value.getFrom(), ""), Objects.toString(value.getTo(), ""))));
  }

  private static PrintValue checkboxDateRangeList(
      String elementId,
      CertificateDataConfigCheckboxDateRangeList config,
      CertificateDataValueDateRangeList value) {
    if (value == null
        || value.getList() == null
        || value.getList().stream().noneMatch(PrintValueConverter::hasBothEnds)) {
      return notAnswered();
    }
    final var grades = config.getList().stream().map(CheckboxDateRange::getId).toList();
    return new Table(
        SICK_LEAVE_HEADINGS,
        value.getList().stream()
            .sorted(Comparator.comparingInt(period -> grades.indexOf(period.getId())))
            .map(period -> periodRow(elementId, config, period))
            .toList());
  }

  private static List<String> periodRow(
      String elementId,
      CertificateDataConfigCheckboxDateRangeList config,
      CertificateDataValueDateRange period) {
    return List.of(
        label(
            elementId,
            period.getId(),
            config.getList(),
            CheckboxDateRange::getId,
            CheckboxDateRange::getLabel),
        Objects.toString(period.getFrom(), ""),
        Objects.toString(period.getTo(), ""));
  }

  private static boolean hasBothEnds(CertificateDataValueDateRange period) {
    return period.getFrom() != null && period.getTo() != null;
  }

  private static PrintValue icf(CertificateDataIcfValue value) {
    if (value == null || StringUtils.isBlank(value.getText())) {
      return notAnswered();
    }
    if (value.getIcfCodes() == null || value.getIcfCodes().isEmpty()) {
      return new Text(value.getText());
    }
    return new Text(String.join(" - ", value.getIcfCodes()) + "\n\n" + value.getText());
  }

  private static PrintValue integer(CertificateDataValueInteger value) {
    if (value == null || value.getValue() == null) {
      return notAnswered();
    }
    final var number = value.getValue().toString();
    final var unit = value.getUnitOfMeasurement();
    return new Text(StringUtils.isBlank(unit) ? number : number + " " + unit);
  }

  private static PrintValue message(String elementId, CertificateDataConfigMessage config) {
    final var message = config.getMessage();
    if (message == null) {
      throw new PrintException("Message element %s has no message".formatted(elementId), null);
    }
    final var level =
        switch (message.getLevel()) {
          case INFO -> PrintValue.MessageLevel.INFO;
          case OBSERVE -> PrintValue.MessageLevel.OBSERVE;
          case null, default ->
              throw new PrintException(
                  "Message element %s has level %s, which the general print does not take"
                      .formatted(elementId, message.getLevel()),
                  null);
        };
    return new PrintValue.Message(message.getContent(), level);
  }

  private static Text notAnswered() {
    return new Text(NOT_ANSWERED);
  }

  private static PrintException codeNotInConfig(String codeId, String elementId) {
    return new PrintException(
        "Code %s of element %s is not in its config list".formatted(codeId, elementId), null);
  }
}
