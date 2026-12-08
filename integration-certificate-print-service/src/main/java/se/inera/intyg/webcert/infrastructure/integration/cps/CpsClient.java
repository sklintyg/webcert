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

import static se.inera.intyg.webcert.infrastructure.logging.MdcLogConstants.EVENT_TYPE_ACCESS;
import static se.inera.intyg.webcert.infrastructure.logging.MdcLogConstants.SESSION_ID_KEY;
import static se.inera.intyg.webcert.infrastructure.logging.MdcLogConstants.TRACE_ID_KEY;

import java.util.Base64;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.CustomPrintRequest;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.CustomPrintResponse;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.GeneralPrintRequest;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.GeneralPrintResponse;
import se.inera.intyg.webcert.infrastructure.logging.MdcHelper;
import se.inera.intyg.webcert.infrastructure.logging.PerformanceLogging;

/** Client for CPS's custom and general print flows. */
@Service
class CpsClient {

  private static final String NO_PDF_DATA = "Response contained no PDF data";

  private final RestClient cpsRestClient;
  private final String customPrintEndpoint;
  private final String generalPrintEndpoint;

  CpsClient(@Qualifier("cpsRestClient") RestClient cpsRestClient, CpsProperties properties) {
    this.cpsRestClient = cpsRestClient;
    this.customPrintEndpoint = properties.customPrintEndpoint();
    this.generalPrintEndpoint = properties.generalPrintEndpoint();
  }

  @PerformanceLogging(
      eventAction = "print-custom-certificate-from-certificate-print-service",
      eventType = EVENT_TYPE_ACCESS)
  public byte[] printCustom(CustomPrintRequest request) {
    final var response = post(customPrintEndpoint, request, CustomPrintResponse.class);

    if (response == null || response.pdfData() == null || response.pdfData().length == 0) {
      throw new RestClientException(NO_PDF_DATA);
    }

    return Base64.getDecoder().decode(response.pdfData());
  }

  /**
   * Prints through CPS's general flow. Its {@code pdfData} is base64-encoded once, by the JSON
   * alone, so the bytes Jackson reads are the PDF and are returned as they are, unlike {@link
   * #printCustom}'s.
   */
  @PerformanceLogging(
      eventAction = "print-general-certificate-from-certificate-print-service",
      eventType = EVENT_TYPE_ACCESS)
  public byte[] printGeneral(GeneralPrintRequest request) {
    final var response = post(generalPrintEndpoint, request, GeneralPrintResponse.class);

    if (response == null || response.pdfData() == null || response.pdfData().length == 0) {
      throw new RestClientException(NO_PDF_DATA);
    }

    return response.pdfData();
  }

  private <T> T post(String endpoint, Object request, Class<T> responseType) {
    return cpsRestClient
        .post()
        .uri(endpoint)
        .contentType(MediaType.APPLICATION_JSON)
        .accept(MediaType.APPLICATION_JSON)
        .header(MdcHelper.LOG_SESSION_ID_HEADER, MDC.get(SESSION_ID_KEY))
        .header(MdcHelper.LOG_TRACE_ID_HEADER, MDC.get(TRACE_ID_KEY))
        .body(request)
        .retrieve()
        .body(responseType);
  }
}
