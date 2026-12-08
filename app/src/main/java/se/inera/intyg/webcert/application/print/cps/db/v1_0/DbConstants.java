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

import se.inera.intyg.webcert.application.print.cps.PrintConstants;

/**
 * Field IDs, checkbox states and text offsets of Socialstyrelsen's dödsbevis form, {@code db} text
 * version {@code 1.0}: the fields {@code common}'s {@code DbPdfGenerator} fills, all on page 1, in
 * the form's order.
 */
final class DbConstants {

  // Ticked when the certificate replaces an earlier one.
  static final String ERSATTER_TIDIGARE = "Ersätter tidigare";

  // The deceased.
  static final String PERSON_NR = "Personnummersamordningsnummer 12 siffror";
  static final String EFTERNAMN = "Efternamn";
  static final String FORNAMN = "Förnamn";
  static final String BOSTADSADRESS = "Bostadsadress";
  static final String POSTNUMMER = "Postnummer";
  static final String POSTORT = "Postort";
  static final String IDENTITETEN_STYRKT_GENOM = "Identiteten styrkt genom";

  // The date of death: the date, whether it is certain, and the date the body was found.
  static final String DODSDATUM = "År mån dag dödsdatum";
  static final String DODSDATUM_SAKERT = "Säkert";
  static final String DODSDATUM_EJ_SAKERT = "Ej säkert";
  static final String ANTRAFFAD_DOD = "År mån dag Om dödsdatum";

  // The place of death: the municipality and the kind of residence, one box each.
  static final String KOMMUN = "Kommun om okänd dödsplats kommunen där kroppen påträffades";
  static final String SJUKHUS = "Sjukhus";
  static final String ORDINART_BOENDE = "Ordinärt boende";
  static final String SARSKILT_BOENDE = "Särskild boende";
  static final String ANNAN_OKAND = "Annan/okänd";

  // A child that died within 28 days of birth. The form's Dödfött cannot be answered in Webcert.
  static final String AVLIDIT = "Avlidit";

  // An explosive implant, and whether it has been removed.
  static final String JA_IMPLANTAT = "Ja";
  static final String NEJ_IMPLANTAT = "Nej";
  static final String JA_IMPLANTAT_AVLAGSNAT = "Ja implantat";
  static final String NEJ_IMPLANTAT_AVLAGSNAT = "nej implantat";

  // The external examination: one box per answer, and its date between the second and the third.
  static final String YTTRE_JA = "Yttre Ja";
  static final String YTTRE_NEJ = "Yttre nej";
  static final String YTTRE_DATUM = "År mån dag Yttre";
  static final String YTTRE_SKA_GORAS = "Yttre Nej, rättsmedicinsk";

  // A police report; the form's own names, which its printed Ja and Nej match.
  static final String POLISANMALAN_JA = "Polisanmälan Ja";
  static final String POLISANMALAN_NEJ = "Polisanmälan_nej";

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

  // The on-state of every checkbox above, the form's own: CPS rejects PrintConstants.CHECKED, 1.
  static final String CHECKED = "Ja";
  static final String UNCHECKED = PrintConstants.UNCHECKED;

  static final int OFFSET_TEXT = -8;

  // Helvetica, the font common's iText print falls back to, over the form's Century Gothic.
  static final String APPEARANCE_TEXT = "/Helv 9 Tf 0 g";

  private DbConstants() {}
}
