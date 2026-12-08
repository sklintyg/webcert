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
package se.inera.intyg.webcert.application.print.cps.fk7263;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import java.util.Arrays;
import org.junit.jupiter.api.Test;
import se.inera.intyg.webcert.application.print.cps.PrintSupport;

class Fk7263RecipientTest {

  // common-pdf's forsakringskassan-logo.png is a JPEG despite its name.
  private static final byte[] JPEG_SIGNATURE = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};

  @Test
  void shallLoadForsakringskassansLogo() {
    final var logo = PrintSupport.loadResource(Fk7263Recipient.FORSAKRINGSKASSAN.logoPath());

    assertArrayEquals(JPEG_SIGNATURE, Arrays.copyOf(logo, JPEG_SIGNATURE.length));
  }
}
