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
package se.inera.intyg.webcert.application.print.cps.lisjp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import se.inera.intyg.webcert.application.print.api.PrintException;
import se.inera.intyg.webcert.application.print.cps.port.CpsIntegration;
import se.inera.intyg.webcert.application.print.cps.port.CpsPrintRequest;
import se.inera.intyg.webcert.application.print.cps.port.GeneralPrintJob;
import se.inera.intyg.webcert.application.print.cps.port.PrintCategory;
import se.inera.intyg.webcert.application.print.cps.port.PrintMetadata;
import se.inera.intyg.webcert.application.print.cps.port.PrintQuestion;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue.LabeledList;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue.LabeledText;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue.Text;

class LisjpCpsIntegrationTest {

  private static final byte[] PDF = {1, 2, 3};
  private static final PrintMetadata METADATA = PrintMetadata.builder().name("LISJP").build();
  private static final String OTHER_INFORMATION = "Övrigt";
  private static final String NOT_BASED_ON_EXAMINATION = "Telefonkontakt";
  private static final String EARLY_START_DATE = "Sent besök";
  private static final Text NOT_ANSWERED = new Text("Ej angivet");
  private static final LabeledText OTHER_INFORMATION_PARAGRAPH =
      new LabeledText("", OTHER_INFORMATION);
  private static final LabeledText NOT_BASED_ON_EXAMINATION_PARAGRAPH =
      new LabeledText(
          "",
          "Motivering till varför utlåtandet inte baseras på undersökning av patienten:"
              + " Telefonkontakt");
  private static final LabeledText EARLY_START_DATE_PARAGRAPH =
      new LabeledText("", "Orsak för att starta perioden mer än 7 dagar bakåt i tiden: Sent besök");

  /** About an empty line between two paragraphs: an entry with an empty label and empty text. */
  private static final LabeledText SPACER = new LabeledText("", "");

  private final CpsIntegration delegate = mock(CpsIntegration.class);
  private final LisjpCpsIntegration integration = new LisjpCpsIntegration(delegate);

  @BeforeEach
  void setUp() {
    when(delegate.printGeneral(any())).thenReturn(PDF);
  }

  @Test
  void shallPrintOtherInformationThenBothMotivationsAsSpacedParagraphsAndLeaveOutTheirQuestions() {
    final var job =
        sent(
            converted(
                new Text(OTHER_INFORMATION),
                new Text(NOT_BASED_ON_EXAMINATION),
                new Text(EARLY_START_DATE),
                null));

    assertEquals(
        printed(
            new LabeledList(
                List.of(
                    OTHER_INFORMATION_PARAGRAPH,
                    SPACER,
                    NOT_BASED_ON_EXAMINATION_PARAGRAPH,
                    SPACER,
                    EARLY_START_DATE_PARAGRAPH)),
            null),
        job.categories());
    assertSame(METADATA, job.metadata());
  }

  @Test
  void shallPrintOnlyTheAnsweredMotivationWhenOtherInformationIsNotAnswered() {
    final var job = sent(converted(NOT_ANSWERED, NOT_ANSWERED, new Text(EARLY_START_DATE), null));

    assertEquals(
        printed(new LabeledList(List.of(EARLY_START_DATE_PARAGRAPH)), null), job.categories());
  }

  @Test
  void shallPrintOtherInformationAsConvertedAndLeaveOutTheMotivationsWhenNothingIsAnswered() {
    final var job = sent(converted(NOT_ANSWERED, NOT_ANSWERED, NOT_ANSWERED, null));

    assertEquals(printed(NOT_ANSWERED, null), job.categories());
  }

  @Test
  void shallPrintOtherInformationAsConvertedWhenOnlyItIsAnswered() {
    final var job = sent(converted(new Text(OTHER_INFORMATION), NOT_ANSWERED, NOT_ANSWERED, null));

    assertEquals(printed(new Text(OTHER_INFORMATION), null), job.categories());
  }

  @Test
  void shallPrintEachLineOfASignedCertificatesOtherInformationWithNoBlankLineBetween() {
    final var job =
        sent(
            converted(
                new Text(
                    NOT_BASED_ON_EXAMINATION_PARAGRAPH.text()
                        + "\n"
                        + EARLY_START_DATE_PARAGRAPH.text()
                        + "\nFörsta raden\nAndra raden"),
                null,
                null,
                null));

    assertEquals(
        printed(
            new LabeledList(
                List.of(
                    NOT_BASED_ON_EXAMINATION_PARAGRAPH,
                    EARLY_START_DATE_PARAGRAPH,
                    new LabeledText("", "Första raden"),
                    new LabeledText("", "Andra raden"))),
            null),
        job.categories());
  }

