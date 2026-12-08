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

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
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
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import se.inera.intyg.webcert.integrationtest.support.IntegrationTest;
import se.inera.intyg.webcert.integrationtest.support.WebcertClient;

/**
 * The Webcert frontend served from the jar on the application port, as nginx serves it from
 * webcert-frontend, to a client that is not logged in: the bundle's files, and the app's {@code
 * index.html} for every other GET outside the backend paths that no file answers. A backend path
 * keeps its 404 and its login, a missing asset is a 404, and the SOAP and internal ports do not
 * serve the frontend.
 *
 * <p>The headers nginx sets, the jar sets per path class: the app and its files may be framed by no
 * one and the backend's paths by the same origin only; HSTS on a request the ingress marks https;
 * one {@code Referrer-Policy} and one {@code Permissions-Policy}; the hashed assets cached for a
 * year and nothing else cached.
 *
 * <p>A GET or a HEAD of one of the bundle's files, under {@code /assets/} or in its root but {@code
 * index.html}, sets no cookie and leaves a logged-in user's session in Redis as it was; the app,
 * {@code index.html} and every client route, sets the {@code XSRF-TOKEN} cookie its first API call
 * needs, and a page load touches the session.
 *
 * <p>A HEAD of the frontend's paths needs no login, as their GET, and is answered without the body.
 * It carries its GET's headers, {@code /}'s HEAD among them, and {@code /} is answered as {@code
 * /index.html} is.
 *
 * <p>A browser without the {@code WEBCERT_BUILD} cookie is told to clear its cache, once: the
 * application port's answer carries {@code Clear-Site-Data: "cache"} and sets the cookie to the
 * bundle's build. A browser with the cookie, whatever build it names, is never told again. The
 * bundle's files, which fill that cache, and the other ports never carry either.
 *
 * <p>Every answer on the application port but a bundle file's names the bundle's build in {@code
 * Webcert-Build}, with the cookie or without, so that a tab left open on another build learns it.
 */
@IntegrationTest
class SpaServingIT {

  private static final String HSA_ID = "TSTNMT2321000156-DRAA";
  private static final String UNIT_ID = "TSTNMT2321000156-ALMC";

  /** Where the application port sends a client that is not logged in, when a login is needed. */
  private static final String ERROR_PAGE = "/error?reason=auth-exception-resource";

  /** What only the app's {@code index.html} has: the element the app renders into. */
  private static final String THE_APP = "<div id=\"root\">";

  private static final String XSRF_COOKIE = "XSRF-TOKEN=";
  private static final String BUILD_COOKIE = "WEBCERT_BUILD=";
  private static final String SESSION_COOKIE = "SESSION=";

  /** Spring Session's hash of a session in Redis, under the session's id. */
  private static final String SESSION_KEY = "spring:session:sessions:";

  private static final byte[] LAST_ACCESSED_TIME = "lastAccessedTime".getBytes(UTF_8);

  private static final Pattern SCRIPT_FROM_ASSETS =
      Pattern.compile("<script[^>]*\\ssrc=\"(/assets/[^\"]+)\"");

  /**
   * Every script {@code index.html} loads from {@code /assets/}: the module entry and the legacy
   * polyfills by {@code src}, and the legacy entry, which the legacy plugin's loader reads, by
   * {@code data-src}.
   */
  private static final Pattern SCRIPTS_THE_APP_LOADS =
      Pattern.compile("\\s(?:src|data-src)=\"(/assets/[^\"]+\\.js)\"");

  /**
   * The ids of two of the welcome page's mock users, the first in its list and Tolvan Tolvanson.
   */
  private static final List<String> MOCK_USER_IDS =
      List.of("TSTNMT2321000156-DRAA", "191212121212");

  private static final Pattern SWAGGER_UI_WEBJAR =
      Pattern.compile("(/webjars/swagger-ui/[^/]+/index\\.html)$");

  /** Where the entry point sends a client that is not logged in from the maillink. */
  private static final String SAML_LOGIN = "/saml2/authenticate/";

  private static final String CONTENT_TYPE = "Content-Type";
  private static final String ACCEPT = "Accept";
  private static final String APPLICATION_JSON = "application/json";
  private static final String CONTENT_LENGTH = "Content-Length";
  private static final String X_FRAME_OPTIONS = "X-Frame-Options";
  private static final String CONTENT_SECURITY_POLICY = "Content-Security-Policy";
  private static final String CACHE_CONTROL = "Cache-Control";
  private static final String STRICT_TRANSPORT_SECURITY = "Strict-Transport-Security";
  private static final String REFERRER_POLICY = "Referrer-Policy";
  private static final String PERMISSIONS_POLICY = "Permissions-Policy";
  private static final String X_FORWARDED_PROTO = "X-Forwarded-Proto";
  private static final String CLEAR_SITE_DATA = "Clear-Site-Data";
  private static final String WEBCERT_BUILD = "Webcert-Build";

  /** The build the frontend's build writes into the bundle's {@code index.html}. */
  private static final Pattern BUILD_META =
      Pattern.compile("<meta name=\"webcert-build\" content=\"([^\"]+)\"");

  /** The {@code Accept} a browser sends on a page navigation. */
  private static final String BROWSER_ACCEPT =
      "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8";

  /** The {@code User-Agent} a browser sends, without which a launch does not reach the login. */
  private static final String BROWSER_USER_AGENT =
      "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36";

