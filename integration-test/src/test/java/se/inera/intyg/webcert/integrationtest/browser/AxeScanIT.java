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
package se.inera.intyg.webcert.integrationtest.browser;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.deque.html.axecore.playwright.AxeBuilder;
import com.deque.html.axecore.results.AxeResults;
import com.deque.html.axecore.results.CheckedNode;
import com.deque.html.axecore.results.Rule;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import se.inera.intyg.webcert.integrationtest.support.BrowserTestSupport;
import se.inera.intyg.webcert.integrationtest.support.IntegrationTest;

/**
 * The accessibility scan: nine of Webcert's pages scanned in the browser with axe-core, as
 * intyg-test-axe scans the deployed build, with its {@link AxeBuilder} and its WCAG tags, and held
 * to the baseline {@code a11y/baseline.txt} (the browser-test plan's phase 5, its Rule 7). Every
 * node axe finds in violation, of every impact, gives a fingerprint, {@code page | rule id |
 * anchor}; a page's test fails on a fingerprint the baseline does not have, and on a line of the
 * page's in the baseline that no longer occurs. So the baseline only shrinks, or grows by a
 * reviewed change to the file.
 *
 * <p>The anchor is taken from the node's own opening tag in axe's {@code html}, never from axe's
 * CSS path, which holds styled-components' generated classes and {@code nth-child} steps: the first
 * of its {@code data-testid}, {@code name}, {@code aria-label} and {@code id} that holds no
 * generated name, React's {@code :rN:} or a UUID; else the tag and the text of the html, its digit
 * runs written {@code #} and cut at 40 characters, so the menu's count badges, whose counts move
 * with the order the JVM's tests run in, and a signed certificate's signing date keep one anchor;
 * else the tag and the {@code src}'s scheme, a data URI's media type or the file's name without the
 * bundle's hash. The nodes of one anchor give one fingerprint, which ends {@code | x<n>} when they
 * are more than one, so a further node of the anchor shows as new and one of them fixed as gone.
 *
 * <p>Axe cuts a node's {@code html} at 300 characters to its opening tag alone, each attribute
 * value at 20. So an element whose html crosses that length takes its bare tag as its anchor (the
 * side panel's old tab list was {@code ul:} on the FK7804 draft and {@code ul:Om intyget} on the
 * ts-diabetes pages), which shows as one fingerprint new and one gone, never as a pass; and a UUID
 * cut short is no longer seen as generated.
 *
 * <p>Each page is a test of its own, so a failure names its page, and a page that fails before its
 * scan reports none of its lines gone. Each scans after the assertion that its content has loaded.
 * The two ts-diabetes pages scan without the menu: their statistics ask PU about the draft's
 * patient, which only {@code lists} answers, once per JVM, so their count badges are there or not
 * by which test ran first. The badges are scanned on the pages whose statistics show a count, the
 * search, create and list pages, each of which waits for a badge before its scan: the statistics
 * answer on a request of their own, after the page's content.
 *
 * <p>The users are the fake-login fixtures' doctor and care administrator at Alfa Psykiatricentrum,
 * under origin NORMAL, as the other browser tests log them in.
 */
@IntegrationTest
class AxeScanIT extends BrowserTestSupport {

  private static final List<String> WCAG_TAGS =
      List.of("wcag2a", "wcag2aa", "wcag21a", "wcag21aa", "wcag22a", "wcag22aa");

  private static final String BASELINE = "a11y/baseline.txt";

  private static final String HSA_ID = "TSTNMT2321000156-DRAA";
  private static final String UNIT_ID = "TSTNMT2321000156-ALPC";
  private static final String ORIGIN = "NORMAL";

  /**
   * The menu, {@code WebcertHeaderNav}'s {@code IDSHeader1177AdminNav}: an IDS class, not a
   * generated one.
   */
  private static final String THE_MENU = "nav.ids-header-1177-admin-nav";

  /** A count badge in the menu, IDS's {@code IDSNotificationBadge}. */
  private static final String A_COUNT_BADGE = THE_MENU + " .ids-notification-badge";

  /** The pages, each by the name its fingerprints carry in the baseline. */
  private enum Scanned {
    START_PAGE_LOGGED_OUT("/ (logged out)"),
    SEARCH("/search"),
    CREATE("/create/{patient}"),
    DRAFT_LIST("/list/draft"),
    SIGNED_LIST("/list/certificate"),
    UNHANDLED_LIST("/list/unhandledcertificates"),
    TS_DIABETES_DRAFT("/certificate/{ts-diabetes draft}"),
    SIGNED_TS_DIABETES("/certificate/{signed ts-diabetes}"),
    FK7804_DRAFT("/certificate/{fk7804 draft}");

