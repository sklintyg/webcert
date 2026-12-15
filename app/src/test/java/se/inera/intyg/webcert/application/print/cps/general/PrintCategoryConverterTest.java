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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static se.inera.intyg.webcert.application.print.cps.PrintConstants.NOT_ANSWERED;

import java.time.LocalDate;
import java.time.Month;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import se.inera.intyg.common.support.facade.model.Certificate;
import se.inera.intyg.common.support.facade.model.CertificateDataElement;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfig;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigCategory;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigCheckboxBoolean;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigCheckboxDateRangeList;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigCheckboxMultipleCode;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigCheckboxMultipleDate;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigDate;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigDateRange;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigDiagnoses;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigDropdown;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigHeader;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigIcf;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigInteger;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigMedicalInvestigation;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigMessage;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigRadioBoolean;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigRadioMultipleCode;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigRadioMultipleCodeOptionalDropdown;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigTextArea;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigTextField;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigViewList;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigViewTable;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigViewText;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigVisualAcuity;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigYear;
import se.inera.intyg.common.support.facade.model.config.CheckboxDateRange;
import se.inera.intyg.common.support.facade.model.config.CheckboxMultipleCode;
import se.inera.intyg.common.support.facade.model.config.CheckboxMultipleDate;
import se.inera.intyg.common.support.facade.model.config.DropdownItem;
import se.inera.intyg.common.support.facade.model.config.Message;
import se.inera.intyg.common.support.facade.model.config.MessageLevel;
import se.inera.intyg.common.support.facade.model.config.RadioMultipleCode;
import se.inera.intyg.common.support.facade.model.config.RadioMultipleCodeOptionalDropdown;
import se.inera.intyg.common.support.facade.model.config.ViewColumn;
import se.inera.intyg.common.support.facade.model.config.VisualAcuity;
import se.inera.intyg.common.support.facade.model.value.CertificateDataIcfValue;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValue;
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
import se.inera.intyg.webcert.application.print.cps.port.PrintCategory;
import se.inera.intyg.webcert.application.print.cps.port.PrintQuestion;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue.LabeledList;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue.LabeledText;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue.Table;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue.Text;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue.TextList;

class PrintCategoryConverterTest {

  private static final String CATEGORY_ID = "kategori";
  private static final String QUESTION_ID = "1.1";
  private static final Text UNANSWERED = new Text(NOT_ANSWERED);
  private static final String MESSAGE_CONTENT = "Meddelandets innehåll";
  private static final String PROGNOSIS_ID = "39";
  private static final String TIME_PERIOD_ID = "39.1";
  private static final String PROGNOSIS_LIKELY = "Patienten kommer med stor sannolikhet att återgå";
  private static final String PROGNOSIS_AFTER_DAYS = "Patienten återgår efter x antal dagar";
  // Visual acuity prints in the JVM default locale, as certificate-service does; the tests pin it.
  private static final Locale PRINT_LOCALE = Locale.forLanguageTag("sv-SE");

  private static Locale defaultLocale;

  @BeforeAll
  static void pinDefaultLocale() {
    defaultLocale = Locale.getDefault();
    Locale.setDefault(PRINT_LOCALE);
  }

  @AfterAll
  static void restoreDefaultLocale() {
    Locale.setDefault(defaultLocale);
  }

  @Test
  void shallConvertCategoriesInIndexOrder() {
    final var certificate =
        certificate(category("a", 3, "Tre"), category("z", 1, "Ett"), category("m", 2, "Två"));

    assertEquals(
        List.of(printCategory("z", "Ett"), printCategory("m", "Två"), printCategory("a", "Tre")),
        PrintCategoryConverter.convert(certificate));
  }

  @Test
  void shallPlaceQuestionsUnderTheirCategoryInIndexOrder() {
    final var certificate =
        certificate(
            textField("a2", "A", 4, "A två"),
            textField("b2", "B", 1, "B två"),
            category("A", 3, "Kategori A"),
            textField("b1", "B", 2, "B ett"),
            category("B", 0, "Kategori B"),
            textField("a1", "A", 5, "A ett"));

    assertEquals(
        List.of(
            printCategory(
                "B", "Kategori B", printQuestion("b2", "B två"), printQuestion("b1", "B ett")),
            printCategory(
                "A", "Kategori A", printQuestion("a2", "A två"), printQuestion("a1", "A ett"))),
        PrintCategoryConverter.convert(certificate));
  }

  @Test
  void shallNestSubquestionsUnderTheirParentQuestion() {
    final var certificate =
        certificate(
            textField("107.5", "107.3", 3, "Tredje nivån"),
            category(CATEGORY_ID, 0, "Kategori"),
            textField("107.3", "107", 2, "Andra nivån"),
            textField("107", CATEGORY_ID, 1, "Första nivån"));

    assertEquals(
        List.of(
            printCategory(
                CATEGORY_ID,
                "Kategori",
                printQuestion(
                    "107",
                    "Första nivån",
                    printQuestion(
                        "107.3", "Andra nivån", printQuestion("107.5", "Tredje nivån"))))),
        PrintCategoryConverter.convert(certificate));
  }

  @Test
  void shallNameCategoriesAndQuestionsByConfigText() {
    final var certificate =
        certificate(
            element(
                CATEGORY_ID,
                null,
                0,
                CertificateDataConfigCategory.builder()
                    .text("Kategoritext")
                    .label("Kategorietikett")
                    .header("Kategorirubrik")
                    .build(),
                null),
            element(
                QUESTION_ID,
                CATEGORY_ID,
                1,
                CertificateDataConfigTextField.builder()
                    .text("Frågetext")
                    .label("Frågeetikett")
                    .header("Frågerubrik")
                    .build(),
                null));

    assertEquals(
        List.of(
            printCategory(
                CATEGORY_ID,
                "Kategoritext",
                new PrintQuestion(QUESTION_ID, "Frågerubrik", "Frågetext", UNANSWERED, List.of()))),
        PrintCategoryConverter.convert(certificate));
  }

  // LISJP's and AG7804's questions 17, 19, 20 and 35 set a header on a text area or an ICF config.
  static Stream<Arguments> configsWithAHeader() {
    return Stream.of(
        Arguments.of(
            CertificateDataConfigTextArea.builder()
                .text("Ange vad syftet är")
                .header("Pågående medicinska behandlingar/åtgärder.")
                .build(),
            "Pågående medicinska behandlingar/åtgärder.",
            "Ange vad syftet är"),
        Arguments.of(
            CertificateDataConfigIcf.builder()
                .text("Beskriv undersökningsfynd")
                .header("Funktionsnedsättning")
                .build(),
            "Funktionsnedsättning",
            "Beskriv undersökningsfynd"));
  }