  /** Spring Security's default HSTS, nginx's value. */
  private static final String HSTS = "max-age=31536000 ; includeSubDomains";

  /** The features a Webcert document and the frames in it may use: nginx sends no such header. */
  private static final String THE_PERMISSIONS_POLICY =
      "camera=(), geolocation=(), payment=(), usb=(), fullscreen=(self)";

  private static final HttpClient HTTP =
      HttpClient.newBuilder().followRedirects(Redirect.NEVER).build();

  private final WebcertClient anonymous = new WebcertClient();
  private final Environment environment;
  private final RedisConnectionFactory redisConnectionFactory;

  @LocalServerPort private int port;

  SpaServingIT(
      @Autowired Environment environment,
      @Autowired RedisConnectionFactory redisConnectionFactory) {
    this.environment = environment;
    this.redisConnectionFactory = redisConnectionFactory;
  }

  @Test
  void theBundlesFilesAreServedWithoutALogin() throws IOException {
    assertThat(List.of("/index.html", "/manifest.json", assetTheIndexNames()))
        .allSatisfy(
            path ->
                assertThat(anonymous.get(port, path).statusCode())
                    .as("the status of GET %s", path)
                    .isEqualTo(200));
  }

  /** A file is served as itself: the manifest is not the app, and {@code index.html} is. */
  @Test
  void theBundlesFilesAreThemselves() throws IOException, InterruptedException {
    assertThat(anonymous.get(port, "/manifest.json").body())
        .as("the body of GET /manifest.json")
        .doesNotContain(THE_APP);
    assertThat(anonymous.get(port, "/index.html").body())
        .as("the body of GET /index.html")
        .contains(THE_APP);
  }

  /**
   * The welcome page's mock users are in none of the scripts every visitor's page loads: they load
   * with the welcome page, in a chunk of its own.
   */
  @Test
  void theScriptsTheAppLoadsCarryNoMockUser() throws IOException, InterruptedException {
    final List<String> scripts =
        SCRIPTS_THE_APP_LOADS
            .matcher(anonymous.get(port, "/index.html").body())
            .results()
            .map(script -> script.group(1))
            .toList();

    // Three, the legacy entry among them: it is named by data-src alone, so a pattern that misses
    // data-src finds two and leaves that script unchecked.
    assertThat(scripts)
        .as("the scripts index.html loads from /assets/")
        .hasSize(3)
        .anySatisfy(script -> assertThat(script).startsWith("/assets/index-legacy-"))
        .allSatisfy(
            script -> {
              final HttpResponse<String> response = anonymous.get(port, script);
              assertThat(response.statusCode()).as("the status of GET %s", script).isEqualTo(200);
              assertThat(MOCK_USER_IDS.stream().filter(response.body()::contains))
                  .as("the mock users in the body of GET %s", script)
                  .isEmpty();
            });
  }

  @Test
  void aMissingAssetIsNotFoundAndNotTheApp() throws IOException, InterruptedException {
    assertNotFoundAndNotTheApp(anonymous.get(port, "/assets/missing.js"), "GET /assets/missing.js");
  }

  @Test
  void everyOtherGetOutsideTheBackendGetsTheApp() {
    assertThat(
            List.of(
                "/",
                "/certificate/abc/sign/err",
                "/welcome",
                "/welcome.html",
                "/error.jsp",
                "/register/step-2",
                "/no-such-page",
                "/apiary"))
        .allSatisfy(path -> assertIsTheApp(anonymous.get(port, path), "GET " + path));
  }

  /** The app's error route, which the backend's redirects send the browser to, is the app's. */
  @Test
  void theErrorRouteIsTheApps() throws IOException, InterruptedException {
    assertIsTheApp(
        anonymous.get(port, "/error?reason=login.failed"), "GET /error?reason=login.failed");
  }

  /**
   * Backend paths no controller scan sees as well as one it does: the maillink, springdoc's API
   * docs and its UI, Spring Boot's webjars, nginx's other two, and the web client API.
   */
  @Test
  void aBackendGetStillNeedsALogin() throws IOException {
    assertThat(
            List.of(
                "/api/user",
                "/maillink/intyg/x/y",
                "/v3/api-docs",
                "/swagger-ui.html",
                "/swagger-ui/index.html",
                swaggerUiInItsWebjar(),
                "/v1/x",
                "/fake/x"))
        .allSatisfy(path -> assertSentToTheErrorPage(anonymous.get(port, path), "GET " + path));
  }

  /** The entry point's maillink, under {@code web}, still sends the browser to the SAML login. */
  @Test
  void theEntryPointsMaillinkStillNeedsALogin() throws IOException, InterruptedException {
    final HttpResponse<String> response = anonymous.get(port, "/web/maillink/x");

    assertThat(response.statusCode()).as("the status of GET /web/maillink/x").isEqualTo(302);
    assertThat(response.headers().firstValue("Location"))
        .as("where GET /web/maillink/x is sent")
        .hasValueSatisfying(location -> assertThat(location).contains(SAML_LOGIN));
  }

