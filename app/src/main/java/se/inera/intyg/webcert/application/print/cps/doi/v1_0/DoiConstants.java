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

import se.inera.intyg.webcert.application.print.cps.PrintConstants;

/**
 * Field IDs, checkbox states and text appearance of Socialstyrelsen's dödsorsaksintyg form, {@code
 * doi} text version {@code 1.0}: the fields of {@code common}'s {@code DoiPdfGenerator} on pages 1
 * and 2, in the form's order.
 */
final class DoiConstants {

  // Ticked when the certificate replaces an earlier one.
  static final String ERSATTER_TIDIGARE = "Ersätter tidigare";

  // The deceased. The personnummer is one field with a widget on page 1 and one on page 2.
  static final String PERSON_NR = "Personnummer";
  static final String EFTERNAMN = "Efternamn";
  static final String FORNAMN = "Förnamn";
  static final String BOSTADSADRESS = "Bostadsadress";
  static final String POSTNUMMER = "Postnummer";
  static final String POSTORT = "Postort";
  static final String LAND = "Land om ej stadigvarande bosatt i Sverige";
  static final String IDENTITETEN_STYRKT_GENOM = "Identiteten styrkt genom";

  // The date of death: the date, whether it is certain, and the date the body was found.
  static final String DODSDATUM = "Dödsdatum år mån dag";
  static final String DODSDATUM_SAKERT = "Säkert";
  static final String DODSDATUM_EJ_SAKERT = "Ej Säkert";
  static final String ANTRAFFAD_DOD = "Om dödsdatum ej säkert År mån dag anträffad död";

  // The place of death: the municipality and the kind of residence, one box each.
  static final String KOMMUN = "Kommun om okänd dödsplats kommunen där kroppen påträffades";
  static final String SJUKHUS = "Sjukhus";
  static final String ORDINART_BOENDE = "Ordinärt boende";
  static final String SARSKILT_BOENDE = "Särskilt boende";
  static final String ANNAN_OKAND = "Annan/okänd";

  // A child that died within 28 days of birth. The form's Dödfött cannot be answered in Webcert.
  static final String AVLIDET_INOM_28_DYGN = "Avlidet inom 28 dygn";

  // The causes of death, each row a description, an approximate debut date and three boxes. The
  // terminal cause is row 1 of one table and its följd rows 2-4; the contributing causes are rows
  // 1-8 of the next, whose debut dates and boxes go on at index 5. The IDs are common's, the
  // contributing description's without a separator before Row.
  static final String CAUSE_DESCRIPTION = "Den terminala dödsorsaken var_%d";
  static final String CONTRIBUTING_DESCRIPTION =
      "Andra sjukdomar eller skador som bidragit till dödsfalletRow%d";
  static final String CAUSE_DEBUT = "Ungefärlig debut år mån dag_%d";
  static final String CAUSE_AKUT = "Akut_%d";
  static final String CAUSE_KRONISK = "Kronisk_%d";
  static final String CAUSE_UPPGIFT_SAKNAS = "Uppgift saknas_%d";
  static final int FOLJD_ROWS = 3;
  static final int CONTRIBUTING_ROWS = 8;
  static final int CONTRIBUTING_FIRST_INDEX = 5;

  // An operation within four weeks of death, on page 2: one box per answer, its date and why.
  static final String OPERERAD_NEJ = "Opererad nej";
  static final String OPERATION_UPPGIFT_SAKNAS = "Uppgift om operation saknas";
  static final String OPERERAD_JA = "Opererad ja";
  static final String OPERATIONSDATUM = "Operationsdatum år mån dag";
  static final String OPERATION_ANLEDNING = "Tillstånd som föranledde ingreppet";

  // An injury or poisoning: one box per cause, its date and how it came about.
  static final String OLYCKSFALL = "Olycksfall";
  static final String AVSIKTLIGT_VALLAD = "Avsiktligt vållad av annan";
  static final String SJALVMORD = "Självmord";
  static final String OKLART = "Oklart om avsikt förelegat";
  static final String FORGIFTNING_DATUM = "Datum för skadaförgiftning år mån dag";
  static final String FORGIFTNING_UPPKOMMELSE =
      "Kort beskrivning av hur skadanförgiftningen uppkom utan att röja eventuellt andra"
          + " inblandades identiteter";

  // The grounds for the causes of death, one box each.
  static final String UNDERSOKNING_FORE_DODEN = "Undersökning före döden";
  static final String RATTSMEDICINSK_OBDUKTION = "Rättsmedicinsk obduktion";
  static final String YTTRE_EFTER_DODEN = "Yttre efter döden";
  static final String RATTSMEDICINSK_LIKBESIKTNING = "Rättsmedicinsk likbesiktning";
  static final String KLINISK_OBDUKTION = "Klinisk obduktion";

  // The signer, filled only for a signed certificate.
  static final String ORT_OCH_DATUM = "Ort och datum";
  static final String LAKARENS_NAMN = "Läkarens efternamn och förnamn";
  static final String BEFATTNING = "Befattning";

  // The signer's care unit.
  static final String TJANSTESTALLE = "Tjänsteställe";
  static final String UTDELNINGSADRESS = "Utdelningsadress";
  static final String POSTNUMMER_ENHET = "Postnummer_2";
  static final String POSTORT_ENHET = "Postort_2";
  static final String TELEFON = "Telefon inkl riktnummer";
  static final String EPOST = "Epost";

  // The form's two on-states. Each box takes its own, On or Ja, and CPS rejects the other, as it
  // rejects PrintConstants.CHECKED, 1.
  static final String ON = "On";
  static final String JA = "Ja";
  static final String UNCHECKED = PrintConstants.UNCHECKED;

  // The offset at which CPS keeps a 9 pt text field's height, as DB's (plan-db.md § Decisions).
  static final int OFFSET_TEXT = -8;

  // Helvetica, the font common's iText print falls back to, over the form's Century Gothic, as
  // DB's (plan-db.md § Decisions).
  static final String APPEARANCE_TEXT = "/Helv 9 Tf 0 g";

  private DoiConstants() {}
}
