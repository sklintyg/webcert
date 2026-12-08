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
package se.inera.intyg.webcert.application.print.cps.db.v1_0;

import static se.inera.intyg.webcert.application.print.cps.PrintConstants.LIST_SEPARATOR;
import static se.inera.intyg.webcert.application.print.cps.PrintConstants.SIGNING_DATE_FORMAT;
import static se.inera.intyg.webcert.application.print.cps.PrintSupport.date;
import static se.inera.intyg.webcert.application.print.cps.PrintSupport.field;
import static se.inera.intyg.webcert.application.print.cps.PrintSupport.nullSafe;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.ANNAN_OKAND;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.ANTRAFFAD_DOD;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.APPEARANCE_TEXT;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.AVLIDIT;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.BEFATTNING;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.BOSTADSADRESS;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.CHECKED;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.DODSDATUM;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.DODSDATUM_EJ_SAKERT;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.DODSDATUM_SAKERT;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.EFTERNAMN;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.EPOST;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.ERSATTER_TIDIGARE;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.FORNAMN;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.IDENTITETEN_STYRKT_GENOM;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.JA_IMPLANTAT;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.JA_IMPLANTAT_AVLAGSNAT;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.KOMMUN;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.LAKARENS_NAMN;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.NEJ_IMPLANTAT;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.NEJ_IMPLANTAT_AVLAGSNAT;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.OFFSET_TEXT;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.ORDINART_BOENDE;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.ORT_OCH_DATUM;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.PERSON_NR;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.POLISANMALAN_JA;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.POLISANMALAN_NEJ;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.POSTNUMMER;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.POSTNUMMER_ENHET;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.POSTORT;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.POSTORT_ENHET;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.SARSKILT_BOENDE;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.SJUKHUS;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.TELEFON;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.TJANSTESTALLE;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.UNCHECKED;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.UTDELNINGSADRESS;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.YTTRE_DATUM;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.YTTRE_JA;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.YTTRE_NEJ;
import static se.inera.intyg.webcert.application.print.cps.db.v1_0.DbConstants.YTTRE_SKA_GORAS;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;
import se.inera.intyg.common.db.model.internal.Undersokning;
import se.inera.intyg.common.db.v1.model.internal.DbUtlatandeV1;
import se.inera.intyg.common.sos_parent.model.internal.DodsplatsBoende;
import se.inera.intyg.common.support.common.enumerations.RelationKod;
import se.inera.intyg.common.support.model.common.internal.GrundData;
import se.inera.intyg.common.support.model.common.internal.HoSPersonal;
import se.inera.intyg.common.support.model.common.internal.Patient;
import se.inera.intyg.common.support.model.common.internal.Relation;
import se.inera.intyg.common.support.model.common.internal.Vardenhet;
import se.inera.intyg.webcert.application.print.cps.port.PdfField;

/**
 * Generates the CPS field map of Socialstyrelsen's dödsbevis form from a {@code db} 1.0 model: the
 * fields {@code common}'s {@code DbPdfGenerator} fills, with its values, in the form's order. Every
 * field is sent on every print: an unanswered text field as an empty string, an unticked checkbox
 * as {@code Off}. Each text field carries the offset that puts its baseline at {@code common}'s; a
 * value too wide for its box is cut by CPS.
 */
@Component
class DbFieldGenerator {

  /** The form's fields, keyed by field ID in the form's order. */
  Map<String, PdfField> generate(DbUtlatandeV1 certificate) {
    final GrundData grundData = certificate.getGrundData();
    final Map<String, PdfField> fields = new LinkedHashMap<>();
    fields.put(ERSATTER_TIDIGARE, checkbox(replacesEarlier(grundData.getRelation())));
    putDeceased(fields, grundData.getPatient(), certificate.getIdentitetStyrkt());
    putDateOfDeath(fields, certificate);
    putPlaceOfDeath(fields, certificate);
    // common ticks it for TRUE alone; the form's Dödfött is not an answer in Webcert.
    fields.put(AVLIDIT, checkbox(Boolean.TRUE.equals(certificate.getBarn())));
    putExplosiveImplant(fields, certificate);
    putExternalExamination(fields, certificate);
    fields.put(POLISANMALAN_JA, yes(certificate.getPolisanmalan()));
    fields.put(POLISANMALAN_NEJ, no(certificate.getPolisanmalan()));
    putSignature(fields, grundData);
    return fields;
  }