  @Test
  void shallPrintOtherInformationsLinesAndEmptyLinesWhenNoMotivationIsAnswered() {
    final var job =
        sent(converted(new Text("Första\r\nAndra\n\nTredje\n"), NOT_ANSWERED, NOT_ANSWERED, null));

    assertEquals(
        printed(
            new LabeledList(
                List.of(
                    new LabeledText("", "Första"),
                    new LabeledText("", "Andra"),
                    SPACER,
                    new LabeledText("", "Tredje"))),
            null),
        job.categories());
  }

  @Test
  void shallPrintTheLinesOfEachParagraphWhenAMotivationIsAnswered() {
    final var job =
        sent(
            converted(
                new Text("Första\nAndra"), new Text("Telefon-\nkontakt"), NOT_ANSWERED, null));

    assertEquals(
        printed(
            new LabeledList(
                List.of(
                    new LabeledText("", "Första"),
                    new LabeledText("", "Andra"),
                    SPACER,
                    new LabeledText(
                        "",
                        "Motivering till varför utlåtandet inte baseras på undersökning av"
                            + " patienten: Telefon-"),
                    new LabeledText("", "kontakt"))),
            null),
        job.categories());
  }

  @Test
  void shallTakeAMotivationAbsentFromThePrintAsNotAnswered() {
    final var job =
        sent(converted(new Text(OTHER_INFORMATION), null, new Text(EARLY_START_DATE), null));

    assertEquals(
        printed(
            new LabeledList(
                List.of(OTHER_INFORMATION_PARAGRAPH, SPACER, EARLY_START_DATE_PARAGRAPH)),
            null),
        job.categories());
  }

  @Test
  void shallTakeABlankMotivationAsNotAnswered() {
    final var job =
        sent(
            converted(new Text(OTHER_INFORMATION), new Text(""), new Text(EARLY_START_DATE), null));

    assertEquals(
        printed(
            new LabeledList(
                List.of(OTHER_INFORMATION_PARAGRAPH, SPACER, EARLY_START_DATE_PARAGRAPH)),
            null),
        job.categories());
  }

  @Test
  void shallFailAMotivationWhoseValueIsNotAText() {
    final var job =
        new GeneralPrintJob(
            converted(
                new Text(OTHER_INFORMATION),
                new LabeledList(List.of(new LabeledText("", NOT_BASED_ON_EXAMINATION))),
                new Text(EARLY_START_DATE),
                null),
            METADATA);

    final var thrown = assertThrows(PrintException.class, () -> integration.printGeneral(job));

    assertEquals("LISJP print question 1.2 has a value that is not a text", thrown.getMessage());
  }

  @ParameterizedTest
  @MethodSource("timePeriods")
  void shallPrintTheTimePeriodInDays(String label, String days) {
    final var job = sent(converted(NOT_ANSWERED, NOT_ANSWERED, NOT_ANSWERED, new Text(label)));

    assertEquals(printed(NOT_ANSWERED, new Text(days)), job.categories());
  }

