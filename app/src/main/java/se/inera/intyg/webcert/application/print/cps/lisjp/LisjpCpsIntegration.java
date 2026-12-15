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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.apache.commons.lang3.StringUtils;
import se.inera.intyg.webcert.application.print.api.PrintException;
import se.inera.intyg.webcert.application.print.cps.PrintConstants;
import se.inera.intyg.webcert.application.print.cps.port.CpsIntegration;
import se.inera.intyg.webcert.application.print.cps.port.CpsPrintRequest;
import se.inera.intyg.webcert.application.print.cps.port.GeneralPrintJob;
import se.inera.intyg.webcert.application.print.cps.port.PrintCategory;
import se.inera.intyg.webcert.application.print.cps.port.PrintQuestion;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue.LabeledList;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue.LabeledText;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue.Text;

/**
 * LISJP's {@link CpsIntegration}, the same for 1.0–1.3: it rewrites the categories of a general
 * print job so that two questions print as {@code common}'s print did, and passes everything else
 * to the integration it wraps. Only {@link LisjpPrintConfiguration} constructs it, so no other
 * certificate type's print passes through it.
 *
 * <p>The motivations {@code 1.2} and {@code 32.1}, whose descriptions say they go to Övriga
 * upplysningar at signing, are left out of the print wherever they stand, with everything below
 * them. Where either is answered, Övriga upplysningar {@code 25} prints as a labeled list with
 * empty labels, one paragraph per piece, because CPS prints a single text as one paragraph and
 * loses its line breaks: its own text when it is answered, then each answered motivation after its
 * prefix, {@code 1.2}'s then {@code 32.1}'s. An entry with an empty label and an empty text stands
 * between each two paragraphs, so that they are about a blank line apart, as {@code common} printed
 * them; CPS gives an entry with an empty label only a little space above it and a margin below it,
 * which together are about one line. Each line of a paragraph is an entry of its own, and an empty
 * line among them is an empty entry, so that the line breaks written in the texts print.
 *
 * <p>Where neither motivation is answered, {@code 25} prints as converted when its text is one
 * line, and as one paragraph of lines when it has several, with no empty entry but where the text
 * has an empty line. This is how a signed certificate prints: intygstjanst holds it as it was
 * signed, where {@code common} has moved both motivations into {@code 25}'s text, after their
 * prefixes, before its own text, each piece joined to the next by one line break. Every line prints
 * on a line of its own and no piece is set apart, as {@code common}'s print showed it, because all
 * three are text areas: their own line breaks cannot be told from the ones that join them, so no
 * blank line could stand evenly between the pieces. The signed order is kept, being what was sent
 * to Försäkringskassan. The three are read from the converted categories, where a blank text is
 * already {@link PrintConstants#NOT_ANSWERED}: a question absent from them, or one whose text is
 * that, is not answered. A value that is not a text fails the print, and so does an answered
 * motivation with no {@code 25} to print it in.
 *
 * <p>The prognosis time period {@code 39.1} prints "30 dagar" to "365 dagar", the labels {@code
 * common} printed, where LISJP's texts label its items "1 månad." to "12 månader.". The converted
 * categories hold the label, not the code, and the five labels name the five codes one to one. A
 * value that is not one of the five labels prints as converted.
 *
 * <p>Every other question keeps its place, order, header and value. The job given is not changed:
 * the categories are rebuilt, and the metadata is passed on as it is.
 */
final class LisjpCpsIntegration implements CpsIntegration {

  private static final String OTHER_INFORMATION_ID = "25";
  private static final String NOT_BASED_ON_EXAMINATION_ID = "1.2";
  private static final String EARLY_START_DATE_ID = "32.1";
  private static final String TIME_PERIOD_ID = "39.1";
  private static final Set<String> MOVED_IDS =
      Set.of(NOT_BASED_ON_EXAMINATION_ID, EARLY_START_DATE_ID);

  /** The prefix of {@code 1.2}'s paragraph in Övriga upplysningar, as {@code common} printed it. */
  private static final String NOT_BASED_ON_EXAMINATION_PREFIX =
      "Motivering till varför utlåtandet inte baseras på undersökning av patienten: ";

  /**
   * The prefix of {@code 32.1}'s paragraph in Övriga upplysningar, as {@code common} printed it.
   */
  private static final String EARLY_START_DATE_PREFIX =
      "Orsak för att starta perioden mer än 7 dagar bakåt i tiden: ";

  /**
   * The entry between two paragraphs of Övriga upplysningar: an empty label and an empty text,
   * which CPS prints as its space above and its margin below, about one line. A text would add a
   * line of its own, two in all.
   */
  private static final LabeledText SPACER = new LabeledText("", "");

  /** A line break, as a text area or {@code common}'s signing writes it. */
  private static final Pattern LINE_BREAK = Pattern.compile("\\R");

  /** {@code 39.1}'s labels in LISJP's texts ({@code KV_FKMU_0007.<code>.RBK}) and their days. */
  private static final Map<String, String> DAYS_BY_TIME_PERIOD_LABEL =
      Map.of(
          "1 månad.", "30 dagar",
          "2 månader.", "60 dagar",
          "3 månader.", "90 dagar",
          "6 månader.", "180 dagar",
          "12 månader.", "365 dagar");

