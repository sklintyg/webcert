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
package se.inera.intyg.webcert.application.print.cps.doi.v1_0;

import static se.inera.intyg.webcert.application.print.cps.PrintConstants.LIST_SEPARATOR;
import static se.inera.intyg.webcert.application.print.cps.PrintConstants.SIGNING_DATE_FORMAT;
import static se.inera.intyg.webcert.application.print.cps.PrintSupport.date;
import static se.inera.intyg.webcert.application.print.cps.PrintSupport.field;
import static se.inera.intyg.webcert.application.print.cps.PrintSupport.nullSafe;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.ANNAN_OKAND;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.ANTRAFFAD_DOD;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.APPEARANCE_TEXT;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.AVLIDET_INOM_28_DYGN;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.AVSIKTLIGT_VALLAD;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.BEFATTNING;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.BOSTADSADRESS;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.CAUSE_AKUT;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.CAUSE_DEBUT;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.CAUSE_DESCRIPTION;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.CAUSE_KRONISK;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.CAUSE_UPPGIFT_SAKNAS;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.CONTRIBUTING_DESCRIPTION;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.CONTRIBUTING_FIRST_INDEX;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.CONTRIBUTING_ROWS;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.DODSDATUM;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.DODSDATUM_EJ_SAKERT;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.DODSDATUM_SAKERT;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.EFTERNAMN;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.EPOST;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.ERSATTER_TIDIGARE;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.FOLJD_ROWS;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.FORGIFTNING_DATUM;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.FORGIFTNING_UPPKOMMELSE;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.FORNAMN;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.IDENTITETEN_STYRKT_GENOM;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.JA;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.KLINISK_OBDUKTION;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.KOMMUN;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.LAKARENS_NAMN;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.LAND;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.OFFSET_TEXT;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.OKLART;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.OLYCKSFALL;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.ON;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.OPERATIONSDATUM;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.OPERATION_ANLEDNING;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.OPERATION_UPPGIFT_SAKNAS;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.OPERERAD_JA;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.OPERERAD_NEJ;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.ORDINART_BOENDE;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.ORT_OCH_DATUM;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.PERSON_NR;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.POSTNUMMER;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.POSTNUMMER_ENHET;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.POSTORT;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.POSTORT_ENHET;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.RATTSMEDICINSK_LIKBESIKTNING;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.RATTSMEDICINSK_OBDUKTION;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.SARSKILT_BOENDE;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.SJALVMORD;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.SJUKHUS;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.TELEFON;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.TJANSTESTALLE;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.UNCHECKED;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.UNDERSOKNING_FORE_DODEN;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.UTDELNINGSADRESS;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.YTTRE_EFTER_DODEN;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.stereotype.Component;
import se.inera.intyg.common.doi.model.internal.Dodsorsak;
import se.inera.intyg.common.doi.model.internal.Dodsorsaksgrund;
import se.inera.intyg.common.doi.model.internal.ForgiftningOrsak;
import se.inera.intyg.common.doi.model.internal.OmOperation;
import se.inera.intyg.common.doi.model.internal.Specifikation;
import se.inera.intyg.common.doi.v1.model.internal.DoiUtlatandeV1;
import se.inera.intyg.common.sos_parent.model.internal.DodsplatsBoende;
import se.inera.intyg.common.support.common.enumerations.RelationKod;
import se.inera.intyg.common.support.model.common.internal.GrundData;
import se.inera.intyg.common.support.model.common.internal.HoSPersonal;
import se.inera.intyg.common.support.model.common.internal.Patient;
import se.inera.intyg.common.support.model.common.internal.Relation;
import se.inera.intyg.common.support.model.common.internal.Vardenhet;
import se.inera.intyg.webcert.application.print.cps.port.PdfField;