  @ParameterizedTest
  @MethodSource("configsWithAHeader")
  void shallSendAQuestionsHeaderWhateverItsConfigType(
      CertificateDataConfig config, String expectedHeader, String expectedName) {
    assertEquals(
        new PrintQuestion(QUESTION_ID, expectedHeader, expectedName, UNANSWERED, List.of()),
        printedQuestion(config, null));
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = "  ")
  void shallSendNoHeaderWhenTheConfigsHeaderIsBlank(String header) {
    final var config = CertificateDataConfigTextArea.builder().text("Fråga").header(header).build();

    assertNull(printedQuestion(config, null).header());
  }

  @Test
  void shallKeepASubquestionsHeaderOnTheSubquestion() {
    final var certificate =
        certificate(
            category(CATEGORY_ID, 0, "Kategori"),
            textField("19", CATEGORY_ID, 1, "Förälder"),
            element(
                "19.1",
                "19",
                2,
                CertificateDataConfigTextArea.builder()
                    .text("Underfråga")
                    .header("Underrubrik")
                    .build(),
                null));

    assertEquals(
        List.of(
            printCategory(
                CATEGORY_ID,
                "Kategori",
                printQuestion(
                    "19",
                    "Förälder",
                    new PrintQuestion(
                        "19.1", "Underrubrik", "Underfråga", UNANSWERED, List.of())))),
        PrintCategoryConverter.convert(certificate));
  }

  static Stream<Arguments> radioBooleanValues() {
    return Stream.of(
        Arguments.of(booleanValue(true), "Valt"),
        Arguments.of(booleanValue(false), "Ej valt"),
        Arguments.of(booleanValue(null), NOT_ANSWERED),
        Arguments.of(null, NOT_ANSWERED));
  }

  @ParameterizedTest
  @MethodSource("radioBooleanValues")
  void shallPrintRadioBoolean(CertificateDataValueBoolean value, String expected) {
    final var config =
        CertificateDataConfigRadioBoolean.builder()
            .text("Fråga")
            .selectedText("Valt")
            .unselectedText("Ej valt")
            .build();

    assertEquals(new Text(expected), printedValue(config, value));
  }

  static Stream<Arguments> checkboxBooleanValues() {
    return Stream.of(
        Arguments.of(booleanValue(true), "Valt"),
        Arguments.of(booleanValue(false), "Ej valt"),
        Arguments.of(booleanValue(null), NOT_ANSWERED),
        Arguments.of(null, NOT_ANSWERED));
  }

  @ParameterizedTest
  @MethodSource("checkboxBooleanValues")
  void shallPrintCheckboxBooleanAsLabeledText(CertificateDataValueBoolean value, String expected) {
    final var config =
        CertificateDataConfigCheckboxBoolean.builder()
            .text("Fråga")
            .label("Etikett")
            .selectedText("Valt")
            .unselectedText("Ej valt")
            .build();

    assertEquals(new LabeledText("Etikett", expected), printedValue(config, value));
  }

  @Test
  void shallPrintVisualAcuityAsTableWithAnEyePerRow() {
    final var value = visualAcuities(eye(0.5, 0.8, null), eye(1.0, 1.5, null), eye(0.7, 2.0, null));

    assertEquals(
        new Table(
            List.of("Utan korrektion", "Med korrektion"),
            List.of(
                List.of("Höger öga", "0,5", "0,8"),
                List.of("Vänster öga", "1,0", "1,5"),
                List.of("Binokulärt", "0,7", "2,0"))),
        printedValue(visualAcuityConfig(null), value));
  }

  @Test
  void shallPrintDashForMissingVisualAcuityValue() {
    final var rightEye =
        CertificateDataValueVisualAcuity.builder().withoutCorrection(acuity(0.8)).build();
    final var value = visualAcuities(rightEye, null, eye(null, 1.2, null));

    assertEquals(
        new Table(
            List.of("Utan korrektion", "Med korrektion"),
            List.of(
                List.of("Höger öga", "0,8", "-"),
                List.of("Vänster öga", "-", "-"),
                List.of("Binokulärt", "-", "1,2"))),
        printedValue(visualAcuityConfig(null), value));
  }

  static Stream<CertificateDataValueVisualAcuities> visualAcuityNotAnswered() {
    return Stream.of(
        null,
        visualAcuities(eye(null, null, null), eye(null, null, null), eye(null, null, null)),
        visualAcuities(null, null, null));
  }

  @ParameterizedTest
  @MethodSource("visualAcuityNotAnswered")
  void shallPrintVisualAcuityNotAnsweredAsEmptyTable(CertificateDataValueVisualAcuities value) {
    assertEquals(
        new Table(
            List.of("Utan korrektion", "Med korrektion", "Kontaktlinser"),
            List.of(
                List.of("Höger öga", "-", "-", "Nej"),
                List.of("Vänster öga", "-", "-", "Nej"),
                List.of("Binokulärt", "-", "-", "-"))),
        printedValue(visualAcuityConfig("Kontaktlinser"), value));
  }

  static Stream<Arguments> contactLenses() {
    return Stream.of(
        Arguments.of(
            booleanValue(true),
            eye(0.6, 0.9, booleanValue(false)),
            "Ja",
            List.of("Vänster öga", "0,6", "0,9", "Nej")),
        Arguments.of(
            booleanValue(false),
            eye(0.6, 0.9, booleanValue(true)),
            "Nej",
            List.of("Vänster öga", "0,6", "0,9", "Ja")),
        Arguments.of(
            booleanValue(null),
            eye(0.6, 0.9, null),
            "Nej",
            List.of("Vänster öga", "0,6", "0,9", "Nej")),
        Arguments.of(booleanValue(true), null, "Ja", List.of("Vänster öga", "-", "-", "Nej")));
  }

  @ParameterizedTest
  @MethodSource("contactLenses")
  void shallPrintContactLensesForEachEye(
      CertificateDataValueBoolean right,
      CertificateDataValueVisualAcuity leftEye,
      String expectedRight,
      List<String> expectedLeftRow) {
    final var value =
        visualAcuities(eye(0.5, 0.8, right), leftEye, eye(0.7, 1.0, booleanValue(true)));

    assertEquals(
        new Table(
            List.of("Utan korrektion", "Med korrektion", "Kontaktlinser"),
            List.of(
                List.of("Höger öga", "0,5", "0,8", expectedRight),
                expectedLeftRow,
                List.of("Binokulärt", "0,7", "1,0", "-"))),
        printedValue(visualAcuityConfig("Kontaktlinser"), value));
  }

  @Test
  void shallPrintRadioMultipleCodeLabel() {
    final var value = CertificateDataValueCode.builder().id("E11").code("E10").build();

    assertEquals(new Text("Typ 2"), printedValue(radioMultipleCodeConfig(), value));
  }

  static Stream<CertificateDataValueCode> radioMultipleCodeNotAnswered() {
    return Stream.of(
        null,
        CertificateDataValueCode.builder().id(null).code("E10").build(),
        CertificateDataValueCode.builder().id(" ").code("E10").build());
  }

  @ParameterizedTest
  @MethodSource("radioMultipleCodeNotAnswered")
  void shallPrintRadioMultipleCodeNotAnswered(CertificateDataValueCode value) {
    assertEquals(UNANSWERED, printedValue(radioMultipleCodeConfig(), value));
  }

