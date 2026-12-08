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

import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.APPEARANCE_TEXT;
import static se.inera.intyg.webcert.application.print.cps.doi.v1_0.DoiConstants.OFFSET_TEXT;

import java.util.List;

/**
 * A cause row's kind, which sizes its description by its length in three steps. CPS wraps a value
 * but does not shrink it, and cuts what does not fit with {@code ...}. Each step's length is the
 * longest text of W alone, the widest letter of Swedish text, that CPS fits in the row's box at the
 * step's size; the smallest size fits such a text at the limit Webcert's UI enforces: terminal 120
 * characters, följd 80, contributing 55. So no Swedish text of letters without spaces is cut; a
 * text of wider glyphs, such as {@code @}, Æ or Œ, or of long W words, which CPS wraps at their
 * breaks, can still be cut. Each offset is {@code 1 - round(size)}, which keeps the box's height.
 * Measured 2026-11-24 with CPS 2.1.0.21's fit code on the template; re-measure when CPS, the
 * template or the UI limits change.
 */
enum CauseRow {
  TERMINAL(
      new DescriptionSize(48, APPEARANCE_TEXT, OFFSET_TEXT),
      new DescriptionSize(81, "/Helv 8 Tf 0 g", -7),
      new DescriptionSize(Integer.MAX_VALUE, "/Helv 6 Tf 0 g", -5)),
  FOLJD(
      new DescriptionSize(24, APPEARANCE_TEXT, OFFSET_TEXT),
      new DescriptionSize(74, "/Helv 6 Tf 0 g", -5),
      new DescriptionSize(Integer.MAX_VALUE, "/Helv 5.5 Tf 0 g", -5)),
  CONTRIBUTING(
      new DescriptionSize(28, APPEARANCE_TEXT, OFFSET_TEXT),
      new DescriptionSize(31, "/Helv 8 Tf 0 g", -7),
      new DescriptionSize(Integer.MAX_VALUE, "/Helv 6.75 Tf 0 g", -6));

  private final List<DescriptionSize> sizes;

  CauseRow(DescriptionSize... sizes) {
    this.sizes = List.of(sizes);
  }

  DescriptionSize sizeFor(int length) {
    return sizes.stream().filter(size -> length <= size.maxLength()).findFirst().orElseThrow();
  }
}
