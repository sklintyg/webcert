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
import static se.inera.intyg.webcert.integrationtest.support.IntegrationTestContainers.MOCKSERVER;

import com.jayway.jsonpath.JsonPath;
import java.io.IOException;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import net.minidev.json.JSONValue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.springframework.boot.test.web.server.LocalServerPort;
import se.inera.intyg.webcert.integrationtest.support.IntegrationTest;
import se.inera.intyg.webcert.integrationtest.support.MockServerFixtures;
import se.inera.intyg.webcert.integrationtest.support.WebcertClient;

/**
 * An FK7804 2.0 certificate, certificate-service's type, created and signed through Webcert's
 * certificate-service path: testability creates the draft {@code UNSIGNED} and filled ({@code
 * MAXIMAL}) in certificate-service, and {@code POST /api/certificate/{id}/sign} signs it with fake
 * signing, which sends certificate-service the signature.
 *
 * <p>certificate-service and intyg-proxy-service are the suite's MockServer, answering from the
 * fixtures of the scenario {@code fk7804}, captured from the real services. certificate-service
 * mints the certificate's id, so the fixture's answer to the create gives the captured id, the one
 * the rest of the fixture answers for; it is loaded once, before the create.
 *
 * <p>The certificate is created and signed once, before the cases, which assert on that one sign:
 * the fixture answers the read of the certificate with the draft once and the signed certificate
 * after it, so a second sign of the same id in this JVM would read the signed one first. The read
 * after the sign answers {@code SIGNED} from the fixture whether or not Webcert signed; that it did
 * is shown by the sign request the MockServer received. The fixture matches that request without
 * its {@code signatureXml}, whose namespace prefixes differ from the capture's, so the case asserts
 * on the signature received.
 */
@IntegrationTest
@TestInstance(Lifecycle.PER_CLASS)
class Fk7804SignIT {

  private static final String HSA_ID = "TSTNMT2321000156-DRAA";
  private static final String UNIT_ID = "TSTNMT2321000156-ALMC";
  private static final String PATIENT_ID = "191212121212";
  private static final String TYPE = "fk7804";
  private static final String TYPE_VERSION = "2.0";
  private static final String SCENARIO = "fk7804";

  private final WebcertClient client = new WebcertClient();
  private final MockServerFixtures mockServer = new MockServerFixtures(MOCKSERVER);

  @LocalServerPort private int port;

  private String id;
  private long version;
  private HttpResponse<String> readAfterSign;

  /**
   * Logs in, creates a filled FK7804 draft, reads it, signs what was read and reads it again; each
   * step before the last must answer as it does for the frontend.
   */
  @BeforeAll
  void createSignAndRead() throws IOException, InterruptedException {
    assertThat(client.fakeLogIn(port, HSA_ID, UNIT_ID).statusCode())
        .as("the fake login's status")
        .isEqualTo(204);
    mockServer.load(SCENARIO, "certificate-service");
    mockServer.load(SCENARIO, "intyg-proxy-service");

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
    id = JsonPath.read(created.body(), "$.certificateId");

    final HttpResponse<String> draft = client.get(port, "/api/certificate/" + id);
    assertThat(draft.statusCode()).as("the status of the read before the sign").isEqualTo(200);
    final Map<String, Object> certificate = JsonPath.read(draft.body(), "$.certificate");
    version = ((Number) JsonPath.read(draft.body(), "$.certificate.metadata.version")).longValue();

    final HttpResponse<String> sign =
        client.post(port, "/api/certificate/" + id + "/sign", JSONValue.toJSONString(certificate));
    assertThat(sign.statusCode()).as("the sign's status").isEqualTo(200);

    readAfterSign = client.get(port, "/api/certificate/" + id);
  }

  @Test
  void aFilledDraftIsSignedAndReadBackSigned() {
    assertThat(readAfterSign.statusCode())
        .as("the status of the read after the sign")
        .isEqualTo(200);
    final Map<String, Object> metadata =
        JsonPath.read(readAfterSign.body(), "$.certificate.metadata");
    assertThat(metadata)
        .as("the signed certificate's metadata")
        .containsEntry("status", "SIGNED")
        .containsEntry("type", TYPE)
        .containsEntry("typeVersion", TYPE_VERSION);
  }

  @Test
  void webcertAsksCertificateServiceAndSendsItTheSignatureOfTheCertificate() {
    final List<Object> asked =
        JsonPath.read(mockServer.received("GET", "/api/certificate/" + id + "/exists"), "$");
    assertThat(asked).as("certificate-service asked whether it has the certificate").isNotEmpty();

    final String received =
        mockServer.received("POST", "/api/certificate/" + id + "/sign/" + version);
    final List<Object> signRequests = JsonPath.read(received, "$");
    assertThat(signRequests).as("the sign requests certificate-service received").hasSize(1);
    final String signature = JsonPath.read(received, "$[0].body.json.signatureXml");
    assertThat(new String(Base64.getDecoder().decode(signature), StandardCharsets.UTF_8))
        .as("the signature Webcert sent certificate-service")
        .contains(id)
        .containsPattern("<(?:\\w+:)?SignatureValue>[A-Za-z0-9+/=\\s]+</(?:\\w+:)?SignatureValue>");
  }
}
