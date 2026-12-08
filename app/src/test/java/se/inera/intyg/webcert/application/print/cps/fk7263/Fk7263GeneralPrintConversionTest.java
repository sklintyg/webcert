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
package se.inera.intyg.webcert.application.print.cps.fk7263;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import se.inera.intyg.common.fk7263.model.converter.InternalToCertificate;
import se.inera.intyg.common.fk7263.model.internal.Fk7263Utlatande;
import se.inera.intyg.common.fk7263.model.internal.PrognosBedomning;
import se.inera.intyg.common.fk7263.model.internal.Rehabilitering;
import se.inera.intyg.common.fk7263.rest.Fk7263ModuleApi;
import se.inera.intyg.common.support.model.InternalDate;
import se.inera.intyg.common.support.model.InternalLocalDateInterval;
import se.inera.intyg.common.support.model.common.internal.GrundData;
import se.inera.intyg.common.support.model.common.internal.HoSPersonal;
import se.inera.intyg.common.support.model.common.internal.Patient;
import se.inera.intyg.common.support.model.common.internal.Vardenhet;
import se.inera.intyg.schemas.contract.Personnummer;
import se.inera.intyg.webcert.application.print.cps.general.PrintCategoryConverter;
import se.inera.intyg.webcert.application.print.cps.port.PrintCategory;
import se.inera.intyg.webcert.application.print.cps.port.PrintQuestion;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue.Table;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue.Text;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue.TextList;

/**
 * Runs a filled fk7263 1.0 certificate, built by {@code common}'s own {@code InternalToCertificate}
 * with fk7263's own messages, through the general print's converter, so an element fk7263 builds
 * that the converter cannot map fails here and not in a print.
 */
class Fk7263GeneralPrintConversionTest {

  private static final LocalDate DATE = LocalDate.of(2026, Month.OCTOBER, 1);

  @Test
  void shallConvertAFilledFk7263Certificate() {
    final var certificate =
        InternalToCertificate.convert(
            filledCertificate(), new Fk7263ModuleApi().getMessagesProvider());

    final var categories = PrintCategoryConverter.convert(certificate);

    assertAll(
        () -> assertEquals(17, categories.size()),
        () ->
            assertEquals(
                new TextList(
                    List.of(
                        "Nuvarande arbete - Snickare",
                        "Arbetslöshet - att utföra sådant arbete som är normalt förekommande"
                            + " på arbetsmarknaden",
                        "Föräldraledighet med föräldrapenning - att vårda sitt barn")),
                question(categories, "11").value()),
        () -> assertInstanceOf(Table.class, question(categories, "12").value()),
        () -> assertEquals(new Text("Annan referens"), question(categories, "6.5").value()),
        () -> assertEquals(1, question(categories, "14").subquestions().size()));
  }

  private static PrintQuestion question(List<PrintCategory> categories, String id) {
    return categories.stream()
        .flatMap(category -> category.questions().stream())
        .flatMap(Fk7263GeneralPrintConversionTest::withSubquestions)
        .filter(question -> id.equals(question.id()))
        .findFirst()
        .orElseThrow(() -> new AssertionError("No question " + id));
  }

  private static Stream<PrintQuestion> withSubquestions(PrintQuestion question) {
    return Stream.concat(
        Stream.of(question),
        question.subquestions().stream()
            .flatMap(Fk7263GeneralPrintConversionTest::withSubquestions));
  }