  /**
   * A CSRF refusal and an authorization refusal are the same redirect, so the token is shown to
   * pass CSRF first: the same cookie and header on a POST that needs no login and is CSRF-checked,
   * the client log's, are not refused. The POST outside the backend can then be refused only by the
   * authorization rule.
   */
  @Test
  void aPostOutsideTheBackendStillNeedsALogin() throws IOException, InterruptedException {
    final Optional<String> token =
        anonymous.get(port, "/").headers().allValues("Set-Cookie").stream()
            .filter(cookie -> cookie.startsWith(XSRF_COOKIE))
            .map(cookie -> cookie.substring(XSRF_COOKIE.length(), endOfValue(cookie)))
            .findFirst();
    assertThat(token).as("the XSRF-TOKEN cookie GET / sets").isPresent();

    final HttpResponse<String> control =
        postWithToken("/api/log/error", token.get(), "{\"message\":\"SpaServingIT\"}");
    assertThat(control.statusCode())
        .as("the status of POST /api/log/error with the token, the control")
        .isNotEqualTo(302);

    assertSentToTheErrorPage(
        postWithToken("/no-such-page", token.get(), "{}"), "POST /no-such-page");
  }

  @Test
  void anUnknownBackendPathIsNotFoundAndNotTheApp() throws IOException, InterruptedException {
    assertNotFoundAndNotTheApp(
        loggedIn().get(port, "/api/no-such-endpoint"), "GET /api/no-such-endpoint, logged in");
  }

  @ParameterizedTest(name = "on {0}")
  @ValueSource(strings = {"internal.api.port", "soap.port", "local.management.port"})
  void theFrontendIsNotServedOnAnotherPort(String portProperty) throws IOException {
    final int otherPort = environment.getRequiredProperty(portProperty, Integer.class);

    assertThat(List.of("/", assetTheIndexNames()))
        .allSatisfy(
            path -> {
              final HttpResponse<String> response = anonymous.get(otherPort, path);
              assertThat(response.statusCode())
                  .as("the status of GET %s on %s", path, portProperty)
                  .isEqualTo(404);
              assertThat(response.body())
                  .as("the body of GET %s on %s", path, portProperty)
                  .isEmpty();
            });
  }

  /**
   * The internal port lets {@code /internalapi} in, so an unmapped path there must not get the app.
   */
  @Test
  void anUnmappedInternalApiPathIsNotFoundAndNotTheApp() throws IOException, InterruptedException {
    final int internalPort = environment.getRequiredProperty("internal.api.port", Integer.class);

    assertNotFoundAndNotTheApp(
        anonymous.get(internalPort, "/internalapi/nope"),
        "GET /internalapi/nope on the internal port");
  }

  /** The app and its files may be framed by no one, as nginx's {@code location /} said. */
  @Test
  void theAppAndItsAssetsMayBeFramedByNoOne() throws IOException {
    assertThat(List.of("/", "/index.html", assetTheIndexNames()))
        .allSatisfy(
            path -> {
              final String request = "GET " + path;
              final HttpResponse<String> response = anonymous.get(port, path);
              assertOnlyValue(response, request, X_FRAME_OPTIONS, "DENY");
              assertOnlyValue(response, request, CONTENT_SECURITY_POLICY, "frame-ancestors 'none'");
            });
  }

  /**
   * The backend's paths may be framed by the same origin only, as nginx's proxied block said: the
   * app's print iframe frames the pdf.
   */
  @Test
  void theBackendsPathsMayBeFramedByTheSameOriginOnly() throws IOException, InterruptedException {
    final WebcertClient loggedIn = loggedIn();

    assertThat(List.of("/api/user", "/moduleapi/intyg/lisjp/no-such-id/pdf"))
        .allSatisfy(
            path -> {
              final String request = "GET " + path + ", logged in";
              final HttpResponse<String> response = loggedIn.get(port, path);
              assertOnlyValue(response, request, X_FRAME_OPTIONS, "SAMEORIGIN");
              assertOnlyValue(response, request, CONTENT_SECURITY_POLICY, "frame-ancestors 'self'");
            });
  }

  /** A hashed asset never changes under its name, so a browser keeps it for a year. */
  @Test
  void anAssetIsCachedForAYear() throws IOException, InterruptedException {
    final String asset = assetTheIndexNames();
    final String request = "GET " + asset;
    final HttpResponse<String> response = anonymous.get(port, asset);

    assertThat(response.statusCode()).as("the status of %s", request).isEqualTo(200);
    assertOnlyValue(response, request, CACHE_CONTROL, "max-age=31536000, public, immutable");
    assertNoHeader(response, request, "Pragma");
    assertNoHeader(response, request, "Expires");
  }

  /** The app and the public root files keep their names across deploys, so none is cached. */
  @Test
  void theAppAndThePublicRootFilesAreNotCached() {
    assertThat(List.of("/", "/index.html", "/manifest.json"))
        .allSatisfy(
            path ->
                assertThat(anonymous.get(port, path).headers().firstValue(CACHE_CONTROL).orElse(""))
                    .as("the %s of GET %s", CACHE_CONTROL, path)
                    .contains("no-store"));
  }

  /** The ingress marks a request https with {@code X-Forwarded-Proto}, as nginx does today. */
  @Test
  void bothClassesCarryHstsOnARequestTheIngressMarksHttps()
      throws IOException, InterruptedException {
    assertOnlyValue(
        anonymous.get(port, "/", X_FORWARDED_PROTO, "https"),
        "GET /, X-Forwarded-Proto: https",
        STRICT_TRANSPORT_SECURITY,
        HSTS);
    assertOnlyValue(
        loggedIn().get(port, "/api/user", X_FORWARDED_PROTO, "https"),
        "GET /api/user, logged in, X-Forwarded-Proto: https",
        STRICT_TRANSPORT_SECURITY,
        HSTS);
  }

