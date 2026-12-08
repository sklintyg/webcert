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
package se.inera.intyg.webcert.application.print.cps.fk7801.v1_2;

import java.util.List;
import se.inera.intyg.webcert.application.print.cps.PrintSupport.DiagnosisRowFields;
import se.inera.intyg.webcert.application.print.cps.PrintSupport.UnderlagRowFields;
import se.inera.intyg.webcert.application.print.cps.SignatureFields;

/** Field IDs and labels of the FK7801 form, text version {@code 1.2}. */
final class Fk7801Constants {

  // The patient's personnummer, one field per page; pages 2-6's are read-only on the form.
  static final String PERSON_NR_PAGE_1 = "form1[0].#subform[0].flt_txtPersonNr[0]";
  static final String PERSON_NR_PAGE_2 = "form1[0].Sida2[0].flt_txtPersonNr[0]";
  static final String PERSON_NR_PAGE_3 = "form1[0].Sida3[0].flt_txtPersonNr[0]";
  static final String PERSON_NR_PAGE_4 = "form1[0].Sida4[0].flt_txtPersonNr[0]";
  static final String PERSON_NR_PAGE_5 = "form1[0].Sida5[0].flt_txtPersonNr[0]";
  static final String PERSON_NR_PAGE_6 = "form1[0].Sida6[0].flt_txtPersonNr[0]";

  // Section 1, the basis for the certificate, on page 1. The form names the kännedom date
  // flt_datU4: it is the box after "Jag har känt patienten sedan den".
  private static final String SECTION_1 = "form1[0].#subform[0].";
  static final String EXAMINATION = SECTION_1 + "ksr_Patient[0]";
  static final String EXAMINATION_DATE = SECTION_1 + "flt_datumUndersokningPatienten[0]";
  static final String RECORDS = SECTION_1 + "ksr_Journaluppgift[0]";
  static final String RECORDS_DATE = SECTION_1 + "flt_datumJournaluppgifter[0]";
  static final String RELATIVE = SECTION_1 + "ksr_Anhorig[0]";
  static final String RELATIVE_DATE = SECTION_1 + "flt_datumAnhorig[0]";
  static final String OTHER = SECTION_1 + "ksr_Annat[0]";
  static final String OTHER_DATE = SECTION_1 + "flt_datumAnnat[0]";
  static final String OTHER_DESCRIPTION = SECTION_1 + "flt_txtAnnatAngeVad[0]";
  static final String ACQUAINTED_SINCE = SECTION_1 + "flt_datU4[0]";

  // Section 2, the underlag, on page 1. The radio's export values are 1 for Ja and 2 for Nej.
  static final String UNDERLAG_FINNS = SECTION_1 + "radio2_1FyllNedan[0].RadioButtonList_Modul2[0]";
  // Type, date and source of each of the form's three underlag rows; the form names the second
  // and third rows' dates flt_datUtredning and flt_datUtredning2. The bifogas radios are not
  // sent: common prints them unticked.
  static final List<UnderlagRowFields> UNDERLAG_ROWS =
      List.of(
          new UnderlagRowFields(
              SECTION_1 + "lbx_listVardeUnderlag[0]",
              SECTION_1 + "flt_datUnderlag[0]",
              SECTION_1 + "flt_txtVilkenVardgivare[0]"),
          new UnderlagRowFields(
              SECTION_1 + "lbx_listVardeUnderlag2[0]",
              SECTION_1 + "flt_datUtredning[0]",
              SECTION_1 + "flt_txtVilkenVardgivare2[0]"),
          new UnderlagRowFields(
              SECTION_1 + "lbx_listVardeUnderlag3[0]",
              SECTION_1 + "flt_datUtredning2[0]",
              SECTION_1 + "flt_txtVilkenVardgivare3[0]"));

  // Section 3, the diagnoses, on page 2.
  private static final String SIDA_2 = "form1[0].Sida2[0].";
  // Description and the five code boxes of each of the form's three diagnosis rows.
  static final List<DiagnosisRowFields> DIAGNOSIS_ROWS =
      List.of(
          DiagnosisRowFields.of(SIDA_2, "flt_txtDiagnoser[0]", 1),
          DiagnosisRowFields.of(SIDA_2, "flt_txtDiagnoser[1]", 6),
          DiagnosisRowFields.of(SIDA_2, "flt_txtDiagnoser[2]", 11));
  static final String DIAGNOSIS_BASIS = SIDA_2 + "flt_txtStallaDiagnoser[0]";
  // The radio's export values are 1 for Ja and 2 for Nej, as section 2's; the form lists Ja first,
  // but the boxes lie as section 2's, Nej left.
  static final String NEW_ASSESSMENT = SIDA_2 + "radio2_1_modul3[0].RadioButtonList_Modul3[0]";
  static final String NEW_ASSESSMENT_DIAGNOSES = SIDA_2 + "flt_txtDiagnoserAvser[0]";

