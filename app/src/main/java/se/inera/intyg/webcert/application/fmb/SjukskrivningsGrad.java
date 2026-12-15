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
package se.inera.intyg.webcert.application.fmb;

import java.util.Arrays;

/** A sick leave degree, by the id the certificate sends, and its nedsättning percentage. */
public enum SjukskrivningsGrad {
  HELT_NEDSATT("HELT_NEDSATT", 100),
  TRE_FJARDEDEL("TRE_FJARDEDEL", 75),
  HALFTEN("HALFTEN", 50),
  EN_FJARDEDEL("EN_FJARDEDEL", 25),

  /**
   * LTS's partial degree, which has no percentage. 50 is provisional until the team decides what it
   * should be; the value reaches no output today, since the length check counts days only.
   */
  DELVIS_NEDSATT("DELVIS_NEDSATT", 50);

  private final String id;
  private final int nedsattning;

  SjukskrivningsGrad(String id, int nedsattning) {
    this.id = id;
    this.nedsattning = nedsattning;
  }

  public int getNedsattning() {
    return nedsattning;
  }

  /**
   * The degree with the id, surrounding whitespace ignored.
   *
   * @throws IllegalArgumentException naming the id, for a null or unknown id
   */
  public static SjukskrivningsGrad fromId(String id) {
    final var trimmedId = id == null ? null : id.trim();
    return Arrays.stream(values())
        .filter(grad -> grad.id.equals(trimmedId))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Unknown sick leave degree id: " + id));
  }
}
