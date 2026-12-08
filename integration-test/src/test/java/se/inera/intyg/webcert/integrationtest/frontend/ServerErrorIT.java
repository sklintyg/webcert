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
package se.inera.intyg.webcert.integrationtest.frontend;

import static java.nio.charset.StandardCharsets.ISO_8859_1;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.env.Environment;
import se.inera.intyg.webcert.integrationtest.support.IntegrationTest;
import se.inera.intyg.webcert.integrationtest.support.WebcertClient;

/**
 * Webcert's error controller at Spring Boot's error path, {@code /server-error}, over real HTTP: on
 * the application port a page navigation that fails is sent to the app's error page, a script's
 * request keeps Spring Boot's JSON without a message or a trace, a request Tomcat rejects keeps
 * Tomcat's page, and a request to {@code /server-error} itself is a 404 with an empty body. Also
 * what the path tricks that reach the application answer, and that a request body no controller can
 * read is a 400 that says neither what the parser nor what Spring said of it, and that a redirect
 * Tomcat completes from a relative path carries a relative {@code Location} on an HTTP/1.1 request,
 * whatever host the client sends. And that the responses no chain's header writer sees, the
 * firewall's, the container's 404 and the port guard's, carry the headers the chains write, by
 * their path's class; Tomcat's own 400, which no filter sees, is not among them.
 *
 * <p>A path the firewall or Tomcat rejects is written byte for byte on a socket, so that no client
 * normalises it first.
 */
@IntegrationTest
class ServerErrorIT {

  private static final String HSA_ID = "TSTNMT2321000156-DRAA";
  private static final String UNIT_ID = "TSTNMT2321000156-ALMC";

  /** The {@code Accept} a browser sends on a page navigation. */
  private static final String BROWSER_ACCEPT =
      "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8";

  /** The {@code Accept} a script's {@code fetch} sends. */
  private static final String SCRIPT_ACCEPT = "*/*";

  /** Where a page navigation that fails is sent. */
  private static final String THE_APPS_ERROR_PAGE = "/error?reason=unknown";

  /** Where the application port sends a client that is not logged in, when a login is needed. */
  private static final String LOGIN_ERROR_PAGE = "/error?reason=auth-exception-resource";

  /** What only the app's {@code index.html} has: the element the app renders into. */
  private static final String THE_APP = "<div id=\"root\">";

  /** A path Spring Security's firewall rejects with 400: a path parameter after {@code ..}. */
  private static final String FIREWALL_REJECTED = "/x/..;/api/user";

  /** A bundle file's path with a path parameter after {@code ..}, which the firewall rejects. */
  private static final String BUNDLE_FILE_FIREWALL_REJECTED = "/favicon.ico/..;/api/user";

  /** A bundle file's path with an encoded slash after {@code ..}, which Tomcat rejects. */
  private static final String BUNDLE_FILE_TOMCAT_REJECTED = "/assets/..%2fapi/user";

  /** The {@code User-Agent} a browser sends. */
  private static final String BROWSER_USER_AGENT =
      "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36";

  /** A host that is not Webcert's, sent as a client's {@code Host} or {@code X-Forwarded-Host}. */
  private static final String FOREIGN_HOST = "evil.example";

  /**
   * The {@code Host} the suite always sends: localhost and the application port, filled in with
   * {@link String#formatted} once the server runs.
   */
  private static final String THE_SUITES_HOST = "localhost:%d";

  private static final String SERVER_ERROR = "/server-error";

  private static final String XSRF_COOKIE = "XSRF-TOKEN=";

  /** A body Jackson cannot parse. */
  private static final String MALFORMED_JSON = "{not json";

  /** The REST advice's answer to a body that cannot be read, whatever the reason. */
  private static final String UNREADABLE_BODY_JSON =
      "{\"errorCode\":\"UNKNOWN_INTERNAL_PROBLEM\",\"message\":\"Request body could not be read\"}";

  private static final Pattern JSON_KEY = Pattern.compile("\"([A-Za-z]+)\"\\s*:");