  @Test
  void aPlainHttpRequestCarriesNoHsts() throws IOException, InterruptedException {
    assertNoHeader(anonymous.get(port, "/"), "GET /", STRICT_TRANSPORT_SECURITY);
    assertNoHeader(
        loggedIn().get(port, "/api/user"), "GET /api/user, logged in", STRICT_TRANSPORT_SECURITY);
  }

  @Test
  void bothClassesCarryTheReferrerPolicy() throws IOException, InterruptedException {
    assertOnlyValue(
        anonymous.get(port, "/"), "GET /", REFERRER_POLICY, "strict-origin-when-cross-origin");
    assertOnlyValue(
        loggedIn().get(port, "/api/user"),
        "GET /api/user, logged in",
        REFERRER_POLICY,
        "strict-origin-when-cross-origin");
  }

  /**
   * The app and a backend path, through the main chain, and a bundle file, through the bundle
   * files' chain, each carry the one {@code Permissions-Policy}.
   */
  @Test
  void everyClassCarriesThePermissionsPolicy() throws IOException, InterruptedException {
    final String asset = assetTheIndexNames();

    assertOnlyValue(anonymous.get(port, "/"), "GET /", PERMISSIONS_POLICY, THE_PERMISSIONS_POLICY);
    assertOnlyValue(
        anonymous.get(port, asset), "GET " + asset, PERMISSIONS_POLICY, THE_PERMISSIONS_POLICY);
    assertOnlyValue(
        loggedIn().get(port, "/api/user"),
        "GET /api/user, logged in",
        PERMISSIONS_POLICY,
        THE_PERMISSIONS_POLICY);
  }

  static Stream<Arguments> aLoginCsrfOrLaunchRedirectCarriesTheReferrerPolicy() {
    final List<String> json = List.of(CONTENT_TYPE, APPLICATION_JSON);
    return Stream.of(
        arguments(
            "entry-api", "GET", "/api/user", false, List.of(ACCEPT, BROWSER_ACCEPT), ERROR_PAGE),
        arguments(
            "entry-api-https",
            "GET",
            "/api/user",
            false,
            List.of(ACCEPT, BROWSER_ACCEPT, X_FORWARDED_PROTO, "https"),
            ERROR_PAGE),
        arguments("csrf", "POST", "/api/log/error", false, json, ERROR_PAGE),
        arguments("csrf-logged-in", "POST", "/api/user/preferences", true, json, ERROR_PAGE),
        arguments(
            "launch",
            "GET",
            "/visa/intyg/x",
            false,
            List.of(ACCEPT, BROWSER_ACCEPT, "User-Agent", BROWSER_USER_AGENT),
            SAML_LOGIN + "siths"));
  }

  /**
   * The redirects the chain answers before any controller: the entry point's to the login error
   * page, a CSRF refusal's, a POST without the token, anonymous or logged in, and a launch's to the
   * SAML login. Each carries the one {@code Referrer-Policy}, which the chain writes on its commit.
   */
  @ParameterizedTest(name = "{0}")
  @MethodSource
  void aLoginCsrfOrLaunchRedirectCarriesTheReferrerPolicy(
      String label,
      String method,
      String path,
      boolean loggedIn,
      List<String> headers,
      String location)
      throws IOException, InterruptedException {
    final HttpRequest.Builder builder =
        HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
            .headers(headers.toArray(String[]::new))
            .method(
                method,
                "POST".equals(method) ? BodyPublishers.ofString("{}") : BodyPublishers.noBody());
    if (loggedIn) {
      builder.header("Cookie", loggedInWithItsSession().cookies());
    }
    final HttpResponse<String> response = HTTP.send(builder.build(), BodyHandlers.ofString());
    final String request = method + " " + path + (loggedIn ? ", logged in" : "") + ", " + label;

    assertSentTo(location, response, request);
    assertOnlyValue(response, request, REFERRER_POLICY, "strict-origin-when-cross-origin");
  }

  /** The backend's answers are cached by no one, as Spring Security sends by default. */
  @Test
  void theBackendsPathsAreNotCached() throws IOException, InterruptedException {
    assertOnlyValue(
        loggedIn().get(port, "/api/user"),
        "GET /api/user, logged in",
        CACHE_CONTROL,
        "no-cache, no-store, max-age=0, must-revalidate");
  }

  /**
   * The bundle's files need no session and no CSRF token, so their answers set neither cookie; a
   * file added to the bundle's root and not to {@code SpaPaths}' root files would.
   */
  @Test
  void theBundlesFilesSetNoCookie() throws IOException {
    assertThat(theBundlesFiles())
        .allSatisfy(
            path -> {
              final String request = "GET " + path;
              final HttpResponse<String> response = anonymous.get(port, path);
              assertThat(response.statusCode()).as("the status of %s", request).isEqualTo(200);
              assertNoHeader(response, request, "Set-Cookie");
            });
  }