  @Test
  void shallFailOnRadioMultipleCodeNotInConfig() {
    final var value = CertificateDataValueCode.builder().id("OKAND").code("E10").build();
    final var certificate = certificateWithQuestion(radioMultipleCodeConfig(), value);

    final var exception =
        assertThrows(PrintException.class, () -> PrintCategoryConverter.convert(certificate));

    assertTrue(exception.getMessage().contains(QUESTION_ID), exception.getMessage());
  }

  @Test
  void shallPrintCheckboxMultipleCodeLabelsInConfigOrder() {
    final var value = codeList(code("C"), code("A"));

    assertEquals(
        new TextList(List.of("Etikett A", "Etikett C")),
        printedValue(checkboxMultipleCodeConfig(), value));
  }

  static Stream<CertificateDataValueCodeList> checkboxMultipleCodeNotAnswered() {
    return Stream.of(
        null,
        CertificateDataValueCodeList.builder().list(null).build(),
        CertificateDataValueCodeList.builder().list(List.of()).build());
  }

  @ParameterizedTest
  @MethodSource("checkboxMultipleCodeNotAnswered")
  void shallPrintCheckboxMultipleCodeNotAnswered(CertificateDataValueCodeList value) {
    assertEquals(UNANSWERED, printedValue(checkboxMultipleCodeConfig(), value));
  }

  @Test
  void shallFailOnCheckboxCodeNotInConfig() {
    final var certificate =
        certificateWithQuestion(checkboxMultipleCodeConfig(), codeList(code("A"), code("OKAND")));

    final var exception =
        assertThrows(PrintException.class, () -> PrintCategoryConverter.convert(certificate));

    assertTrue(exception.getMessage().contains(QUESTION_ID), exception.getMessage());
  }

  static Stream<Arguments> simpleValues() {
    final var date = CertificateDataConfigDate.builder().text("Datum").build();
    final var year = CertificateDataConfigYear.builder().text("År").build();
    final var textField = CertificateDataConfigTextField.builder().text("Textfält").build();
    final var textArea = CertificateDataConfigTextArea.builder().text("Textområde").build();
    return Stream.of(
        Arguments.of(
            date,
            CertificateDataValueDate.builder().date(LocalDate.of(2024, Month.MARCH, 5)).build(),
            "2024-03-05"),
        Arguments.of(date, CertificateDataValueDate.builder().date(null).build(), NOT_ANSWERED),
        Arguments.of(date, null, NOT_ANSWERED),
        Arguments.of(year, CertificateDataValueYear.builder().year(2019).build(), "2019"),
        Arguments.of(year, CertificateDataValueYear.builder().year(null).build(), NOT_ANSWERED),
        Arguments.of(year, null, NOT_ANSWERED),
        Arguments.of(textField, textValue("Fri text"), "Fri text"),
        Arguments.of(textField, textValue(null), NOT_ANSWERED),
        Arguments.of(textField, textValue(" \t"), NOT_ANSWERED),
        Arguments.of(textField, null, NOT_ANSWERED),
        Arguments.of(textArea, textValue("Rad ett\nRad två"), "Rad ett\nRad två"),
        Arguments.of(textArea, textValue(null), NOT_ANSWERED),
        Arguments.of(textArea, textValue(" \t"), NOT_ANSWERED),
        Arguments.of(textArea, null, NOT_ANSWERED));
  }

  @ParameterizedTest
  @MethodSource("simpleValues")
  void shallPrintDateYearAndText(
      CertificateDataConfig config, CertificateDataValue value, String expected) {
    assertEquals(new Text(expected), printedValue(config, value));
  }

  @Test
  void shallPrintViewTextAsText() {
    assertEquals(new Text("Visad text"), printedValue(viewTextConfig(), viewText("Visad text")));
  }

  static Stream<CertificateDataValueViewText> viewTextNotAnswered() {
    return Stream.of(null, viewText(null), viewText(""), viewText("  "));
  }

  @ParameterizedTest
  @MethodSource("viewTextNotAnswered")
  void shallPrintViewTextNotAnswered(CertificateDataValueViewText value) {
    assertEquals(UNANSWERED, printedValue(viewTextConfig(), value));
  }

  @Test
  void shallPrintViewTableWithHeadingsAndRowsMatchedByColumnId() {
    final var value =
        viewTable(
            row(cell("med", "0,8"), cell("typ", "Höger öga"), cell("utan", "0,5")),
            row(cell("utan", "0,6"), cell("med", "1,0"), cell("typ", "Vänster öga")));

    assertEquals(
        new Table(
            List.of("", "Utan korrektion", "Med korrektion"),
            List.of(List.of("Höger öga", "0,5", "0,8"), List.of("Vänster öga", "0,6", "1,0"))),
        printedValue(viewTableConfig(), value));
  }

  @Test
  void shallPrintEmptyCellForMissingOrNullColumn() {
    final var value =
        viewTable(
            row(cell("typ", "Höger öga"), cell("med", null)),
            CertificateDataValueViewRow.builder().columns(null).build());

    assertEquals(
        new Table(
            List.of("", "Utan korrektion", "Med korrektion"),
            List.of(List.of("Höger öga", "", ""), List.of("", "", ""))),
        printedValue(viewTableConfig(), value));
  }

  static Stream<CertificateDataValueViewTable> viewTableNotAnswered() {
    return Stream.of(
        null,
        CertificateDataValueViewTable.builder().rows(null).build(),
        CertificateDataValueViewTable.builder().rows(List.of()).build());
  }

  @ParameterizedTest
  @MethodSource("viewTableNotAnswered")
  void shallPrintViewTableNotAnswered(CertificateDataValueViewTable value) {
    assertEquals(UNANSWERED, printedValue(viewTableConfig(), value));
  }

  @Test
  void shallPrintAViewListAsATextListInItsOrder() {
    final var value = viewList(viewText("Nuvarande arbete - Snickare"), viewText("Arbetslöshet"));

    assertEquals(
        new TextList(List.of("Nuvarande arbete - Snickare", "Arbetslöshet")),
        printedValue(viewListConfig(), value));
  }

  @Test
  void shallLeaveBlankViewListTextsOut() {
    final var value =
        viewList(viewText(" "), viewText("Föräldraledighet"), null, viewText(null), viewText(""));

    assertEquals(new TextList(List.of("Föräldraledighet")), printedValue(viewListConfig(), value));
  }

  static Stream<CertificateDataValueViewList> viewListNotAnswered() {
    return Stream.of(
        null,
        CertificateDataValueViewList.builder().list(null).build(),
        viewList(),
        viewList(viewText(null), viewText("  ")));
  }

  @ParameterizedTest
  @MethodSource("viewListNotAnswered")
  void shallPrintAnEmptyViewListAsNotAnswered(CertificateDataValueViewList value) {
    assertEquals(UNANSWERED, printedValue(viewListConfig(), value));
  }