  /** The application port's property, which the running server sets. */
  private static final String APPLICATION_PORT = "local.server.port";

  private static final String X_FRAME_OPTIONS = "x-frame-options";
  private static final String CONTENT_SECURITY_POLICY = "content-security-policy";
  private static final String REFERRER_POLICY = "referrer-policy";
  private static final String PERMISSIONS_POLICY = "permissions-policy";
  private static final String X_CONTENT_TYPE_OPTIONS = "x-content-type-options";
  private static final String CACHE_CONTROL = "cache-control";
  private static final String STRICT_TRANSPORT_SECURITY = "strict-transport-security";

  /** Spring Security's default {@code Cache-Control}: cached by no one. */
  private static final String NOT_CACHED = "no-cache, no-store, max-age=0, must-revalidate";

  /** Spring Security's default HSTS, on a request the ingress marks https. */
  private static final String HSTS = "max-age=31536000 ; includeSubDomains";

  /** The features a Webcert document and the frames in it may use, on every response. */
  private static final String THE_PERMISSIONS_POLICY =
      "camera=(), geolocation=(), payment=(), usb=(), fullscreen=(self)";

  /** Who may frame the app and its files: no one. */
  private static final Frames THE_APPS_FRAMES = new Frames("DENY", "frame-ancestors 'none'");

  /** Who may frame the backend's paths: the same origin only. */
  private static final Frames THE_BACKENDS_FRAMES =
      new Frames("SAMEORIGIN", "frame-ancestors 'self'");

  private static final HttpClient HTTP =
      HttpClient.newBuilder().followRedirects(Redirect.NEVER).build();

  private final Environment environment;

  @LocalServerPort private int port;

  ServerErrorIT(@Autowired Environment environment) {
    this.environment = environment;
  }

  @Test
  void aPageNavigationTheFirewallRejectsIsSentToTheAppsErrorPage() throws IOException {
    final Answer answer = raw(port, FIREWALL_REJECTED, Map.of("Accept", BROWSER_ACCEPT));

    assertSentTo(answer, THE_APPS_ERROR_PAGE, "GET " + FIREWALL_REJECTED + ", a browser's Accept");
  }

  /**
   * Spring Boot's JSON, whose {@code message} key {@code DefaultErrorAttributes} puts whenever the
   * message is included: without it, the message is never included, nor is the trace.
   */
  @Test
  void aScriptsRequestTheFirewallRejectsKeepsBootsJsonWithoutMessageOrTrace() throws IOException {
    final Answer answer = raw(port, FIREWALL_REJECTED, Map.of("Accept", SCRIPT_ACCEPT));

    assertBootsJsonBadRequest(answer, "GET " + FIREWALL_REJECTED + ", Accept: */*");
  }

  @Test
  void secFetchDestDocumentIsAPageNavigationWhateverTheAccept() throws IOException {
    final Answer answer =
        raw(port, FIREWALL_REJECTED, Map.of("Accept", SCRIPT_ACCEPT, "Sec-Fetch-Dest", "document"));

    assertSentTo(
        answer,
        THE_APPS_ERROR_PAGE,
        "GET " + FIREWALL_REJECTED + ", Sec-Fetch-Dest: document, Accept: */*");
  }

  /**
   * A bundle file's path with a path parameter after {@code ..}, which normalises to {@code
   * /api/user}, gets the firewall's 400 before any chain or controller sees it. The bundle files'
   * chain permits a request by its servlet path, while Spring MVC's handler mappings read the
   * request URI, by Spring's documented behaviour; a firewall setting that let this form through is
   * expected to change this answer.
   */
  @Test
  void aBundleFilesPathTheFirewallRejectsKeepsBootsJson() throws IOException {
    final Answer answer = raw(port, BUNDLE_FILE_FIREWALL_REJECTED, Map.of("Accept", SCRIPT_ACCEPT));

    assertBootsJsonBadRequest(answer, "GET " + BUNDLE_FILE_FIREWALL_REJECTED + ", Accept: */*");
  }

