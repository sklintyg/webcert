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
package se.inera.intyg.webcert.application.print.cps.fk7800.v1_3;

import static se.inera.intyg.webcert.application.print.cps.PrintConstants.CHECKED;
import static se.inera.intyg.webcert.application.print.cps.PrintConstants.UNCHECKED;
import static se.inera.intyg.webcert.application.print.cps.PrintSupport.checkbox;
import static se.inera.intyg.webcert.application.print.cps.PrintSupport.date;
import static se.inera.intyg.webcert.application.print.cps.PrintSupport.field;
import static se.inera.intyg.webcert.application.print.cps.PrintSupport.freeText;
import static se.inera.intyg.webcert.application.print.cps.PrintSupport.nullSafe;
import static se.inera.intyg.webcert.application.print.cps.PrintSupport.yesNo;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.ABILITIES;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.ABILITIES_LABEL;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.ACQUAINTED_SINCE;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.ACTIVITY_LIMITATION;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.ACTIVITY_LIMITATION_LABEL;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.BALANCE;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.BALANCE_LABEL;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.COMMUNICATION;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.COMMUNICATION_LABEL;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.COMPLETED_TREATMENT;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.COMPLETED_TREATMENT_LABEL;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.CONCENTRATION;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.CONCENTRATION_LABEL;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.CONTACT;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.CONTACT_REASON;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.CONTACT_REASON_LABEL;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.CONTINUATION;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.DIAGNOSIS_BASIS;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.DIAGNOSIS_BASIS_LABEL;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.DIAGNOSIS_ROWS;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.EXAMINATION;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.EXAMINATION_DATE;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.INTELLECTUAL_FUNCTION;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.INTELLECTUAL_FUNCTION_LABEL;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.MEDICAL_HISTORY;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.MEDICAL_HISTORY_LABEL;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.MOTIVERING_PREFIX;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.NEW_ASSESSMENT;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.NEW_ASSESSMENT_DIAGNOSES;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.NEW_ASSESSMENT_DIAGNOSES_LABEL;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.ONGOING_TREATMENT;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.ONGOING_TREATMENT_LABEL;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.OTHER;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.OTHER_DATE;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.OTHER_DESCRIPTION;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.OTHER_DESCRIPTION_LABEL;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.OTHER_INFORMATION;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.OTHER_INFORMATION_LABEL;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.OTHER_MENTAL_FUNCTION;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.OTHER_MENTAL_FUNCTION_LABEL;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.OTHER_PHYSICAL_FUNCTION;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.OTHER_PHYSICAL_FUNCTION_LABEL;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.PERSON_NR_PAGE_1;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.PERSON_NR_PAGE_2;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.PERSON_NR_PAGE_3;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.PERSON_NR_PAGE_4;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.PERSON_NR_PAGE_5;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.PERSON_NR_PAGE_6;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.PLANNED_TREATMENT;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.PLANNED_TREATMENT_LABEL;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.RECORDS;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.RECORDS_DATE;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.RELATIVE;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.RELATIVE_DATE;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.SENSES;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.SENSES_LABEL;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.SIGNATURE;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.SUBSTANCE_USE;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.SUBSTANCE_USE_LABEL;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.UNDERLAG_FINNS;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.UNDERLAG_ROWS;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.WORK_PROSPECTS;
import static se.inera.intyg.webcert.application.print.cps.fk7800.v1_3.Fk7800Constants.WORK_PROSPECTS_LABEL;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;
import se.inera.intyg.common.luse.v1.model.internal.LuseUtlatandeV1;
import se.inera.intyg.common.support.model.UtkastStatus;
import se.inera.intyg.common.support.model.common.internal.GrundData;
import se.inera.intyg.webcert.application.print.cps.PrintSupport;
import se.inera.intyg.webcert.application.print.cps.port.PdfField;