  @Test
  void shallPrintHeaderWithItsChildren() {
    final var certificate =
        certificate(
            category(CATEGORY_ID, 0, "Kategori"),
            element(
                "rubrik",
                CATEGORY_ID,
                1,
                CertificateDataConfigHeader.builder().text("Rubrik").build(),
                null),
            element("vy", "rubrik", 2, viewTextConfig(), viewText("Under rubriken")));

    assertEquals(
        List.of(
            printCategory(
                CATEGORY_ID,
                "Kategori",
                new PrintQuestion(
                    "rubrik",
                    null,
                    "Rubrik",
                    new Text(""),
                    List.of(
                        new PrintQuestion(
                            "vy", null, "Vy", new Text("Under rubriken"), List.of()))))),
        PrintCategoryConverter.convert(certificate));
  }

  @Test
  void shallPrintMessageWithItsChildren() {
    final var certificate =
        certificate(
            category(CATEGORY_ID, 0, "Kategori"),
            element("efter", CATEGORY_ID, 3, viewTextConfig(), viewText("Efter meddelandet")),
            element(
                "meddelande",
                CATEGORY_ID,
                2,
                messageConfig("Synskärpa", message(MessageLevel.OBSERVE)),
                null),
            element("under", "meddelande", 1, viewTextConfig(), viewText("Under meddelandet")),
            element("fore", CATEGORY_ID, 1, viewTextConfig(), viewText("Före meddelandet")));

    assertEquals(
        List.of(
            printCategory(
                CATEGORY_ID,
                "Kategori",
                new PrintQuestion("fore", null, "Vy", new Text("Före meddelandet"), List.of()),
                new PrintQuestion(
                    "meddelande",
                    null,
                    "Synskärpa",
                    new PrintValue.Message(MESSAGE_CONTENT, PrintValue.MessageLevel.OBSERVE),
                    List.of(
                        new PrintQuestion(
                            "under", null, "Vy", new Text("Under meddelandet"), List.of()))),
                new PrintQuestion("efter", null, "Vy", new Text("Efter meddelandet"), List.of()))),
        PrintCategoryConverter.convert(certificate));
  }

  @Test
  void shallPrintMessageWithoutText() {
    final var certificate =
        certificate(
            category(CATEGORY_ID, 0, "Kategori"),
            element(
                "meddelande",
                CATEGORY_ID,
                1,
                messageConfig(null, message(MessageLevel.INFO)),
                null));

    assertEquals(
        List.of(
            printCategory(
                CATEGORY_ID,
                "Kategori",
                new PrintQuestion(
                    "meddelande",
                    null,
                    null,
                    new PrintValue.Message(MESSAGE_CONTENT, PrintValue.MessageLevel.INFO),
                    List.of()))),
        PrintCategoryConverter.convert(certificate));
  }

  static Stream<Arguments> messageVisibility() {
    final var printed =
        List.of(
            new PrintQuestion(
                "meddelande",
                null,
                null,
                new PrintValue.Message(MESSAGE_CONTENT, PrintValue.MessageLevel.INFO),
                List.of()));
    return Stream.of(
        Arguments.of(Boolean.TRUE, printed),
        Arguments.of(null, printed),
        Arguments.of(Boolean.FALSE, List.of()));
  }

  @ParameterizedTest
  @MethodSource("messageVisibility")
  void shallPrintMessageByVisible(Boolean visible, List<PrintQuestion> expected) {
    final var certificate =
        certificate(
            category(CATEGORY_ID, 0, "Kategori"),
            visible(
                element(
                    "meddelande",
                    CATEGORY_ID,
                    1,
                    messageConfig(null, message(MessageLevel.INFO)),
                    null),
                visible));

    assertEquals(
        List.of(new PrintCategory(CATEGORY_ID, "Kategori", expected)),
        PrintCategoryConverter.convert(certificate));
  }

  @Test
  void shallFailParentlessMessage() {
    final var certificate =
        certificate(
            category(CATEGORY_ID, 0, "Kategori"),
            element(
                "meddelande",
                null,
                1,
                messageConfig("Synskärpa", message(MessageLevel.OBSERVE)),
                null));

    final var exception =
        assertThrows(PrintException.class, () -> PrintCategoryConverter.convert(certificate));

    assertTrue(exception.getMessage().contains("meddelande"), exception.getMessage());
    assertTrue(exception.getMessage().contains("is not a category"), exception.getMessage());
  }

  static Stream<Arguments> messagesCpsDoesNotTake() {
    return Stream.of(
        Arguments.of(message(MessageLevel.ERROR), "ERROR"),
        Arguments.of(message(null), "null"),
        Arguments.of(null, "no message"));
  }

  @ParameterizedTest
  @MethodSource("messagesCpsDoesNotTake")
  void shallFailMessageWithLevelCpsDoesNotTake(Message message, String expectedInException) {
    final var certificate = certificateWithQuestion(messageConfig("Synskärpa", message), null);

    final var exception =
        assertThrows(PrintException.class, () -> PrintCategoryConverter.convert(certificate));

    assertTrue(exception.getMessage().contains(QUESTION_ID), exception.getMessage());
    assertTrue(exception.getMessage().contains(expectedInException), exception.getMessage());
  }

  @Test
  void shallPrintDiagnosesAsTableWithACodeAndDescriptionRowPerDiagnosis() {
    final var value = diagnosisList(diagnosis("J20", "Akut bronkit"), diagnosis("A01", null));

    assertEquals(
        new Table(
            List.of("Diagnoskod enligt ICD-10 SE", ""),
            List.of(List.of("J20", "Akut bronkit"), List.of("A01", ""))),
        printedValue(diagnosesConfig(), value));
  }

  static Stream<CertificateDataValueDiagnosisList> diagnosesNotAnswered() {
    return Stream.of(
        null,
        CertificateDataValueDiagnosisList.builder().list(null).build(),
        CertificateDataValueDiagnosisList.builder().list(List.of()).build(),
        diagnosisList(diagnosis("J20", null), diagnosis(" ", "Akut bronkit")));
  }

  @ParameterizedTest
  @MethodSource("diagnosesNotAnswered")
  void shallPrintDiagnosesNotAnswered(CertificateDataValueDiagnosisList value) {
    assertEquals(UNANSWERED, printedValue(diagnosesConfig(), value));
  }

  @Test
  void shallPrintCheckboxMultipleDatesInConfigOrder() {
    final var value =
        dateList(
            dateValue("C", LocalDate.of(2024, Month.MARCH, 5)),
            dateValue("A", LocalDate.of(2024, Month.JANUARY, 2)));

    assertEquals(
        new LabeledList(
            List.of(
                new LabeledText("Etikett A", "2024-01-02"),
                new LabeledText("Etikett B", NOT_ANSWERED),
                new LabeledText("Etikett C", "2024-03-05"),
                new LabeledText("Etikett D", NOT_ANSWERED))),
        printedValue(checkboxMultipleDateConfig(), value));
  }