/**
 * Generates the CPS field map of Socialstyrelsen's dödsorsaksintyg form from a {@code doi} 1.0
 * model: the fields of {@code common}'s {@code DoiPdfGenerator}, with its values, in the form's
 * order. Every field is sent on every print: an unanswered text field as an empty string, an
 * unticked checkbox as {@code Off}, and a ticked one as its own on-state. Each text field carries
 * the offset that keeps its size, and prints at 9 pt but for a cause of death's description longer
 * than its row's first length, which prints in one of two smaller sizes ({@link CauseRow}); a value
 * too wide for its box is cut by CPS.
 */
@Component
class DoiFieldGenerator {

  // A row without a cause: no description, date or specification.
  private static final Dodsorsak NO_CAUSE = Dodsorsak.create(null, null, null);

  /** The form's fields, keyed by field ID in the form's order. */
  Map<String, PdfField> generate(DoiUtlatandeV1 certificate) {
    final GrundData grundData = certificate.getGrundData();
    final Map<String, PdfField> fields = new LinkedHashMap<>();
    fields.put(ERSATTER_TIDIGARE, checkbox(replacesEarlier(grundData.getRelation()), ON));
    putDeceased(fields, grundData.getPatient(), certificate);
    putDateOfDeath(fields, certificate);
    putPlaceOfDeath(fields, certificate);
    // common ticks it for TRUE alone; the form's Dödfött is not an answer in Webcert.
    fields.put(AVLIDET_INOM_28_DYGN, checkbox(Boolean.TRUE.equals(certificate.getBarn()), ON));
    putCauses(fields, certificate);
    putOperation(fields, certificate);
    putInjuryOrPoisoning(fields, certificate);
    putGrounds(fields, certificate.getGrunder());
    putSignature(fields, grundData);
    return fields;
  }

  // As common's AbstractSoSPdfGenerator.ersatterTidigareIntyg.
  private static boolean replacesEarlier(Relation relation) {
    return relation != null && relation.getRelationKod() == RelationKod.ERSATT;
  }

  private static void putDeceased(
      Map<String, PdfField> fields, Patient patient, DoiUtlatandeV1 certificate) {
    fields.put(PERSON_NR, text(patient.getPersonId().getPersonnummer()));
    fields.put(EFTERNAMN, text(patient.getEfternamn()));
    fields.put(FORNAMN, text(patient.getFornamn()));
    fields.put(BOSTADSADRESS, text(patient.getPostadress()));
    fields.put(POSTNUMMER, text(patient.getPostnummer()));
    fields.put(POSTORT, text(patient.getPostort()));
    fields.put(LAND, text(certificate.getLand()));
    fields.put(IDENTITETEN_STYRKT_GENOM, text(certificate.getIdentitetStyrkt()));
  }

  // The date the body was found is printed whether or not the date of death is certain, as common.
  private static void putDateOfDeath(Map<String, PdfField> fields, DoiUtlatandeV1 certificate) {
    fields.put(DODSDATUM, text(date(certificate.getDodsdatum())));
    fields.put(DODSDATUM_SAKERT, yes(certificate.getDodsdatumSakert(), ON));
    fields.put(DODSDATUM_EJ_SAKERT, no(certificate.getDodsdatumSakert(), ON));
    fields.put(ANTRAFFAD_DOD, text(date(certificate.getAntraffatDodDatum())));
  }

  private static void putPlaceOfDeath(Map<String, PdfField> fields, DoiUtlatandeV1 certificate) {
    final DodsplatsBoende boende = certificate.getDodsplatsBoende();
    fields.put(KOMMUN, text(certificate.getDodsplatsKommun()));
    fields.put(SJUKHUS, checkbox(boende == DodsplatsBoende.SJUKHUS, JA));
    fields.put(ORDINART_BOENDE, checkbox(boende == DodsplatsBoende.ORDINART_BOENDE, JA));
    fields.put(SARSKILT_BOENDE, checkbox(boende == DodsplatsBoende.SARSKILT_BOENDE, ON));
    fields.put(ANNAN_OKAND, checkbox(boende == DodsplatsBoende.ANNAN, ON));
  }