  private final CpsIntegration delegate;

  LisjpCpsIntegration(CpsIntegration delegate) {
    this.delegate = delegate;
  }

  @Override
  public byte[] print(CpsPrintRequest job) {
    return delegate.print(job);
  }

  @Override
  public byte[] printGeneral(GeneralPrintJob job) {
    return delegate.printGeneral(new GeneralPrintJob(rewrite(job.categories()), job.metadata()));
  }

  private static List<PrintCategory> rewrite(List<PrintCategory> categories) {
    final var otherInformation = otherInformation(categories);
    return categories.stream()
        .map(
            category ->
                new PrintCategory(
                    category.id(),
                    category.name(),
                    questions(category.questions(), otherInformation)))
        .toList();
  }

  private static List<PrintQuestion> questions(
      List<PrintQuestion> questions, PrintValue otherInformation) {
    return questions.stream()
        .filter(question -> !MOVED_IDS.contains(question.id()))
        .map(
            question ->
                new PrintQuestion(
                    question.id(),
                    question.header(),
                    question.name(),
                    value(question, otherInformation),
                    questions(question.subquestions(), otherInformation)))
        .toList();
  }

  private static PrintValue value(PrintQuestion question, PrintValue otherInformation) {
    if (otherInformation != null && OTHER_INFORMATION_ID.equals(question.id())) {
      return otherInformation;
    }
    if (TIME_PERIOD_ID.equals(question.id())
        && question.value() instanceof Text text
        && text.text() != null
        && DAYS_BY_TIME_PERIOD_LABEL.containsKey(text.text())) {
      return new Text(DAYS_BY_TIME_PERIOD_LABEL.get(text.text()));
    }
    return question.value();
  }

  /**
   * Övriga upplysningar as paragraphs where a motivation is answered or its own text has several
   * lines; null, so that it prints as converted, where neither is so.
   */
  private static PrintValue otherInformation(List<PrintCategory> categories) {
    final var otherInformation = find(categories, OTHER_INFORMATION_ID);
    final var otherInformationText = answer(otherInformation);
    final var motivations = new ArrayList<String>();
    addParagraph(
        motivations,
        NOT_BASED_ON_EXAMINATION_PREFIX,
        answer(find(categories, NOT_BASED_ON_EXAMINATION_ID)));
    addParagraph(
        motivations, EARLY_START_DATE_PREFIX, answer(find(categories, EARLY_START_DATE_ID)));
    if (motivations.isEmpty()) {
      return otherInformationText == null || !LINE_BREAK.matcher(otherInformationText).find()
          ? null
          : listed(List.of(otherInformationText));
    }
    if (otherInformation == null) {
      throw new PrintException(
          "LISJP print has no question %s to print the motivations %s and %s in"
              .formatted(OTHER_INFORMATION_ID, NOT_BASED_ON_EXAMINATION_ID, EARLY_START_DATE_ID),
          null);
    }
    final var paragraphs = new ArrayList<String>();
    addParagraph(paragraphs, "", otherInformationText);
    paragraphs.addAll(motivations);
    return listed(paragraphs);
  }

  /**
   * The paragraphs as a list: each line an entry, an empty line a {@link #SPACER}, and a {@link
   * #SPACER} between each two paragraphs. Empty lines first or last in a paragraph are left out;
   * null where no line is left.
   */
  private static LabeledList listed(List<String> paragraphs) {
    final var entries = new ArrayList<LabeledText>();
    for (final var paragraph : paragraphs) {
      final var lines = List.of(LINE_BREAK.split(paragraph.strip(), -1));
      if (lines.size() == 1 && lines.get(0).isBlank()) {
        continue;
      }
      if (!entries.isEmpty()) {
        entries.add(SPACER);
      }
      lines.forEach(
          line -> entries.add(StringUtils.isBlank(line) ? SPACER : new LabeledText("", line)));
    }
    return entries.isEmpty() ? null : new LabeledList(List.copyOf(entries));
  }

  private static void addParagraph(List<String> paragraphs, String prefix, String text) {
    if (StringUtils.isNotBlank(text)) {
      paragraphs.add(prefix + text);
    }
  }

  /** The question's text; null where the question is absent or not answered. */
  private static String answer(PrintQuestion question) {
    if (question == null) {
      return null;
    }
    if (!(question.value() instanceof Text text)) {
      throw new PrintException(
          "LISJP print question %s has a value that is not a text".formatted(question.id()), null);
    }
    return PrintConstants.NOT_ANSWERED.equals(text.text()) ? null : text.text();
  }

  /** The first question with the id, at any depth; null where there is none. */
  private static PrintQuestion find(List<PrintCategory> categories, String id) {
    return categories.stream()
        .flatMap(category -> category.questions().stream())
        .flatMap(LisjpCpsIntegration::withSubquestions)
        .filter(question -> id.equals(question.id()))
        .findFirst()
        .orElse(null);
  }

  private static Stream<PrintQuestion> withSubquestions(PrintQuestion question) {
    return Stream.concat(
        Stream.of(question),
        question.subquestions().stream().flatMap(LisjpCpsIntegration::withSubquestions));
  }
}
