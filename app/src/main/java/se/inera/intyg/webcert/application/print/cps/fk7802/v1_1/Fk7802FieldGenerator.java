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
package se.inera.intyg.webcert.application.print.cps.fk7802.v1_1;

import static se.inera.intyg.webcert.application.print.cps.PrintConstants.CHECKED;
import static se.inera.intyg.webcert.application.print.cps.PrintConstants.UNCHECKED;
import static se.inera.intyg.webcert.application.print.cps.PrintSupport.checkbox;
import static se.inera.intyg.webcert.application.print.cps.PrintSupport.date;
import static se.inera.intyg.webcert.application.print.cps.PrintSupport.field;
import static se.inera.intyg.webcert.application.print.cps.PrintSupport.freeText;
import static se.inera.intyg.webcert.application.print.cps.PrintSupport.nullSafe;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.ACQUAINTED_SINCE;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.ANLEDNING;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.ANLEDNING_LABEL;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.CONTINUATION;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.DEBUT;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.DEBUT_LABEL;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.DIAGNOSIS_ROWS;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.EXAMINATION;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.EXAMINATION_DATE;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.KONTAKT;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.OTHER;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.OTHER_DATE;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.OTHER_DESCRIPTION;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.OTHER_DESCRIPTION_LABEL;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.OVRIGT;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.OVRIGT_LABEL;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.PAVERKAN;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.PAVERKAN_LABEL;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.PERSON_NR_PAGE_1;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.PERSON_NR_PAGE_2;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.PERSON_NR_PAGE_3;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.PERSON_NR_PAGE_4;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.RECORDS;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.RECORDS_DATE;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.RELATIVE;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.RELATIVE_DATE;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.SIGNATURE;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.UNDERLAG_FINNS;
import static se.inera.intyg.webcert.application.print.cps.fk7802.v1_1.Fk7802Constants.UNDERLAG_ROWS;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;
import se.inera.intyg.common.luae_fs.v1.model.internal.LuaefsUtlatandeV1;
import se.inera.intyg.common.support.model.UtkastStatus;
import se.inera.intyg.common.support.model.common.internal.GrundData;
import se.inera.intyg.common.support.model.common.internal.Patient;
import se.inera.intyg.webcert.application.print.cps.PrintSupport;
import se.inera.intyg.webcert.application.print.cps.port.PdfField;

/**
 * Generates the CPS field map of the FK7802 form, text version {@code 1.1}, from a {@code luae_fs}
 * model: the patient's personnummer, the basis section (1), the underlag section (2), the diagnosis
 * section (3), the free-text sections (4-6) and the signature section (7). Every free-text field
 * overflows to the continuation page under its question's text.
 */
@Component
class Fk7802FieldGenerator {

  /** The form's fields, keyed by field ID in the form's order. */
  Map<String, PdfField> generate(LuaefsUtlatandeV1 certificate, UtkastStatus utkastStatus) {
    final GrundData grundData = certificate.getGrundData();
    final Map<String, PdfField> fields = new LinkedHashMap<>();
    putPersonnummer(fields, grundData.getPatient());
    putBasis(fields, certificate);
    PrintSupport.putUnderlag(
        fields,
        UNDERLAG_FINNS,
        UNDERLAG_ROWS,
        certificate.getUnderlagFinns(),
        certificate.getUnderlag());
    PrintSupport.putDiagnoses(fields, DIAGNOSIS_ROWS, certificate.getDiagnoser());
    putFreeTextSections(fields, certificate);
    PrintSupport.putSignature(fields, SIGNATURE, grundData, utkastStatus);
    return fields;
  }

  private static void putPersonnummer(Map<String, PdfField> fields, Patient patient) {
    final String personnummer = patient.getPersonId().getPersonnummer();
    fields.put(PERSON_NR_PAGE_1, field(personnummer));
    fields.put(PERSON_NR_PAGE_2, field(personnummer));
    fields.put(PERSON_NR_PAGE_3, field(personnummer));
    fields.put(PERSON_NR_PAGE_4, field(personnummer));
  }

  // Section 1: the basis for the certificate.
  private static void putBasis(Map<String, PdfField> fields, LuaefsUtlatandeV1 certificate) {
    fields.put(EXAMINATION, checkbox(certificate.getUndersokningAvPatienten()));
    fields.put(EXAMINATION_DATE, field(date(certificate.getUndersokningAvPatienten())));
    fields.put(RECORDS, checkbox(certificate.getJournaluppgifter()));
    fields.put(RECORDS_DATE, field(date(certificate.getJournaluppgifter())));
    fields.put(RELATIVE, checkbox(certificate.getAnhorigsBeskrivningAvPatienten()));
    fields.put(RELATIVE_DATE, field(date(certificate.getAnhorigsBeskrivningAvPatienten())));
    fields.put(OTHER, checkbox(certificate.getAnnatGrundForMU()));
    fields.put(OTHER_DATE, field(date(certificate.getAnnatGrundForMU())));
    fields.put(
        OTHER_DESCRIPTION,
        freeText(
            nullSafe(certificate.getAnnatGrundForMUBeskrivning()),
            CONTINUATION,
            OTHER_DESCRIPTION_LABEL));
    fields.put(ACQUAINTED_SINCE, field(date(certificate.getKannedomOmPatient())));
  }

  // Sections 4-6: the free-text sections and the contact request.
  private static void putFreeTextSections(
      Map<String, PdfField> fields, LuaefsUtlatandeV1 certificate) {
    fields.put(
        DEBUT,
        freeText(nullSafe(certificate.getFunktionsnedsattningDebut()), CONTINUATION, DEBUT_LABEL));
    fields.put(
        PAVERKAN,
        freeText(
            nullSafe(certificate.getFunktionsnedsattningPaverkan()), CONTINUATION, PAVERKAN_LABEL));
    fields.put(
        OVRIGT,
        freeText(
            PrintSupport.luaeOvrigt(
                certificate.getOvrigt(), certificate.getMotiveringTillInteBaseratPaUndersokning()),
            CONTINUATION,
            OVRIGT_LABEL));
    // common's safeBoolean: only TRUE checks the box.
    fields.put(
        KONTAKT, field(Boolean.TRUE.equals(certificate.getKontaktMedFk()) ? CHECKED : UNCHECKED));
    fields.put(
        ANLEDNING,
        freeText(nullSafe(certificate.getAnledningTillKontakt()), CONTINUATION, ANLEDNING_LABEL));
  }
}
