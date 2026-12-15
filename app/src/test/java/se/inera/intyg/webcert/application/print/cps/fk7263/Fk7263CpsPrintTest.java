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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import se.inera.intyg.common.fk7263.model.internal.Fk7263Utlatande;
import se.inera.intyg.common.support.model.InternalDate;
import se.inera.intyg.common.support.model.InternalLocalDateInterval;
import se.inera.intyg.common.support.model.Status;
import se.inera.intyg.common.support.model.UtkastStatus;
import se.inera.intyg.common.support.model.common.internal.GrundData;
import se.inera.intyg.common.support.model.common.internal.HoSPersonal;
import se.inera.intyg.common.support.model.common.internal.Patient;
import se.inera.intyg.common.support.model.common.internal.Vardenhet;
import se.inera.intyg.common.support.modules.support.ApplicationOrigin;
import se.inera.intyg.common.util.integration.json.CustomObjectMapper;
import se.inera.intyg.schemas.contract.Personnummer;
import se.inera.intyg.webcert.application.print.api.PrintException;
import se.inera.intyg.webcert.application.print.api.PrintRequest;
import se.inera.intyg.webcert.application.print.api.PrintResult;
import se.inera.intyg.webcert.application.print.cps.CpsCertificatePrint;

class Fk7263CpsPrintTest {

  private static final LocalDate DATE = LocalDate.of(2026, Month.OCTOBER, 1);
  private static final CustomObjectMapper OBJECT_MAPPER = new CustomObjectMapper();

  @Test
  void shallFoldFieldsFourBEightBAndTenIntoFieldThirteenAsIntygstjanstHoldsThem() {
    final var folded = fold(webcertCopy());

    assertAll(
        () ->
            assertEquals(
                "4b: Annan referens. 8b: Kortare dagar. Halva dagar. Korta pass."
                    + " 10: Oklart förlopp. Övrigt",
                folded.getKommentar()),
        () -> assertNull(folded.getAnnanReferensBeskrivning()),
        () -> assertNull(folded.getNedsattMed25Beskrivning()),
        () -> assertNull(folded.getNedsattMed50Beskrivning()),
        () -> assertNull(folded.getNedsattMed75Beskrivning()),
        () -> assertNull(folded.getArbetsformagaPrognosGarInteAttBedomaBeskrivning()));
  }

  @Test
  void shallFoldDiagnosisDescriptionOneSamsjuklighetAndBidiagnosesIntoFieldTwo() {
    final var folded = fold(webcertCopy());

    assertAll(
        () ->
            assertEquals(
                "Klämskada. Samsjuklighet föreligger."
                    + " M79 Andra sjukdomstillstånd i mjukvävnader."
                    + " J22 Akut infektion i nedre luftvägarna. Klämskada på överarm",
                folded.getDiagnosBeskrivning()),
        () -> assertEquals("S47", folded.getDiagnosKod()),
        () -> assertNull(folded.getDiagnosBeskrivning1()),
        () -> assertNull(folded.getSamsjuklighet()),
        () -> assertNull(folded.getDiagnosKod2()),
        () -> assertNull(folded.getDiagnosKodsystem2()),
        () -> assertNull(folded.getDiagnosBeskrivning2()),
        () -> assertNull(folded.getDiagnosKod3()),
        () -> assertNull(folded.getDiagnosKodsystem3()),
        () -> assertNull(folded.getDiagnosBeskrivning3()));
  }

  @Test
  void shallLeaveAnAlreadyFoldedModelAsItIs() {
    final var onceFolded = Fk7263CpsPrint.foldFields(json(webcertCopy()));

    assertEquals(onceFolded, Fk7263CpsPrint.foldFields(onceFolded));
  }

  @Test
  void shallPrintTheFoldedModelWithTheRestOfTheRequestAsGiven() {
    final var generalPrint = mock(CpsCertificatePrint.class);
    final var result = new PrintResult("lakarintyg_fk7263.pdf", new byte[] {1});
    when(generalPrint.print(any())).thenReturn(result);
    final var statuses = List.<Status>of();
    final var optionalFields = List.of("!diagnoser");
    final var jsonModel = json(webcertCopy());
    final var request =
        new PrintRequest(
            "fk7263",
            "1.0",
            jsonModel,
            statuses,
            ApplicationOrigin.MINA_INTYG,
            UtkastStatus.SIGNED,
            true,
            optionalFields);

    final var printed = new Fk7263CpsPrint(generalPrint).print(request);

    final var captor = ArgumentCaptor.forClass(PrintRequest.class);
    verify(generalPrint).print(captor.capture());
    final var sent = captor.getValue();
    assertAll(
        () -> assertSame(result, printed),
        () -> assertEquals(Fk7263CpsPrint.foldFields(jsonModel), sent.jsonModel()),
        () -> assertEquals("fk7263", sent.certificateType()),
        () -> assertEquals("1.0", sent.version()),
        () -> assertSame(statuses, sent.statuses()),
        () -> assertEquals(ApplicationOrigin.MINA_INTYG, sent.origin()),
        () -> assertEquals(UtkastStatus.SIGNED, sent.utkastStatus()),
        () -> assertEquals(true, sent.employerCopy()),
        () -> assertSame(optionalFields, sent.optionalFields()));
  }

  @Test
  void shallFailWithAPrintExceptionWhenTheModelCannotBeRead() {
    assertThrows(PrintException.class, () -> Fk7263CpsPrint.foldFields("not json"));
  }

  private static Fk7263Utlatande fold(Fk7263Utlatande utlatande) {
    return OBJECT_MAPPER.readValue(
        Fk7263CpsPrint.foldFields(json(utlatande)), Fk7263Utlatande.class);
  }

  private static String json(Fk7263Utlatande utlatande) {
    return OBJECT_MAPPER.writeValueAsString(utlatande);
  }

  /** An FK7263 as Webcert stores it, with every field the transport folds filled. */
  private static Fk7263Utlatande webcertCopy() {
    final var utlatande = new Fk7263Utlatande();
    utlatande.setId("certificate-id");
    utlatande.setTyp("fk7263");
    utlatande.setGrundData(grundData());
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
    utlatande.setAnnanReferens(new InternalDate(DATE));
    utlatande.setAnnanReferensBeskrivning("Annan referens");
    utlatande.setNedsattMed25(interval(0));
    utlatande.setNedsattMed50(interval(10));
    utlatande.setNedsattMed75(interval(20));
    utlatande.setNedsattMed25Beskrivning("Kortare dagar");
    utlatande.setNedsattMed50Beskrivning("Halva dagar");
    utlatande.setNedsattMed75Beskrivning("Korta pass");
    utlatande.setArbetsformagaPrognosGarInteAttBedomaBeskrivning("Oklart förlopp");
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
