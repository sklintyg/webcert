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
package se.inera.intyg.webcert.application.print.legacy;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import se.inera.intyg.common.support.modules.registry.IntygModuleRegistry;
import se.inera.intyg.common.support.modules.registry.ModuleNotFoundException;
import se.inera.intyg.common.support.modules.support.api.ModuleApi;
import se.inera.intyg.common.support.modules.support.api.dto.PdfResponse;
import se.inera.intyg.common.support.modules.support.api.exception.ModuleException;
import se.inera.intyg.webcert.application.print.api.CertificatePrint;
import se.inera.intyg.webcert.application.print.api.PrintException;
import se.inera.intyg.webcert.application.print.api.PrintRequest;
import se.inera.intyg.webcert.application.print.api.PrintResult;

/** Prints a certificate with the PDF generator of its module in {@code common}. */
@Service
@RequiredArgsConstructor
public class CommonPrintService implements CertificatePrint {

  private final IntygModuleRegistry moduleRegistry;

  @Override
  public PrintResult print(PrintRequest request) {
    try {
      final ModuleApi moduleApi =
          moduleRegistry.getModuleApi(request.certificateType(), request.version());
      final PdfResponse response = printWith(moduleApi, request);
      return new PrintResult(response.getFilename(), response.getPdfData());
    } catch (ModuleException | ModuleNotFoundException e) {
      throw new PrintException(
          "Could not print certificate of type '%s' version '%s'"
              .formatted(request.certificateType(), request.version()),
          e);
    }
  }

  private static PdfResponse printWith(ModuleApi moduleApi, PrintRequest request)
      throws ModuleException {
    if (request.employerCopy()) {
      return moduleApi.pdfEmployer(
          request.jsonModel(),
          request.statuses(),
          request.origin(),
          request.optionalFields(),
          request.utkastStatus());
    }
    return moduleApi.pdf(
        request.jsonModel(), request.statuses(), request.origin(), request.utkastStatus());
  }
}
