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
package se.inera.intyg.webcert.integrationtest.support;

import static se.inera.intyg.webcert.integrationtest.support.IntegrationTestContainers.MOCKSERVER;

import com.jayway.jsonpath.JsonPath;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Route;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import java.io.IOException;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minidev.json.JSONValue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestInfo;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * What the browser tests share, after ehr's ADR 0016: headless Chromium against the application the
 * test starts, a {@link BrowserContext} and a {@link #page} of their own for each test, and every
 * action, navigation and assertion waiting at most 10 s. Chromium is launched once per thread and
 * reused by every test on it, because Playwright for Java is not thread-safe; each is closed when
 * the JVM exits.
 *
 * <p>The page is opened at {@code wc.localtest.me}, which Chromium resolves to the loopback the
 * application listens on: devops/dev sets the session cookie's domain to that host ({@code
 * webcert.cookie.domain.name}), so a page at {@code localhost} would lose its session. The origin
 * is marked secure, as https or localhost would be, because the app calls {@code
 * crypto.randomUUID}, which only a secure context has. Every request off the origin is aborted:
 * nothing a test sees comes from outside the application. The flag names the port of the test that
 * launched the browser, so every browser test runs in {@link IntegrationTest}'s one application
 * context.
 *
 * <p>A test's drafts, made by {@link #createDraft} or by its page under {@link
 * #answerAndRecordTheDraftThePageCreates}, are deleted after it through testability, once its
 * context is closed. A draft made by {@link #createFk7804Draft} is certificate-service's, which the
 * MockServer answers for, so nothing is deleted.
 *
 * <p>Each test leaves a HAR of its context and a screenshot of each of its pages under the
 * directory the system property {@value #OUTPUT_PROPERTY} names, which the suite's Gradle task sets
 * to {@code build/browser-tests}.
 *
 * <p>Subclasses inherit the tag {@code browser}, which {@code -PexcludeTags=browser} leaves out.
 */
@Tag("browser")
public abstract class BrowserTestSupport {

  /**
   * The wait of every action, navigation and assertion in a test: ehr ADR 0029's 5 s doubled, so
   * the JVM's first browser test pays Chromium's and the application's cold start inside it, with
   * no warm-up.
   */
  private static final double TEN_SECONDS_IN_MILLIS = 10_000;

  /** The host devops/dev gives the session cookie. */
  private static final String HOST = "wc.localtest.me";

  private static final String OUTPUT_PROPERTY = "browser-tests.output";

  /** The status a filled draft, ts-diabetes or FK7804, shows on its certificate page. */
  protected static final String READY_TO_SIGN = "Klart att signera";

  /** The status an empty draft, ts-diabetes or FK7804, shows on its certificate page. */
  protected static final String REQUIRED_MISSING = "Obligatoriska uppgifter saknas";

  /**
   * The status a signed certificate, ts-diabetes or FK7804, shows in its certificate page's header,
   * and the line its history gives the signing, after the line's date.
   */
  protected static final String SIGNED = "Intyget är signerat";

  /**
   * The name of the button that signs a draft under fake signing, of a type that is not signed and
   * sent in one step: ts-diabetes, and FK7804 in certificate-service.
   */
  protected static final String SIGN = "Signera intyget";

  /**
   * The name of the button that forwards a draft, which Webcert offers SJUKSKOTERSKA under origin
   * NORMAL in place of the sign button.
   */
  protected static final String FORWARD = "Vidarebefordra utkast";

  /**
   * The nurse Anna Sjuksköterska, SJUKSKOTERSKA, whose login the scenario {@code fake-login-nurse}
   * answers; {@code fake-login} answers the doctor's. {@code IntegrationTestContainers} loads both.
   */
  protected static final String NURSE_HSA_ID = "TSTNMT2321000156-SKAA";

  /**
   * The care administrator Alva Vårdadministratör, VARDADMINISTRATOR, whose login the scenario
   * {@code fake-login-admin} answers. {@code IntegrationTestContainers} loads it with the other
   * two.
   */
  protected static final String ADMIN_HSA_ID = "TSTNMT2321000156-VAAA";

  /** The heading of the draft list, {@code /list/draft}, and the start of its menu link's name. */
  protected static final String DRAFT_LIST = "Ej signerade utkast";

  /** The heading of the signed list, {@code /list/certificate}, and its menu link's name. */
  protected static final String SIGNED_LIST = "Signerade intyg";

  /** The heading of the question list, {@code /list/unhandledcertificates}. */
  protected static final String UNHANDLED_LIST = "Ej hanterade ärenden";

  /** The question list's secondary title while its unit filter is empty, as it is on load. */
  protected static final String QUESTIONS_OF_ALL_UNITS = "Ärenden visas för alla enheter";

  /** The status a filled ts-diabetes draft shows in the draft list. */
  protected static final String READY_TO_SIGN_IN_A_LIST = "Utkast, kan signeras";

  /** The status a certificate sent to its recipient shows in the signed list. */
  protected static final String SENT_IN_A_LIST = "Skickat";

  /** The name an FK7804 has in a list. */
  protected static final String FK7804_IN_A_LIST = "Läkarintyg för sjukpenning";

  /** The patient of the ts-diabetes and FK7804 fixtures, as a list shows the personnummer. */
  protected static final String PATIENT_IN_A_LIST = "19121212-1212";

  /** The patient of the ts-diabetes and FK7804 fixtures, as the patient search takes him. */
  protected static final String PATIENT_TO_SEARCH = "19121212-1212";

  /** The name of the patient search's text box on {@code /search}: its label. */
  protected static final String PATIENT_SEARCH_BOX =
      "Patientens personnummer eller samordningsnummer";

  /** The name of the button that sends the patient search. */
  protected static final String CONTINUE = "Sök";

  /** The heading above the patient search on {@code /search}. */
  protected static final String PATIENT_SEARCH_HEADING = "Sök patient";

  /**
   * The name of the logged-out start page's second login link: the page shows its two login links
   * once the configuration has loaded.
   */
  protected static final String LOG_IN_WITH_BANKID = "BankID";

  /**
   * The patient's create page, {@code /create/{id}}, with his id as the patient search puts it in
   * the path: {@link #PATIENT_TO_SEARCH} encoded, {@code
   * encodeURIComponent(btoa("19121212-1212"))}. A literal on purpose, so the search's encoding is
   * checked against a value it does not compute.
   */
  protected static final String CREATE_PAGE = "/create/MTkxMjEyMTItMTIxMg%3D%3D";

  /**
   * The heading of the create page's type list, and the name of each of its rows' create buttons
   * for a type that names none of its own.
   */
  protected static final String CREATE = "Skapa intyg";

  /** FK7804's name and type id in the create page's type list, certificate-service's type. */
  protected static final String FK7804_IN_THE_TYPE_LIST = "Läkarintyg för sjukpenning FK7804";

  /** ts-diabetes's name and type id in the create page's type list, Webcert's own type. */
  protected static final String TS_DIABETES_IN_THE_TYPE_LIST =
      "Transportstyrelsens läkarintyg diabetes TSTRK1031";

  /** The title of the error page when the user lacks the page's resource link. */
  protected static final String NO_ACCESS = "Behörighet saknas";

  /** The status a certificate sent to Försäkringskassan shows on its certificate page. */
  protected static final String SENT = "Intyget är skickat till Försäkringskassan";

  /** The text of the question from Försäkringskassan on {@link #FK7804_LAUNCH_CERTIFICATE_ID}. */
  protected static final String QUESTION =
      "Hur har arbetsförmågan utvecklats sedan intyget skrevs?";

  /**
   * The certificate of the scenario in two parts {@code fk7804-launch-djupintegration} and {@code
   * fk7804-launch-normal}: an FK7804 that certificate-service has signed and sent, written at Alfa
   * Psykiatricentrum, with a question from Försäkringskassan.
   */
  protected static final String FK7804_LAUNCH_CERTIFICATE_ID =
      "216ef2da-96d3-4df9-9097-de58ed010b0b";

  /** The patient of the ts-diabetes and FK7804 draft fixtures. */
  private static final String PATIENT_ID = "191212121212";

  /** The doctor the scenario {@code fk7804-draft} recorded the drafts' creates as. */
  private static final String FK7804_DRAFT_HSA_ID = "TSTNMT2321000156-DRAA";

  /** The unit, Alfa Psykiatricentrum, the scenario {@code fk7804-draft} recorded them at. */
  private static final String FK7804_DRAFT_UNIT_ID = "TSTNMT2321000156-ALPC";

  private static final MockServerFixtures MOCK_SERVER = new MockServerFixtures(MOCKSERVER);

  private static final List<Playwright> OPENED = new CopyOnWriteArrayList<>();

  private static final ThreadLocal<Browser> BROWSER = new ThreadLocal<>();

  /** Whether {@code fk7804-draft} is loaded; read and set under the class's lock. */
  private static boolean fk7804DraftLoaded;

  /** Whether {@code lists} is loaded; read and set under the class's lock. */
  private static boolean listsLoaded;

  /** Whether {@code create} is loaded; read and set under the class's lock. */
  private static boolean createLoaded;

  static {
    PlaywrightAssertions.setDefaultAssertionTimeout(TEN_SECONDS_IN_MILLIS);
    Runtime.getRuntime().addShutdownHook(new Thread(() -> OPENED.forEach(Playwright::close)));
  }

  @LocalServerPort private int serverPort;

  private BrowserContext context;

  /** The ids of the test's drafts, deleted after its context is closed. */
  private final List<String> draftIds = new ArrayList<>();

  /** The test's page, opened at the application's origin. */
  protected Page page;

  @BeforeEach
  void openAPage(TestInfo test) {
    context = newContext(browser(), Path.of(output(), "har", nameOf(test) + ".har"));
    page = context.newPage();
  }

  @AfterEach
  void closeThePage(TestInfo test) throws IOException, InterruptedException {
    if (context == null) {
      // openAPage threw, in the browser's launch or the context's start: no page to keep.
      return;
    }
    try {
      final List<Page> pages = context.pages();
      for (int i = 0; i < pages.size(); i++) {
        final String suffix = i == 0 ? "" : "-tab" + i;
        pages
            .get(i)
            .screenshot(
                new Page.ScreenshotOptions()
                    .setFullPage(true)
                    .setPath(Path.of(output(), "screenshots", nameOf(test) + suffix + ".png")));
      }
    } finally {
      // Closing the context writes its HAR, and its pages ask nothing more of the drafts.
      context.close();
      for (final String id : draftIds) {
        deleteDraft(id);
      }
    }
  }

  /** A second page in the test's context, as a new tab of the same browser window is. */
  protected Page newTab() {
    return context.newPage();
  }

  /** The application's origin, as the page opens it. */
  protected String baseUrl() {
    return "http://" + HOST + ":" + serverPort;
  }

  /** The URL of the path at the application's origin. */
  protected String urlOf(String path) {
    return baseUrl() + path;
  }

  /**
   * Creates a filled ts-diabetes draft, as {@link #createDraft(String, String, String)} does with
   * the fill type {@code MAXIMAL}.
   */
  protected String createDraft(String hsaId, String unitId)
      throws IOException, InterruptedException {
    return createDraft(hsaId, unitId, "MAXIMAL");
  }

  /**
   * Logs in as the user at the unit, in an HTTP client of its own, and creates a ts-diabetes draft
   * there through testability, as {@code TsDiabetesSignIT} does, filled as the fill type says:
   * {@code MAXIMAL} or {@code EMPTY}. The fixtures that answer for it are loaded: the create's
   * before it, the sign's for its id after, which also answer its read and its validation. Returns
   * its id; the draft is deleted after the test, once its context is closed.
   */
  protected String createDraft(String hsaId, String unitId, String fillType)
      throws IOException, InterruptedException {
    final String id =
        create(
            hsaId,
            unitId,
            "ts-diabetes",
            "4.2",
            fillType,
            () -> {
              MOCK_SERVER.load("ts-diabetes-create", "certificate-service");
              MOCK_SERVER.load("ts-diabetes-create", "intyg-proxy-service");
            });
    draftIds.add(id);
    loadTheTsDiabetesSign(id);
    return id;
  }

  /**
   * Logs in as the doctor at Alfa Psykiatricentrum, in an HTTP client of its own, and creates an
   * FK7804 2.0 draft in certificate-service there through testability, filled as the fill type
   * says: {@code MAXIMAL} or {@code EMPTY}, as the scenario {@code fk7804-draft} recorded it, which
   * answers that doctor at that unit only. The scenario answers the draft's create, read, events,
   * validation, save and sign. Returns the id it gives the draft of that fill type, the captured
   * one.
   *
   * <p>The scenario is loaded once per JVM, before the JVM's first create of an FK7804 draft, and
   * the MockServer keeps it. The {@code MAXIMAL} draft's read answers it unsigned once and then
   * signed, so a JVM signs it once. From then on the scenario also answers DRAA's unit statistics,
   * whichever test asks.
   *
   * <p>The draft is not deleted after the test: Webcert holds no row of a certificate-service
   * draft, so its testability delete has nothing to remove.
   */
  protected String createFk7804Draft(String fillType) throws IOException, InterruptedException {
    return create(
        FK7804_DRAFT_HSA_ID,
        FK7804_DRAFT_UNIT_ID,
        "fk7804",
        "2.0",
        fillType,
        BrowserTestSupport::loadTheFk7804Draft);
  }

  /**
   * Logs in as the user at the unit, in an HTTP client of its own, runs the loader it is given,
   * after the login and before the post, and creates a draft of the type through testability for
   * the patient of the ts-diabetes and FK7804 fixtures. Returns its id.
   */
  private String create(
      String hsaId,
      String unitId,
      String type,
      String version,
      String fillType,
      Runnable loadTheFixtures)
      throws IOException, InterruptedException {
    final WebcertClient client = new WebcertClient();
    final int login = client.fakeLogIn(serverPort, hsaId, unitId).statusCode();
    if (login != 204) {
      throw new IllegalStateException("The fake login answered " + login);
    }
    loadTheFixtures.run();
    final HttpResponse<String> created =
        client.post(
            serverPort,
            "/testability/certificate",
            JSONValue.toJSONString(
                Map.of(
                    "certificateType", type,
                    "certificateTypeVersion", version,
                    "patientId", PATIENT_ID,
                    "personId", hsaId,
                    "unitId", unitId,
                    "status", "UNSIGNED",
                    "fillType", fillType)));
    if (created.statusCode() != 200) {
      throw new IllegalStateException("The draft's create answered " + created.statusCode());
    }
    return JsonPath.read(created.body(), "$.certificateId");
  }

  /**
   * The element of the test's page whose whole visible text is the text, anywhere on the page. It
   * is not scoped to the certificate page's header, whose statuses have no role or accessible name
   * to scope by; for a signed status it finds the header's all the same, because the history's line
   * of the same event starts with its date, so it is not matched, open or not.
   */
  protected Locator exactText(String text) {
    return page.getByText(text, new Page.GetByTextOptions().setExact(true));
  }

  /**
   * Logs the test's context in through testability's fake login, from the application's origin, so
   * the session's cookies land in the browser as a real login's do.
   */
  protected void logIn(String hsaId, String unitId, String origin) {
    logIn(page, hsaId, unitId, origin);
  }

  /**
   * The fake login, posted from a page at {@code /manifest.json}: a file of the application's
   * origin that needs no login, so the app is not loaded before the session exists.
   */
  private static void logIn(Page page, String hsaId, String unitId, String origin) {
    page.navigate("/manifest.json");
    final Object status =
        page.evaluate(
            """
            async ([hsaId, enhetId, origin]) => (await fetch('/testability/fake', {
              method: 'POST', headers: {'Content-Type': 'application/json'},
              body: JSON.stringify({hsaId, enhetId, origin})})).status""",
            List.of(hsaId, unitId, origin));
    if (!Integer.valueOf(204).equals(status)) {
      throw new IllegalStateException("The fake login answered " + status);
    }
  }

  /**
   * Launches the certificate in the test's page as a journal system does: a form posted to {@code
   * /visa/intyg/{id}} with the unit as {@code enhet}. The session must be of origin
   * DJUPINTEGRATION; the browser follows the redirect.
   */
  protected void launch(String id, String unitId) {
    launch(page, id, unitId);
  }

  /**
   * Launches the certificate as {@link #launch(String, String)} does, with no {@code enhet}, so
   * Webcert lets the user choose the unit.
   */
  protected void launchWithoutAUnit(String id) {
    launch(page, id, null);
  }

  /**
   * The form, built and submitted from the page where it is; a null unit sends no {@code enhet}.
   */
  private static void launch(Page page, String id, String unitId) {
    page.evaluate(
        """
        ([action, enhet]) => {
          const form = document.createElement('form');
          form.method = 'POST';
          form.action = action;
          if (enhet) {
            const input = document.createElement('input');
            input.type = 'hidden';
            input.name = 'enhet';
            input.value = enhet;
            form.appendChild(input);
          }
          document.body.appendChild(form);
          form.submit();
        }""",
        Arrays.asList("/visa/intyg/" + id, unitId));
  }

  /**
   * Loads the part of the FK7804 launch recorded under the origin, {@code
   * fk7804-launch-djupintegration} or {@code fk7804-launch-normal}: certificate-service's and
   * intyg-proxy-service's answers to a launch of {@link #FK7804_LAUNCH_CERTIFICATE_ID} under that
   * origin alone. A request sent as from the other origin finds no answer in the part, but the
   * MockServer keeps every expectation loaded in the JVM, so once the other origin's case has
   * loaded its part, that part answers it. The id is the captured one, so the fixtures carry no
   * placeholder.
   */
  protected void loadTheFk7804Launch(String origin) {
    final String part = "fk7804-launch-" + origin.toLowerCase(Locale.ROOT);
    MOCK_SERVER.load(part, "certificate-service");
    MOCK_SERVER.load(part, "intyg-proxy-service");
  }

  /**
   * Launches the certificate in the test's page as a journal system does in a session of origin
   * NORMAL: a GET of {@code /webcert/web/user/launch/certificate/{id}/questions}, which the browser
   * follows to the certificate's questions.
   */
  protected void launchToTheQuestions(String id) {
    page.navigate("/webcert/web/user/launch/certificate/" + id + "/questions");
  }

  /**
   * Loads {@code fk7804-draft}'s certificate-service and intyg-proxy-service fixtures the first
   * time in the JVM. It counts as loaded once the MockServer has accepted both, so a create after a
   * failed load tries again.
   */
  private static synchronized void loadTheFk7804Draft() {
    if (!fk7804DraftLoaded) {
      MOCK_SERVER.load("fk7804-draft", "certificate-service");
      MOCK_SERVER.load("fk7804-draft", "intyg-proxy-service");
      fk7804DraftLoaded = true;
    }
  }

  /**
   * Loads the scenario {@code lists} the first time in the JVM, before a list case's first
   * navigation: certificate-service's, intygstjanst's and intyg-proxy-service's answers to the list
   * pages of the doctor and the care administrator at Alfa Psykiatricentrum, and to their unit
   * statistics. The MockServer keeps them for the JVM. They count as loaded once the MockServer has
   * accepted all three, so a case after a failed load tries again.
   *
   * <p>The doctor's statistics request is the same as {@code fk7804-draft}'s, and whichever
   * scenario the JVM loads first answers it; no case asserts a badge.
   */
  protected static synchronized void loadTheLists() {
    if (!listsLoaded) {
      MOCK_SERVER.load("lists", "certificate-service");
      MOCK_SERVER.load("lists", "intygstjanst");
      MOCK_SERVER.load("lists", "intyg-proxy-service");
      listsLoaded = true;
    }
  }

  /**
   * Loads the scenario {@code create} the first time in the JVM, before a create case's first
   * navigation: certificate-service's, intygstjanst's and intyg-proxy-service's answers to the
   * patient search and the create page of the doctor at Alfa Psykiatricentrum, its type list and
   * its earlier certificates. The MockServer keeps them for the JVM. They count as loaded once the
   * MockServer has accepted all three, so a case after a failed load tries again.
   *
   * <p>The doctor's statistics request is the same as {@code lists}' and {@code fk7804-draft}'s,
   * and whichever scenario the JVM loads first answers it; no case asserts a badge.
   */
  protected static synchronized void loadTheCreate() {
    if (!createLoaded) {
      MOCK_SERVER.load("create", "certificate-service");
      MOCK_SERVER.load("create", "intygstjanst");
      MOCK_SERVER.load("create", "intyg-proxy-service");
      createLoaded = true;
    }
  }

  /**
   * Answers and records the ts-diabetes draft the test's page creates, from the click that creates
   * it on: loads {@code ts-diabetes-create}, which answers the create, and holds the page's create,
   * {@code POST /api/certificate}, until the draft is answered. The create goes on to Webcert; from
   * a successful answer the draft's id is recorded, so the draft is deleted after the test, once
   * its context is closed, whatever the page does next, and {@code ts-diabetes-sign} is loaded for
   * it, which answers its read and its validation, as {@link #createDraft} does; then the answer
   * goes on to the page, which is always answered, also when the load fails, and is resumed
   * unanswered when the fetch itself fails. Without the hold, the page's first read of the draft,
   * sent as soon as it has the id, would find no answer from certificate-service and send the page
   * to the error page.
   *
   * <p>Playwright fetches outside Chromium, where the host is not mapped, so the create is fetched
   * at {@code 127.0.0.1} with the page's own headers: its session cookie and its {@code Host}.
   */
  protected void answerAndRecordTheDraftThePageCreates() {
    MOCK_SERVER.load("ts-diabetes-create", "certificate-service");
    MOCK_SERVER.load("ts-diabetes-create", "intyg-proxy-service");
    final String create = baseUrl() + "/api/certificate";
    page.route(
        create::equals,
        route -> {
          if (!"POST".equals(route.request().method())) {
            route.resume();
            return;
          }
          APIResponse created = null;
          try {
            created =
                route.fetch(
                    new Route.FetchOptions()
                        .setUrl("http://127.0.0.1:" + serverPort + "/api/certificate")
                        .setHeaders(route.request().allHeaders()));
            if (created.ok()) {
              final String id = JsonPath.read(created.text(), "$.certificateId");
              draftIds.add(id);
              loadTheTsDiabetesSign(id);
            }
          } finally {
            if (created == null) {
              route.resume();
            } else {
              route.fulfill(new Route.FulfillOptions().setResponse(created));
              created.dispose();
            }
          }
        });
  }

  /**
   * Loads {@code ts-diabetes-sign} for the ts-diabetes draft of the id: it answers the draft's
   * read, its validation and its sign.
   */
  private static void loadTheTsDiabetesSign(String id) {
    final Map<String, String> placeholders = Map.of("certificateId", id);
    MOCK_SERVER.load("ts-diabetes-sign", "certificate-service", placeholders);
    MOCK_SERVER.load("ts-diabetes-sign", "intygstjanst", placeholders);
    MOCK_SERVER.load("ts-diabetes-sign", "intyg-proxy-service", placeholders);
  }

  /** The thread's Chromium, launched on first use. */
  private Browser browser() {
    if (BROWSER.get() == null) {
      final Playwright playwright = Playwright.create();
      OPENED.add(playwright);
      BROWSER.set(
          playwright
              .chromium()
              .launch(
                  new BrowserType.LaunchOptions()
                      // Full Chromium in new headless mode: the headless shell ignores the flag.
                      .setChannel("chromium")
                      .setArgs(
                          List.of(
                              "--host-resolver-rules=MAP " + HOST + " 127.0.0.1",
                              "--unsafely-treat-insecure-origin-as-secure=" + baseUrl()))));
    }
    return BROWSER.get();
  }

  /**
   * Deletes the draft through testability, which needs no session. A missing draft is also deleted
   * with 200, so the check shows the call, not the removal.
   */
  private void deleteDraft(String id) throws IOException, InterruptedException {
    final int status =
        new WebcertClient().delete(serverPort, "/testability/intyg/" + id).statusCode();
    if (status != 200) {
      throw new IllegalStateException("The delete of " + id + " answered " + status);
    }
  }

  /**
   * A context at the application's origin that waits 10 s, aborts what is off the origin and
   * records a HAR.
   */
  private BrowserContext newContext(Browser browser, Path har) {
    final BrowserContext created =
        browser.newContext(
            new Browser.NewContextOptions().setBaseURL(baseUrl()).setRecordHarPath(har));
    created.setDefaultTimeout(TEN_SECONDS_IN_MILLIS);
    // The bundle's Google Fonts link, among others, would hold up the page's "load".
    final String origin = baseUrl() + "/";
    created.route(url -> !url.startsWith(origin), Route::abort);
    return created;
  }

  private static String output() {
    return System.getProperty(OUTPUT_PROPERTY, "build/browser-tests");
  }

  private String nameOf(TestInfo test) {
    return getClass().getSimpleName() + "-" + test.getTestMethod().orElseThrow().getName();
  }
}
