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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import se.inera.intyg.common.support.model.Status;
import se.inera.intyg.common.support.model.UtkastStatus;
import se.inera.intyg.common.support.modules.registry.IntygModuleRegistry;
import se.inera.intyg.common.support.modules.registry.ModuleNotFoundException;
import se.inera.intyg.common.support.modules.support.ApplicationOrigin;
import se.inera.intyg.common.support.modules.support.api.ModuleApi;
import se.inera.intyg.common.support.modules.support.api.dto.PdfResponse;
import se.inera.intyg.common.support.modules.support.api.exception.ModuleException;
import se.inera.intyg.webcert.application.print.api.PrintException;
import se.inera.intyg.webcert.application.print.api.PrintRequest;

@ExtendWith(MockitoExtension.class)
class CommonPrintServiceTest {

  private static final String CERTIFICATE_TYPE = "luae_fs";
  private static final String VERSION = "1.0";
  private static final String JSON_MODEL = "{\"id\":\"certificate-id\"}";
  private static final List<Status> STATUSES = List.of(new Status());
  private static final ApplicationOrigin ORIGIN = ApplicationOrigin.MINA_INTYG;
  private static final UtkastStatus UTKAST_STATUS = UtkastStatus.DRAFT_COMPLETE;
  private static final List<String> OPTIONAL_FIELDS = List.of("!diagnoser");
  private static final String FILENAME = "lakarutlatande_aktivitetsersattning.pdf";
  private static final byte[] PDF_DATA = {1, 2, 3};

  @Mock private IntygModuleRegistry moduleRegistry;
  @Mock private ModuleApi moduleApi;
  @InjectMocks private CommonPrintService commonPrintService;

  private static PrintRequest request(boolean employerCopy) {
    return new PrintRequest(
        CERTIFICATE_TYPE,
        VERSION,
        JSON_MODEL,
        STATUSES,
        ORIGIN,
        UTKAST_STATUS,
        employerCopy,
        OPTIONAL_FIELDS);
  }

  @Test
  void shouldPrintWithPdfFromTheRequestsModuleAndArguments() throws Exception {
    when(moduleRegistry.getModuleApi(CERTIFICATE_TYPE, VERSION)).thenReturn(moduleApi);
    when(moduleApi.pdf(anyString(), anyList(), any(), any()))
        .thenReturn(new PdfResponse(PDF_DATA, FILENAME));

    commonPrintService.print(request(false));

    verify(moduleApi).pdf(JSON_MODEL, STATUSES, ORIGIN, UTKAST_STATUS);
  }

  @Test
  void shouldPrintWithPdfEmployerAndTheOptionalFieldsWhenEmployerCopy() throws Exception {
    when(moduleRegistry.getModuleApi(CERTIFICATE_TYPE, VERSION)).thenReturn(moduleApi);
    when(moduleApi.pdfEmployer(anyString(), anyList(), any(), anyList(), any()))
        .thenReturn(new PdfResponse(PDF_DATA, FILENAME));

    commonPrintService.print(request(true));

    verify(moduleApi).pdfEmployer(JSON_MODEL, STATUSES, ORIGIN, OPTIONAL_FIELDS, UTKAST_STATUS);
  }

  @Test
  void shouldReturnTheFilenameAndBytesOfTheModulesPdf() throws Exception {
    when(moduleRegistry.getModuleApi(CERTIFICATE_TYPE, VERSION)).thenReturn(moduleApi);
    when(moduleApi.pdf(anyString(), anyList(), any(), any()))
        .thenReturn(new PdfResponse(PDF_DATA, FILENAME));

    final var result = commonPrintService.print(request(false));

    assertEquals(FILENAME, result.filename());
    assertSame(PDF_DATA, result.pdfData());
  }

  @Test
  void shouldWrapModuleExceptionFromPdfInPrintExceptionKeepingTheCause() throws Exception {
    final var cause = new ModuleException("pdf failed");
    when(moduleRegistry.getModuleApi(CERTIFICATE_TYPE, VERSION)).thenReturn(moduleApi);
    when(moduleApi.pdf(anyString(), anyList(), any(), any())).thenThrow(cause);

    final var request = request(false);
    final var exception =
        assertThrows(PrintException.class, () -> commonPrintService.print(request));

    assertSame(cause, exception.getCause());
  }

  @Test
  void shouldWrapModuleNotFoundExceptionInPrintExceptionKeepingTheCause() throws Exception {
    final var cause = new ModuleNotFoundException("no such module");
    when(moduleRegistry.getModuleApi(CERTIFICATE_TYPE, VERSION)).thenThrow(cause);

    final var request = request(false);
    final var exception =
        assertThrows(PrintException.class, () -> commonPrintService.print(request));

    assertSame(cause, exception.getCause());
  }
}
