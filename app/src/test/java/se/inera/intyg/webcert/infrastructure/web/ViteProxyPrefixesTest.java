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
package se.inera.intyg.webcert.infrastructure.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * Pins Vite's proxy list in {@code frontend/vite.config.ts} to {@link SpaPaths}' prefixes. Under
 * {@code pnpm dev}, Vite answers a path it does not proxy with the app's {@code index.html}: a
 * backend prefix missing from its list gets the app instead of the backend, and a key that is no
 * backend prefix sends an app route to the backend, both the opposite of the jar. Vite proxies
 * every prefix but the four no browser reaches, and nothing else.
 *
 * <p>The list is read from the file, relative to the working directory {@code app/}: with the
 * comments after {@code const proxy = [} removed, every quoted {@code '/…'} between it and the next
 * {@code ]}, without its slash. Anything else left in the list but commas and whitespace, such as a
 * double-quoted key, a template literal, a RegExp or a spread, fails both list cases with that
 * text, as a key this reading cannot see would otherwise pass unseen. {@code app/build.gradle}
 * declares the file an input of {@code :app:test}, so a change of it alone runs this test again.
 */
class ViteProxyPrefixesTest {

  private static final Path VITE_CONFIG = Path.of("..", "frontend", "vite.config.ts");

  private static final String PROXY_LIST_START = "const proxy = [";

  private static final Pattern QUOTED_KEY = Pattern.compile("'/([^']+)'");

  private static final Pattern COMMENT = Pattern.compile("/\\*.*?\\*/|//[^\\n]*", Pattern.DOTALL);

  private static final Pattern SEPARATORS = Pattern.compile("[\\s,]+");

  /** {@link SpaPaths}' prefixes that no browser reaches, which Vite does not proxy. */
  private static final Set<String> NEVER_BROWSER =
      Set.of(
          // Spring Boot's error dispatch: a direct request of it is answered 404 with no body
          "server-error",
          // PortGuardFilter's, served on the SOAP, the internal and the management port only: the
          // application port, the one a browser reaches, answers them 404
          "services",
          "internalapi",
          "actuator");

  @Test
  void viteProxiesEveryPrefixABrowserReaches() throws IOException {
    final var notProxied = new TreeSet<>(browserPrefixes());
    notProxied.removeAll(viteProxyPrefixes());

    assertThat(notProxied)
        .as("SpaPaths prefixes a browser reaches that Vite does not proxy")
        .isEmpty();
  }

  @Test
  void viteProxiesNothingButThePrefixesABrowserReaches() throws IOException {
    final var proxiedBeyond = viteProxyPrefixes();
    proxiedBeyond.removeAll(browserPrefixes());

    assertThat(proxiedBeyond)
        .as("Vite proxy keys that are no SpaPaths prefix a browser reaches")
        .isEmpty();
  }

  @Test
  void theNeverBrowserPrefixesAreBackendPrefixes() {
    assertThat(SpaPaths.backendPrefixes())
        .as("SpaPaths prefixes, which the never-browser ones must be among")
        .containsAll(NEVER_BROWSER);
  }

  private static SortedSet<String> browserPrefixes() {
    final var prefixes = new TreeSet<>(SpaPaths.backendPrefixes());
    prefixes.removeAll(NEVER_BROWSER);
    return prefixes;
  }

  private static SortedSet<String> viteProxyPrefixes() throws IOException {
    final var configPath = VITE_CONFIG.toAbsolutePath().normalize();
    if (!Files.isRegularFile(configPath)) {
      return fail("No Vite config at %s", configPath);
    }

    final var config = Files.readString(configPath);
    final var start = config.indexOf(PROXY_LIST_START);
    final var afterStart =
        start < 0
            ? ""
            : COMMENT.matcher(config.substring(start + PROXY_LIST_START.length())).replaceAll("");
    final var end = afterStart.indexOf(']');
    if (end < 0) {
      return fail("No proxy list, %s … ], in %s", PROXY_LIST_START, configPath);
    }

    final var list = afterStart.substring(0, end);
    final var leftover =
        SEPARATORS.matcher(QUOTED_KEY.matcher(list).replaceAll(" ")).replaceAll(" ").strip();
    if (!leftover.isEmpty()) {
      return fail("Proxy list in %s holds more than quoted '/…' keys: %s", configPath, leftover);
    }

    final var prefixes = new TreeSet<String>();
    final var keys = QUOTED_KEY.matcher(list);
    while (keys.find()) {
      prefixes.add(keys.group(1));
    }
    return prefixes;
  }
}