  /** The app's first API call needs the {@code XSRF-TOKEN} cookie, which its page load sets. */
  @Test
  void theAppSetsTheXsrfCookie() {
    assertThat(List.of("/", "/index.html", "/certificate/abc"))
        .allSatisfy(
            path ->
                assertThat(anonymous.get(port, path).headers().allValues("Set-Cookie"))
                    .as("the Set-Cookie of GET %s", path)
                    .anySatisfy(cookie -> assertThat(cookie).startsWith(XSRF_COOKIE)));
  }

  /**
   * The login's {@code SESSION} cookie has no {@code Domain} attribute, so a browser sends it to
   * Webcert's own host only and to no other host under the same domain.
   */
  @Test
  void theSessionCookieIsHostOnly() throws IOException, InterruptedException {
    final HttpResponse<String> login = new WebcertClient().fakeLogIn(port, HSA_ID, UNIT_ID);
    assertThat(login.statusCode()).as("the fake login").isEqualTo(204);

    assertThat(login.headers().allValues("Set-Cookie"))
        .as("the SESSION Set-Cookie of the fake login")
        .filteredOn(setCookie -> setCookie.startsWith(SESSION_COOKIE))
        .isNotEmpty()
        .allSatisfy(
            setCookie ->
                assertThat(setCookie)
                    .as("the attributes of %s", setCookie)
                    .doesNotContainPattern("(?i);\\s*Domain="));
  }

  @Test
  void aBundleFileLeavesTheSessionAlone() throws IOException, InterruptedException {
    final LoggedIn user = loggedInWithItsSession();

    assertThat(theBundlesFiles())
        .allSatisfy(
            path -> {
              final String request = "GET " + path + ", logged in";
              final byte[] before = lastAccessedTime(user.sessionId());
              assertThat(user.client().get(port, path).statusCode())
                  .as("the status of %s", request)
                  .isEqualTo(200);
              assertThat(lastAccessedTime(user.sessionId()))
                  .as("the session's lastAccessedTime after %s", request)
                  .isEqualTo(before);
            });
  }

  /** A page load is the user's activity, and renews the session as before. */
  @Test
  void aPageLoadStillTouchesTheSession() throws IOException, InterruptedException {
    final LoggedIn user = loggedInWithItsSession();
    final String request = "GET /certificate/abc, logged in";
    final byte[] before = lastAccessedTime(user.sessionId());

    assertThat(user.client().get(port, "/certificate/abc").statusCode())
        .as("the status of %s", request)
        .isEqualTo(200);
    assertThat(lastAccessedTime(user.sessionId()))
        .as("the session's lastAccessedTime after %s", request)
        .isNotEqualTo(before);
  }

  /** The bundle's files are served by a chain of their own, which must still write HSTS. */
  @Test
  void aBundleFileStillCarriesHsts() throws IOException {
    assertThat(List.of(assetTheIndexNames(), "/manifest.json"))
        .allSatisfy(
            path -> {
              assertOnlyValue(
                  anonymous.get(port, path, X_FORWARDED_PROTO, "https"),
                  "GET " + path + ", X-Forwarded-Proto: https",
                  STRICT_TRANSPORT_SECURITY,
                  HSTS);
              assertNoHeader(anonymous.get(port, path), "GET " + path, STRICT_TRANSPORT_SECURITY);
            });
  }

  /**
   * The app's HEAD needs no login, as its GET: it has the GET's type and length, and sets the
   * {@code XSRF-TOKEN} cookie as the GET does. The client reads no body of a HEAD.
   */
  @Test
  void anAnonymousHeadOfTheAppIsAnsweredAsItsGet() {
    assertThat(List.of("/", "/index.html", "/certificate/abc"))
        .allSatisfy(
            path -> {
              final String request = "HEAD " + path;
              final HttpResponse<String> head = head(path);
              final HttpResponse<String> get = anonymous.get(port, path);
              assertThat(head.statusCode()).as("the status of %s", request).isEqualTo(200);
              assertSameHeader(head, get, request, CONTENT_TYPE);
              assertSameHeader(head, get, request, CONTENT_LENGTH);
              assertThat(head.headers().allValues("Set-Cookie"))
                  .as("the Set-Cookie of %s", request)
                  .anySatisfy(cookie -> assertThat(cookie).startsWith(XSRF_COOKIE));
            });
  }

  /** The app's HEAD carries its GET's frame and cache headers, {@code /}'s among them. */
  @Test
  void anAnonymousHeadOfTheAppCarriesItsGetsFrameAndCacheHeaders() {
    assertThat(List.of("/", "/index.html", "/certificate/abc"))
        .allSatisfy(
            path -> {
              final String request = "HEAD " + path;
              final HttpResponse<String> head = head(path);
              final HttpResponse<String> get = anonymous.get(port, path);
              assertThat(head.statusCode()).as("the status of %s", request).isEqualTo(200);
              assertSameHeader(head, get, request, X_FRAME_OPTIONS);
              assertSameHeader(head, get, request, CONTENT_SECURITY_POLICY);
              assertSameHeader(head, get, request, CACHE_CONTROL);
            });
  }

