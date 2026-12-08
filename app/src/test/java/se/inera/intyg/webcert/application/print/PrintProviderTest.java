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
package se.inera.intyg.webcert.application.print;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import se.inera.intyg.webcert.application.print.cps.CpsCertificatePrint;
import se.inera.intyg.webcert.application.print.legacy.CommonPrintService;

class PrintProviderTest {

  private final CommonPrintService commonPrintService = mock(CommonPrintService.class);
  private final CpsCertificatePrint luaeFsV1 = cpsPrint("luae_fs", "1.0", true);

  @Test
  void shouldReturnCommonPrintWhenCpsPrintIsInactive() {
    final var inactive = cpsPrint("luae_fs", "1.0", false);
    final var printProvider = provider(inactive);
    assertSame(commonPrintService, printProvider.get("luae_fs", "1.0"));
  }

  @Test
  void shouldReturnCpsPrintForMatchingTypeAndVersionWhenItIsActive() {
    final var printProvider = provider(luaeFsV1);
    assertSame(luaeFsV1, printProvider.get("luae_fs", "1.0"));
  }

  @Test
  void shouldReturnCommonPrintForOtherMinorVersion() {
    final var printProvider = provider(luaeFsV1);
    assertSame(commonPrintService, printProvider.get("luae_fs", "1.1"));
  }

  @Test
  void shouldReturnCpsPrintRegisteredForEachVersion() {
    final var luaeFsV11 = cpsPrint("luae_fs", "1.1", true);
    final var printProvider = provider(luaeFsV1, luaeFsV11);
    assertAll(
        () -> assertSame(luaeFsV1, printProvider.get("luae_fs", "1.0")),
        () -> assertSame(luaeFsV11, printProvider.get("luae_fs", "1.1")));
  }

  @Test
  void shouldReturnCpsPrintOnlyForTheVersionThatIsActive() {
    final var luaeFsV10 = cpsPrint("luae_fs", "1.0", false);
    final var luaeFsV11 = cpsPrint("luae_fs", "1.1", true);
    final var printProvider = provider(luaeFsV10, luaeFsV11);
    assertAll(
        () -> assertSame(commonPrintService, printProvider.get("luae_fs", "1.0")),
        () -> assertSame(luaeFsV11, printProvider.get("luae_fs", "1.1")));
  }

  @Test
  void shouldReturnCommonPrintForOtherMajorVersion() {
    final var printProvider = provider(luaeFsV1);
    assertSame(commonPrintService, printProvider.get("luae_fs", "2.0"));
  }

  @Test
  void shouldReturnCommonPrintForOtherType() {
    final var printProvider = provider(luaeFsV1);
    assertSame(commonPrintService, printProvider.get("lisjp", "1.0"));
  }

  @Test
  void shouldReturnCommonPrintWhenNoCpsPrintIsRegistered() {
    final var printProvider = provider();
    assertSame(commonPrintService, printProvider.get("luae_fs", "1.0"));
  }

  @Test
  void shouldFailWhenTwoCpsPrintsHaveSameTypeAndVersion() {
    final var duplicate = cpsPrint("luae_fs", "1.0", true);
    assertThrows(IllegalStateException.class, () -> provider(luaeFsV1, duplicate));
  }

  private PrintProvider provider(CpsCertificatePrint... cpsPrints) {
    final ObjectProvider<CpsCertificatePrint> objectProvider = mock();
    when(objectProvider.orderedStream()).thenReturn(List.of(cpsPrints).stream());
    return new PrintProvider(commonPrintService, objectProvider);
  }

  private static CpsCertificatePrint cpsPrint(
      String certificateType, String version, boolean active) {
    final var cpsPrint = mock(CpsCertificatePrint.class);
    when(cpsPrint.certificateType()).thenReturn(certificateType);
    when(cpsPrint.version()).thenReturn(version);
    when(cpsPrint.active(any())).thenReturn(active);
    return cpsPrint;
  }
}