  /** An encoded slash Tomcat rejects before Spring sees the request, so no error dispatch runs. */
  @Test
  void aRequestTomcatRejectsKeepsTomcatsPage() throws IOException {
    final Answer answer = raw(port, "/api%2fuser", Map.of("Accept", BROWSER_ACCEPT));

    assertTomcatsBadRequestPage(answer, "GET /api%2fuser, a browser's Accept");
  }

  /**
   * A bundle file's path with an encoded slash after {@code ..}, which normalises to {@code
   * /api/user}, gets Tomcat's 400 before any chain or controller sees it; a Tomcat setting that
   * decoded the slash is expected to change this answer.
   */
  @Test
  void aBundleFilesPathTomcatRejectsKeepsTomcatsPage() throws IOException {
    final Answer answer = raw(port, BUNDLE_FILE_TOMCAT_REJECTED, Map.of("Accept", BROWSER_ACCEPT));

    assertTomcatsBadRequestPage(
        answer, "GET " + BUNDLE_FILE_TOMCAT_REJECTED + ", a browser's Accept");
  }

  /** An encoded letter in a backend prefix is decoded before the authorization rules see it. */
  @Test
  void anEncodedBackendPrefixStillNeedsALogin() throws IOException {
    final Answer answer = raw(port, "/%61pi/user", Map.of("Accept", BROWSER_ACCEPT));

    assertSentTo(answer, LOGIN_ERROR_PAGE, "GET /%61pi/user");
  }

  /**
   * The backend prefixes match by case, as Spring's handler mapping does, so {@code /API/user}
   * reaches no controller: it is a path outside the backend, and gets the app.
   */
  @Test
  void anUpperCaseBackendPrefixIsTheAppAndNoController() throws IOException {
    final Answer answer = raw(port, "/API/user", Map.of("Accept", BROWSER_ACCEPT));

    assertThat(answer.status()).as("the status of GET /API/user: %s", answer).isEqualTo(200);
    assertThat(answer.body()).as("the body of GET /API/user").contains(THE_APP);
  }

  static Stream<Arguments> aRedirectsLocationCarriesNoHostWhateverTheClientSends() {
    final Map<String, String> browser = Map.of("Accept", BROWSER_ACCEPT);
    final Map<String, String> forwardedHost =
        Map.of("Accept", BROWSER_ACCEPT, "X-Forwarded-Host", FOREIGN_HOST);
    return Stream.of(
        arguments(FOREIGN_HOST, "/api/user", browser, LOGIN_ERROR_PAGE, "foreign host, login"),
        arguments(
            FOREIGN_HOST + ":8443",
            "/api/user",
            browser,
            LOGIN_ERROR_PAGE,
            "foreign host with a port, login"),
        arguments(
            FOREIGN_HOST,
            "/api/user",
            Map.of("Accept", BROWSER_ACCEPT, "X-Forwarded-Proto", "https"),
            LOGIN_ERROR_PAGE,
            "foreign host marked https, login"),
        arguments(
            FOREIGN_HOST,
            FIREWALL_REJECTED,
            browser,
            THE_APPS_ERROR_PAGE,
            "foreign host, error page"),
        arguments(
            FOREIGN_HOST,
            "/visa/intyg/x",
            Map.of("Accept", BROWSER_ACCEPT, "User-Agent", BROWSER_USER_AGENT),
            "/saml2/authenticate/siths",
            "foreign host, SAML launch"),
        arguments(
            THE_SUITES_HOST, "/api/user", forwardedHost, LOGIN_ERROR_PAGE, "forwarded host, login"),
        arguments(
            THE_SUITES_HOST,
            FIREWALL_REJECTED,
            forwardedHost,
            THE_APPS_ERROR_PAGE,
            "forwarded host, error page"),
        arguments(
            THE_SUITES_HOST,
            "/api/user",
            browser,
            LOGIN_ERROR_PAGE,
            "the suite's own host, login"));
  }

