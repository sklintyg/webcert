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
package se.inera.intyg.webcert.infrastructure.security.filter;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.web.header.HeaderWriter;
import org.springframework.security.web.header.writers.CacheControlHeadersWriter;
import org.springframework.security.web.header.writers.HstsHeaderWriter;
import org.springframework.security.web.header.writers.PermissionsPolicyHeaderWriter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;
import org.springframework.security.web.header.writers.XContentTypeOptionsHeaderWriter;
import org.springframework.security.web.header.writers.XXssProtectionHeaderWriter;
import org.springframework.security.web.header.writers.XXssProtectionHeaderWriter.HeaderValue;
import org.springframework.web.filter.OncePerRequestFilter;
import se.inera.intyg.webcert.infrastructure.security.auth.FrameAncestorsHeaderWriter;

/**
 * Writes the main security chain's headers on an error dispatch, which Spring Security's {@code
 * HeaderWriterFilter} skips. The firewall's rejection and the servlet container's own errors, such
 * as its 404 for {@code /META-INF/**}, call {@code sendError} before any chain's header writer has
 * run, and reach the application only as an error dispatch to {@code /server-error}; without this
 * filter their responses carry none of the headers the chains write.
 *
 * <p>The writers are Spring Security's own, as the main chain's {@code .headers(...)} in {@code
 * WebSecurityConfig#filterChain} configures them: {@code X-Content-Type-Options}, {@code
 * X-XSS-Protection} disabled, {@code Cache-Control} with {@code Pragma} and {@code Expires}, HSTS
 * on a secure request, {@code Referrer-Policy} as {@link #REFERRER_POLICY}, {@code
 * Permissions-Policy} as {@link #PERMISSIONS_POLICY}, and the frame headers by the original
 * request's path. The list is a copy of that configuration, not read from it: a header added to or
 * changed in either chain's {@code .headers(...)} is added or changed here too, and both chains'
 * comments there say so. Each leaves a header the response already carries, so on a request whose
 * first dispatch passed {@code HeaderWriterFilter}, which wrote the headers when its {@code
 * sendError} committed the response, nothing is replaced, an asset's year in {@code Cache-Control}
 * included.
 *
 * <p>It belongs on the main chain only: an error dispatch's path, {@code /server-error}, matches no
 * other chain.
 */
public class ErrorDispatchHeadersFilter extends OncePerRequestFilter {

  /** The {@code Referrer-Policy} of every response: both chains' and this filter's. */
  public static final ReferrerPolicy REFERRER_POLICY =
      ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN;

  /**
   * The {@code Permissions-Policy} of every response: both chains' and this filter's. It denies
   * Webcert's documents and every frame in them the camera, the location, the Payment Request API
   * and WebUSB, and keeps full screen to Webcert's own origin, so that a frame from another origin
   * may not go full screen even when its {@code allow} attribute asks for it; nothing in Webcert
   * goes full screen. It does not name the microphone, so the browser's default for it holds
   * unchanged.
   */
  public static final String PERMISSIONS_POLICY =
      "camera=(), geolocation=(), payment=(), usb=(), fullscreen=(self)";

  private final List<HeaderWriter> headerWriters;

  public ErrorDispatchHeadersFilter(FrameAncestorsHeaderWriter frameAncestorsHeaderWriter) {
    final XXssProtectionHeaderWriter xssProtection = new XXssProtectionHeaderWriter();
    xssProtection.setHeaderValue(HeaderValue.DISABLED);
    this.headerWriters =
        List.of(
            new XContentTypeOptionsHeaderWriter(),
            xssProtection,
            new CacheControlHeadersWriter(),
            new HstsHeaderWriter(),
            new ReferrerPolicyHeaderWriter(REFERRER_POLICY),
            new PermissionsPolicyHeaderWriter(PERMISSIONS_POLICY),
            frameAncestorsHeaderWriter);
  }

  @Override
  protected boolean shouldNotFilterErrorDispatch() {
    return false;
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    return request.getDispatcherType() != DispatcherType.ERROR;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    headerWriters.forEach(writer -> writer.writeHeaders(request, response));
    chain.doFilter(request, response);
  }
}
