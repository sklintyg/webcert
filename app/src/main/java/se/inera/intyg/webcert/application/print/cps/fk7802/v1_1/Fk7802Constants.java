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

import java.util.List;
import se.inera.intyg.webcert.application.print.cps.PrintSupport.DiagnosisRowFields;
import se.inera.intyg.webcert.application.print.cps.PrintSupport.UnderlagRowFields;
import se.inera.intyg.webcert.application.print.cps.SignatureFields;

/** Field IDs, values and labels of the FK7802 form, text version {@code 1.1}. */
final class Fk7802Constants {

  static final String PERSON_NR_PAGE_1 = "form1[0].#subform[0].flt_txtPersonNr[0]";
  static final String PERSON_NR_PAGE_2 = "form1[0].Sida2[0].flt_txtPersonNr[0]";
  static final String PERSON_NR_PAGE_3 = "form1[0].#subform[6].flt_txtPersonNr[1]";
  static final String PERSON_NR_PAGE_4 = "form1[0].#subform[7].flt_txtPersonNr[2]";
  private static final String SECTION_1 = "form1[0].#subform[0].";
  static final String EXAMINATION = SECTION_1 + "ksr_Patient[0]";
  static final String EXAMINATION_DATE = SECTION_1 + "flt_datumPatient[0]";
  static final String RECORDS = SECTION_1 + "ksr_Journaluppgifter[0]";
  static final String RECORDS_DATE = SECTION_1 + "flt_datumJournaluppgifter[0]";
  static final String RELATIVE = SECTION_1 + "ksr_AnhorigAnnansBeskrivning[0]";
  static final String RELATIVE_DATE = SECTION_1 + "flt_datumAnhorig[0]";
  static final String OTHER = SECTION_1 + "ksr_Annat[0]";
  static final String OTHER_DATE = SECTION_1 + "flt_datumAnnat[0]";
  static final String OTHER_DESCRIPTION = SECTION_1 + "flt_txtAnnatAngeVad[0]";
  static final String ACQUAINTED_SINCE = SECTION_1 + "flt_datKantPatienten[0]";
  static final String UNDERLAG_FINNS = SECTION_1 + "radio2_1_Modul1a[0].RadioButtonList_Modul2[0]";
  // Type, date and source of each of the form's three underlag rows. The bifogas radios are not
  // sent: common prints them unticked and the template's default renders blank.
  static final List<UnderlagRowFields> UNDERLAG_ROWS =
      List.of(
          new UnderlagRowFields(
              SECTION_1 + "lbx_listVardeUnderlagUtredning[0]",
              SECTION_1 + "flt_datUnderlag[0]",
              SECTION_1 + "flt_txtVilkenVardgivare[0]"),
          new UnderlagRowFields(
              SECTION_1 + "lbx_listVardeUnderlagUtredning2[0]",
              SECTION_1 + "flt_datUtredning[0]",
              SECTION_1 + "flt_txtVilkenVardgivare2[0]"),
          new UnderlagRowFields(
              SECTION_1 + "lbx_listVardeUnderlagUtredning3[0]",
              SECTION_1 + "flt_datUtredning1[0]",
              SECTION_1 + "flt_txtVilkenVardgivare3[0]"));
  private static final String SIDA_2 = "form1[0].Sida2[0].";
  // Description and the five code boxes of each of the form's three diagnosis rows.
  static final List<DiagnosisRowFields> DIAGNOSIS_ROWS =
      List.of(
          DiagnosisRowFields.of(SIDA_2, "flt_txtDiagnoser[0]", 1),
          DiagnosisRowFields.of(SIDA_2, "flt_txtDiagnoser2[0]", 6),
          DiagnosisRowFields.of(SIDA_2, "flt_txtDiagnoser3[0]", 11));
  static final String DEBUT = SIDA_2 + "flt_txtFunktionsnedsattningDebuterat[0]";
  static final String PAVERKAN = SIDA_2 + "flt_txtFunktionsnedsattningPaverkat[0]";
  static final String OVRIGT = SIDA_2 + "flt_txtOvrigaUpplysningar[0]";
  static final String KONTAKT = SIDA_2 + "ksr_ForsakringskassanKontaktar[0]";
  static final String ANLEDNING = SIDA_2 + "flt_txtkontakt[0]";
  // The last continuation page (D-06): its field and its page index, which CPS clones for
  // overflow. The two must name the same page; change them together.
  static final String CONTINUATION = "form1[0].#subform[7].flt_txtFortsättningsblad_2[0]";
  static final int OVERFLOW_PAGE_INDEX = 3;

  // The questions' texts in common's texterMU_LUAE_FS_v1.1.xml, the overflow labels.
  static final String OTHER_DESCRIPTION_LABEL = "Ange vad annat är:";
  static final String DEBUT_LABEL =
      "Beskriv när och hur patientens funktionsnedsättning debuterat, utvecklats och visar sig för"
          + " närvarande";
  static final String PAVERKAN_LABEL =
      "Beskriv på vilket sätt funktionsnedsättningen påverkar eller har påverkat patientens"
          + " förmåga att klara sin skolgång";
  static final String OVRIGT_LABEL = "Övriga upplysningar";
  static final String ANLEDNING_LABEL = "Ange gärna varför du vill ha kontakt";

  // Section 7, the signature, on page 2.
  static final SignatureFields SIGNATURE =
      new SignatureFields(
          "form1[0].Sida2[0].flt_datumUnderskrift[0]",
          "form1[0].Sida2[0].flt_txtNamnfortydligande[0]",
          "form1[0].Sida2[0].flt_txtBefattning[0]",
          "form1[0].Sida2[0].flt_txtEventuellSpecialistkompetens[0]",
          "form1[0].Sida2[0].flt_txtLakarensHSA-id[0]",
          "form1[0].Sida2[0].flt_txtArbetsplatskod[0]",
          "form1[0].Sida2[0].flt_txtVardenhetensNamnAdressTelefon[0]");

  private Fk7802Constants() {}
}