  @Test
  void shallPrintCheckedCheckboxDateWithoutDateAsNullText() {
    final var value = dateList(dateValue("B", null));

    assertEquals(
        new LabeledList(
            List.of(
                new LabeledText("Etikett A", NOT_ANSWERED),
                new LabeledText("Etikett B", null),
                new LabeledText("Etikett C", NOT_ANSWERED),
                new LabeledText("Etikett D", NOT_ANSWERED))),
        printedValue(checkboxMultipleDateConfig(), value));
  }

  static Stream<CertificateDataValueDateList> checkboxMultipleDateNotAnswered() {
    return Stream.of(
        null,
        CertificateDataValueDateList.builder().list(null).build(),
        CertificateDataValueDateList.builder().list(List.of()).build());
  }

  @ParameterizedTest
  @MethodSource("checkboxMultipleDateNotAnswered")
  void shallPrintCheckboxMultipleDateNotAnswered(CertificateDataValueDateList value) {
    assertEquals(UNANSWERED, printedValue(checkboxMultipleDateConfig(), value));
  }

  @Test
  void shallFailOnCheckboxDateNotInConfig() {
    final var certificate =
        certificateWithQuestion(
            checkboxMultipleDateConfig(),
            dateList(
                dateValue("A", LocalDate.of(2024, Month.JANUARY, 2)),
                dateValue("OKAND", LocalDate.of(2024, Month.MARCH, 5))));

    final var exception =
        assertThrows(PrintException.class, () -> PrintCategoryConverter.convert(certificate));

    assertTrue(exception.getMessage().contains(QUESTION_ID), exception.getMessage());
    assertTrue(exception.getMessage().contains("OKAND"), exception.getMessage());
  }

  @Test
  void shallPrintDateRangeAsTableWithTextAndLabelsAsHeadings() {
    final var value =
        dateRange(LocalDate.of(2024, Month.MARCH, 5), LocalDate.of(2024, Month.APRIL, 30));

    assertEquals(
        new Table(
            List.of("Period", "Från och med", "Till och med"),
            List.of(List.of("2024-03-05", "2024-04-30"))),
        printedValue(dateRangeConfig(), value));
  }

  static Stream<Arguments> dateRangeOneEndOpen() {
    final var date = LocalDate.of(2024, Month.MARCH, 5);
    return Stream.of(
        Arguments.of(dateRange(date, null), List.of("2024-03-05", "")),
        Arguments.of(dateRange(null, date), List.of("", "2024-03-05")));
  }

  @ParameterizedTest
  @MethodSource("dateRangeOneEndOpen")
  void shallPrintDateRangeWithOneEndOpen(
      CertificateDataValueDateRange value, List<String> expectedRow) {
    assertEquals(
        new Table(List.of("Period", "Från och med", "Till och med"), List.of(expectedRow)),
        printedValue(dateRangeConfig(), value));
  }

  static Stream<CertificateDataValueDateRange> dateRangeNotAnswered() {
    return Stream.of(null, dateRange(null, null));
  }

  @ParameterizedTest
  @MethodSource("dateRangeNotAnswered")
  void shallPrintDateRangeNotAnswered(CertificateDataValueDateRange value) {
    assertEquals(UNANSWERED, printedValue(dateRangeConfig(), value));
  }

  @Test
  void shallPrintIntegerWithItsUnit() {
    final var value =
        CertificateDataValueInteger.builder().value(50).unitOfMeasurement("%").build();

    assertEquals(new Text("50 %"), printedValue(integerConfig(), value));
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = " ")
  void shallPrintIntegerWithoutUnitWhenItHasNone(String unit) {
    final var value =
        CertificateDataValueInteger.builder().value(50).unitOfMeasurement(unit).build();

    assertEquals(new Text("50"), printedValue(integerConfig(), value));
  }

  static Stream<CertificateDataValueInteger> integerNotAnswered() {
    return Stream.of(
        null, CertificateDataValueInteger.builder().value(null).unitOfMeasurement("%").build());
  }

  @ParameterizedTest
  @MethodSource("integerNotAnswered")
  void shallPrintIntegerNotAnswered(CertificateDataValueInteger value) {
    assertEquals(UNANSWERED, printedValue(integerConfig(), value));
  }

  @Test
  void shallPrintSickLeavePeriodsAsTableInConfigOrder() {
    final var value =
        sickLeavePeriods(
            sickLeavePeriod(
                "TRE_FJARDEDEL",
                LocalDate.of(2024, Month.JANUARY, 2),
                LocalDate.of(2024, Month.JANUARY, 31)),
            sickLeavePeriod(
                "HELT_NEDSATT",
                LocalDate.of(2024, Month.MARCH, 5),
                LocalDate.of(2024, Month.APRIL, 30)),
            sickLeavePeriod("EN_FJARDEDEL", LocalDate.of(2024, Month.MAY, 1), null),
            sickLeavePeriod(
                "HALFTEN",
                LocalDate.of(2024, Month.FEBRUARY, 1),
                LocalDate.of(2024, Month.MARCH, 4)));

    assertEquals(
        new Table(
            List.of("Nedsättningsgrad", "Från och med", "Till och med"),
            List.of(
                List.of("25 procent", "2024-05-01", ""),
                List.of("50 procent", "2024-02-01", "2024-03-04"),
                List.of("75 procent", "2024-01-02", "2024-01-31"),
                List.of("100 procent", "2024-03-05", "2024-04-30"))),
        printedValue(sickLeaveConfig(), value));
  }

  static Stream<CertificateDataValueDateRangeList> sickLeavePeriodsNotAnswered() {
    return Stream.of(
        null,
        CertificateDataValueDateRangeList.builder().list(null).build(),
        CertificateDataValueDateRangeList.builder().list(List.of()).build(),
        sickLeavePeriods(sickLeavePeriod("HALFTEN", LocalDate.of(2024, Month.MARCH, 5), null)),
        sickLeavePeriods(sickLeavePeriod("HALFTEN", null, LocalDate.of(2024, Month.APRIL, 30))));
  }

  @ParameterizedTest
  @MethodSource("sickLeavePeriodsNotAnswered")
  void shallPrintSickLeavePeriodsNotAnswered(CertificateDataValueDateRangeList value) {
    assertEquals(UNANSWERED, printedValue(sickLeaveConfig(), value));
  }

  @Test
  void shallFailOnSickLeaveGradeNotInConfig() {
    final var certificate =
        certificateWithQuestion(
            sickLeaveConfig(),
            sickLeavePeriods(
                sickLeavePeriod(
                    "OKAND",
                    LocalDate.of(2024, Month.MARCH, 5),
                    LocalDate.of(2024, Month.APRIL, 30))));

    final var exception =
        assertThrows(PrintException.class, () -> PrintCategoryConverter.convert(certificate));

    assertTrue(exception.getMessage().contains(QUESTION_ID), exception.getMessage());
    assertTrue(exception.getMessage().contains("OKAND"), exception.getMessage());
  }