  /**
   * A redirect Tomcat completes from a relative path keeps it relative on an HTTP/1.1 request, the
   * protocol {@link #raw} writes, so neither the {@code Host} nor the {@code X-Forwarded-Host} a
   * client sends reaches the {@code Location}: the login and SAML launch redirects of the entry
   * point and the error controller's redirect. Tomcat makes an HTTP/1.0 request's {@code Location}
   * absolute whatever the setting. The last row is the host the suite always sends, which an
   * allow-list of hosts would keep absolute.
   */
  @ParameterizedTest(name = "{4}")
  @MethodSource
  void aRedirectsLocationCarriesNoHostWhateverTheClientSends(
      String host, String path, Map<String, String> headers, String location, String label)
      throws IOException {
    final Answer answer = raw(port, host.formatted(port), path, headers);
    final String request = "GET " + path + ", " + label;

    assertThat(answer.status()).as("the status of %s: %s", request, answer).isEqualTo(302);
    assertThat(answer.header("location"))
        .as("where %s is sent: %s", request, answer)
        .isEqualTo(location);
  }

  static Stream<Arguments> aResponseNoChainFilterWroteCarriesTheChainsHeaders() {
    final Map<String, String> script = Map.of("Accept", SCRIPT_ACCEPT);
    return Stream.of(
        arguments("fw-json", APPLICATION_PORT, FIREWALL_REJECTED, script, 400, THE_APPS_FRAMES),
        arguments(
            "fw-json-asset", APPLICATION_PORT, "/assets/../api/user", script, 400, THE_APPS_FRAMES),
        arguments(
            "fw-page",
            APPLICATION_PORT,
            FIREWALL_REJECTED,
            Map.of("Accept", BROWSER_ACCEPT),
            302,
            THE_APPS_FRAMES),
        arguments(
            "meta-inf", APPLICATION_PORT, "/META-INF/MANIFEST.MF", script, 404, THE_APPS_FRAMES),
        arguments(
            "guard-app", APPLICATION_PORT, "/internalapi/x", script, 404, THE_BACKENDS_FRAMES),
        arguments("guard-soap", "soap.port", "/api/user", script, 404, THE_BACKENDS_FRAMES),
        arguments(
            "guard-internal", "internal.api.port", "/api/user", script, 404, THE_BACKENDS_FRAMES));
  }

  /**
   * The responses no chain's header writer sees: the firewall's rejection, as Spring Boot's JSON or
   * the redirect to the app's error page, and the 404 of {@code /META-INF/}, both of which reach
   * the application only as an error dispatch; and the port guard's 404 on each port. Each carries
   * the headers a response the chains write carries, by its path's class.
   */
  @ParameterizedTest(name = "{0}")
  @MethodSource
  void aResponseNoChainFilterWroteCarriesTheChainsHeaders(
      String label,
      String portProperty,
      String path,
      Map<String, String> headers,
      int status,
      Frames frames)
      throws IOException {
    final int onPort = environment.getRequiredProperty(portProperty, Integer.class);
    final Answer answer = raw(onPort, path, headers);
    final String request = "GET " + path + " on " + portProperty + ", " + label;

    assertThat(answer.status()).as("the status of %s: %s", request, answer).isEqualTo(status);
    assertFrames(answer, request, frames);
    assertHeader(answer, request, REFERRER_POLICY, "strict-origin-when-cross-origin");
    assertHeader(answer, request, PERMISSIONS_POLICY, THE_PERMISSIONS_POLICY);
    assertHeader(answer, request, X_CONTENT_TYPE_OPTIONS, "nosniff");
    assertHeader(answer, request, CACHE_CONTROL, NOT_CACHED);
  }

