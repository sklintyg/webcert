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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static se.inera.intyg.webcert.infrastructure.logging.MdcLogConstants.SESSION_ID_KEY;
import static se.inera.intyg.webcert.infrastructure.logging.MdcLogConstants.TRACE_ID_KEY;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.slf4j.MDC;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.CustomPdfField;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.CustomPrintRequest;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.GeneralPrintMetadata;
import se.inera.intyg.webcert.infrastructure.integration.cps.dto.GeneralPrintRequest;
import se.inera.intyg.webcert.infrastructure.logging.MdcHelper;

class CpsIntegrationClientTest {

  private static final String BASE_URL = "http://cps";
  private static final String CUSTOM_PRINT_ENDPOINT = "/api/print/custom";
  private static final String URL = BASE_URL + CUSTOM_PRINT_ENDPOINT;
  // Unlike CPS's /api/print/general and the custom endpoint: the client must use the property.
  private static final String GENERAL_PRINT_ENDPOINT = "/test/general";
  private static final String GENERAL_URL = BASE_URL + GENERAL_PRINT_ENDPOINT;
  private static final byte[] PDF = "%PDF-1.7".getBytes(StandardCharsets.UTF_8);
  // CPS's pdfData carries the PDF base64-encoded a second time inside the JSON base64.
  private static final String PDF_RESPONSE =
      "{\"pdfData\":\""
          + Base64.getEncoder().encodeToString(Base64.getEncoder().encode(PDF))
          + "\"}";
  // The general flow's pdfData carries the PDF base64-encoded once: the JSON base64 only.
  private static final String GENERAL_PDF_RESPONSE =
      "{\"pdfData\":\"" + Base64.getEncoder().encodeToString(PDF) + "\"}";

  private MockRestServiceServer server;
  private CpsClient integration;

  @BeforeEach
  void setUp() {
    final var builder = RestClient.builder();
    server = MockRestServiceServer.bindTo(builder).build();
    integration =
        new CpsClient(
            builder.baseUrl(BASE_URL).build(),
            new CpsProperties(BASE_URL, CUSTOM_PRINT_ENDPOINT, GENERAL_PRINT_ENDPOINT));
  }

  @AfterEach
  void tearDown() {
    MDC.clear();
  }

  private static CustomPrintRequest request() {
    final var fields = new LinkedHashMap<String, CustomPdfField>();
    fields.put("diagnos", CustomPdfField.builder().value("J20").build());
    return CustomPrintRequest.builder().template("fk7802").fields(fields).build();
  }

  @Test
  void shallPostToCustomPrintPath() {
    server
        .expect(requestTo(URL))
        .andExpect(method(HttpMethod.POST))
        .andRespond(withSuccess(PDF_RESPONSE, MediaType.APPLICATION_JSON));

    integration.printCustom(request());

    server.verify();
  }

  @Test
  void shallSendTraceAndSessionHeadersFromMdc() {
    MDC.put(SESSION_ID_KEY, "session-1");
    MDC.put(TRACE_ID_KEY, "trace-1");
    server
        .expect(requestTo(URL))
        .andExpect(header(MdcHelper.LOG_SESSION_ID_HEADER, "session-1"))
        .andExpect(header(MdcHelper.LOG_TRACE_ID_HEADER, "trace-1"))
        .andRespond(withSuccess(PDF_RESPONSE, MediaType.APPLICATION_JSON));

    integration.printCustom(request());

    server.verify();
  }

  @Test
  void shallSendRequestAsJson() {
    server
        .expect(requestTo(URL))
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE))
        .andExpect(
            content()
                .json(
                    "{\"template\":\"fk7802\",\"fields\":{\"diagnos\":{\"value\":\"J20\",\"skipTextFitting\":false}}}",
                    true))
        .andRespond(withSuccess(PDF_RESPONSE, MediaType.APPLICATION_JSON));

    integration.printCustom(request());

    server.verify();
  }

  @Test
  void shallReturnThePdfDecodedFromCpsBase64PdfData() {
    server.expect(requestTo(URL)).andRespond(withSuccess(PDF_RESPONSE, MediaType.APPLICATION_JSON));

    assertArrayEquals(PDF, integration.printCustom(request()));
  }

  private static GeneralPrintRequest generalRequest() {
    return GeneralPrintRequest.builder()
        .categories(List.of())
        .metadata(GeneralPrintMetadata.builder().name("Läkarintyg").build())
        .build();
  }

  @Test
  void shallPostToGeneralPrintPath() {
    server
        .expect(requestTo(GENERAL_URL))
        .andExpect(method(HttpMethod.POST))
        .andRespond(withSuccess(GENERAL_PDF_RESPONSE, MediaType.APPLICATION_JSON));

    integration.printGeneral(generalRequest());

    server.verify();
  }

  @Test
  void shallSendTraceAndSessionHeadersAndJsonOnGeneralPrint() {
    MDC.put(SESSION_ID_KEY, "session-1");
    MDC.put(TRACE_ID_KEY, "trace-1");
    server
        .expect(requestTo(GENERAL_URL))
        .andExpect(header(MdcHelper.LOG_SESSION_ID_HEADER, "session-1"))
        .andExpect(header(MdcHelper.LOG_TRACE_ID_HEADER, "trace-1"))
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE))
        .andExpect(content().json("{\"categories\":[],\"metadata\":{\"name\":\"Läkarintyg\"}}"))
        .andRespond(withSuccess(GENERAL_PDF_RESPONSE, MediaType.APPLICATION_JSON));

    integration.printGeneral(generalRequest());

    server.verify();
  }

  @Test
  void shallReturnTheGeneralPdfDecodedOnce() {
    server
        .expect(requestTo(GENERAL_URL))
        .andRespond(withSuccess(GENERAL_PDF_RESPONSE, MediaType.APPLICATION_JSON));

    assertArrayEquals(PDF, integration.printGeneral(generalRequest()));
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "{}", "{\"pdfData\":\"\"}"})
  void shallRejectAGeneralResponseWithoutPdfData(String response) {
    server
        .expect(requestTo(GENERAL_URL))
        .andRespond(withSuccess(response, MediaType.APPLICATION_JSON));
    final var request = generalRequest();

    assertThrows(RestClientException.class, () -> integration.printGeneral(request));
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "{}", "{\"pdfData\":\"\"}"})
  void shallRejectACustomResponseWithoutPdfData(String response) {
    server.expect(requestTo(URL)).andRespond(withSuccess(response, MediaType.APPLICATION_JSON));
    final var request = request();

    assertThrows(RestClientException.class, () -> integration.printCustom(request));
  }
}