  @Test
  void shallPrintPrognosisAsTheChosenOptionsLabel() {
    assertEquals(
        new Text(PROGNOSIS_AFTER_DAYS), printedValue(prognosisConfig(), code("ATER_X_ANTAL_DGR")));
  }

  static Stream<CertificateDataValueCode> prognosisNotAnswered() {
    return Stream.of(
        null,
        CertificateDataValueCode.builder().id(null).code("STOR_SANNOLIKHET").build(),
        CertificateDataValueCode.builder().id(" ").code("STOR_SANNOLIKHET").build());
  }

  @ParameterizedTest
  @MethodSource("prognosisNotAnswered")
  void shallPrintPrognosisNotAnswered(CertificateDataValueCode value) {
    assertEquals(UNANSWERED, printedValue(prognosisConfig(), value));
  }

  @Test
  void shallFailOnPrognosisCodeNotInConfig() {
    final var certificate = certificateWithQuestion(prognosisConfig(), code("OKAND"));

    final var exception =
        assertThrows(PrintException.class, () -> PrintCategoryConverter.convert(certificate));

    assertTrue(exception.getMessage().contains(QUESTION_ID), exception.getMessage());
    assertTrue(exception.getMessage().contains("OKAND"), exception.getMessage());
  }

  @Test
  void shallPrintTheDropdownAsASubquestionWithTheChosenItemsLabel() {
    final var certificate =
        certificate(
            category(CATEGORY_ID, 0, "Kategori"),
            element(PROGNOSIS_ID, CATEGORY_ID, 1, prognosisConfig(), code("ATER_X_ANTAL_DGR")),
            element(TIME_PERIOD_ID, PROGNOSIS_ID, 2, timePeriodConfig(), code("SEXTIO_DGR")));

    assertEquals(
        List.of(
            printCategory(
                CATEGORY_ID,
                "Kategori",
                new PrintQuestion(
                    PROGNOSIS_ID,
                    null,
                    "Prognos",
                    new Text(PROGNOSIS_AFTER_DAYS),
                    List.of(
                        new PrintQuestion(
                            TIME_PERIOD_ID, null, null, new Text("60 dagar"), List.of()))))),
        PrintCategoryConverter.convert(certificate));
  }

  static Stream<CertificateDataValueCode> dropdownNotAnswered() {
    return Stream.of(
        null,
        CertificateDataValueCode.builder().id(null).code(null).build(),
        CertificateDataValueCode.builder().id("").code("").build());
  }

  @ParameterizedTest
  @MethodSource("dropdownNotAnswered")
  void shallLeaveOutAnUnansweredDropdown(CertificateDataValueCode value) {
    final var certificate =
        certificate(
            category(CATEGORY_ID, 0, "Kategori"),
            element(PROGNOSIS_ID, CATEGORY_ID, 1, prognosisConfig(), code("STOR_SANNOLIKHET")),
            element(TIME_PERIOD_ID, PROGNOSIS_ID, 2, timePeriodConfig(), value),
            textField("39.2", PROGNOSIS_ID, 3, "Syskonfråga"));

    assertEquals(
        List.of(
            printCategory(
                CATEGORY_ID,
                "Kategori",
                new PrintQuestion(
                    PROGNOSIS_ID,
                    null,
                    "Prognos",
                    new Text(PROGNOSIS_LIKELY),
                    List.of(printQuestion("39.2", "Syskonfråga"))))),
        PrintCategoryConverter.convert(certificate));
  }

  @Test
  void shallFailOnDropdownCodeNotInConfig() {
    final var certificate = certificateWithQuestion(timePeriodConfig(), code("OKAND"));

    final var exception =
        assertThrows(PrintException.class, () -> PrintCategoryConverter.convert(certificate));

    assertTrue(exception.getMessage().contains(QUESTION_ID), exception.getMessage());
    assertTrue(exception.getMessage().contains("OKAND"), exception.getMessage());
  }

  static Stream<Arguments> icfValues() {
    return Stream.of(
        Arguments.of(
            icf(List.of("Minne", "Uppmärksamhet"), "Fritext"), "Minne - Uppmärksamhet\n\nFritext"),
        Arguments.of(icf(null, "Fritext"), "Fritext"),
        Arguments.of(icf(List.of(), "Fritext"), "Fritext"),
        Arguments.of(icf(List.of("Minne"), " "), NOT_ANSWERED),
        Arguments.of(icf(List.of("Minne"), null), NOT_ANSWERED),
        Arguments.of(null, NOT_ANSWERED));
  }

  @ParameterizedTest
  @MethodSource("icfValues")
  void shallPrintIcfCodesBeforeText(CertificateDataIcfValue value, String expected) {
    assertEquals(
        new Text(expected),
        printedValue(
            CertificateDataConfigIcf.builder().text("Funktionsnedsättning").build(), value));
  }

  @Test
  void shallFailOnUnsupportedElementType() {
    final var certificate =
        certificateWithQuestion(
            CertificateDataConfigMedicalInvestigation.builder().text("Utredningar").build(), null);

    final var exception =
        assertThrows(PrintException.class, () -> PrintCategoryConverter.convert(certificate));

    assertTrue(exception.getMessage().contains(QUESTION_ID), exception.getMessage());
    assertTrue(exception.getMessage().contains("UE_MEDICAL_INVESTIGATION"), exception.getMessage());
  }

  static Stream<CertificateDataConfig> topLevelConfigsThatAreNotACategory() {
    return Stream.of(
        CertificateDataConfigRadioBoolean.builder().text("Fråga").build(), timePeriodConfig());
  }

  @ParameterizedTest
  @MethodSource("topLevelConfigsThatAreNotACategory")
  void shallFailOnTopLevelElementThatIsNotACategory(CertificateDataConfig config) {
    final var certificate =
        certificate(
            category(CATEGORY_ID, 0, "Kategori"), element(QUESTION_ID, null, 1, config, null));

    final var exception =
        assertThrows(PrintException.class, () -> PrintCategoryConverter.convert(certificate));

    assertTrue(exception.getMessage().contains(QUESTION_ID), exception.getMessage());
  }

  @Test
  void shallSkipTopLevelElementThatIsNotACategoryWhenNotVisible() {
    final var certificate =
        certificate(
            category(CATEGORY_ID, 0, "Kategori"),
            visible(
                element(
                    QUESTION_ID,
                    null,
                    1,
                    CertificateDataConfigRadioBoolean.builder().text("Fråga").build(),
                    null),
                Boolean.FALSE));

    assertEquals(
        List.of(printCategory(CATEGORY_ID, "Kategori")),
        PrintCategoryConverter.convert(certificate));
  }

  static Stream<Arguments> visibility() {
    final var everything =
        List.of(
            printCategory(
                "B",
                "Kategori B",
                printQuestion("b2", "B två"),
                printQuestion("b1", "B ett", printQuestion("b1.1", "B ett ett"))),
            printCategory("A", "Kategori A", printQuestion("a1", "A ett")));
    return Stream.of(
        Arguments.of(null, everything),
        Arguments.of(Boolean.TRUE, everything),
        Arguments.of(
            Boolean.FALSE,
            List.of(printCategory("B", "Kategori B", printQuestion("b2", "B två")))));
  }