  // Every row is sent, a row without a cause empty. A list longer than the form's rows, which the
  // validator flags on a draft, prints its first rows only. The model never holds a null list.
  private static void putCauses(Map<String, PdfField> fields, DoiUtlatandeV1 certificate) {
    putCauseRow(
        fields,
        String.format(CAUSE_DESCRIPTION, 1),
        1,
        Objects.requireNonNullElse(certificate.getTerminalDodsorsak(), NO_CAUSE),
        CauseRow.TERMINAL);
    for (int i = 0; i < FOLJD_ROWS; i++) {
      putCauseRow(
          fields,
          String.format(CAUSE_DESCRIPTION, 2 + i),
          2 + i,
          causeAt(certificate.getFoljd(), i),
          CauseRow.FOLJD);
    }
    for (int i = 0; i < CONTRIBUTING_ROWS; i++) {
      putCauseRow(
          fields,
          String.format(CONTRIBUTING_DESCRIPTION, 1 + i),
          CONTRIBUTING_FIRST_INDEX + i,
          causeAt(certificate.getBidragandeSjukdomar(), i),
          CauseRow.CONTRIBUTING);
    }
  }

  private static Dodsorsak causeAt(List<Dodsorsak> causes, int i) {
    return i < causes.size() ? causes.get(i) : NO_CAUSE;
  }

  // As common's setCauseOfDeathFields: the debut date as written, one Ja box per specification.
  private static void putCauseRow(
      Map<String, PdfField> fields,
      String descriptionId,
      int index,
      Dodsorsak cause,
      CauseRow row) {
    final Specifikation specifikation = cause.getSpecifikation();
    fields.put(descriptionId, description(cause.getBeskrivning(), row));
    fields.put(String.format(CAUSE_DEBUT, index), text(date(cause.getDatum())));
    fields.put(
        String.format(CAUSE_AKUT, index), checkbox(specifikation == Specifikation.PLOTSLIG, JA));
    fields.put(
        String.format(CAUSE_KRONISK, index), checkbox(specifikation == Specifikation.KRONISK, JA));
    fields.put(
        String.format(CAUSE_UPPGIFT_SAKNAS, index),
        checkbox(specifikation == Specifikation.UPPGIFT_SAKNAS, JA));
  }

  private static void putOperation(Map<String, PdfField> fields, DoiUtlatandeV1 certificate) {
    final OmOperation operation = certificate.getOperation();
    fields.put(OPERERAD_NEJ, checkbox(operation == OmOperation.NEJ, ON));
    fields.put(OPERATION_UPPGIFT_SAKNAS, checkbox(operation == OmOperation.UPPGIFT_SAKNAS, ON));
    fields.put(OPERERAD_JA, checkbox(operation == OmOperation.JA, ON));
    fields.put(OPERATIONSDATUM, text(date(certificate.getOperationDatum())));
    fields.put(OPERATION_ANLEDNING, text(certificate.getOperationAnledning()));
  }

  private static void putInjuryOrPoisoning(
      Map<String, PdfField> fields, DoiUtlatandeV1 certificate) {
    final ForgiftningOrsak orsak = certificate.getForgiftningOrsak();
    fields.put(OLYCKSFALL, checkbox(orsak == ForgiftningOrsak.OLYCKSFALL, JA));
    fields.put(AVSIKTLIGT_VALLAD, checkbox(orsak == ForgiftningOrsak.AVSIKTLIGT_VALLAD, JA));
    fields.put(SJALVMORD, checkbox(orsak == ForgiftningOrsak.SJALVMORD, JA));
    fields.put(OKLART, checkbox(orsak == ForgiftningOrsak.OKLART, JA));
    fields.put(FORGIFTNING_DATUM, text(date(certificate.getForgiftningDatum())));
    fields.put(FORGIFTNING_UPPKOMMELSE, text(certificate.getForgiftningUppkommelse()));
  }

