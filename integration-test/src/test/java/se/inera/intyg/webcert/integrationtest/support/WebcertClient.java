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
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.ArrayList;
import java.util.List;

/**
 * A client of the application an integration test starts, on whichever of its ports a request
 * names. It does not follow redirects, so a test sees the status the port answers with and not the
 * page a redirect leads to.
 *
 * <p>After {@link #fakeLogIn} every request carries the session's cookies. The client sends them
 * itself, in one {@code Cookie} header. A POST also carries the {@code XSRF-TOKEN} cookie's value
 * as {@code X-XSRF-TOKEN}, as the Webcert frontend sends it.
 */
public final class WebcertClient {

  private static final String XSRF_COOKIE = "XSRF-TOKEN=";

  private static final HttpClient HTTP =
      HttpClient.newBuilder().followRedirects(Redirect.NEVER).build();

  private final List<String> cookies = new ArrayList<>();

  /** A GET of the path on the port, with the session's cookies once logged in. */
  public HttpResponse<String> get(int port, String path) throws IOException, InterruptedException {
    return HTTP.send(
        withSession(HttpRequest.newBuilder(uri(port, path)).GET()).build(),
        BodyHandlers.ofString());
  }

  /**
   * A GET of the path on the port with the headers, given as one or more name and value pairs as
   * {@link HttpRequest.Builder#headers} takes them, and the session's cookies once logged in.
   */
  public HttpResponse<String> get(int port, String path, String... headers)
      throws IOException, InterruptedException {
    return HTTP.send(
        withSession(HttpRequest.newBuilder(uri(port, path)).headers(headers).GET()).build(),
        BodyHandlers.ofString());
  }

  /**
   * A POST of the JSON to the path on the port, with the session's cookies and the {@code
   * X-XSRF-TOKEN} header once logged in.
   */
  public HttpResponse<String> post(int port, String path, String json)
      throws IOException, InterruptedException {
    final HttpRequest.Builder request =
        withSession(
            HttpRequest.newBuilder(uri(port, path))
                .header("Content-Type", "application/json")
                .POST(BodyPublishers.ofString(json)));
    cookies.stream()
        .filter(cookie -> cookie.startsWith(XSRF_COOKIE))
        .findFirst()
        .ifPresent(
            cookie -> request.header("X-XSRF-TOKEN", cookie.substring(XSRF_COOKIE.length())));
    return HTTP.send(request.build(), BodyHandlers.ofString());
  }

  /**
   * A DELETE of the path on the port, with the session's cookies once logged in. It sends no {@code
   * X-XSRF-TOKEN}: testability's deletes need neither a session nor the token.
   */
  public HttpResponse<String> delete(int port, String path)
      throws IOException, InterruptedException {
    return HTTP.send(
        withSession(HttpRequest.newBuilder(uri(port, path)).DELETE()).build(),
        BodyHandlers.ofString());
  }

  /**
   * Logs in through testability's fake login as the user at the unit, and keeps the cookies the
   * response sets for the requests after it. The caller asserts the status: 204 when it succeeds.
   */
  public HttpResponse<String> fakeLogIn(int port, String hsaId, String unitId)
      throws IOException, InterruptedException {
    final String user =
        """
        {"hsaId":"%s","enhetId":"%s","origin":"NORMAL"}"""
            .formatted(hsaId, unitId);
    final HttpResponse<String> response =
        HTTP.send(
            HttpRequest.newBuilder(uri(port, "/testability/fake"))
                .header("Content-Type", "application/json")
                .POST(BodyPublishers.ofString(user))
                .build(),
            BodyHandlers.ofString());
    cookies.clear();
    response.headers().allValues("Set-Cookie").stream()
        .map(WebcertClient::nameAndValue)
        .forEach(cookies::add);
    return response;
  }

  /** The request with the session's cookies in one {@code Cookie} header, once logged in. */
  private HttpRequest.Builder withSession(HttpRequest.Builder request) {
    if (!cookies.isEmpty()) {
      request.header("Cookie", String.join("; ", cookies));
    }
    return request;
  }

  private static URI uri(int port, String path) {
    return URI.create("http://localhost:" + port + path);
  }

  private static String nameAndValue(String setCookie) {
    final int attributes = setCookie.indexOf(';');
    return attributes < 0 ? setCookie : setCookie.substring(0, attributes);
  }
}