  /** The firewall's rejection of a request the ingress marks https carries HSTS too. */
  @Test
  void aRejectionMarkedHttpsCarriesHsts() throws IOException {
    final Answer answer =
        raw(port, FIREWALL_REJECTED, Map.of("Accept", SCRIPT_ACCEPT, "X-Forwarded-Proto", "https"));
    final String request = "GET " + FIREWALL_REJECTED + ", X-Forwarded-Proto: https";

    assertThat(answer.status()).as("the status of %s: %s", request, answer).isEqualTo(400);
    assertHeader(answer, request, STRICT_TRANSPORT_SECURITY, HSTS);
  }

  /**
   * A missing asset's 404 is answered through the error path, {@code /server-error}, whose own
   * class is the backend's: the response keeps the app's frame headers.
   */
  @Test
  void aMissingAssetsErrorKeepsTheAppsFrameHeaders() throws IOException {
    final Answer answer = raw(port, "/assets/no-such.js", Map.of("Accept", SCRIPT_ACCEPT));
    final String request = "GET /assets/no-such.js";

    assertThat(answer.status()).as("the status of %s: %s", request, answer).isEqualTo(404);
    assertFrames(answer, request, THE_APPS_FRAMES);
  }

  @Test
  void anUnmappedBackendPathsErrorKeepsTheBackendsFrameHeaders()
      throws IOException, InterruptedException {
    final Answer answer = loggedInGet("/api/no-such-endpoint", "application/json");
    final String request = "GET /api/no-such-endpoint, logged in, Accept: application/json";

    assertThat(answer.status()).as("the status of %s: %s", request, answer).isEqualTo(404);
    assertFrames(answer, request, THE_BACKENDS_FRAMES);
  }

  /** A direct request needs no login, and is not the app. */
  @ParameterizedTest(name = "Accept: {0}")
  @ValueSource(strings = {BROWSER_ACCEPT, SCRIPT_ACCEPT})
  void aDirectGetOfTheErrorPathIsNotFoundWithAnEmptyBody(String accept)
      throws IOException, InterruptedException {
    final Answer answer =
        Answer.of(
            HTTP.send(
                HttpRequest.newBuilder(uri(port, SERVER_ERROR)).header("Accept", accept).build(),
                BodyHandlers.ofString()));

    assertNotFoundWithAnEmptyBody(answer, "GET " + SERVER_ERROR + ", Accept: " + accept);
  }

