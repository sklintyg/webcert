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
package se.inera.intyg.webcert.integrationtest.certificate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static se.inera.intyg.webcert.integrationtest.support.IntegrationTestContainers.MOCKSERVER;

import com.jayway.jsonpath.JsonPath;
import java.io.IOException;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import net.minidev.json.JSONValue;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;
import se.inera.intyg.webcert.integrationtest.support.IntegrationTest;
import se.inera.intyg.webcert.integrationtest.support.MockServerFixtures;
import se.inera.intyg.webcert.integrationtest.support.WebcertClient;

/**
 * A ts-diabetes 4.2 certificate, Webcert's own type, created and signed through Webcert's own sign
 * path: testability creates the draft {@code UNSIGNED} and filled ({@code MAXIMAL}), and {@code
 * POST /api/certificate/{id}/sign} signs it with fake signing. One case then prints the signed
 * certificate through {@code GET /moduleapi/intyg/ts-diabetes/{id}/pdf}, which reads it from
 * intygstjanst and prints 4.2 through certificate-print-service's general flow. It does so because
 * devops/dev's {@code application-dev.properties}, which the suite loads, sets {@code
 * certificateprintservice.tstrk1031.v4_2.active.from} to a date that has passed; without it Webcert
 * prints 4.2 with {@code common}'s own generator, and the print case finds no request.
 *
 * <p>certificate-service, intygstjanst, intyg-proxy-service and certificate-print-service are the
 * suite's MockServer, answering from fixtures captured from the real services in three parts:
 * {@code ts-diabetes-create}, loaded before the create, {@code ts-diabetes-sign}, loaded after it
 * with the id Webcert minted in place of the captured one, and {@code ts-diabetes-print}, loaded
 * after the sign with the id, its certificate-print-service fixture captured through a proxy in
 * front of the real service. Each case creates a certificate of its own, so each loads the sign
 * part, and the print case the print part, for its own id.
 *
 * <p>intygstjanst's SOAP operations are matched on their path alone, since their bodies carry the
 * run's time; that the register carried this certificate is asserted on the body the MockServer
 * received. Webcert registers the certificate after the sign has answered, over JMS, so the
 * register is awaited. The general print request is matched on its type and version alone, since
 * the rest of its body carries the signing date and the id; that it reached
 * certificate-print-service with this certificate's id is asserted on the body the MockServer
 * received, and nothing else of the print is asserted.
 */
@IntegrationTest
class TsDiabetesSignIT {

  private static final String HSA_ID = "TSTNMT2321000156-DRAA";
  private static final String UNIT_ID = "TSTNMT2321000156-ALMC";
  private static final String PATIENT_ID = "191212121212";
  private static final String TYPE = "ts-diabetes";
  private static final String TYPE_VERSION = "4.2";
  private static final String REGISTER = "/inera-certificate/register-certificate-se/v3.0";
  private static final String GENERAL_PRINT = "/api/print/general";
  private static final String PRINT_SCENARIO = "ts-diabetes-print";

  private final WebcertClient client = new WebcertClient();
  private final MockServerFixtures mockServer = new MockServerFixtures(MOCKSERVER);

  @LocalServerPort private int port;

  @Test
  void aFilledDraftIsSignedAndReadBackSigned() throws IOException, InterruptedException {
    final String id = createAndSign();

    final HttpResponse<String> read = client.get(port, "/api/certificate/" + id);

    assertThat(read.statusCode()).as("the status of the read after the sign").isEqualTo(200);
    final Map<String, Object> metadata = JsonPath.read(read.body(), "$.certificate.metadata");
    assertThat(metadata)
        .as("the signed certificate's metadata")
        .containsEntry("status", "SIGNED")
        .containsEntry("type", TYPE)
        .containsEntry("typeVersion", TYPE_VERSION);
  }

  @Test
  void webcertAsksCertificateServiceAndRegistersTheSignedCertificateWithIntygstjanst()
      throws IOException, InterruptedException {
    final String id = createAndSign();

    final List<Object> asked =
        JsonPath.read(mockServer.received("GET", "/api/certificate/" + id + "/exists"), "$");
    assertThat(asked).as("certificate-service asked whether it has the certificate").isNotEmpty();
    await("intygstjanst registering the certificate")
        .atMost(Duration.ofSeconds(30))
        .untilAsserted(
            () ->
                assertThat(mockServer.received("POST", REGISTER))
                    .as("the register requests the MockServer received")
                    .contains(id));
  }

  @Test
  void webcertAsksCertificatePrintServiceToPrintTheSignedCertificate()
      throws IOException, InterruptedException {
    final String id = createAndSign();
    final Map<String, String> placeholders = Map.of("certificateId", id);
    mockServer.load(PRINT_SCENARIO, "certificate-service", placeholders);
    mockServer.load(PRINT_SCENARIO, "intygstjanst", placeholders);
    mockServer.load(PRINT_SCENARIO, "intyg-proxy-service", placeholders);
    mockServer.load(PRINT_SCENARIO, "certificate-print-service", placeholders);

    client.get(port, "/moduleapi/intyg/" + TYPE + "/" + id + "/pdf");

    assertThat(mockServer.received("POST", GENERAL_PRINT))
        .as("the general print requests the MockServer received")
        .contains(id);
  }

  /**
   * Logs in, creates a filled ts-diabetes draft, reads it and signs what was read; each step must
   * answer as it does for the frontend. Returns the certificate's id.
   */
  private String createAndSign() throws IOException, InterruptedException {
    assertThat(client.fakeLogIn(port, HSA_ID, UNIT_ID).statusCode())
        .as("the fake login's status")
        .isEqualTo(204);
    mockServer.load("ts-diabetes-create", "certificate-service");
    mockServer.load("ts-diabetes-create", "intyg-proxy-service");

    final HttpResponse<String> created =
        client.post(
            port,
            "/testability/certificate",
            JSONValue.toJSONString(
                Map.of(
                    "certificateType", TYPE,
                    "certificateTypeVersion", TYPE_VERSION,
                    "patientId", PATIENT_ID,
                    "personId", HSA_ID,
                    "unitId", UNIT_ID,
                    "status", "UNSIGNED",
                    "fillType", "MAXIMAL")));
    assertThat(created.statusCode()).as("the create's status").isEqualTo(200);
    final String id = JsonPath.read(created.body(), "$.certificateId");

    final Map<String, String> placeholders = Map.of("certificateId", id);
    mockServer.load("ts-diabetes-sign", "certificate-service", placeholders);
    mockServer.load("ts-diabetes-sign", "intygstjanst", placeholders);
    mockServer.load("ts-diabetes-sign", "intyg-proxy-service", placeholders);

    final HttpResponse<String> draft = client.get(port, "/api/certificate/" + id);
    assertThat(draft.statusCode()).as("the status of the read before the sign").isEqualTo(200);
    final Map<String, Object> certificate = JsonPath.read(draft.body(), "$.certificate");

    final HttpResponse<String> sign =
        client.post(port, "/api/certificate/" + id + "/sign", JSONValue.toJSONString(certificate));
    assertThat(sign.statusCode()).as("the sign's status").isEqualTo(200);
    return id;
  }
}
