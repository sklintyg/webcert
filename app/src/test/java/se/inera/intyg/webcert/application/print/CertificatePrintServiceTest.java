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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import se.inera.intyg.common.support.model.UtkastStatus;
import se.inera.intyg.common.support.modules.support.ApplicationOrigin;
import se.inera.intyg.webcert.application.print.api.CertificatePrint;
import se.inera.intyg.webcert.application.print.api.PrintException;
import se.inera.intyg.webcert.application.print.api.PrintRequest;
import se.inera.intyg.webcert.application.print.api.PrintResult;

@ExtendWith(MockitoExtension.class)
class CertificatePrintServiceTest {

  private static final String CERTIFICATE_TYPE = "luae_fs";
  private static final String VERSION = "1.0";

  @Mock private PrintProvider printProvider;
  @Mock private CertificatePrint certificatePrint;
  @InjectMocks private CertificatePrintService certificatePrintService;

  @ParameterizedTest
  @CsvSource(
      value = {"NULL, 1.0", "'', 1.0", "luae_fs, NULL", "luae_fs, ''", "luae_fs, ' '"},
      nullValues = "NULL")
  void shouldThrowWhenTypeOrVersionIsMissing(String certificateType, String version) {
    final var request = request(certificateType, version);

    assertThrows(IllegalStateException.class, () -> certificatePrintService.print(request));
    verifyNoInteractions(printProvider);
  }

  @Test
  void shouldPrintWithWhatTheProviderReturnsForTheRequestsTypeAndVersion() {
    final var request = request(CERTIFICATE_TYPE, VERSION);
    final var expected = new PrintResult("certificate.pdf", new byte[] {1});
    when(printProvider.get(CERTIFICATE_TYPE, VERSION)).thenReturn(certificatePrint);
    when(certificatePrint.print(request)).thenReturn(expected);

    assertSame(expected, certificatePrintService.print(request));
  }

  @Test
  void shouldRethrowPrintExceptionFromCertificatePrint() {
    final var request = request(CERTIFICATE_TYPE, VERSION);
    final var expected = new PrintException("Printing failed", new IllegalStateException());
    when(printProvider.get(CERTIFICATE_TYPE, VERSION)).thenReturn(certificatePrint);
    when(certificatePrint.print(request)).thenThrow(expected);

    assertSame(
        expected, assertThrows(PrintException.class, () -> certificatePrintService.print(request)));
  }

  @Test
  void shouldWrapOtherExceptionsFromCertificatePrint() {
    final var request = request(CERTIFICATE_TYPE, VERSION);
    final var cause = new IllegalArgumentException("Invalid print request");
    when(printProvider.get(CERTIFICATE_TYPE, VERSION)).thenReturn(certificatePrint);
    when(certificatePrint.print(request)).thenThrow(cause);

    final var exception =
        assertThrows(PrintException.class, () -> certificatePrintService.print(request));

    assertEquals("Cannot print certificate", exception.getMessage());
    assertSame(cause, exception.getCause());
  }

  private static PrintRequest request(String certificateType, String version) {
    return new PrintRequest(
        certificateType,
        version,
        "{}",
        List.of(),
        ApplicationOrigin.WEBCERT,
        UtkastStatus.SIGNED,
        false,
        List.of());
  }
}