    private final String title;

    Scanned(String title) {
      this.title = title;
    }
  }

  @Test
  void theStartPageLoggedOut() {
    page.navigate("/");

    // The second login link: both are there once the configuration has loaded.
    assertThat(
            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(LOG_IN_WITH_BANKID)))
        .isVisible();
    assertTheBaselineHolds(Scanned.START_PAGE_LOGGED_OUT);
  }

  @Test
  void theSearchPage() {
    // create answers the doctor's statistics, so the menu's badges are there whatever ran first.
    loadTheCreate();
    logIn(HSA_ID, UNIT_ID, ORIGIN);

    page.navigate("/search");

    assertThat(
            page.getByRole(
                AriaRole.HEADING,
                new Page.GetByRoleOptions().setName(PATIENT_SEARCH_HEADING).setExact(true)))
        .isVisible();
    assertTheMenuShowsACount();
    assertTheBaselineHolds(Scanned.SEARCH);
  }

  @Test
  void theCreatePage() {
    loadTheCreate();
    logIn(HSA_ID, UNIT_ID, ORIGIN);

    page.navigate(CREATE_PAGE);

    assertThat(exactText(TS_DIABETES_IN_THE_TYPE_LIST)).isVisible();
    assertTheMenuShowsACount();
    assertTheBaselineHolds(Scanned.CREATE);
  }

  @Test
  void theDraftList() {
    // No Webcert draft of the test's own: its statistics would ask PU, which lists answers once.
    loadTheLists();
    logIn(HSA_ID, UNIT_ID, ORIGIN);

    page.navigate("/list/draft");

    assertThat(page.getByRole(AriaRole.ROW).filter(hasText(FK7804_IN_A_LIST)).first()).isVisible();
    assertTheMenuShowsACount();
    assertTheBaselineHolds(Scanned.DRAFT_LIST);
  }

  @Test
  void theSignedList() {
    loadTheLists();
    logIn(HSA_ID, UNIT_ID, ORIGIN);

    page.navigate("/list/certificate");

    assertThat(
            page.getByRole(AriaRole.ROW)
                .filter(hasText(FK7804_IN_A_LIST))
                .filter(
                    new Locator.FilterOptions()
                        .setHas(
                            page.getByRole(
                                AriaRole.CELL,
                                new Page.GetByRoleOptions()
                                    .setName(SENT_IN_A_LIST)
                                    .setExact(true)))))
        .isVisible();
    assertTheMenuShowsACount();
    assertTheBaselineHolds(Scanned.SIGNED_LIST);
  }

  @Test
  void theUnhandledList() {
    loadTheLists();
    logIn(ADMIN_HSA_ID, UNIT_ID, ORIGIN);

    page.navigate("/");

    assertThat(page).hasURL(urlOf("/list/unhandledcertificates"));
    assertThat(
            page.getByRole(
                AriaRole.HEADING,
                new Page.GetByRoleOptions().setName(UNHANDLED_LIST).setExact(true)))
        .isVisible();
    assertTheMenuShowsACount();
    assertTheBaselineHolds(Scanned.UNHANDLED_LIST);
  }

  @Test
  void aTsDiabetesDraft() throws IOException, InterruptedException {
    openATsDiabetesDraft();

    assertTheBaselineHolds(Scanned.TS_DIABETES_DRAFT, THE_MENU);
  }

  @Test
  void aSignedTsDiabetes() throws IOException, InterruptedException {
    openATsDiabetesDraft();

    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(SIGN)).click();

    assertThat(exactText(SIGNED)).isVisible();
    assertTheBaselineHolds(Scanned.SIGNED_TS_DIABETES, THE_MENU);
  }

  /**
   * The empty FK7804 draft: {@code fk7804-draft} answers the filled one's read unsigned once in the
   * JVM, and {@code CertificatePageIT}'s sign case needs that answer; the empty one's every time.
   */
  @Test
  void anFk7804Draft() throws IOException, InterruptedException {
    final String id = createFk7804Draft("EMPTY");
    logIn(HSA_ID, UNIT_ID, ORIGIN);

    page.navigate("/certificate/" + id);

    assertThat(page.getByText(REQUIRED_MISSING).first()).isVisible();
    assertTheBaselineHolds(Scanned.FK7804_DRAFT);
  }

  /** The doctor's ts-diabetes draft, filled MAXIMAL, open and ready to sign. */
  private void openATsDiabetesDraft() throws IOException, InterruptedException {
    final String id = createDraft(HSA_ID, UNIT_ID);
    logIn(HSA_ID, UNIT_ID, ORIGIN);
    page.navigate("/certificate/" + id);
    assertThat(page.getByText(READY_TO_SIGN).first()).isVisible();
  }

  /** A count badge in the menu, so the statistics have answered before the scan. */
  private void assertTheMenuShowsACount() {
    assertThat(page.locator(A_COUNT_BADGE).first()).isVisible();
  }

  private static Locator.FilterOptions hasText(String text) {
    return new Locator.FilterOptions().setHasText(text);
  }

  /**
   * Scans the test's page, without the elements the selectors name, and asserts that its
   * fingerprints are the baseline's lines of the page: none new and none gone.
   */
  private void assertTheBaselineHolds(Scanned scanned, String... excluded) {
    AxeBuilder builder = new AxeBuilder(page).withTags(WCAG_TAGS);
    if (excluded.length > 0) {
      builder = builder.exclude(Arrays.asList(excluded));
    }
    final AxeResults results = builder.analyze();
    assertFalse(
        results.isErrored(),
        () -> "axe did not analyse " + scanned.title + ": " + results.getErrorMessage());
    assertFalse(
        results.getPasses().isEmpty(),
        () -> "axe passed no rule on " + scanned.title + ", so it did not run");

    final Baseline baseline = Baseline.read();
    assertEquals(
        baseline.axeCoreVersion(),
        results.getTestEngine().getVersion(),
        () ->
            "axe-core's version is not the one "
                + BASELINE
                + " was reviewed under: review every line again and rewrite its header");

    final Map<String, String> found = fingerprintsOf(scanned, results);
    final Set<String> expected = baseline.linesOf(scanned);
    final List<String> problems = new ArrayList<>();
    found.forEach(
        (fingerprint, html) -> {
          if (!expected.contains(fingerprint)) {
            problems.add(
                "new violation: "
                    + fingerprint
                    + " — fix it, or add it to "
                    + BASELINE
                    + " with a reason; the node: "
                    + html);
          }
        });
    expected.stream()
        .filter(line -> !found.containsKey(line))
        .forEach(line -> problems.add("fixed: " + line + " — remove it from " + BASELINE));
    assertTrue(problems.isEmpty(), () -> String.join("\n", problems));
  }

  /**
   * The page's fingerprints, sorted, each with the html of its first node; one that several nodes
   * give ends {@code | x<n>}, their count.
   */
  private static Map<String, String> fingerprintsOf(Scanned scanned, AxeResults results) {
    final Map<String, List<String>> nodes = new TreeMap<>();
    for (final Rule rule : results.getViolations()) {
      for (final CheckedNode node : rule.getNodes()) {
        nodes
            .computeIfAbsent(
                scanned.title + " | " + rule.getId() + " | " + Anchor.of(node.getHtml()),
                fingerprint -> new ArrayList<>())
            .add(node.getHtml());
      }
    }
    final Map<String, String> fingerprints = new TreeMap<>();
    nodes.forEach(
        (fingerprint, html) ->
            fingerprints.put(
                html.size() == 1 ? fingerprint : fingerprint + " | x" + html.size(), html.get(0)));
    return fingerprints;
  }

  /** A node's anchor, from its opening tag in axe's {@code html}. */
  static final class Anchor {

    private static final List<String> NAMING_ATTRIBUTES =
        List.of("data-testid", "name", "aria-label", "id");

    private static final Pattern OPENING_TAG =
        Pattern.compile("^\\s*<([a-zA-Z][a-zA-Z0-9-]*)([^>]*)");

    private static final Pattern ATTRIBUTE =
        Pattern.compile("([^\\s=\"'>/]+)(?:\\s*=\\s*\"([^\"]*)\")?");

    /** React's {@code useId}, {@code :r1f:}, or a UUID, anywhere in the value. */
    private static final Pattern GENERATED =
        Pattern.compile(
            ":r[0-9a-z]+:"
                + "|[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}");

    /** The bundle's content hash in a file name, {@code image-Bx1k2_9a.png}. */
    private static final Pattern BUNDLE_HASH = Pattern.compile("-[A-Za-z0-9_-]{8}(?=\\.[a-z]+$)");

    private static final int TEXT_LENGTH = 40;

    private Anchor() {}

    static String of(String html) {
      final Matcher tag = OPENING_TAG.matcher(html);
      if (!tag.find()) {
        return "?:" + textOf(html);
      }
      final String name = tag.group(1).toLowerCase(Locale.ROOT);
      final Map<String, String> attributes = attributesOf(tag.group(2));
      for (final String attribute : NAMING_ATTRIBUTES) {
        final String value = attributes.get(attribute);
        if (value != null && !value.isBlank() && !GENERATED.matcher(value).find()) {
          return "[" + attribute + "=" + value + "]";
        }
      }
      final String text = textOf(html);
      if (!text.isEmpty()) {
        return name + ":" + text;
      }
      final String src = attributes.get("src");
      return name + ":" + (src == null ? "" : schemeOf(src));
    }

    private static Map<String, String> attributesOf(String attributes) {
      final Map<String, String> found = new TreeMap<>();
      final Matcher attribute = ATTRIBUTE.matcher(attributes);
      while (attribute.find()) {
        final String value = attribute.group(2);
        found.putIfAbsent(
            attribute.group(1).toLowerCase(Locale.ROOT),
            value == null ? null : value.replaceAll("\\s+", " ").strip());
      }
      return found;
    }

    /** The html's text, its tags stripped, digit runs as {@code #}, at most 40 characters. */
    private static String textOf(String html) {
      final String text =
          html.replaceAll("<[^>]*(>|$)", " ")
              .replaceAll("\\d+", "#")
              .replaceAll("\\s+", " ")
              .trim();
      return text.length() > TEXT_LENGTH ? text.substring(0, TEXT_LENGTH) : text;
    }

    /** A data URI's media type, else the file's name without the bundle's hash. */
    private static String schemeOf(String src) {
      if (src.startsWith("data:")) {
        final int end = indexOfAny(src, ";,");
        return end < 0 ? src : src.substring(0, end);
      }
      final String path = src.replaceAll("[?#].*$", "");
      final String file = path.substring(path.lastIndexOf('/') + 1);
      return BUNDLE_HASH.matcher(file).replaceFirst("");
    }

    private static int indexOfAny(String text, String characters) {
      for (int i = 0; i < text.length(); i++) {
        if (characters.indexOf(text.charAt(i)) >= 0) {
          return i;
        }
      }
      return -1;
    }
  }

  /**
   * {@code a11y/baseline.txt}: a header {@code # axe-core <version>}, {@code #} comments, and one
   * fingerprint a line, each naming one of the scanned pages, so no line sits where no test reads
   * it, and each after the one before it in sort order, so none is repeated.
   */
  record Baseline(String axeCoreVersion, Map<Scanned, Set<String>> lines) {

    private static final Pattern HEADER = Pattern.compile("^# axe-core (\\S+)");

    private static final Pattern LINE = Pattern.compile("^([^|]+) \\| ([a-z0-9-]+) \\| (.+)$");

    Set<String> linesOf(Scanned scanned) {
      return lines.getOrDefault(scanned, Set.of());
    }

    static Baseline read() {
      final Map<String, Scanned> byName =
          Arrays.stream(Scanned.values()).collect(Collectors.toMap(s -> s.title, s -> s));
      final Map<Scanned, Set<String>> lines = new TreeMap<>();
      String version = null;
      String previous = null;
      try (InputStream in = AxeScanIT.class.getClassLoader().getResourceAsStream(BASELINE)) {
        if (in == null) {
          throw new IllegalStateException(BASELINE + " is not on the classpath");
        }
        final BufferedReader reader =
            new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        String line;
        while ((line = reader.readLine()) != null) {
          final Matcher header = HEADER.matcher(line);
          if (version == null && header.find()) {
            version = header.group(1);
          }
          if (line.isBlank() || line.startsWith("#")) {
            continue;
          }
          final Matcher fingerprint = LINE.matcher(line.strip());
          final Scanned scanned = fingerprint.matches() ? byName.get(fingerprint.group(1)) : null;
          if (scanned == null) {
            throw new IllegalStateException(
                BASELINE
                    + " has a line of no scanned page, or not 'page | rule id | anchor': "
                    + line);
          }
          if (previous != null && line.strip().compareTo(previous) <= 0) {
            throw new IllegalStateException(
                BASELINE + " is out of order, or repeats a line: " + line + " after " + previous);
          }
          previous = line.strip();
          lines.computeIfAbsent(scanned, s -> new TreeSet<>()).add(previous);
        }
      } catch (IOException e) {
        throw new UncheckedIOException(e);
      }
      if (version == null) {
        throw new IllegalStateException(BASELINE + " has no header '# axe-core <version>'");
      }
      return new Baseline(version, lines);
    }
  }
}
