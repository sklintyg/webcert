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

import java.util.List;
import se.inera.intyg.webcert.application.print.cps.PrintSupport.DiagnosisRowFields;
import se.inera.intyg.webcert.application.print.cps.PrintSupport.UnderlagRowFields;
import se.inera.intyg.webcert.application.print.cps.SignatureFields;

/** Field IDs and labels of the FK7800 form, text version {@code 1.3}. */
final class Fk7800Constants {

  // The patient's personnummer, one field per page; pages 2-6's are read-only on the form.
  static final String PERSON_NR_PAGE_1 = "form1[0].#subform[0].flt_txtPersonNr[0]";
  static final String PERSON_NR_PAGE_2 = "form1[0].Sida2[0].flt_txtPersonNr[0]";
  static final String PERSON_NR_PAGE_3 = "form1[0].Sida3[0].flt_txtPersonNr[0]";
  static final String PERSON_NR_PAGE_4 = "form1[0].Sida4[0].flt_txtPersonNr[0]";
  static final String PERSON_NR_PAGE_5 = "form1[0].Sida5[0].flt_txtPersonNr[0]";
  static final String PERSON_NR_PAGE_6 = "form1[0].Sida6[0].flt_txtPersonNr[0]";

  // Section 1, the basis for the certificate, on page 1.
  private static final String SECTION_1 = "form1[0].#subform[0].";
  static final String EXAMINATION = SECTION_1 + "ksr_UndersokningPatienten[0]";
  static final String EXAMINATION_DATE = SECTION_1 + "flt_datumUndersokningPatient[0]";
  static final String RECORDS = SECTION_1 + "ksr_Journaluppgifter[0]";
  static final String RECORDS_DATE = SECTION_1 + "flt_datumJournaluppgifter[0]";
  static final String RELATIVE = SECTION_1 + "ksr_Anhorig[0]";
  static final String RELATIVE_DATE = SECTION_1 + "flt_datumAnhorig[0]";
  static final String OTHER = SECTION_1 + "ksr_Annat[0]";
  static final String OTHER_DATE = SECTION_1 + "flt_datumAnnat[0]";
  static final String OTHER_DESCRIPTION = SECTION_1 + "flt_txtAnnatAngeVad[0]";
  static final String ACQUAINTED_SINCE = SECTION_1 + "flt_datumKantPatienten[0]";

  // Section 2, the underlag, on page 1. The form spells the radio group Moudl.
  static final String UNDERLAG_FINNS =
      SECTION_1 + "radio2_1_Modul1a[0].RadioButtonList_Moudl2_1[0]";
  // Type, date and source of each of the form's three underlag rows; the form names the third
  // row's date flt_datumUnderlagUtredning2[1]. The bifogas radios are not sent: common prints them
  // unticked and the template's default renders blank.
  static final List<UnderlagRowFields> UNDERLAG_ROWS =
      List.of(
          new UnderlagRowFields(
              SECTION_1 + "lbx_listVardeUtredningUnderlag[0]",
              SECTION_1 + "flt_datumUnderlagUtredning[0]",
              SECTION_1 + "flt_txtVilkenVardgivare[0]"),
          new UnderlagRowFields(
              SECTION_1 + "lbx_listVardeUnderlagUtredning2[0]",
              SECTION_1 + "flt_datumUnderlagUtredning2[0]",
              SECTION_1 + "flt_txtVilkenVardgivare2[0]"),
          new UnderlagRowFields(
              SECTION_1 + "lbx_listVardeUnderlagUtredning3[0]",
              SECTION_1 + "flt_datumUnderlagUtredning2[1]",
              SECTION_1 + "flt_txtVilkenVardgivare3[0]"));

