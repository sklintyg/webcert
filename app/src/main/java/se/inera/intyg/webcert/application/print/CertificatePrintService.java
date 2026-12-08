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

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import se.inera.intyg.webcert.application.print.api.PrintException;
import se.inera.intyg.webcert.application.print.api.PrintRequest;
import se.inera.intyg.webcert.application.print.api.PrintResult;

/** Webcert's single entry point for printing a certificate as PDF. */
@Service
@RequiredArgsConstructor
public class CertificatePrintService {

  private final PrintProvider printProvider;

  /**
   * Prints the certificate the request describes.
   *
   * @throws IllegalStateException if the request has no certificate type or version
   * @throws PrintException if the certificate could not be printed
   */
  public PrintResult print(PrintRequest request) throws PrintException {
    if (isBlank(request.certificateType()) || isBlank(request.version())) {
      throw new IllegalStateException(
          "Cannot print certificate without type and version, got type '%s' and version '%s'"
              .formatted(request.certificateType(), request.version()));
    }
    try {
      return printProvider.get(request.certificateType(), request.version()).print(request);
    } catch (final PrintException e) {
      throw e;
    } catch (final Exception e) {
      throw new PrintException("Cannot print certificate", e);
    }
  }

  private static boolean isBlank(String value) {
    return value == null || value.isBlank();
  }
}
