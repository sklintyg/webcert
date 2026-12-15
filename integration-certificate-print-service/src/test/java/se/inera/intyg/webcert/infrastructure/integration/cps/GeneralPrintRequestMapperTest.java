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

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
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

class GeneralPrintRequestMapperTest {

  private static final PrintMetadata NO_METADATA = PrintMetadata.builder().build();

  @Test
  void shouldConvertCategoriesQuestionsAndSubquestions() {
    final var job =
        new GeneralPrintJob(
            List.of(
                PrintCategory.builder()
                    .id("KAT_1")
                    .name("Grund för intyget")
                    .questions(
                        List.of(
                            PrintQuestion.builder()
                                .id("1")
                                .name("Första frågan")
                                .value(new PrintValue.Text("Svar ett"))
                                .build(),
                            PrintQuestion.builder()
                                .id("2")
                                .name("Andra frågan")
                                .subquestions(
                                    List.of(
                                        PrintQuestion.builder()
                                            .id("2.1")
                                            .name("Delfråga")
                                            .value(new PrintValue.Text("Svar två ett"))
                                            .build()))
                                .build()))
                    .build(),
                PrintCategory.builder()
                    .id("KAT_2")
                    .name("Diagnos")
                    .questions(
                        List.of(
                            PrintQuestion.builder()
                                .id("3")
                                .name("Tredje frågan")
                                .value(new PrintValue.Text("Svar tre"))
                                .build(),
                            PrintQuestion.builder()
                                .id("4")
                                .name("Fjärde frågan")
                                .value(new PrintValue.Text("Svar fyra"))
                                .build()))
                    .build()),
            NO_METADATA);

    final var expected =
        List.of(
            GeneralPrintCategory.builder()
                .id("KAT_1")
                .name("Grund för intyget")
                .questions(
                    List.of(
                        GeneralPrintQuestion.builder()
                            .id("1")
                            .name("Första frågan")
                            .value(new GeneralPrintValue.Text("Svar ett"))
                            .subquestions(List.of())
                            .build(),
                        GeneralPrintQuestion.builder()
                            .id("2")
                            .name("Andra frågan")
                            .subquestions(
                                List.of(
                                    GeneralPrintQuestion.builder()
                                        .id("2.1")
                                        .name("Delfråga")
                                        .value(new GeneralPrintValue.Text("Svar två ett"))
                                        .subquestions(List.of())
                                        .build()))
                            .build()))
                .build(),
            GeneralPrintCategory.builder()
                .id("KAT_2")
                .name("Diagnos")
                .questions(
                    List.of(
                        GeneralPrintQuestion.builder()
                            .id("3")
                            .name("Tredje frågan")
                            .value(new GeneralPrintValue.Text("Svar tre"))
                            .subquestions(List.of())
                            .build(),
                        GeneralPrintQuestion.builder()
                            .id("4")
                            .name("Fjärde frågan")
                            .value(new GeneralPrintValue.Text("Svar fyra"))
                            .subquestions(List.of())
                            .build()))
                .build());

    assertEquals(expected, GeneralPrintRequestMapper.toGeneralPrintRequest(job).categories());
  }