  // Section 3, the diagnoses, on page 2.
  private static final String SIDA_2 = "form1[0].Sida2[0].";
  // Description and the five code boxes of each of the form's three diagnosis rows.
  static final List<DiagnosisRowFields> DIAGNOSIS_ROWS =
      List.of(
          DiagnosisRowFields.of(SIDA_2, "flt_txtDiagnosArbetsformaga[0]", 1),
          DiagnosisRowFields.of(SIDA_2, "flt_txtDiagnosArbetsformaga2[0]", 6),
          DiagnosisRowFields.of(SIDA_2, "flt_txtDiagnosArbetsformaga3[0]", 11));
  static final String DIAGNOSIS_BASIS = SIDA_2 + "flt_txtDiagnoserStalla[0]";
  static final String NEW_ASSESSMENT = SIDA_2 + "radio2_1_modul3[0].RadioButtonList_Modul3[0]";
  static final String NEW_ASSESSMENT_DIAGNOSES = SIDA_2 + "flt_txtDiagnoserAvser[0]";

  // Section 4, the medical history, and the first half of section 5, the functional impairments,
  // on page 2.
  static final String MEDICAL_HISTORY = SIDA_2 + "flt_txtSjukdomsforlopp[0]";
  static final String INTELLECTUAL_FUNCTION = SIDA_2 + "flt_txtIntellektuellFunktion[0]";
  static final String COMMUNICATION = SIDA_2 + "flt_txtKommunikation[0]";
  static final String CONCENTRATION = SIDA_2 + "flt_txtUppmärksamhet[0]";
  static final String OTHER_MENTAL_FUNCTION = SIDA_2 + "flt_txtPsykiskFunktion[0]";

  // The rest of section 5, section 6, the activity limitations, and section 7, the treatments,
  // on page 3.
  private static final String SIDA_3 = "form1[0].Sida3[0].";
  static final String SENSES = SIDA_3 + "flt_txtSynHorselTal[0]";
  static final String BALANCE = SIDA_3 + "flt_txtBalans[0]";
  static final String OTHER_PHYSICAL_FUNCTION = SIDA_3 + "flt_txtKroppsligFunktion[0]";
  static final String ACTIVITY_LIMITATION = SIDA_3 + "flt_txtKonkretExempel[0]";
  static final String COMPLETED_TREATMENT = SIDA_3 + "flt_txtMedicinskBehandling[0]";
  static final String ONGOING_TREATMENT = SIDA_3 + "flt_txtPagandeMedicinskBehandling[0]";
  static final String PLANNED_TREATMENT = SIDA_3 + "flt_txtPlaneradMedicinskBehandling[0]";
  static final String SUBSTANCE_USE = SIDA_3 + "flt_txtSubstansintag[0]";

  // Section 8, the work prospects, section 9, övrigt, and section 10, the contact request, on
  // page 4.
  private static final String SIDA_4 = "form1[0].Sida4[0].";
  static final String WORK_PROSPECTS = SIDA_4 + "flt_txtPatientensMedicinska[0]";
  static final String ABILITIES = SIDA_4 + "flt_txtPatientenKan[0]";
  static final String OTHER_INFORMATION = SIDA_4 + "flt_txtOvrigaUpplysningar[0]";
  static final String CONTACT = SIDA_4 + "ksr_ForsakringskassanKontakta[0]";
  static final String CONTACT_REASON = SIDA_4 + "flt_txtKontakt[0]";

  // The last continuation page, page 6: its field and its page index, which CPS clones for
  // overflow. The two must name the same page; change them together.
  static final String CONTINUATION = "form1[0].Sida6[0].flt_txtFortsättningsblad[0]";
  static final int OVERFLOW_PAGE_INDEX = 5;