  /** The app's HEAD on a request the ingress marks https carries HSTS, as its GET does. */
  @Test
  void anAnonymousHeadOfTheAppMarkedHttpsCarriesHsts() {
    assertThat(List.of("/", "/index.html", "/certificate/abc"))
        .allSatisfy(
            path -> {
              final String request = "HEAD " + path + ", X-Forwarded-Proto: https";
              final HttpResponse<String> head = head(path, X_FORWARDED_PROTO, "https");
              final HttpResponse<String> get =
                  anonymous.get(port, path, X_FORWARDED_PROTO, "https");
              assertThat(head.statusCode()).as("the status of %s", request).isEqualTo(200);
              assertOnlyValue(head, request, STRICT_TRANSPORT_SECURITY, HSTS);
              assertSameHeader(head, get, request, STRICT_TRANSPORT_SECURITY);
            });
  }

  /**
   * {@code /} is answered as {@code /index.html} is: the same status, 200, type and body, without
   * an {@code Accept} and with one that names JSON alone. Spring Boot's welcome page, which
   * forwards {@code /} to {@code index.html}, answered it with a type of its own, and the JSON one
   * with a 406.
   */
  @Test
  void theAppsRootIsItsIndexHtml() throws IOException, InterruptedException {
    assertTheRootIsItsIndexHtml(anonymous.get(port, "/"), anonymous.get(port, "/index.html"), "");
    assertTheRootIsItsIndexHtml(
        anonymous.get(port, "/", ACCEPT, APPLICATION_JSON),
        anonymous.get(port, "/index.html", ACCEPT, APPLICATION_JSON),
        ", " + ACCEPT + ": " + APPLICATION_JSON);
  }

  /** A bundle file's HEAD goes through the bundle files' chain, as its GET: it sets no cookie. */
  @Test
  void anAnonymousHeadOfABundleFileIsAnsweredAsItsGetWithoutACookie() throws IOException {
    assertThat(theBundlesFiles())
        .allSatisfy(
            path -> {
              final String request = "HEAD " + path;
              final HttpResponse<String> head = head(path);
              final HttpResponse<String> get = anonymous.get(port, path);
              assertThat(head.statusCode()).as("the status of %s", request).isEqualTo(200);
              assertSameHeader(head, get, request, CONTENT_LENGTH);
              assertSameHeader(head, get, request, CACHE_CONTROL);
              assertNoHeader(head, request, "Set-Cookie");
            });
  }

  /** Only HEAD joins GET, and only outside the backend. */
  @Test
  void aBackendHeadAndAnOptionsStillNeedALogin() throws IOException, InterruptedException {
    assertSentToTheErrorPage(head("/api/user"), "HEAD /api/user");
    assertSentToTheErrorPage(
        HTTP.send(
            HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/"))
                .method("OPTIONS", BodyPublishers.noBody())
                .build(),
            BodyHandlers.ofString()),
        "OPTIONS /");
  }

  @Test
  void aHeadOfABundleFileLeavesTheSessionAlone() throws IOException, InterruptedException {
    final LoggedIn user = loggedInWithItsSession();
    final String asset = assetTheIndexNames();
    final String request = "HEAD " + asset + ", logged in";
    final byte[] before = lastAccessedTime(user.sessionId());

    assertThat(head(asset, "Cookie", user.cookies()).statusCode())
        .as("the status of %s", request)
        .isEqualTo(200);
    assertThat(lastAccessedTime(user.sessionId()))
        .as("the session's lastAccessedTime after %s", request)
        .isEqualTo(before);
  }

  /**
   * A browser without the build's cookie, a first visit or one from before the cookie, is told to
   * clear its cache on the app's page, on an API call and on the login redirect alike, and is given
   * the cookie for a year.
   */
  @Test
  void aFirstRequestClearsTheCacheAndSetsTheBuild() throws IOException {
    final String build = theBundlesBuild();

    assertThat(List.of("/", "/api/user"))
        .allSatisfy(
            path -> {
              final String request = "GET " + path;
              final HttpResponse<String> response = anonymous.get(port, path);
              assertOnlyValue(response, request, CLEAR_SITE_DATA, "\"cache\"");
              assertThat(response.headers().allValues("Set-Cookie"))
                  .as("the Set-Cookie of %s", request)
                  .filteredOn(cookie -> cookie.startsWith(BUILD_COOKIE))
                  .singleElement()
                  .satisfies(
                      cookie ->
                          assertThat(cookie)
                              .startsWith(BUILD_COOKIE + build + ";")
                              .contains("Path=/", "Max-Age=31536000", "HttpOnly"));
            });
  }

  /** A browser that has the cookie keeps its cache, the bundle's build or an older one. */
  @Test
  void aRequestWithTheCookieIsNotCleared() throws IOException, InterruptedException {
    final List<String> cookies =
        List.of(BUILD_COOKIE + theBundlesBuild(), BUILD_COOKIE + "0123456789abcdef");

    for (final String path : List.of("/", "/api/user")) {
      for (final String cookie : cookies) {
        final String request = "GET " + path + ", with " + cookie;
        final HttpResponse<String> response = anonymous.get(port, path, "Cookie", cookie);
        assertNoHeader(response, request, CLEAR_SITE_DATA);
        assertNoBuildCookie(response, request);
      }
    }
  }

  /** The app's page and its API name the build, to a browser with the cookie or without. */
  @Test
  void theAppAndItsApiSendTheBuild() throws IOException, InterruptedException {
    final String build = theBundlesBuild();

    for (final String path : List.of("/", "/api/user")) {
      assertOnlyValue(anonymous.get(port, path), "GET " + path, WEBCERT_BUILD, build);
      assertOnlyValue(
          anonymous.get(port, path, "Cookie", BUILD_COOKIE + build),
          "GET " + path + ", with the build's cookie",
          WEBCERT_BUILD,
          build);
    }
  }