  // Section 4, the medical history, and the first half of section 5, the functional impairments,
  // on page 2. The form spells Uppmärksamhet with its ä.
  static final String MEDICAL_HISTORY = SIDA_2 + "flt_txtSjukdomsforlopp[0]";
  static final String INTELLECTUAL_FUNCTION = SIDA_2 + "flt_txtIntellektuellFunktion[0]";
  static final String COMMUNICATION = SIDA_2 + "flt_txtKommunikation[0]";
  static final String CONCENTRATION = SIDA_2 + "flt_txtUppmärksamhet[0]";
  static final String OTHER_MENTAL_FUNCTION = SIDA_2 + "flt_txtPsykiskFunktion[0]";

  // The rest of section 5, section 6, the activity limitations, and section 7, the treatments,
  // on page 3. The form names both pågående and planerade flt_txtPlaneradMedicinskBehandling:
  // index 0, the upper box, is pågående, and index 1 is planerade.
  private static final String SIDA_3 = "form1[0].Sida3[0].";
  static final String SENSES = SIDA_3 + "flt_txtSynHorselTal[0]";
  static final String BALANCE = SIDA_3 + "flt_txtBalans[0]";
  static final String OTHER_PHYSICAL_FUNCTION = SIDA_3 + "flt_txtKroppsligFunktion[0]";
  static final String ACTIVITY_LIMITATION = SIDA_3 + "flt_txtExempel[0]";
  static final String COMPLETED_TREATMENT = SIDA_3 + "flt_txtMedicinskBehandling[0]";
  static final String ONGOING_TREATMENT = SIDA_3 + "flt_txtPlaneradMedicinskBehandling[0]";
  static final String PLANNED_TREATMENT = SIDA_3 + "flt_txtPlaneradMedicinskBehandling[1]";
  static final String SUBSTANCE_USE = SIDA_3 + "flt_txtSubstansintag[0]";

  // Section 8, the work prospects, section 9, övrigt, and section 10, the contact request, on
  // page 4. Section 8's third box, flt_txtUnderlatta, holds forslagTillAtgard.
  private static final String SIDA_4 = "form1[0].Sida4[0].";
  static final String WORK_PROSPECTS = SIDA_4 + "flt_txtPatientensMedicinska[0]";
  static final String ABILITIES = SIDA_4 + "flt_txtPatientenKan[0]";
  static final String SUGGESTIONS = SIDA_4 + "flt_txtUnderlatta[0]";
  static final String OTHER_INFORMATION = SIDA_4 + "flt_txtOvrigt[0]";
  static final String CONTACT = SIDA_4 + "ksr_ForsakringskassanKontakter[0]";
  static final String CONTACT_REASON = SIDA_4 + "flt_txtKontakt[0]";

  // The last continuation page, page 6: its field and its page index, which CPS clones for
  // overflow. The two must name the same page; change them together. The form spells the field
  // without the ä of FK7800's flt_txtFortsättningsblad.
  static final String CONTINUATION = "form1[0].Sida6[0].flt_txtFortsattningsblad[0]";
  static final int OVERFLOW_PAGE_INDEX = 5;

  // The questions' texts in texterMU_LUAE_NA_v1.2.xml, joined as common's
  // LuaenaPdfDefinitionBuilder joins them: the overflow labels.
  static final String OTHER_DESCRIPTION_LABEL = "Ange vad annat är:";
  static final String DIAGNOSIS_BASIS_LABEL = "När och var ställdes diagnosen/diagnoserna?";
  static final String NEW_ASSESSMENT_DIAGNOSES_LABEL =
      "Beskriv vilken eller vilka diagnoser som avses.";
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
  static final String SUGGESTIONS_LABEL =
      "Beskriv eller lämna förslag på vad som kan underlätta för patienten att komma ut i arbete";
  static final String OTHER_INFORMATION_LABEL = "Övriga upplysningar";
  static final String CONTACT_REASON_LABEL = "Ange gärna varför du vill ha kontakt";

  // Section 11, the signature, on page 4. The physician's personnummer, flt_txtPersonNrLakare, is
  // not sent: common prints it blank, as on FK7800.
  static final SignatureFields SIGNATURE =
      new SignatureFields(
          "form1[0].Sida4[0].flt_datumUnderskrift[0]",
          "form1[0].Sida4[0].flt_txtNamnfortydligande[0]",
          "form1[0].Sida4[0].flt_txtBefattning[0]",
          "form1[0].Sida4[0].flt_txtEventuellSpecialistkompetens[0]",
          // Lower-case id on this form.
          "form1[0].Sida4[0].flt_txtLakarensHSA-id[0]",
          "form1[0].Sida4[0].flt_txtArbetsplatskod[0]",
          "form1[0].Sida4[0].flt_txtVardenhetensNamnAdressTelefon[0]");

  private Fk7801Constants() {}
}