  // One box per grund of the list. The model never holds a null list: an unanswered one is empty.
  // Two enum names differ from their boxes' labels, as in common: UNDERSOKNING_EFTER_DODEN ticks
  // Yttre efter döden, and RATTSMEDICINSK_BESIKTNING ticks Rättsmedicinsk likbesiktning.
  private static void putGrounds(Map<String, PdfField> fields, List<Dodsorsaksgrund> grunder) {
    fields.put(
        UNDERSOKNING_FORE_DODEN,
        checkbox(grunder.contains(Dodsorsaksgrund.UNDERSOKNING_FORE_DODEN), JA));
    fields.put(
        RATTSMEDICINSK_OBDUKTION,
        checkbox(grunder.contains(Dodsorsaksgrund.RATTSMEDICINSK_OBDUKTION), JA));
    fields.put(
        YTTRE_EFTER_DODEN,
        checkbox(grunder.contains(Dodsorsaksgrund.UNDERSOKNING_EFTER_DODEN), JA));
    fields.put(
        RATTSMEDICINSK_LIKBESIKTNING,
        checkbox(grunder.contains(Dodsorsaksgrund.RATTSMEDICINSK_BESIKTNING), JA));
    fields.put(
        KLINISK_OBDUKTION, checkbox(grunder.contains(Dodsorsaksgrund.KLINISK_OBDUKTION), JA));
  }

  // As common's fillSignature: the signer only with a signing date, the care unit always.
  private static void putSignature(Map<String, PdfField> fields, GrundData grundData) {
    final HoSPersonal signer = grundData.getSkapadAv();
    final Vardenhet unit = signer.getVardenhet();
    final LocalDateTime signed = grundData.getSigneringsdatum();
    fields.put(ORT_OCH_DATUM, text(signed == null ? "" : signed.format(SIGNING_DATE_FORMAT)));
    fields.put(LAKARENS_NAMN, text(signed == null ? "" : signer.getFullstandigtNamn()));
    fields.put(
        BEFATTNING,
        text(signed == null ? "" : String.join(LIST_SEPARATOR, signer.getBefattningarAsCode())));
    fields.put(
        TJANSTESTALLE,
        text(
            nullSafe(unit.getEnhetsnamn())
                + LIST_SEPARATOR
                + nullSafe(unit.getVardgivare().getVardgivarnamn())));
    fields.put(UTDELNINGSADRESS, text(unit.getPostadress()));
    fields.put(POSTNUMMER_ENHET, text(unit.getPostnummer()));
    fields.put(POSTORT_ENHET, text(unit.getPostort()));
    fields.put(TELEFON, text(unit.getTelefonnummer()));
    fields.put(EPOST, text(unit.getEpost()));
  }

  // A text value, null as empty, in Helvetica at the offset that keeps its size.
  private static PdfField text(String value) {
    return PdfField.builder()
        .value(nullSafe(value))
        .offset(OFFSET_TEXT)
        .appearance(APPEARANCE_TEXT)
        .build();
  }

  // A cause's description, null as empty, at the largest of its row's sizes its length allows.
  private static PdfField description(String value, CauseRow row) {
    final String description = nullSafe(value);
    final DescriptionSize size = row.sizeFor(description.length());
    return PdfField.builder()
        .value(description)
        .offset(size.offset())
        .appearance(size.appearance())
        .build();
  }

  // A box ticked with the form's own on-state for it, On or Ja: CPS rejects the other.
  private static PdfField checkbox(boolean ticked, String onState) {
    return field(ticked ? onState : UNCHECKED);
  }

  // The yes box of a yes/no pair: ticked for TRUE alone, as common.
  private static PdfField yes(Boolean answer, String onState) {
    return checkbox(Boolean.TRUE.equals(answer), onState);
  }

  // The no box of a yes/no pair: ticked for FALSE alone, as common.
  private static PdfField no(Boolean answer, String onState) {
    return checkbox(Boolean.FALSE.equals(answer), onState);
  }
}