  @ParameterizedTest
  @MethodSource("visibility")
  void shallSkipElementsNotVisible(Boolean visible, List<PrintCategory> expected) {
    final var certificate =
        certificate(
            visible(category("A", 4, "Kategori A"), visible),
            textField("a1", "A", 5, "A ett"),
            category("B", 0, "Kategori B"),
            visible(textField("b1", "B", 2, "B ett"), visible),
            textField("b1.1", "b1", 3, "B ett ett"),
            textField("b2", "B", 1, "B två"));

    assertEquals(expected, PrintCategoryConverter.convert(certificate));
  }

  @Test
  void shallReplaceANamedElementsValueKeepingItsHeadingAndChildren() {
    final var certificate =
        certificate(
            category(CATEGORY_ID, 0, "Kategori"),
            element(
                "4",
                CATEGORY_ID,
                1,
                CertificateDataConfigRadioBoolean.builder()
                    .text("Diagnos")
                    .selectedText("Ja")
                    .unselectedText("Nej")
                    .build(),
                booleanValue(true)),
            element(
                "4.1",
                "4",
                2,
                CertificateDataConfigTextField.builder().text("Underfråga").build(),
                textValue("Svaret")));

    assertEquals(
        List.of(
            printCategory(
                CATEGORY_ID,
                "Kategori",
                new PrintQuestion(
                    "4",
                    null,
                    "Diagnos",
                    new Text("Ersatt"),
                    List.of(
                        new PrintQuestion(
                            "4.1", null, "Underfråga", new Text("Svaret"), List.of()))))),
        PrintCategoryConverter.convert(certificate, Map.of("4", "Ersatt")));
  }

  private static PrintValue printedValue(CertificateDataConfig config, CertificateDataValue value) {
    return printedQuestion(config, value).value();
  }

  private static PrintQuestion printedQuestion(
      CertificateDataConfig config, CertificateDataValue value) {
    return PrintCategoryConverter.convert(certificateWithQuestion(config, value))
        .getFirst()
        .questions()
        .getFirst();
  }

  private static Certificate certificateWithQuestion(
      CertificateDataConfig config, CertificateDataValue value) {
    return certificate(
        category(CATEGORY_ID, 0, "Kategori"), element(QUESTION_ID, CATEGORY_ID, 1, config, value));
  }

  private static Certificate certificate(CertificateDataElement... elements) {
    final var data = new LinkedHashMap<String, CertificateDataElement>();
    Arrays.stream(elements).forEach(element -> data.put(element.getId(), element));
    final var certificate = new Certificate();
    certificate.setData(data);
    return certificate;
  }

  private static CertificateDataElement category(String id, int index, String text) {
    return element(
        id, null, index, CertificateDataConfigCategory.builder().text(text).build(), null);
  }

  private static CertificateDataElement textField(
      String id, String parent, int index, String text) {
    return element(
        id, parent, index, CertificateDataConfigTextField.builder().text(text).build(), null);
  }

  private static CertificateDataElement element(
      String id,
      String parent,
      int index,
      CertificateDataConfig config,
      CertificateDataValue value) {
    return CertificateDataElement.builder()
        .id(id)
        .parent(parent)
        .index(index)
        .config(config)
        .value(value)
        .build();
  }

  private static CertificateDataElement visible(CertificateDataElement element, Boolean visible) {
    return CertificateDataElement.builder()
        .id(element.getId())
        .parent(element.getParent())
        .index(element.getIndex())
        .config(element.getConfig())
        .value(element.getValue())
        .visible(visible)
        .build();
  }

  private static PrintCategory printCategory(String id, String name, PrintQuestion... questions) {
    return new PrintCategory(id, name, List.of(questions));
  }

  private static PrintQuestion printQuestion(
      String id, String name, PrintQuestion... subquestions) {
    return new PrintQuestion(id, null, name, UNANSWERED, List.of(subquestions));
  }

  private static CertificateDataValueBoolean booleanValue(Boolean selected) {
    return CertificateDataValueBoolean.builder().selected(selected).build();
  }

  private static CertificateDataValueText textValue(String text) {
    return CertificateDataValueText.builder().text(text).build();
  }

  private static CertificateDataConfigRadioMultipleCode radioMultipleCodeConfig() {
    return CertificateDataConfigRadioMultipleCode.builder()
        .text("Typ av diabetes")
        .list(
            List.of(
                RadioMultipleCode.builder().id("E10").label("Typ 1").build(),
                RadioMultipleCode.builder().id("E11").label("Typ 2").build()))
        .build();
  }

  private static CertificateDataConfigCheckboxMultipleCode checkboxMultipleCodeConfig() {
    return CertificateDataConfigCheckboxMultipleCode.builder()
        .text("Behandling")
        .list(
            List.of(
                CheckboxMultipleCode.builder().id("A").label("Etikett A").build(),
                CheckboxMultipleCode.builder().id("B").label("Etikett B").build(),
                CheckboxMultipleCode.builder().id("C").label("Etikett C").build()))
        .build();
  }

  private static CertificateDataValueCode code(String id) {
    return CertificateDataValueCode.builder().id(id).code("kod-" + id).build();
  }

  private static CertificateDataValueCodeList codeList(CertificateDataValueCode... codes) {
    return CertificateDataValueCodeList.builder().list(List.of(codes)).build();
  }

  private static CertificateDataConfigViewText viewTextConfig() {
    return CertificateDataConfigViewText.builder().text("Vy").build();
  }

  private static CertificateDataValueViewText viewText(String text) {
    return CertificateDataValueViewText.builder().text(text).build();
  }

  private static CertificateDataConfigViewList viewListConfig() {
    return CertificateDataConfigViewList.builder().build();
  }

  private static CertificateDataValueViewList viewList(CertificateDataValueViewText... texts) {
    return CertificateDataValueViewList.builder().list(Arrays.asList(texts)).build();
  }

  private static CertificateDataConfigViewTable viewTableConfig() {
    return CertificateDataConfigViewTable.builder()
        .text("Synskärpa")
        .columns(
            List.of(
                ViewColumn.builder().id("typ").build(),
                ViewColumn.builder().id("utan").text("Utan korrektion").build(),
                ViewColumn.builder().id("med").text("Med korrektion").build()))
        .build();
  }

  private static CertificateDataValueViewTable viewTable(CertificateDataValueViewRow... rows) {
    return CertificateDataValueViewTable.builder().rows(List.of(rows)).build();
  }

  private static CertificateDataValueViewRow row(CertificateDataValueText... cells) {
    return CertificateDataValueViewRow.builder().columns(List.of(cells)).build();
  }

  private static CertificateDataValueText cell(String id, String text) {
    return CertificateDataValueText.builder().id(id).text(text).build();
  }