  // The questions' texts in common's texterMU_LUSE_v1.3.xml, the overflow labels.
  static final String OTHER_DESCRIPTION_LABEL = "Ange vad annat är:";
  static final String DIAGNOSIS_BASIS_LABEL = "När och var ställdes diagnosen/diagnoserna?";
  static final String NEW_ASSESSMENT_DIAGNOSES_LABEL =
      "Beskriv vilken eller vilka diagnoser som avses";
  static final String MEDICAL_HISTORY_LABEL =
      "Bakgrund - beskriv kortfattat förloppet för aktuella sjukdomar";
  // Section 5's fields under their FRG_n texts alone, as common labels them.
  static final String INTELLECTUAL_FUNCTION_LABEL = "Intellektuell funktion";
  static final String COMMUNICATION_LABEL = "Övergripande psykosociala funktioner";
  static final String CONCENTRATION_LABEL = "Uppmärksamhet, koncentration och exekutiv funktion";
  static final String OTHER_MENTAL_FUNCTION_LABEL = "Annan psykisk funktion";
  static final String SENSES_LABEL = "Sinnesfunktioner och smärta";
  static final String BALANCE_LABEL = "Balans, koordination och motorik";
  static final String OTHER_PHYSICAL_FUNCTION_LABEL = "Annan kroppslig funktion";
  // Section 6's field under DFR_17.1, not the question.
  static final String ACTIVITY_LIMITATION_LABEL = "Ge konkreta exempel";
  // Section 7 joins FRG_n and DFR_n.1 as "FRG. DFR", and substansintag as "FRG (DFR)".
  static final String COMPLETED_TREATMENT_LABEL =
      "Avslutade medicinska behandlingar/åtgärder. Ange under vilka perioder de pågick och vilka"
          + " resultat de gav. Ange även erbjudna men inte genomförda/avböjda"
          + " behandlingar/åtgärder.";
  static final String ONGOING_TREATMENT_LABEL =
      "Pågående medicinska behandlingar/åtgärder. Ange vad syftet är och om möjligt tidplan samt"
          + " ansvarig vårdenhet";
  static final String PLANNED_TREATMENT_LABEL =
      "Planerade medicinska behandlingar/åtgärder. Ange vad syftet är och om möjligt tidplan samt"
          + " ansvarig vårdenhet";
  static final String SUBSTANCE_USE_LABEL =
      "Substansintag (Substansintag (ordinerade läkemedel och övriga eventuella substansintag,"
          + " exempelvis narkotika eller överkonsumtion av alkohol))";
  static final String WORK_PROSPECTS_LABEL =
      "Hur bedömer du att patientens medicinska förutsättningar för arbete, helt eller delvis, kan"
          + " utvecklas över tid? Beskriv även om det finns medicinska skäl till särskilda"
          + " arbetstider.";
  static final String ABILITIES_LABEL =
      "Beskriv vad patienten kan göra trots sin sjukdom eller sina begränsningar";
  static final String OTHER_INFORMATION_LABEL = "Övriga upplysningar";
  static final String CONTACT_REASON_LABEL = "Ange gärna varför du vill ha kontakt";

  // common's prefix of the motivering in övrigt, with no space after the colon.
  static final String MOTIVERING_PREFIX =
      "Motivering till varför utlåtandet inte baseras på undersökning av patienten:";

  // Section 11, the signature, on page 4. The physician's personnummer, flt_txtPersonNrLakare, is
  // not sent: common prints it blank and the template's default renders blank.
  static final SignatureFields SIGNATURE =
      new SignatureFields(
          "form1[0].Sida4[0].flt_datumUnderskrift[0]",
          "form1[0].Sida4[0].flt_txtNamnfortydligande[0]",
          "form1[0].Sida4[0].flt_txtBefattning[0]",
          "form1[0].Sida4[0].flt_txtEventuellSpecialistkompetens[0]",
          // Capital ID on this form.
          "form1[0].Sida4[0].flt_txtLakarensHSA-ID[0]",
          "form1[0].Sida4[0].flt_txtArbetsplatskod[0]",
          "form1[0].Sida4[0].flt_txtVardenhetensNamnAdressTelefon[0]");

  private Fk7800Constants() {}
}