  static Stream<Arguments> timePeriods() {
    return Stream.of(
        Arguments.of("1 månad.", "30 dagar"),
        Arguments.of("2 månader.", "60 dagar"),
        Arguments.of("3 månader.", "90 dagar"),
        Arguments.of("6 månader.", "180 dagar"),
        Arguments.of("12 månader.", "365 dagar"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"4 månader.", "1 månad"})
  void shallPrintTheTimePeriodAsConvertedWhenItsLabelIsNotOneOfTheFive(String label) {
    final var job = sent(converted(NOT_ANSWERED, NOT_ANSWERED, NOT_ANSWERED, new Text(label)));

    assertEquals(printed(NOT_ANSWERED, new Text(label)), job.categories());
  }

  @Test
  void shallPassACustomPrintRequestOnAndReturnItsPdf() {
    final var request = CpsPrintRequest.builder().template("template").build();
    when(delegate.print(same(request))).thenReturn(PDF);

    assertSame(PDF, integration.print(request));
  }

  @Test
  void shallReturnTheGeneralPrintsPdf() {
    final var job =
        new GeneralPrintJob(
            converted(new Text(OTHER_INFORMATION), NOT_ANSWERED, NOT_ANSWERED, null), METADATA);

    assertSame(PDF, integration.printGeneral(job));
  }

  @Test
  void shallLeaveTheJobItWasGivenUnchanged() {
    final var categories =
        mutable(
            converted(
                new Text(OTHER_INFORMATION),
                new Text(NOT_BASED_ON_EXAMINATION),
                new Text(EARLY_START_DATE),
                new Text("1 månad.")));

    integration.printGeneral(new GeneralPrintJob(categories, METADATA));

    assertEquals(
        converted(
            new Text(OTHER_INFORMATION),
            new Text(NOT_BASED_ON_EXAMINATION),
            new Text(EARLY_START_DATE),
            new Text("1 månad.")),
        categories);
  }

  @Test
  void shallFailAnAnsweredMotivationWithNoOtherInformationToPrintItIn() {
    final var job =
        new GeneralPrintJob(
            converted(null, NOT_ANSWERED, new Text(EARLY_START_DATE), null), METADATA);

    final var thrown = assertThrows(PrintException.class, () -> integration.printGeneral(job));

    assertEquals(
        "LISJP print has no question 25 to print the motivations 1.2 and 32.1 in",
        thrown.getMessage());
  }

  @Test
  void shallPassAPrintWithoutOtherInformationOrMotivationsOnUnchanged() {
    final var job = sent(converted(null, null, null, null));

    assertEquals(printed(null, null), job.categories());
  }

  /** The job the delegate is sent when the converted categories are printed. */
  private GeneralPrintJob sent(List<PrintCategory> categories) {
    integration.printGeneral(new GeneralPrintJob(categories, METADATA));
    final var job = ArgumentCaptor.forClass(GeneralPrintJob.class);
    verify(delegate).printGeneral(job.capture());
    return job.getValue();
  }

  /**
   * The categories as converted, every question with a header, a question absent where its value is
   * null: question {@code 1} in {@code grundformu} with {@code 1.2} between two siblings, {@code
   * 32.1} between two questions in {@code bedomning}, the prognosis {@code 39} with its time period
   * {@code 39.1} below it, and Övriga upplysningar {@code 25} in {@code ovrigt}.
   */
  private static List<PrintCategory> converted(
      PrintValue otherInformation,
      PrintValue notBasedOnExamination,
      PrintValue earlyStartDate,
      PrintValue timePeriod) {
    return categories(
        questions(
            question("1.1", new Text("Undersökning")),
            question("1.2", notBasedOnExamination),
            question("1.3", new Text("Journal"))),
        questions(
            question("32", new Text("Nedsatt till hälften")),
            question("32.1", earlyStartDate),
            question("33", new Text("Nej")),
            prognosis(timePeriod)),
        otherInformation);
  }

  /** The categories as printed: {@link #converted} without {@code 1.2} and {@code 32.1}. */
  private static List<PrintCategory> printed(PrintValue otherInformation, PrintValue timePeriod) {
    return categories(
        questions(question("1.1", new Text("Undersökning")), question("1.3", new Text("Journal"))),
        questions(
            question("32", new Text("Nedsatt till hälften")),
            question("33", new Text("Nej")),
            prognosis(timePeriod)),
        otherInformation);
  }

  private static List<PrintCategory> categories(
      List<PrintQuestion> basisSubquestions,
      List<PrintQuestion> assessment,
      PrintValue otherInformation) {
    return List.of(
        new PrintCategory(
            "grundformu",
            "Grund för medicinskt underlag",
            List.of(
                new PrintQuestion(
                    "1", "Rubrik 1", "Intyget är baserat på", NOT_ANSWERED, basisSubquestions),
                question("2", new Text("Nej")))),
        new PrintCategory("bedomning", "Bedömning", assessment),
        new PrintCategory(
            "ovrigt", "Övriga upplysningar", questions(question("25", otherInformation))));
  }

  private static PrintQuestion prognosis(PrintValue timePeriod) {
    return new PrintQuestion(
        "39",
        "Rubrik 39",
        "Prognos",
        new Text("Återgår efter"),
        questions(question("39.1", timePeriod)));
  }

  /** A question, or null, so that {@link #questions} leaves it out, where its value is null. */
  private static PrintQuestion question(String id, PrintValue value) {
    return value == null
        ? null
        : new PrintQuestion(id, "Rubrik " + id, "Frågan " + id, value, List.of());
  }

  /** The questions given, without the absent ones. */
  private static List<PrintQuestion> questions(PrintQuestion... questions) {
    return Stream.of(questions).filter(Objects::nonNull).toList();
  }

  /** The categories in lists that can be changed, so that a change to them would show. */
  private static List<PrintCategory> mutable(List<PrintCategory> categories) {
    return new ArrayList<>(
        categories.stream()
            .map(
                category ->
                    new PrintCategory(
                        category.id(), category.name(), mutableQuestions(category.questions())))
            .toList());
  }

  private static List<PrintQuestion> mutableQuestions(List<PrintQuestion> questions) {
    return new ArrayList<>(
        questions.stream()
            .map(
                question ->
                    new PrintQuestion(
                        question.id(),
                        question.header(),
                        question.name(),
                        question.value(),
                        mutableQuestions(question.subquestions())))
            .toList());
  }
}