  /** An asset fills the cache the app's page cleared: its answer must not clear it again. */
  @Test
  void anAssetIsNeverCleared() throws IOException, InterruptedException {
    final String asset = assetTheIndexNames();
    final String request = "GET " + asset;
    final HttpResponse<String> response = anonymous.get(port, asset);

    assertThat(response.statusCode()).as("the status of %s", request).isEqualTo(200);
    assertNoHeader(response, request, CLEAR_SITE_DATA);
    assertNoBuildCookie(response, request);
    assertNoHeader(response, request, WEBCERT_BUILD);
  }

  /** Monitoring on the management port is no browser. */
  @Test
  void theManagementPortIsNeverCleared() throws IOException, InterruptedException {
    assertNeverCleared("local.management.port", "/actuator/health");
  }

  /** Mina intyg on the internal port and the journal systems on the SOAP port are no browsers. */
  @Test
  void theSoapAndInternalPortsAreNeverCleared() throws IOException, InterruptedException {
    assertNeverCleared("soap.port", "/services");
    assertNeverCleared("internal.api.port", "/internalapi/nope");
  }

  /**
   * A path the port lets in, so that the request reaches the chain behind the port guard, answers
   * without the headers and the cookie.
   */
  private void assertNeverCleared(String portProperty, String path)
      throws IOException, InterruptedException {
    final int otherPort = environment.getRequiredProperty(portProperty, Integer.class);
    final String request = "GET " + path + " on " + portProperty;
    final HttpResponse<String> response = anonymous.get(otherPort, path);

    assertThat(response.statusCode()).as("the status of %s", request).isNotZero();
    assertNoHeader(response, request, CLEAR_SITE_DATA);
    assertNoBuildCookie(response, request);
    assertNoHeader(response, request, WEBCERT_BUILD);
  }

  private static void assertNoBuildCookie(HttpResponse<String> response, String request) {
    assertThat(response.headers().allValues("Set-Cookie"))
        .as("the Set-Cookie of %s", request)
        .noneSatisfy(cookie -> assertThat(cookie).startsWith(BUILD_COOKIE));
  }

  /** The build {@code index.html} on the classpath names in its {@code webcert-build} meta. */
  private static String theBundlesBuild() throws IOException {
    try (InputStream index = new ClassPathResource("static/index.html").getInputStream()) {
      final Matcher meta = BUILD_META.matcher(new String(index.readAllBytes(), UTF_8));
      assertThat(meta.find()).as("index.html carries the webcert-build meta").isTrue();
      return meta.group(1);
    }
  }

  /**
   * A client logged in through the fake login, the id of the session it is logged in to, and the
   * cookies the login set, as one {@code Cookie} header.
   */
  private record LoggedIn(WebcertClient client, String sessionId, String cookies) {}

  /** A client logged in through the fake login, with the id its {@code SESSION} cookie carries. */
  private LoggedIn loggedInWithItsSession() throws IOException, InterruptedException {
    final WebcertClient client = new WebcertClient();
    final HttpResponse<String> login = client.fakeLogIn(port, HSA_ID, UNIT_ID);
    assertThat(login.statusCode()).as("the fake login").isEqualTo(204);
    final List<String> setCookies = login.headers().allValues("Set-Cookie");
    final Optional<String> cookie =
        setCookies.stream()
            .filter(setCookie -> setCookie.startsWith(SESSION_COOKIE))
            .map(setCookie -> setCookie.substring(SESSION_COOKIE.length(), endOfValue(setCookie)))
            .findFirst();
    assertThat(cookie).as("the SESSION cookie the fake login sets").isPresent();
    final String cookies =
        String.join(
            "; ",
            setCookies.stream()
                .map(setCookie -> setCookie.substring(0, endOfValue(setCookie)))
                .toList());
    // The cookie carries the session's id base64-encoded
    return new LoggedIn(
        client, new String(Base64.getDecoder().decode(cookie.get()), UTF_8), cookies);
  }

  /** {@code GET /} has its {@code GET /index.html}'s status, 200, type and body. */
  private static void assertTheRootIsItsIndexHtml(
      HttpResponse<String> root, HttpResponse<String> index, String headers) {
    final String request = "GET /" + headers;
    final String against = ", against GET /index.html" + headers + "'s";
    assertThat(root.statusCode()).as("the status of %s", request).isEqualTo(200);
    assertThat(root.statusCode())
        .as("the status of %s%s", request, against)
        .isEqualTo(index.statusCode());
    assertThat(root.headers().allValues(CONTENT_TYPE))
        .as("the %s of %s%s", CONTENT_TYPE, request, against)
        .isEqualTo(index.headers().allValues(CONTENT_TYPE));
    assertThat(root.body()).as("the body of %s%s", request, against).isEqualTo(index.body());
  }