/**
 * Generates the CPS field map of the FK7800 form, text version {@code 1.3}, from a {@code luse}
 * model: the patient's personnummer on each of the form's six pages, then sections 1 to 11 in the
 * form's order, from the basis and the underlag on page 1 to the signature on page 4. A draft fills
 * every section; only the signer is blanked, as common does. Every free-text field overflows to the
 * continuation page under its question's text, as written, line breaks included. Tilläggsfrågor are
 * not printed.
 */
@Component
class Fk7800FieldGenerator {

  /** The form's fields, keyed by field ID in the form's order. */
  Map<String, PdfField> generate(LuseUtlatandeV1 certificate, UtkastStatus utkastStatus) {
    final GrundData grundData = certificate.getGrundData();
    final String personnummer = grundData.getPatient().getPersonId().getPersonnummer();
    final Map<String, PdfField> fields = new LinkedHashMap<>();
    putPersonnummer(fields, personnummer);
    putBasis(fields, certificate);
    PrintSupport.putUnderlag(
        fields,
        UNDERLAG_FINNS,
        UNDERLAG_ROWS,
        certificate.getUnderlagFinns(),
        certificate.getUnderlag());
    putDiagnosisSection(fields, certificate);
    putFreeTextSections(fields, certificate);
    PrintSupport.putSignature(fields, SIGNATURE, grundData, utkastStatus);
    return fields;
  }

  private static void putPersonnummer(Map<String, PdfField> fields, String personnummer) {
    fields.put(PERSON_NR_PAGE_1, field(personnummer));
    fields.put(PERSON_NR_PAGE_2, field(personnummer));
    fields.put(PERSON_NR_PAGE_3, field(personnummer));
    fields.put(PERSON_NR_PAGE_4, field(personnummer));
    fields.put(PERSON_NR_PAGE_5, field(personnummer));
    fields.put(PERSON_NR_PAGE_6, field(personnummer));
  }

  // Section 1: the basis for the certificate. A draft fills it too, as common does.
  private static void putBasis(Map<String, PdfField> fields, LuseUtlatandeV1 certificate) {
    fields.put(EXAMINATION, checkbox(certificate.getUndersokningAvPatienten()));
    fields.put(EXAMINATION_DATE, field(date(certificate.getUndersokningAvPatienten())));
    fields.put(RECORDS, checkbox(certificate.getJournaluppgifter()));
    fields.put(RECORDS_DATE, field(date(certificate.getJournaluppgifter())));
    fields.put(RELATIVE, checkbox(certificate.getAnhorigsBeskrivningAvPatienten()));
    fields.put(RELATIVE_DATE, field(date(certificate.getAnhorigsBeskrivningAvPatienten())));
    fields.put(OTHER, checkbox(certificate.getAnnatGrundForMU()));
    fields.put(OTHER_DATE, field(date(certificate.getAnnatGrundForMU())));
    putFreeText(
        fields,
        OTHER_DESCRIPTION,
        certificate.getAnnatGrundForMUBeskrivning(),
        OTHER_DESCRIPTION_LABEL);
    fields.put(ACQUAINTED_SINCE, field(date(certificate.getKannedomOmPatient())));
  }

  // Section 3: the diagnoses, the basis for them and whether one is to be revised. The diagnoses
  // to revise are printed whatever the answer, as common does.
  private static void putDiagnosisSection(
      Map<String, PdfField> fields, LuseUtlatandeV1 certificate) {
    PrintSupport.putDiagnoses(fields, DIAGNOSIS_ROWS, certificate.getDiagnoser());
    putFreeText(fields, DIAGNOSIS_BASIS, certificate.getDiagnosgrund(), DIAGNOSIS_BASIS_LABEL);
    fields.put(NEW_ASSESSMENT, field(yesNo(certificate.getNyBedomningDiagnosgrund())));
    putFreeText(
        fields,
        NEW_ASSESSMENT_DIAGNOSES,
        certificate.getDiagnosForNyBedomning(),
        NEW_ASSESSMENT_DIAGNOSES_LABEL);
  }

