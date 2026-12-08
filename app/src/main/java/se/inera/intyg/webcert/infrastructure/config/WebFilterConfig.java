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
package se.inera.intyg.webcert.infrastructure.config;

import jakarta.servlet.DispatcherType;
import java.util.EnumSet;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import se.inera.intyg.webcert.infrastructure.logging.AccessLogFilter;
import se.inera.intyg.webcert.infrastructure.logging.MdcServletFilter;
import se.inera.intyg.webcert.infrastructure.logging.MdcUserServletFilter;
import se.inera.intyg.webcert.infrastructure.security.filter.PrincipalUpdatedFilter;
import se.inera.intyg.webcert.infrastructure.security.filter.RequestContextHolderUpdateFilter;
import se.inera.intyg.webcert.infrastructure.security.filter.SessionTimeoutFilter;
import se.inera.intyg.webcert.infrastructure.web.SpaPaths;
import se.inera.intyg.webcert.infrastructure.web.filter.AllowCorsFilter;
import se.inera.intyg.webcert.infrastructure.web.filter.DefaultCharacterEncodingFilter;
import se.inera.intyg.webcert.infrastructure.web.filter.LaunchIdValidationFilter;
import se.inera.intyg.webcert.infrastructure.web.filter.UnitSelectedAssuranceFilter;

/**
 * Registers all servlet filters with explicit ordering, preserving the order from the legacy
 * web.xml. Bean method names use the "Registration" suffix to avoid conflicts with the existing
 * {@code @Component} filter beans of the same base name.
 *
 * <p>springSecurityFilterChain (order 60) and springSessionRepositoryFilter (order 10) are
 * auto-managed by Spring Boot and Spring Session via application.properties:
 *
 * <ul>
 *   <li>spring.security.filter.order=60
 *   <li>spring.session.servlet.filter-order=10
 * </ul>
 */
@Configuration
@RequiredArgsConstructor
public class WebFilterConfig {

  // @Component filters — inject the existing Spring-managed beans
  private final MdcServletFilter mdcServletFilter;
  private final MdcUserServletFilter mdcUserServletFilter;
  private final DefaultCharacterEncodingFilter defaultCharacterEncodingFilter;
  private final UnitSelectedAssuranceFilter unitSelectedAssuranceFilter;
  private final LaunchIdValidationFilter launchIdValidationFilter;
  private final AllowCorsFilter allowCorsFilter;

  // Order 20 — updates RequestContextHolder after spring-session sets up the session
  @Bean
  public FilterRegistrationBean<RequestContextHolderUpdateFilter>
      requestContextHolderUpdateFilterRegistration() {
    var registration = new FilterRegistrationBean<>(new RequestContextHolderUpdateFilter());
    registration.addUrlPatterns("/*");
    registration.setOrder(20);
    return registration;
  }

  // Order 30 — MDC correlation IDs for logging
  @Bean
  public FilterRegistrationBean<MdcServletFilter> mdcServletFilterRegistration() {
    var registration = new FilterRegistrationBean<>(mdcServletFilter);
    registration.addUrlPatterns("/*");
    registration.setOrder(30);
    return registration;
  }

  // Order 40 — character encoding fix for legacy PDF view URLs
  @Bean
  public FilterRegistrationBean<DefaultCharacterEncodingFilter>
      defaultCharacterEncodingFilterRegistration() {
    var registration = new FilterRegistrationBean<>(defaultCharacterEncodingFilter);
    registration.addUrlPatterns("/v2/visa/intyg/*");
    registration.setOrder(40);
    return registration;
  }

  // Order 45 — one access-log line per request. Inside MdcServletFilter (30), so the line carries
  // the trace id, and outside Spring Security (60), so a request it or the port guard rejects is
  // logged with its answer.
  @Bean
  public FilterRegistrationBean<AccessLogFilter> accessLogFilterRegistration() {
    var registration = new FilterRegistrationBean<>(new AccessLogFilter());
    registration.addUrlPatterns("/*");
    registration.setOrder(45);
    return registration;
  }

  // Order 50 — custom session timeout (runs before Spring Security so it can pre-invalidate).
  // Status polls and the frontend bundle's files do not renew the session; a page load does.
  // The bundle's files are SpaPaths' (SpaPaths.bundleFilePaths). A GET or a HEAD of them the
  // filter does not see at all (SpaPaths.isBundleFileGet); the list still spares the other
  // methods of them, and index.html.
  @Bean
  public FilterRegistrationBean<SessionTimeoutFilter> sessionTimeoutFilterRegistration() {
    var filter = new SessionTimeoutFilter();
    filter.setSkipRenewSessionUrls(
        Stream.concat(
                Stream.of("/moduleapi/stat", "/api/session-auth-check/ping", "/index.html"),
                SpaPaths.bundleFilePaths().stream())
            .collect(Collectors.joining(",")));
    var registration = new FilterRegistrationBean<>(filter);
    registration.addUrlPatterns("/*");
    registration.setOrder(50);
    return registration;
  }

  // Order 70 — detects principal changes and touches the Redis session so changes are persisted
  @Bean
  public FilterRegistrationBean<PrincipalUpdatedFilter> principalUpdatedFilterRegistration() {
    var registration = new FilterRegistrationBean<>(new PrincipalUpdatedFilter());
    registration.addUrlPatterns("/*");
    registration.setOrder(70);
    return registration;
  }

  // Order 80 — verifies a unit is selected before allowing access to api/moduleapi
  @Bean
  public FilterRegistrationBean<UnitSelectedAssuranceFilter>
      unitSelectedAssuranceFilterRegistration() {
    var registration = new FilterRegistrationBean<>(unitSelectedAssuranceFilter);
    registration.addUrlPatterns("/api/*", "/moduleapi/*");
    registration.setInitParameters(
        Map.of(
            "ignoredUrls",
            "/api/config,/api/anvandare,/api/anvandare/andraenhet,/api/jslog,/moduleapi/stat,/api/user"));
    registration.setOrder(80);
    return registration;
  }

  // Order 100 — populates MDC with authenticated user details for logging
  @Bean
  public FilterRegistrationBean<MdcUserServletFilter> mdcUserServletFilterRegistration() {
    var registration = new FilterRegistrationBean<>(mdcUserServletFilter);
    registration.addUrlPatterns("/*");
    registration.setOrder(100);
    return registration;
  }

  // Order 120 — validates launchId header on api/moduleapi requests
  @Bean
  public FilterRegistrationBean<LaunchIdValidationFilter> launchIdValidationFilterRegistration() {
    var registration = new FilterRegistrationBean<>(launchIdValidationFilter);
    registration.addUrlPatterns("/api/*", "/moduleapi/*");
    registration.setOrder(120);
    return registration;
  }

  // Order 130 — allows CORS for the session invalidation endpoint
  @Bean
  public FilterRegistrationBean<AllowCorsFilter> allowCorsFilterRegistration() {
    var registration = new FilterRegistrationBean<>(allowCorsFilter);
    registration.addUrlPatterns("/api/v1/session/invalidate");
    registration.setDispatcherTypes(EnumSet.of(DispatcherType.REQUEST));
    registration.setOrder(130);
    return registration;
  }
}
