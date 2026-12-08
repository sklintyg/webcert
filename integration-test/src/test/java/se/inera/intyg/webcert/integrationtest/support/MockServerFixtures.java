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

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.testcontainers.mockserver.MockServerContainer;

/**
 * The fixtures of a MockServer, through its REST API: a scenario's fixture of a service loaded as
 * its expectations, and the requests it received read back.
 *
 * <p>A fixture is {@code fixtures/<scenario>/<service>.json} on the classpath, a JSON array of
 * MockServer expectations that {@code integration-test/capture/normalise.jq} made from a capture of
 * the real service, as {@code docs/integration-test/capture.md} describes. It is never edited by
 * hand. {@code fixtures/manifest.md} names each scenario's capture.
 *
 * <p>A fixture may carry placeholders, {@code ${name}}, where the capture had a value that differs
 * per run, such as the id of a certificate Webcert created; the manifest names them. They are
 * filled before the fixture is loaded, and a fixture with one left unfilled is not loaded.
 */
public final class MockServerFixtures {

  private static final HttpClient HTTP = HttpClient.newHttpClient();

  private static final Pattern PLACEHOLDER = Pattern.compile("\\$\\{([^}]+)}");

  private final MockServerContainer mockServer;

  /** The fixtures of the MockServer, which need not be started until the first request. */
  public MockServerFixtures(MockServerContainer mockServer) {
    this.mockServer = mockServer;
  }

  /** Loads the scenario's fixture of the service, which has no placeholders, as expectations. */
  public void load(String scenario, String service) {
    load(scenario, service, Map.of());
  }

  /**
   * Loads the scenario's fixture of the service as the MockServer's expectations, each placeholder
   * {@code ${name}} in it replaced by the value of {@code name}.
   *
   * @throws IllegalArgumentException if the fixture has a placeholder the values do not fill, so a
   *     forgotten value fails here and not as the MockServer's 502 to a request it no longer
   *     matches
   */
  public void load(String scenario, String service, Map<String, String> placeholders) {
    final String fixture = "fixtures/" + scenario + "/" + service + ".json";
    send(
        "/mockserver/expectation",
        filled(fixture, read(fixture), placeholders),
        201,
        "loading " + fixture);
  }

  /**
   * The requests the MockServer received with the method on the path, as MockServer's JSON array of
   * them, oldest first.
   */
  public String received(String method, String path) {
    final String matcher =
        """
        {"method":"%s","path":"%s"}"""
            .formatted(method, path);
    return send(
        "/mockserver/retrieve?type=REQUESTS&format=JSON",
        matcher,
        200,
        "retrieving the requests " + method + " " + path);
  }

  private String send(String path, String body, int expectedStatus, String what) {
    try {
      final HttpResponse<String> response =
          HTTP.send(
              HttpRequest.newBuilder(URI.create(mockServer.getEndpoint() + path))
                  .header("Content-Type", "application/json")
                  .PUT(BodyPublishers.ofString(body))
                  .build(),
              BodyHandlers.ofString());
      if (response.statusCode() != expectedStatus) {
        throw new IllegalStateException(
            "MockServer answered %d %s".formatted(response.statusCode(), what)
                + ": "
                + response.body());
      }
      return response.body();
    } catch (IOException e) {
      throw new UncheckedIOException(what, e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException(what, e);
    }
  }

  private static String filled(String fixture, String json, Map<String, String> placeholders) {
    final Matcher placeholder = PLACEHOLDER.matcher(json);
    final StringBuilder filled = new StringBuilder();
    while (placeholder.find()) {
      final String value = placeholders.get(placeholder.group(1));
      if (value == null) {
        throw new IllegalArgumentException(
            "No value for the placeholder " + placeholder.group() + " of " + fixture);
      }
      placeholder.appendReplacement(filled, Matcher.quoteReplacement(value));
    }
    placeholder.appendTail(filled);
    return filled.toString();
  }

  private static String read(String resource) {
    try (InputStream fixture =
        MockServerFixtures.class.getClassLoader().getResourceAsStream(resource)) {
      if (fixture == null) {
        throw new IllegalArgumentException("No fixture " + resource + " on the classpath");
      }
      return new String(fixture.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException(resource, e);
    }
  }
}
