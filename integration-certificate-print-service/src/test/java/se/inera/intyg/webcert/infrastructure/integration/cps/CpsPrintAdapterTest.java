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
package se.inera.intyg.webcert.infrastructure.integration.cps;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.ResourceAccessException;
import se.inera.intyg.webcert.application.print.api.PrintException;
import se.inera.intyg.webcert.application.print.cps.port.CpsPrintRequest;
import se.inera.intyg.webcert.application.print.cps.port.GeneralPrintJob;
import se.inera.intyg.webcert.application.print.cps.port.PdfMetadata;
import se.inera.intyg.webcert.application.print.cps.port.PrintMetadata;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.CustomPdfMetadata;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.CustomPrintRequest;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.GeneralPrintMetadata;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.GeneralPrintRequest;

@ExtendWith(MockitoExtension.class)
class CpsIntegrationServiceTest {

  private static final byte[] PDF = "%PDF-1.7".getBytes(StandardCharsets.UTF_8);

  @Mock private CpsClient cpsClient;

  @Test
  void shouldReturnThePdfCpsPrintsForTheConvertedRequest() {
    final var adapter = new CpsPrintAdapter(cpsClient);
    final var converted =
        CustomPrintRequest.builder()
            .template("dGVtcGxhdGU=")
            .metadata(CustomPdfMetadata.builder().customTexts(List.of()).build())
            .fields(Map.of())
            .build();
    when(cpsClient.printCustom(converted)).thenReturn(PDF);

    final var result =
        adapter.print(
            CpsPrintRequest.builder()
                .template("dGVtcGxhdGU=")
                .metadata(PdfMetadata.builder().build())
                .build());

    assertArrayEquals(PDF, result);
  }

  @Test
  void shouldThrowPrintExceptionKeepingTheCauseWhenCpsCallFails() {
    final var adapter = new CpsPrintAdapter(cpsClient);
    final var cpsFailure = new ResourceAccessException("CPS unreachable");
    when(cpsClient.printCustom(any())).thenThrow(cpsFailure);
    final var request =
        CpsPrintRequest.builder()
            .template("dGVtcGxhdGU=")
            .metadata(PdfMetadata.builder().build())
            .build();

    final var thrown = assertThrows(PrintException.class, () -> adapter.print(request));

    assertSame(cpsFailure, thrown.getCause());
  }

  @Test
  void shouldReturnThePdfCpsPrintsForTheConvertedGeneralRequest() {
    final var adapter = new CpsPrintAdapter(cpsClient);
    final var converted =
        GeneralPrintRequest.builder()
            .categories(List.of())
            .metadata(GeneralPrintMetadata.builder().typeId("TSTRK1031").build())
            .build();
    when(cpsClient.printGeneral(converted)).thenReturn(PDF);

    final var result =
        adapter.printGeneral(
            new GeneralPrintJob(List.of(), PrintMetadata.builder().typeId("TSTRK1031").build()));

    assertArrayEquals(PDF, result);
  }

  @Test
  void shouldThrowPrintExceptionKeepingTheCauseWhenCpsGeneralCallFails() {
    final var adapter = new CpsPrintAdapter(cpsClient);
    final var cpsFailure = new ResourceAccessException("CPS unreachable");
    when(cpsClient.printGeneral(any())).thenThrow(cpsFailure);
    final var job = new GeneralPrintJob(List.of(), PrintMetadata.builder().build());

    final var thrown = assertThrows(PrintException.class, () -> adapter.printGeneral(job));

    assertSame(cpsFailure, thrown.getCause());
  }
}