  private static CertificateDataConfigVisualAcuity visualAcuityConfig(String contactLensesLabel) {
    return CertificateDataConfigVisualAcuity.builder()
        .text("Synskärpa")
        .withoutCorrectionLabel("Utan korrektion")
        .withCorrectionLabel("Med korrektion")
        .contactLensesLabel(contactLensesLabel)
        .rightEye(VisualAcuity.builder().label("Höger öga").build())
        .leftEye(VisualAcuity.builder().label("Vänster öga").build())
        .binocular(VisualAcuity.builder().label("Binokulärt").build())
        .build();
  }

  private static CertificateDataValueVisualAcuities visualAcuities(
      CertificateDataValueVisualAcuity rightEye,
      CertificateDataValueVisualAcuity leftEye,
      CertificateDataValueVisualAcuity binocular) {
    return CertificateDataValueVisualAcuities.builder()
        .rightEye(rightEye)
        .leftEye(leftEye)
        .binocular(binocular)
        .build();
  }

  private static CertificateDataValueVisualAcuity eye(
      Double withoutCorrection, Double withCorrection, CertificateDataValueBoolean contactLenses) {
    return CertificateDataValueVisualAcuity.builder()
        .withoutCorrection(acuity(withoutCorrection))
        .withCorrection(acuity(withCorrection))
        .contactLenses(contactLenses)
        .build();
  }

  private static CertificateDataValueDouble acuity(Double value) {
    return CertificateDataValueDouble.builder().value(value).build();
  }

  private static CertificateDataConfigMessage messageConfig(String text, Message message) {
    return CertificateDataConfigMessage.builder().text(text).message(message).build();
  }

  private static Message message(MessageLevel level) {
    return Message.builder().content(MESSAGE_CONTENT).level(level).build();
  }

  private static CertificateDataConfigDiagnoses diagnosesConfig() {
    return CertificateDataConfigDiagnoses.builder().text("Diagnos").build();
  }

  private static CertificateDataValueDiagnosisList diagnosisList(
      CertificateDataValueDiagnosis... diagnoses) {
    return CertificateDataValueDiagnosisList.builder().list(List.of(diagnoses)).build();
  }

  private static CertificateDataValueDiagnosis diagnosis(String code, String description) {
    return CertificateDataValueDiagnosis.builder()
        .id("diagnos-" + code)
        .terminology("ICD_10_SE")
        .code(code)
        .description(description)
        .build();
  }

  private static CertificateDataConfigCheckboxMultipleDate checkboxMultipleDateConfig() {
    return CertificateDataConfigCheckboxMultipleDate.builder()
        .text("Intyget är baserat på")
        .list(
            List.of(
                CheckboxMultipleDate.builder().id("A").label("Etikett A").build(),
                CheckboxMultipleDate.builder().id("B").label("Etikett B").build(),
                CheckboxMultipleDate.builder().id("C").label("Etikett C").build(),
                CheckboxMultipleDate.builder().id("D").label("Etikett D").build()))
        .build();
  }

  private static CertificateDataValueDateList dateList(CertificateDataValueDate... dates) {
    return CertificateDataValueDateList.builder().list(List.of(dates)).build();
  }

  private static CertificateDataValueDate dateValue(String id, LocalDate date) {
    return CertificateDataValueDate.builder().id(id).date(date).build();
  }

  private static CertificateDataConfigDateRange dateRangeConfig() {
    return CertificateDataConfigDateRange.builder()
        .text("Period")
        .fromLabel("Från och med")
        .toLabel("Till och med")
        .build();
  }

  private static CertificateDataValueDateRange dateRange(LocalDate from, LocalDate to) {
    return CertificateDataValueDateRange.builder().from(from).to(to).build();
  }

  private static CertificateDataConfigInteger integerConfig() {
    return CertificateDataConfigInteger.builder()
        .text("Arbetsförmåga")
        .unitOfMeasurement("%")
        .build();
  }

  private static CertificateDataConfigCheckboxDateRangeList sickLeaveConfig() {
    return CertificateDataConfigCheckboxDateRangeList.builder()
        .text("Behov av sjukskrivning")
        .list(
            List.of(
                CheckboxDateRange.builder().id("EN_FJARDEDEL").label("25 procent").build(),
                CheckboxDateRange.builder().id("HALFTEN").label("50 procent").build(),
                CheckboxDateRange.builder().id("TRE_FJARDEDEL").label("75 procent").build(),
                CheckboxDateRange.builder().id("HELT_NEDSATT").label("100 procent").build()))
        .build();
  }

  private static CertificateDataValueDateRangeList sickLeavePeriods(
      CertificateDataValueDateRange... periods) {
    return CertificateDataValueDateRangeList.builder().list(List.of(periods)).build();
  }

  private static CertificateDataValueDateRange sickLeavePeriod(
      String grade, LocalDate from, LocalDate to) {
    return CertificateDataValueDateRange.builder().id(grade).from(from).to(to).build();
  }

  private static CertificateDataConfigRadioMultipleCodeOptionalDropdown prognosisConfig() {
    return CertificateDataConfigRadioMultipleCodeOptionalDropdown.builder()
        .text("Prognos")
        .list(
            List.of(
                prognosisOption("STOR_SANNOLIKHET", PROGNOSIS_LIKELY, null),
                prognosisOption("ATER_X_ANTAL_DGR", PROGNOSIS_AFTER_DAYS, TIME_PERIOD_ID),
                prognosisOption("SANNOLIKT_INTE", "Patienten kan sannolikt inte återgå", null),
                prognosisOption("PROGNOS_OKLAR", "Prognosen är oklar", null)))
        .build();
  }

  private static RadioMultipleCodeOptionalDropdown prognosisOption(
      String id, String label, String dropdownQuestionId) {
    return RadioMultipleCodeOptionalDropdown.builder()
        .id(id)
        .label(label)
        .dropdownQuestionId(dropdownQuestionId)
        .build();
  }

  // As common builds AG7804's 39.1: without a text, and its first item blank.
  private static CertificateDataConfigDropdown timePeriodConfig() {
    return CertificateDataConfigDropdown.builder()
        .list(
            List.of(
                DropdownItem.builder().id("").label("Välj tidsperiod").build(),
                DropdownItem.builder().id("TRETTIO_DGR").label("30 dagar").build(),
                DropdownItem.builder().id("SEXTIO_DGR").label("60 dagar").build(),
                DropdownItem.builder().id("NITTIO_DGR").label("90 dagar").build(),
                DropdownItem.builder().id("HUNDRAATTIO_DAGAR").label("180 dagar").build(),
                DropdownItem.builder().id("TREHUNDRASEXTIOFEM_DAGAR").label("365 dagar").build()))
        .build();
  }

  private static CertificateDataIcfValue icf(List<String> icfCodes, String text) {
    return CertificateDataIcfValue.builder().id("icf").icfCodes(icfCodes).text(text).build();
  }
}