  /** A HEAD of the path on the application port, without a cookie. */
  private HttpResponse<String> head(String path) throws IOException, InterruptedException {
    return HTTP.send(
        HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).HEAD().build(),
        BodyHandlers.ofString());
  }

  /** A HEAD of the path on the application port, with the one header. */
  private HttpResponse<String> head(String path, String header, String value)
      throws IOException, InterruptedException {
    return HTTP.send(
        HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
            .header(header, value)
            .HEAD()
            .build(),
        BodyHandlers.ofString());
  }

  /** The session's {@code lastAccessedTime} in Redis, as Spring Session stores it. */
  private byte[] lastAccessedTime(String sessionId) {
    try (RedisConnection redis = redisConnectionFactory.getConnection()) {
      final byte[] value =
          redis.hashCommands().hGet((SESSION_KEY + sessionId).getBytes(UTF_8), LAST_ACCESSED_TIME);
      assertThat(value).as("the lastAccessedTime of session %s in Redis", sessionId).isNotNull();
      return value;
    }
  }

  /**
   * The asset {@code index.html} loads and every file in the bundle's root but {@code index.html},
   * as the classpath has them.
   */
  private static List<String> theBundlesFiles() throws IOException {
    final List<String> rootFiles = new ArrayList<>();
    for (Resource resource :
        new PathMatchingResourcePatternResolver().getResources("classpath:static/*")) {
      if (resource.isReadable() && !"index.html".equals(resource.getFilename())) {
        rootFiles.add("/" + resource.getFilename());
      }
    }
    assertThat(rootFiles).as("the bundle's root files on the classpath").isNotEmpty();
    final List<String> files = new ArrayList<>(List.of(assetTheIndexNames()));
    files.addAll(rootFiles);
    return files;
  }

  /** A client logged in through the fake login, whose requests carry the session's cookies. */
  private WebcertClient loggedIn() throws IOException, InterruptedException {
    final WebcertClient loggedIn = new WebcertClient();
    assertThat(loggedIn.fakeLogIn(port, HSA_ID, UNIT_ID).statusCode())
        .as("the fake login")
        .isEqualTo(204);
    return loggedIn;
  }

  /** A POST of the JSON with the token as the {@code XSRF-TOKEN} cookie and as the header. */
  private HttpResponse<String> postWithToken(String path, String token, String json)
      throws IOException, InterruptedException {
    return HTTP.send(
        HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
            .header("Cookie", XSRF_COOKIE + token)
            .header("X-XSRF-TOKEN", token)
            .header("Content-Type", "application/json")
            .POST(BodyPublishers.ofString(json))
            .build(),
        BodyHandlers.ofString());
  }

  /** Swagger UI's {@code index.html} in its webjar, at the version on the classpath. */
  private static String swaggerUiInItsWebjar() throws IOException {
    final Resource[] found =
        new PathMatchingResourcePatternResolver()
            .getResources("classpath*:META-INF/resources/webjars/swagger-ui/*/index.html");
    assertThat(found).as("swagger-ui's webjar on the classpath").isNotEmpty();
    final Matcher path = SWAGGER_UI_WEBJAR.matcher(found[0].getURL().toString());
    assertThat(path.find()).as("the webjar's path in %s", found[0]).isTrue();
    return path.group(1);
  }

  /** The first script under {@code /assets/} that the bundle's {@code index.html} loads. */
  private static String assetTheIndexNames() throws IOException {
    try (InputStream index = new ClassPathResource("static/index.html").getInputStream()) {
      final Matcher script = SCRIPT_FROM_ASSETS.matcher(new String(index.readAllBytes(), UTF_8));
      assertThat(script.find()).as("index.html loads a script from /assets/").isTrue();
      return script.group(1);
    }
  }

  private static void assertIsTheApp(HttpResponse<String> response, String request) {
    assertThat(response.statusCode()).as("the status of %s", request).isEqualTo(200);
    assertThat(response.body()).as("the body of %s", request).contains(THE_APP);
  }

  private static void assertNotFoundAndNotTheApp(HttpResponse<String> response, String request) {
    assertThat(response.statusCode()).as("the status of %s", request).isEqualTo(404);
    assertThat(response.body()).as("the body of %s", request).doesNotContain(THE_APP);
  }

  private static void assertSentToTheErrorPage(HttpResponse<String> response, String request) {
    assertSentTo(ERROR_PAGE, response, request);
  }

  private static void assertSentTo(String page, HttpResponse<String> response, String request) {
    assertThat(response.statusCode()).as("the status of %s", request).isEqualTo(302);
    assertThat(response.headers().firstValue("Location"))
        .as("where %s is sent", request)
        .hasValueSatisfying(location -> assertThat(location).endsWith(page));
  }

  /** The header has the one value: none, another or a second one fails, naming the request. */
  private static void assertOnlyValue(
      HttpResponse<String> response, String request, String header, String value) {
    assertThat(response.headers().allValues(header))
        .as("the %s of %s", header, request)
        .containsExactly(value);
  }

  /** The HEAD carries the header as its GET does: the same values, or neither any. */
  private static void assertSameHeader(
      HttpResponse<String> head, HttpResponse<String> get, String request, String header) {
    assertThat(head.headers().allValues(header))
        .as("the %s of %s, against its GET's", header, request)
        .isEqualTo(get.headers().allValues(header));
  }

  private static void assertNoHeader(HttpResponse<String> response, String request, String header) {
    assertThat(response.headers().allValues(header)).as("the %s of %s", header, request).isEmpty();
  }

  private static int endOfValue(String setCookie) {
    final int attributes = setCookie.indexOf(';');
    return attributes < 0 ? setCookie.length() : attributes;
  }
}