  /** With the CSRF token, so that the CSRF check does not answer first. */
  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"POST", "PUT", "DELETE"})
  void aDirectRequestOfAnotherMethodToTheErrorPathIsNotFoundWithAnEmptyBody(String method)
      throws IOException, InterruptedException {
    final String token = xsrfToken();
    final Answer answer =
        Answer.of(
            HTTP.send(
                HttpRequest.newBuilder(uri(port, SERVER_ERROR))
                    .header("Cookie", XSRF_COOKIE + token)
                    .header("X-XSRF-TOKEN", token)
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .method(method, BodyPublishers.ofString("{}"))
                    .build(),
                BodyHandlers.ofString()));

    assertNotFoundWithAnEmptyBody(answer, method + " " + SERVER_ERROR + " with the CSRF token");
  }

  /**
   * An {@code OPTIONS} that no error dispatch sent matches neither mapping, so Spring MVC answers
   * it itself with the methods it allows, before the controller: not the 404 of the other methods,
   * and no Spring Boot body either.
   */
  @Test
  void anOptionsRequestToTheErrorPathIsAnsweredBySpringWithItsAllowAndNoBody()
      throws IOException, InterruptedException {
    final Answer answer =
        Answer.of(
            HTTP.send(
                HttpRequest.newBuilder(uri(port, SERVER_ERROR))
                    .header("Accept", SCRIPT_ACCEPT)
                    .method("OPTIONS", BodyPublishers.noBody())
                    .build(),
                BodyHandlers.ofString()));
    final String request = "OPTIONS " + SERVER_ERROR;

    assertThat(answer.status()).as("the status of %s: %s", request, answer).isEqualTo(200);
    assertThat(answer.header("allow"))
        .as("the Allow of %s: %s", request, answer)
        .contains("OPTIONS");
    assertThat(answer.header("location")).as("where %s is sent: %s", request, answer).isNull();
    assertThat(answer.body()).as("the body of %s", request).isEmpty();
  }

  @Test
  void aPageNavigationToAnUnmappedBackendPathIsSentToTheAppsErrorPage()
      throws IOException, InterruptedException {
    final Answer answer = loggedInGet("/api/no-such-endpoint", BROWSER_ACCEPT);

    assertSentTo(
        answer, THE_APPS_ERROR_PAGE, "GET /api/no-such-endpoint, logged in, a browser's Accept");
  }

  @Test
  void aJsonRequestToAnUnmappedBackendPathKeepsItsNotFound()
      throws IOException, InterruptedException {
    final Answer answer = loggedInGet("/api/no-such-endpoint", "application/json");
    final String request = "GET /api/no-such-endpoint, logged in, Accept: application/json";

    assertThat(answer.status()).as("the status of %s: %s", request, answer).isEqualTo(404);
    assertThat(answer.body()).as("the body of %s", request).contains("\"status\":404");
  }

  /**
   * Only the application port serves the app's error page, so no other port sends a client there.
   */
  @Test
  void onTheInternalPortAPageNavigationIsNotSentToTheAppsErrorPage() throws IOException {
    final int internalPort = environment.getRequiredProperty("internal.api.port", Integer.class);
    final Answer answer = raw(internalPort, "/internalapi/nope", Map.of("Accept", BROWSER_ACCEPT));
    final String request = "GET /internalapi/nope on the internal port, a browser's Accept";

    assertThat(answer.status()).as("the status of %s: %s", request, answer).isEqualTo(404);
    assertThat(answer.header("location")).as("where %s is sent: %s", request, answer).isNull();
    assertThat(answer.body()).as("the body of %s", request).doesNotContain(THE_APP);
  }

  /** The client log needs no login, so any caller can send it a body it cannot read. */
  @Test
  void aMalformedBodyIsABadRequestWithoutTheParsersText() throws IOException, InterruptedException {
    final String token = xsrfToken();
    final Answer answer =
        Answer.of(
            HTTP.send(
                postJson(port, "/api/log/error", MALFORMED_JSON)
                    .header("Cookie", XSRF_COOKIE + token)
                    .header("X-XSRF-TOKEN", token)
                    .build(),
                BodyHandlers.ofString()));

    assertUnreadableBody(answer, "POST /api/log/error, a malformed body");
  }

  @Test
  void anEmptyBodyIsABadRequestWithoutTheControllersSignature()
      throws IOException, InterruptedException {
    final String token = xsrfToken();
    final Answer answer =
        Answer.of(
            HTTP.send(
                postJson(port, "/api/log/error", "")
                    .header("Cookie", XSRF_COOKIE + token)
                    .header("X-XSRF-TOKEN", token)
                    .build(),
                BodyHandlers.ofString()));

    assertUnreadableBody(answer, "POST /api/log/error, an empty body");
  }

  /** The internal API's controllers are under the same advice, on their own port. */
  @Test
  void onTheInternalPortAMalformedBodyIsABadRequestWithoutTheParsersText()
      throws IOException, InterruptedException {
    final int internalPort = environment.getRequiredProperty("internal.api.port", Integer.class);
    final Answer answer =
        Answer.of(
            HTTP.send(
                postJson(internalPort, "/internalapi/unanswered-communication", MALFORMED_JSON)
                    .build(),
                BodyHandlers.ofString()));

    assertUnreadableBody(
        answer,
        "POST /internalapi/unanswered-communication on the internal port, a malformed body");
  }

  /** A GET with the {@code Accept}, logged in through the fake login with its session's cookies. */
  private Answer loggedInGet(String path, String accept) throws IOException, InterruptedException {
    final HttpResponse<String> login = new WebcertClient().fakeLogIn(port, HSA_ID, UNIT_ID);
    assertThat(login.statusCode()).as("the fake login").isEqualTo(204);
    final String cookies =
        String.join(
            "; ",
            login.headers().allValues("Set-Cookie").stream()
                .map(cookie -> cookie.substring(0, endOfValue(cookie)))
                .toList());
    return Answer.of(
        HTTP.send(
            HttpRequest.newBuilder(uri(port, path))
                .header("Cookie", cookies)
                .header("Accept", accept)
                .build(),
            BodyHandlers.ofString()));
  }

  private String xsrfToken() throws IOException, InterruptedException {
    return HTTP
        .send(HttpRequest.newBuilder(uri(port, "/")).build(), BodyHandlers.ofString())
        .headers()
        .allValues("Set-Cookie")
        .stream()
        .filter(cookie -> cookie.startsWith(XSRF_COOKIE))
        .map(cookie -> cookie.substring(XSRF_COOKIE.length(), endOfValue(cookie)))
        .findFirst()
        .orElseThrow();
  }

  private static HttpRequest.Builder postJson(int port, String path, String json) {
    return HttpRequest.newBuilder(uri(port, path))
        .header("Content-Type", "application/json")
        .header("Accept", "application/json")
        .POST(BodyPublishers.ofString(json));
  }

  private static URI uri(int port, String path) {
    return URI.create("http://localhost:" + port + path);
  }

  private static int endOfValue(String setCookie) {
    final int attributes = setCookie.indexOf(';');
    return attributes < 0 ? setCookie.length() : attributes;
  }

  private static List<String> jsonKeys(String json) {
    final Matcher key = JSON_KEY.matcher(json);
    return key.results().map(found -> found.group(1)).toList();
  }

  private static void assertSentTo(Answer answer, String page, String request) {
    assertThat(answer.status()).as("the status of %s: %s", request, answer).isEqualTo(302);
    assertThat(answer.header("location"))
        .as("where %s is sent: %s", request, answer)
        .endsWith(page);
  }

  /** The firewall's 400 as Spring Boot's JSON, with exactly its four keys. */
  private static void assertBootsJsonBadRequest(Answer answer, String request) {
    assertThat(answer.status()).as("the status of %s: %s", request, answer).isEqualTo(400);
    assertThat(answer.header("content-type"))
        .as("the content type of %s: %s", request, answer)
        .startsWith("application/json");
    assertThat(jsonKeys(answer.body()))
        .as("the JSON keys of %s: %s", request, answer)
        .containsExactlyInAnyOrder("timestamp", "status", "error", "path");
  }

  /** Tomcat's own 400 page, with no {@code Location}. */
  private static void assertTomcatsBadRequestPage(Answer answer, String request) {
    assertThat(answer.status()).as("the status of %s: %s", request, answer).isEqualTo(400);
    assertThat(answer.header("location")).as("where %s is sent: %s", request, answer).isNull();
    assertThat(answer.body()).as("the body of %s", request).contains("HTTP Status 400");
  }

  /**
   * A 400 with the advice's fixed answer, and nothing else: not the parser's text, nor Spring's
   * text for a missing body, which names the controller method's signature.
   */
  private static void assertUnreadableBody(Answer answer, String request) {
    assertThat(answer.status()).as("the status of %s: %s", request, answer).isEqualTo(400);
    assertThat(answer.body()).as("the body of %s", request).isEqualTo(UNREADABLE_BODY_JSON);
  }

  /** The header has the one value: none, another or a second one fails, naming the request. */
  private static void assertHeader(Answer answer, String request, String header, String value) {
    assertThat(answer.header(header))
        .as("the %s of %s: %s", header, request, answer)
        .isEqualTo(value);
  }

  private static void assertFrames(Answer answer, String request, Frames frames) {
    assertHeader(answer, request, X_FRAME_OPTIONS, frames.xFrameOptions());
    assertHeader(answer, request, CONTENT_SECURITY_POLICY, frames.frameAncestors());
  }

  private static void assertNotFoundWithAnEmptyBody(Answer answer, String request) {
    assertThat(answer.status()).as("the status of %s: %s", request, answer).isEqualTo(404);
    assertThat(answer.header("location")).as("where %s is sent: %s", request, answer).isNull();
    assertThat(answer.body()).as("the body of %s", request).isEmpty();
  }

  /**
   * A GET written byte for byte on a socket to the port, with the headers, so that no client
   * normalises the path.
   */
  private static Answer raw(int port, String path, Map<String, String> headers) throws IOException {
    return raw(port, THE_SUITES_HOST.formatted(port), path, headers);
  }

  /** {@link #raw(int, String, Map)} with the {@code Host} the client sends. */
  private static Answer raw(int port, String host, String path, Map<String, String> headers)
      throws IOException {
    final StringBuilder request =
        new StringBuilder("GET " + path + " HTTP/1.1\r\nHost: " + host + "\r\n");
    headers.forEach(
        (name, value) -> request.append(name).append(": ").append(value).append("\r\n"));
    request.append("Connection: close\r\n\r\n");
    try (Socket socket = new Socket("localhost", port)) {
      socket.setSoTimeout(15_000);
      final OutputStream out = socket.getOutputStream();
      out.write(request.toString().getBytes(ISO_8859_1));
      out.flush();
      final ByteArrayOutputStream all = new ByteArrayOutputStream();
      socket.getInputStream().transferTo(all);
      return Answer.parse(all.toString(ISO_8859_1));
    }
  }

  /**
   * Who may frame a response: its {@code X-Frame-Options} and its CSP's {@code frame-ancestors}.
   */
  private record Frames(String xFrameOptions, String frameAncestors) {}

  /** A response's status, its headers by lower-case name, and its body. */
  private record Answer(int status, Map<String, String> headers, String body) {

    String header(String name) {
      return headers.get(name);
    }

    static Answer of(HttpResponse<String> response) {
      final Map<String, String> headers = new LinkedHashMap<>();
      response
          .headers()
          .map()
          .forEach((name, values) -> headers.put(name.toLowerCase(), String.join(", ", values)));
      return new Answer(response.statusCode(), headers, response.body());
    }

    /** The response as read off the socket, its body de-chunked and decoded as UTF-8. */
    static Answer parse(String text) {
      final int endOfHead = text.indexOf("\r\n\r\n");
      final String head = endOfHead < 0 ? text : text.substring(0, endOfHead);
      final String rawBody = endOfHead < 0 ? "" : text.substring(endOfHead + 4);
      final String[] lines = head.split("\r\n");
      final Map<String, String> headers = new LinkedHashMap<>();
      for (int i = 1; i < lines.length; i++) {
        final int colon = lines[i].indexOf(':');
        if (colon > 0) {
          headers.merge(
              lines[i].substring(0, colon).trim().toLowerCase(),
              lines[i].substring(colon + 1).trim(),
              (first, second) -> first + ", " + second);
        }
      }
      final String body =
          "chunked".equalsIgnoreCase(headers.get("transfer-encoding")) ? dechunk(rawBody) : rawBody;
      return new Answer(
          Integer.parseInt(lines[0].split(" ")[1]),
          headers,
          new String(body.getBytes(ISO_8859_1), UTF_8));
    }

    private static String dechunk(String chunked) {
      final StringBuilder out = new StringBuilder();
      int at = 0;
      while (at < chunked.length()) {
        final int endOfSize = chunked.indexOf("\r\n", at);
        final int size =
            endOfSize < 0
                ? 0
                : Integer.parseInt(chunked.substring(at, endOfSize).split(";")[0].trim(), 16);
        if (size == 0) {
          break;
        }
        out.append(chunked, endOfSize + 2, Math.min(chunked.length(), endOfSize + 2 + size));
        at = endOfSize + 2 + size + 2;
      }
      return out.toString();
    }

    @Override
    public String toString() {
      final String flat = body.replaceAll("\\s+", " ");
      return "status="
          + status
          + " content-type="
          + header("content-type")
          + " location="
          + header("location")
          + " body="
          + (flat.length() > 160 ? flat.substring(0, 160) + "..." : flat);
    }
  }
}