  // Sections 4-10: the free texts, övrigt and the contact request, each under common's label.
  private static void putFreeTextSections(
      Map<String, PdfField> fields, LuseUtlatandeV1 certificate) {
    putFreeText(fields, MEDICAL_HISTORY, certificate.getSjukdomsforlopp(), MEDICAL_HISTORY_LABEL);
    putFreeText(
        fields,
        INTELLECTUAL_FUNCTION,
        certificate.getFunktionsnedsattningIntellektuell(),
        INTELLECTUAL_FUNCTION_LABEL);
    putFreeText(
        fields,
        COMMUNICATION,
        certificate.getFunktionsnedsattningKommunikation(),
        COMMUNICATION_LABEL);
    putFreeText(
        fields,
        CONCENTRATION,
        certificate.getFunktionsnedsattningKoncentration(),
        CONCENTRATION_LABEL);
    putFreeText(
        fields,
        OTHER_MENTAL_FUNCTION,
        certificate.getFunktionsnedsattningPsykisk(),
        OTHER_MENTAL_FUNCTION_LABEL);
    putFreeText(fields, SENSES, certificate.getFunktionsnedsattningSynHorselTal(), SENSES_LABEL);
    putFreeText(
        fields, BALANCE, certificate.getFunktionsnedsattningBalansKoordination(), BALANCE_LABEL);
    putFreeText(
        fields,
        OTHER_PHYSICAL_FUNCTION,
        certificate.getFunktionsnedsattningAnnan(),
        OTHER_PHYSICAL_FUNCTION_LABEL);
    putFreeText(
        fields,
        ACTIVITY_LIMITATION,
        certificate.getAktivitetsbegransning(),
        ACTIVITY_LIMITATION_LABEL);
    putFreeText(
        fields,
        COMPLETED_TREATMENT,
        certificate.getAvslutadBehandling(),
        COMPLETED_TREATMENT_LABEL);
    putFreeText(
        fields, ONGOING_TREATMENT, certificate.getPagaendeBehandling(), ONGOING_TREATMENT_LABEL);
    putFreeText(
        fields, PLANNED_TREATMENT, certificate.getPlaneradBehandling(), PLANNED_TREATMENT_LABEL);
    putFreeText(fields, SUBSTANCE_USE, certificate.getSubstansintag(), SUBSTANCE_USE_LABEL);
    putFreeText(
        fields,
        WORK_PROSPECTS,
        certificate.getMedicinskaForutsattningarForArbete(),
        WORK_PROSPECTS_LABEL);
    putFreeText(fields, ABILITIES, certificate.getFormagaTrotsBegransning(), ABILITIES_LABEL);
    putFreeText(fields, OTHER_INFORMATION, ovrigt(certificate), OTHER_INFORMATION_LABEL);
    // common's safeBoolean: only TRUE checks the box.
    fields.put(
        CONTACT, field(Boolean.TRUE.equals(certificate.getKontaktMedFk()) ? CHECKED : UNCHECKED));
    putFreeText(
        fields, CONTACT_REASON, certificate.getAnledningTillKontakt(), CONTACT_REASON_LABEL);
  }

  // A free text, null as empty, that overflows to page 6 under its label.
  private static void putFreeText(
      Map<String, PdfField> fields, String id, String value, String label) {
    fields.put(id, freeText(nullSafe(value), CONTINUATION, label));
  }

  // common's LusePdfDefinitionBuilder: the motivering after its prefix and one line break, then
  // övrigt, each if non-empty.
  private static String ovrigt(LuseUtlatandeV1 certificate) {
    final StringBuilder text = new StringBuilder();
    final String motivering = nullSafe(certificate.getMotiveringTillInteBaseratPaUndersokning());
    if (!motivering.isEmpty()) {
      text.append(MOTIVERING_PREFIX).append(motivering).append('\n');
    }
    final String ovrigt = nullSafe(certificate.getOvrigt());
    if (!ovrigt.isEmpty()) {
      text.append(ovrigt);
    }
    return text.toString();
  }
}
