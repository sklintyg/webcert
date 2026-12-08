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

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.springframework.http.HttpMethod;

/**
 * The backend's paths, which the Webcert frontend's fallback to {@code index.html} leaves alone and
 * which a GET or a HEAD without a login is not let into. A path is the backend's when its first
 * segment, whole, is one of the prefixes: {@code /api/user} is, {@code /apiary} is not.
 *
 * <p>The prefixes are the first segments of every controller's mapping, of the paths the security
 * chain's own filters and libraries serve, and of Spring Boot's error path. A new controller's path
 * must lie under one of these prefixes; {@code SpaPathsCoverageTest} fails otherwise. A path that a
 * library or Spring Boot serves without a controller, as {@code webjars} is, no scan sees: it is
 * added here by hand.
 *
 * <p>{@code services}, {@code internalapi} and {@code actuator} are also {@code PortGuardFilter}'s,
 * which keeps them off the application port but lets {@code internalapi} through on the internal
 * port, where the fallback would otherwise answer an unmapped path with the app. The two lists are
 * kept in step by hand: a prefix added to the guard's list is added here too. {@code SpaServingIT}
 * pins {@code internalapi} only. Vite's proxy list in {@code frontend/vite.config.ts}, which {@code
 * pnpm dev} serves the app through, carries the same prefixes but the four no browser reaches,
 * {@code server-error} and the guard's three; {@code ViteProxyPrefixesTest} pins it.
 *
 * <p>It also names the bundle's files, those under {@code /assets/} and the public root files,
 * whose GET or HEAD needs no session and no CSRF token ({@link #isBundleFileGet}).
 *
 * <p>A HEAD is taken as a GET, here as by Spring MVC: it is the GET without its body (RFC 9110,
 * section 9.3.2), and goes through the same chain and handler as the GET. Its answer has the GET's
 * headers. Every other method is not taken.
 */
public final class SpaPaths {

  private static final Set<String> BACKEND_PREFIXES =
      Set.of(
          // The controllers' mappings
          "api",
          "authtestability",
          "testability",
          "moduleapi",
          "stubs",
          "visa",
          "v2",
          "webcert",
          "maillink",
          // What the security chain serves: SAML, login and logout, and the entry point's
          // /web/maillink/**
          "saml2",
          "login",
          "logout",
          "web",
          // What nginx proxies besides the above
          "v1",
          "fake",
          // springdoc's API docs and UI
          "v3",
          "swagger-ui",
          "swagger-ui.html",
          // Spring Boot's webjars handler, /webjars/**; springdoc puts swagger-ui there
          "webjars",
          // Spring Boot's error path: must equal spring.web.error.path, without its slash, and
          // ServerErrorController's mapping
          "server-error",
          // PortGuardFilter's: the SOAP port's, the internal port's and the management port's
          "services",
          "internalapi",
          "actuator");

  /** Where the bundle's hashed files are. */
  private static final String ASSETS = "/assets/";

  /**
   * The bundle's public root files, those of {@code frontend/public}. {@code SpaServingIT} reads
   * the bundle's root from the classpath and fails on a file there, but {@code index.html}, not
   * listed here. {@code WebFilterConfig}'s skip list for {@code SessionTimeoutFilter} takes the
   * same files, and {@code /assets/}, from {@link #bundleFilePaths}.
   */
  private static final List<String> BUNDLE_ROOT_FILES =
      List.of("favicon.ico", "logo192.png", "logo512.png", "manifest.json", "robots.txt");

  private SpaPaths() {}

  /**
   * The backend's prefixes, each a first segment without its slash, for the tests that pin them.
   */
  static Set<String> backendPrefixes() {
    return BACKEND_PREFIXES;
  }

  /**
   * Whether the path, within the application, is the backend's: its first segment is one of the
   * backend's prefixes. The path may start with {@code /}, as a request's does, or not, as a
   * resource handler's does.
   */
  public static boolean isBackendPath(String path) {
    final String withoutLeadingSlash = path.startsWith("/") ? path.substring(1) : path;
    final int endOfFirstSegment = withoutLeadingSlash.indexOf('/');
    final String firstSegment =
        endOfFirstSegment < 0
            ? withoutLeadingSlash
            : withoutLeadingSlash.substring(0, endOfFirstSegment);
    return BACKEND_PREFIXES.contains(firstSegment);
  }

  /**
   * Whether the request is a GET or a HEAD of the Webcert frontend, which needs no login: of a path
   * outside the backend's, which the bundle's files and the app's {@code index.html} answer. The
   * path is the one the servlet container decoded and mapped, its servlet path and path info, as
   * the dispatcher servlet's handlers see it.
   */
  public static boolean isFrontendGet(HttpServletRequest request) {
    return isGetOrHead(request) && !isBackendPath(pathOf(request));
  }

  /**
   * Whether the request is a GET or a HEAD of one of the bundle's files: a file under {@code
   * /assets/} or one of the public root files. Their responses need no session and no CSRF token.
   * {@code index.html} is not one of them: it is the app, whose first API call needs the {@code
   * XSRF-TOKEN} cookie its response sets. The path is read as {@link #isFrontendGet} reads it.
   */
  public static boolean isBundleFileGet(HttpServletRequest request) {
    if (!isGetOrHead(request)) {
      return false;
    }
    final String path = pathOf(request);
    return (path.startsWith(ASSETS) && path.length() > ASSETS.length())
        || (path.startsWith("/") && BUNDLE_ROOT_FILES.contains(path.substring(1)));
  }

  /**
   * The paths, each with its slash, by which a request's URI names the bundle's files: {@code
   * /assets/}, under which the hashed files are, then each public root file. {@code
   * WebFilterConfig}'s skip list for {@code SessionTimeoutFilter} takes them, so that a request for
   * one of the files does not renew the session.
   */
  public static List<String> bundleFilePaths() {
    return Stream.concat(Stream.of(ASSETS), BUNDLE_ROOT_FILES.stream().map(file -> "/" + file))
        .toList();
  }

  /** A HEAD is the GET without its body. */
  private static boolean isGetOrHead(HttpServletRequest request) {
    final String method = request.getMethod();
    return HttpMethod.GET.matches(method) || HttpMethod.HEAD.matches(method);
  }

  /**
   * The request's path within the application, as {@link #isFrontendGet} reads it: its servlet path
   * and its path info, the context path not included.
   */
  public static String pathOf(HttpServletRequest request) {
    final String pathInfo = request.getPathInfo();
    return pathInfo == null ? request.getServletPath() : request.getServletPath() + pathInfo;
  }
}