  @Test
  void shouldConvertEveryValueType() {
    final var job =
        jobWithValues(
            new PrintValue.Text("Text"),
            new PrintValue.TextList(List.of("Rad ett", "Rad två")),
            new PrintValue.Table(
                List.of("Kolumn ett", "Kolumn två"),
                List.of(List.of("A1", "A2"), List.of("B1", "B2"))),
            new PrintValue.LabeledList(
                List.of(
                    new PrintValue.LabeledText("Etikett ett", "Text ett"),
                    new PrintValue.LabeledText("Etikett två", "Text två"))),
            new PrintValue.LabeledText("Etikett", "Text med etikett"));

    final var expected =
        List.of(
            new GeneralPrintValue.Text("Text"),
            new GeneralPrintValue.ListValue(List.of("Rad ett", "Rad två")),
            new GeneralPrintValue.Table(
                List.of("Kolumn ett", "Kolumn två"),
                List.of(List.of("A1", "A2"), List.of("B1", "B2"))),
            new GeneralPrintValue.LabeledList(
                List.of(
                    new GeneralPrintValue.LabeledText("Etikett ett", "Text ett"),
                    new GeneralPrintValue.LabeledText("Etikett två", "Text två"))),
            new GeneralPrintValue.LabeledText("Etikett", "Text med etikett"));

    assertEquals(expected, valuesOf(GeneralPrintRequestMapper.toGeneralPrintRequest(job)));
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(strings = "Rubrik")
  void shouldMapAQuestionsHeader(String header) {
    final var job =
        new GeneralPrintJob(
            List.of(
                PrintCategory.builder()
                    .id("KAT_1")
                    .name("Kategori")
                    .questions(
                        List.of(
                            PrintQuestion.builder().id("1").header(header).name("Fråga").build()))
                    .build()),
            NO_METADATA);

    assertEquals(
        header,
        GeneralPrintRequestMapper.toGeneralPrintRequest(job)
            .categories()
            .getFirst()
            .questions()
            .getFirst()
            .header());
  }

  static Stream<Arguments> messageLevels() {
    return Stream.of(
        Arguments.of(PrintValue.MessageLevel.INFO, GeneralPrintValue.MessageLevel.INFO),
        Arguments.of(PrintValue.MessageLevel.OBSERVE, GeneralPrintValue.MessageLevel.OBSERVE));
  }

  @ParameterizedTest
  @MethodSource("messageLevels")
  void shouldConvertMessage(
      PrintValue.MessageLevel level, GeneralPrintValue.MessageLevel expectedLevel) {
    final var job = jobWithValues(new PrintValue.Message("Meddelandets innehåll", level));

    assertEquals(
        List.of(new GeneralPrintValue.Message("Meddelandets innehåll", expectedLevel)),
        valuesOf(GeneralPrintRequestMapper.toGeneralPrintRequest(job)));
  }

  @Test
  void shouldConvertAllMetadata() {
    final var logo = "logo".getBytes(StandardCharsets.UTF_8);
    final var metadata =
        PrintMetadata.builder()
            .name("Intyg om körförmåga")
            .fileName("intyg_om_korformaga")
            .version("1.0")
            .typeId("TSTRK1031")
            .certificateId("certificate-id")
            .signed(LocalDateTime.of(2026, 11, 5, 14, 10, 55))
            .sent(LocalDateTime.of(2026, 11, 6, 9, 0))
            .recipientLogo(logo)
            .recipientName("Transportstyrelsen")
            .recipientId("TRANSP")
            .canSendElectronically(true)
            .applicationOrigin("Webcert")
            .personId("19121212-1212")
            .description("Beskrivning")
            .issuerName("Ajla Doktor")
            .issuerQualifications(List.of("Överläkare", "Allmänmedicin"))
            .issuingUnit("Alfa vårdenhet")
            .unitInformation(List.of("Storgatan 1", "12345 Staden"))
            .leftMarginText("Vänstermarginal")
            .draftAlertText("Utkastvarning")
            .revoked(true)
            .watermarkText("MAKULERAT")
            .build();

    final var expected =
        GeneralPrintMetadata.builder()
            .name("Intyg om körförmåga")
            .fileName("intyg_om_korformaga")
            .version("1.0")
            .typeId("TSTRK1031")
            .certificateId("certificate-id")
            .signingDate("2026-11-05")
            .sentDate("2026-11-06T09:00")
            .recipientLogo(logo)
            .recipientName("Transportstyrelsen")
            .recipientId("TRANSP")
            .canSendElectronically(true)
            .applicationOrigin("Webcert")
            .personId("19121212-1212")
            .description("Beskrivning")
            .issuerName("Ajla Doktor")
            .issuerQualifications(List.of("Överläkare", "Allmänmedicin"))
            .issuingUnit("Alfa vårdenhet")
            .unitInformation(List.of("Storgatan 1", "12345 Staden"))
            .generalPrintText(new GeneralPrintText("Vänstermarginal", "Utkastvarning"))
            .revoked(true)
            .watermarkText("MAKULERAT")
            .build();

    assertEquals(expected, metadataOf(metadata));
  }

  @Test
  void shouldLeaveSignedAndSentNullForADraft() {
    final var result = metadataOf(PrintMetadata.builder().signed(null).sent(null).build());

    assertAll(() -> assertNull(result.signingDate()), () -> assertNull(result.sentDate()));
  }

  @Test
  void shouldSendEmptyListsWhereCpsNeedsOne() {
    final var noCategories =
        GeneralPrintRequestMapper.toGeneralPrintRequest(new GeneralPrintJob(null, NO_METADATA));
    final var noQuestions =
        GeneralPrintRequestMapper.toGeneralPrintRequest(
            new GeneralPrintJob(List.of(PrintCategory.builder().id("KAT_1").build()), NO_METADATA));
    final var noSubquestions =
        GeneralPrintRequestMapper.toGeneralPrintRequest(jobWithValues(new PrintValue.Text("Svar")));
    final var noLabeledTexts =
        GeneralPrintRequestMapper.toGeneralPrintRequest(
            jobWithValues(new PrintValue.LabeledList(null)));

    assertAll(
        () -> assertEquals(List.of(), noCategories.categories()),
        () -> assertEquals(List.of(), noQuestions.categories().getFirst().questions()),
        () ->
            assertEquals(
                List.of(),
                noSubquestions.categories().getFirst().questions().getFirst().subquestions()),
        () ->
            assertEquals(
                List.of(new GeneralPrintValue.LabeledList(List.of())), valuesOf(noLabeledTexts)));
  }

  @ParameterizedTest
  @MethodSource("printTexts")
  void shouldBuildGeneralPrintTextWhenEitherTextIsSet(
      String leftMarginText, String draftAlertText, GeneralPrintText expected) {
    final var result =
        metadataOf(
            PrintMetadata.builder()
                .leftMarginText(leftMarginText)
                .draftAlertText(draftAlertText)
                .build());

    assertEquals(expected, result.generalPrintText());
  }

  static Stream<Arguments> printTexts() {
    return Stream.of(
        Arguments.of(
            "Marginal", "Utkastvarning", new GeneralPrintText("Marginal", "Utkastvarning")),
        Arguments.of("Marginal", null, new GeneralPrintText("Marginal", null)),
        Arguments.of(null, "Utkastvarning", new GeneralPrintText(null, "Utkastvarning")),
        Arguments.of(null, null, null));
  }

  private static GeneralPrintJob jobWithValues(PrintValue... values) {
    final var questions =
        Arrays.stream(values)
            .map(value -> PrintQuestion.builder().id("1").name("Fråga").value(value).build())
            .toList();
    return new GeneralPrintJob(
        List.of(PrintCategory.builder().id("KAT_1").name("Kategori").questions(questions).build()),
        NO_METADATA);
  }

  private static List<GeneralPrintValue> valuesOf(GeneralPrintRequest request) {
    return request.categories().getFirst().questions().stream()
        .map(GeneralPrintQuestion::value)
        .toList();
  }

  private static GeneralPrintMetadata metadataOf(PrintMetadata metadata) {
    return GeneralPrintRequestMapper.toGeneralPrintRequest(new GeneralPrintJob(List.of(), metadata))
        .metadata();
  }
}