  private static Fk7263Utlatande filledCertificate() {
    final var utlatande = new Fk7263Utlatande();
    utlatande.setId("certificate-id");
    utlatande.setGrundData(grundData());
    utlatande.setAvstangningSmittskydd(true);
    utlatande.setDiagnosKod("S47");
    utlatande.setDiagnosKodsystem1("ICD_10_SE");
    utlatande.setDiagnosBeskrivning("Klämskada på överarm");
    utlatande.setDiagnosBeskrivning1("Klämskada");
    utlatande.setDiagnosKod2("M79");
    utlatande.setDiagnosKodsystem2("ICD_10_SE");
    utlatande.setDiagnosBeskrivning2("Andra sjukdomstillstånd i mjukvävnader");
    utlatande.setDiagnosKod3("J22");
    utlatande.setDiagnosKodsystem3("ICD_10_SE");
    utlatande.setDiagnosBeskrivning3("Akut infektion i nedre luftvägarna");
    utlatande.setSamsjuklighet(true);
    utlatande.setSjukdomsforlopp("Bröt armen i en trappa");
    utlatande.setFunktionsnedsattning("Kan inte lyfta armen");
    utlatande.setUndersokningAvPatienten(new InternalDate(DATE));
    utlatande.setTelefonkontaktMedPatienten(new InternalDate(DATE.plusDays(1)));
    utlatande.setJournaluppgifter(new InternalDate(DATE.plusDays(2)));
    utlatande.setAnnanReferens(new InternalDate(DATE.plusDays(3)));
    utlatande.setAnnanReferensBeskrivning("Annan referens");
    utlatande.setAktivitetsbegransning("Kan inte bära");
    utlatande.setRekommendationKontaktArbetsformedlingen(true);
    utlatande.setRekommendationKontaktForetagshalsovarden(true);
    utlatande.setRekommendationOvrigtCheck(true);
    utlatande.setRekommendationOvrigt("Vila");
    utlatande.setAtgardInomSjukvarden("Gips");
    utlatande.setAnnanAtgard("Sjukgymnastik");
    utlatande.setRehabilitering(Rehabilitering.rehabiliteringAktuell);
    utlatande.setNuvarandeArbete(true);
    utlatande.setNuvarandeArbetsuppgifter("Snickare");
    utlatande.setArbetsloshet(true);
    utlatande.setForaldrarledighet(true);
    utlatande.setTjanstgoringstid("40");
    utlatande.setNedsattMed25(interval(0));
    utlatande.setNedsattMed50(interval(10));
    utlatande.setNedsattMed75(interval(20));
    utlatande.setNedsattMed100(interval(30));
    utlatande.setNedsattMed25Beskrivning("Kortare dagar");
    utlatande.setNedsattMed50Beskrivning("Halva dagar");
    utlatande.setNedsattMed75Beskrivning("Korta pass");
    utlatande.setArbetsformagaPrognos("Längre tid än beslutsstödet anger");
    utlatande.setPrognosBedomning(PrognosBedomning.arbetsformagaPrognosGarInteAttBedoma);
    utlatande.setArbetsformagaPrognosGarInteAttBedomaBeskrivning("Oklart förlopp");
    utlatande.setRessattTillArbeteAktuellt(true);
    utlatande.setKontaktMedFk(true);
    utlatande.setKommentar("Övrigt");
    return utlatande;
  }

  private static InternalLocalDateInterval interval(int offset) {
    return new InternalLocalDateInterval(
        new InternalDate(DATE.plusDays(offset)), new InternalDate(DATE.plusDays(offset + 9)));
  }

  private static GrundData grundData() {
    final var unit = new Vardenhet();
    unit.setEnhetsid("enhet-id");
    unit.setEnhetsnamn("Vårdenheten");
    final var issuer = new HoSPersonal();
    issuer.setPersonId("issuer-id");
    issuer.setFullstandigtNamn("Ajla Doktor");
    issuer.setVardenhet(unit);
    final var patient = new Patient();
    patient.setPersonId(Personnummer.createPersonnummer("19121212-1212").orElseThrow());
    final var grundData = new GrundData();
    grundData.setSkapadAv(issuer);
    grundData.setPatient(patient);
    grundData.setSigneringsdatum(LocalDateTime.of(2026, Month.OCTOBER, 1, 10, 0));
    return grundData;
  }
}