  // As common's AbstractSoSPdfGenerator.ersatterTidigareIntyg.
  private static boolean replacesEarlier(Relation relation) {
    return relation != null && relation.getRelationKod() == RelationKod.ERSATT;
  }

  private static void putDeceased(
      Map<String, PdfField> fields, Patient patient, String identitetStyrkt) {
    fields.put(PERSON_NR, text(patient.getPersonId().getPersonnummer()));
    fields.put(EFTERNAMN, text(patient.getEfternamn()));
    fields.put(FORNAMN, text(patient.getFornamn()));
    fields.put(BOSTADSADRESS, text(patient.getPostadress()));
    fields.put(POSTNUMMER, text(patient.getPostnummer()));
    fields.put(POSTORT, text(patient.getPostort()));
    fields.put(IDENTITETEN_STYRKT_GENOM, text(identitetStyrkt));
  }

  // The date the body was found is printed whether or not the date of death is certain, as common.
  private static void putDateOfDeath(Map<String, PdfField> fields, DbUtlatandeV1 certificate) {
    fields.put(DODSDATUM, text(date(certificate.getDodsdatum())));
    fields.put(DODSDATUM_SAKERT, yes(certificate.getDodsdatumSakert()));
    fields.put(DODSDATUM_EJ_SAKERT, no(certificate.getDodsdatumSakert()));
    fields.put(ANTRAFFAD_DOD, text(date(certificate.getAntraffatDodDatum())));
  }

  private static void putPlaceOfDeath(Map<String, PdfField> fields, DbUtlatandeV1 certificate) {
    final DodsplatsBoende boende = certificate.getDodsplatsBoende();
    fields.put(KOMMUN, text(certificate.getDodsplatsKommun()));
    fields.put(SJUKHUS, checkbox(boende == DodsplatsBoende.SJUKHUS));
    fields.put(ORDINART_BOENDE, checkbox(boende == DodsplatsBoende.ORDINART_BOENDE));
    fields.put(SARSKILT_BOENDE, checkbox(boende == DodsplatsBoende.SARSKILT_BOENDE));
    fields.put(ANNAN_OKAND, checkbox(boende == DodsplatsBoende.ANNAN));
  }

  private static void putExplosiveImplant(Map<String, PdfField> fields, DbUtlatandeV1 certificate) {
    fields.put(JA_IMPLANTAT, yes(certificate.getExplosivImplantat()));
    fields.put(NEJ_IMPLANTAT, no(certificate.getExplosivImplantat()));
    fields.put(JA_IMPLANTAT_AVLAGSNAT, yes(certificate.getExplosivAvlagsnat()));
    fields.put(NEJ_IMPLANTAT_AVLAGSNAT, no(certificate.getExplosivAvlagsnat()));
  }

  private static void putExternalExamination(
      Map<String, PdfField> fields, DbUtlatandeV1 certificate) {
    final Undersokning yttre = certificate.getUndersokningYttre();
    fields.put(YTTRE_JA, checkbox(yttre == Undersokning.JA));
    fields.put(YTTRE_NEJ, checkbox(yttre == Undersokning.UNDERSOKNING_GJORT_KORT_FORE_DODEN));
    fields.put(YTTRE_DATUM, text(date(certificate.getUndersokningDatum())));
    fields.put(YTTRE_SKA_GORAS, checkbox(yttre == Undersokning.UNDERSOKNING_SKA_GORAS));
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

  private static PdfField checkbox(boolean ticked) {
    return field(ticked ? CHECKED : UNCHECKED);
  }

  // The Ja box of a Ja/Nej pair: ticked for TRUE alone, as common.
  private static PdfField yes(Boolean answer) {
    return checkbox(Boolean.TRUE.equals(answer));
  }

  // The Nej box of a Ja/Nej pair: ticked for FALSE alone, as common.
  private static PdfField no(Boolean answer) {
    return checkbox(Boolean.FALSE.equals(answer));
  }
}
