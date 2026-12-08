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
package se.inera.intyg.webcert.application.print.cps;

import java.time.format.DateTimeFormatter;

/** Texts and formats shared by all CPS certificate prints, mirroring those of {@code common}. */
public final class PrintConstants {

  public static final DateTimeFormatter FILENAME_DATE =
      DateTimeFormatter.ofPattern("yy-MM-dd_HHmm");

  public static final String WATERMARK_LOCKED = "LÅST UTKAST";
  public static final String WATERMARK_DRAFT = "UTKAST";
  public static final String WATERMARK_REVOKED = "MAKULERAT";

  public static final String MARGIN_FORMAT = "Intygs-ID: %s. %s";

  public static final String ORIGIN_WEBCERT = "Webcert";
  public static final String ORIGIN_MINA_INTYG = "1177 intyg";

  public static final String PRINTED_FROM = "Intyget är utskrivet från ";
  public static final String PRINTED_FROM_WEBCERT = PRINTED_FROM + ORIGIN_WEBCERT;
  public static final String PRINTED_FROM_MINA_INTYG = PRINTED_FROM + ORIGIN_MINA_INTYG;

  // The electronic-copy text's two sentences: the SoS prints draw one per line, the FK prints the
  // whole text on one.
  public static final String ELECTRONIC_COPY_LINE_1 =
      "Detta är en utskrift av ett elektroniskt intyg.";
  public static final String ELECTRONIC_COPY_LINE_2 =
      "Intyget har signerats elektroniskt av intygsutfärdaren.";
  public static final String ELECTRONIC_COPY_TEXT =
      ELECTRONIC_COPY_LINE_1 + " " + ELECTRONIC_COPY_LINE_2;

  public static final String NOT_ANSWERED = "Ej angivet";

  // The on and off states of an FK form's checkboxes.
  public static final String CHECKED = "1";
  public static final String UNCHECKED = "Off";

  // The values of the FK forms' Ja/Nej radios: the templates' renders showed 1 as Ja and 2 as Nej.
  // Off ticks neither, as common does for an unanswered question.
  public static final String YES = "1";
  public static final String NO = "2";
  public static final String UNANSWERED = "Off";

  // The one-character code boxes of each diagnosis row on the FK forms; not comb fields.
  public static final int CODE_BOXES = 5;

  // Formats of common's FkBasePdfDefinitionBuilder, as its PDFs print the signature section.
  public static final DateTimeFormatter SIGNING_DATE_FORMAT =
      DateTimeFormatter.ofPattern("yyyy-MM-dd");
  public static final String LIST_SEPARATOR = ", ";

  // The text before the motivering in övrigt, with a space after the colon, as common's
  // LuaefsPdfDefinitionBuilder and LuaenaPdfDefinitionBuilder print it for luae_fs and luae_na.
  public static final String MOTIVERING_PREFIX_LUAE =
      "Motivering till varför det medicinska underlaget inte baseras på en undersökning av"
          + " patienten: ";

  private PrintConstants() {}
}
