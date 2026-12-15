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

import static org.springframework.security.config.Customizer.withDefaults;
import static se.inera.intyg.webcert.infrastructure.security.auth.common.AuthConstants.ATTRIBUTE_EMPLOYEE_HSA_ID;
import static se.inera.intyg.webcert.infrastructure.security.auth.common.AuthConstants.ATTRIBUTE_IDENTITY_PROVIDER_FOR_SIGN;
import static se.inera.intyg.webcert.infrastructure.security.auth.common.AuthConstants.ATTRIBUTE_LOGIN_METHOD;
import static se.inera.intyg.webcert.infrastructure.security.auth.common.AuthConstants.ATTRIBUTE_SECURITY_LEVEL_DESCRIPTION;
import static se.inera.intyg.webcert.infrastructure.security.auth.common.AuthConstants.ATTRIBUTE_SUBJECT_SERIAL_NUMBER;
import static se.inera.intyg.webcert.infrastructure.security.auth.common.AuthConstants.AUTHN_CONTEXT_CLASS_REF_PATTERN;
import static se.inera.intyg.webcert.infrastructure.security.auth.common.AuthConstants.ELEMENT_LOCAL_NAME_SESSION_INDEX;
import static se.inera.intyg.webcert.infrastructure.security.auth.common.AuthConstants.METADATA_LOCATION_STRING_TEMPLATE;
import static se.inera.intyg.webcert.infrastructure.security.auth.common.AuthConstants.NAMESPACE_PREFIX_SAML2P;
import static se.inera.intyg.webcert.infrastructure.security.auth.common.AuthConstants.REGISTRATION_ID_ELEG;
import static se.inera.intyg.webcert.infrastructure.security.auth.common.AuthConstants.REGISTRATION_ID_SITHS;
import static se.inera.intyg.webcert.infrastructure.security.auth.common.AuthConstants.REGISTRATION_ID_SITHS_NORMAL;
import static se.inera.intyg.webcert.infrastructure.security.auth.common.AuthConstants.SAML_2_0_NAMEID_FORMAT_TRANSIENT;
import static se.inera.intyg.webcert.infrastructure.security.auth.common.AuthConstants.SAML_2_0_PROTOCOL;

import java.io.FileInputStream;
import java.io.IOException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.opensaml.core.xml.schema.impl.XSStringImpl;
import org.opensaml.saml.saml2.core.SessionIndex;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer.FrameOptionsConfig;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.saml2.core.Saml2X509Credential;
import org.springframework.security.saml2.provider.service.authentication.OpenSaml5AuthenticationProvider;
import org.springframework.security.saml2.provider.service.authentication.OpenSaml5AuthenticationProvider.ResponseAuthenticationConverter;
import org.springframework.security.saml2.provider.service.authentication.Saml2AssertionAuthentication;
import org.springframework.security.saml2.provider.service.registration.InMemoryRelyingPartyRegistrationRepository;
import org.springframework.security.saml2.provider.service.registration.RelyingPartyRegistration;
import org.springframework.security.saml2.provider.service.registration.RelyingPartyRegistrationRepository;
import org.springframework.security.saml2.provider.service.registration.RelyingPartyRegistrations;
import org.springframework.security.saml2.provider.service.web.DefaultRelyingPartyRegistrationResolver;
import org.springframework.security.saml2.provider.service.web.authentication.OpenSaml5AuthenticationRequestResolver;
import org.springframework.security.saml2.provider.service.web.authentication.Saml2AuthenticationRequestResolver;
import org.springframework.security.saml2.provider.service.web.authentication.logout.OpenSaml5LogoutRequestResolver;
import org.springframework.security.saml2.provider.service.web.authentication.logout.Saml2LogoutRequestResolver;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.header.HeaderWriterFilter;
import org.springframework.security.web.savedrequest.NullRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisIndexedHttpSession;
import org.springframework.session.web.http.DefaultCookieSerializer;
import org.springframework.util.ResourceUtils;
import se.inera.intyg.webcert.infrastructure.security.auth.CsrfCookieFilter;
import se.inera.intyg.webcert.infrastructure.security.auth.CustomAccessDeniedHandler;
import se.inera.intyg.webcert.infrastructure.security.auth.CustomAuthenticationEntrypoint;
import se.inera.intyg.webcert.infrastructure.security.auth.CustomAuthenticationFailureHandler;
import se.inera.intyg.webcert.infrastructure.security.auth.CustomAuthenticationSuccessHandler;
import se.inera.intyg.webcert.infrastructure.security.auth.FrameAncestorsHeaderWriter;
import se.inera.intyg.webcert.infrastructure.security.auth.Saml2AuthenticationToken;
import se.inera.intyg.webcert.infrastructure.security.auth.SpaCsrfTokenRequestHandler;
import se.inera.intyg.webcert.infrastructure.security.auth.WebcertUserDetailsService;
import se.inera.intyg.webcert.infrastructure.security.auth.common.AuthConstants;
import se.inera.intyg.webcert.infrastructure.security.auth.eleg.ElegAuthenticationMethodResolver;
import se.inera.intyg.webcert.infrastructure.security.auth.eleg.ElegWebCertUserDetailsService;
import se.inera.intyg.webcert.infrastructure.security.cookie.IneraCookieSerializer;
import se.inera.intyg.webcert.infrastructure.security.filter.ErrorDispatchHeadersFilter;
import se.inera.intyg.webcert.infrastructure.security.filter.PortGuardFilter;
import se.inera.intyg.webcert.infrastructure.security.filter.ServiceConsumerAllowListFilter;
import se.inera.intyg.webcert.infrastructure.security.filter.SessionHidingFilter;
import se.inera.intyg.webcert.infrastructure.web.FrontendBuild;
import se.inera.intyg.webcert.infrastructure.web.SpaPaths;
import se.inera.intyg.webcert.infrastructure.web.filter.FrontendBuildCacheFilter;

@Configuration(proxyBeanMethods = false)
@Slf4j
@EnableWebSecurity
@RequiredArgsConstructor
@EnableRedisIndexedHttpSession
public class WebSecurityConfig {

  private final ElegWebCertUserDetailsService elegWebCertUserDetailsService;
  private final ElegAuthenticationMethodResolver elegAuthMethodResolver;
  private final WebcertUserDetailsService webcertUserDetailsService;
  private final CustomAuthenticationFailureHandler customAuthenticationFailureHandler;
  private final CustomAuthenticationSuccessHandler customAuthenticationSuccessHandler;
  private final Environment environment;

  /**
   * Spring Boot's error path, where a 404 or a 500 is dispatched; a client without a login gets the
   * error, not a redirect.
   */
  @Value("${spring.web.error.path}")
  private String serverErrorPath;

  @Value("${saml.sp.entity.id.eleg}")
  private String samlEntityIdEleg;

  @Value("${saml.sp.entity.id.siths}")
  private String samlEntityIdSiths;

  @Value("${saml.sp.entity.id.siths.normal}")
  private String samlEntityIdSithsNormal;

  @Value("${saml.sp.assertion.consumer.service.location.siths}")
  private String assertionConsumerServiceLocationSiths;

  @Value("${saml.sp.assertion.consumer.service.location.eleg}")
  private String assertionConsumerServiceLocationEleg;

  @Value("${saml.sp.assertion.consumer.service.location.siths.normal}")
  private String assertionConsumerServiceLocationSithsNormal;

  @Value("${saml.idp.metadata.location.siths}")
  private String samlIdpMetadataLocationSiths;

  @Value("${saml.idp.metadata.location.eleg}")
  private String samlIdpMetadataLocationEleg;

  @Value("${saml.sp.single.logout.service.location}")
  private String singleLogoutServiceLocation;

  @Value("${saml.sp.single.logout.service.response.location}")
  private String singleLogoutServiceResponseLocation;

  @Value("${saml.logout.success.url}")
  private String samlLogoutSuccessUrl;

  @Value("${saml.keystore.type:PKCS12}")
  private String keyStoreTypeSiths;

  @Value("${sakerhetstjanst.saml.keystore.file}")
  private String keyStorePath;

  @Value("${sakerhetstjanst.saml.keystore.alias}")
  private String keyAlias;

  @Value("${sakerhetstjanst.saml.keystore.password}")
  private String keyStorePassword;

  @Value("${webcert.domain.name}")
  private String webcertDomainName;

  @Value("${soap.port}")
  private int soapPort;

  @Value("${internal.api.port}")
  private int internalApiPort;

  @Value("${app.security.service-consumer-allow-list.enabled}")
  private boolean serviceConsumerAllowListEnabled;

  @Value("${app.security.service-consumer-allow-list.hsa-ids}")
  private List<String> serviceConsumerAllowListHsaIds;

  @Bean
  public RelyingPartyRegistrationRepository relyingPartyRegistrationRepository()
      throws KeyStoreException,
          UnrecoverableKeyException,
          NoSuchAlgorithmException,
          IOException,
          CertificateException {

    final var keyStoreSiths = KeyStore.getInstance(keyStoreTypeSiths);
    keyStoreSiths.load(
        new FileInputStream(ResourceUtils.getFile(keyStorePath)), keyStorePassword.toCharArray());
    final var appPrivateKey =
        (PrivateKey) keyStoreSiths.getKey(keyAlias, keyStorePassword.toCharArray());
    final var appCertificate = (X509Certificate) keyStoreSiths.getCertificate(keyAlias);

    final var registrationEleg =
        buildRegistration(
            samlIdpMetadataLocationEleg,
            REGISTRATION_ID_ELEG,
            samlEntityIdEleg,
            assertionConsumerServiceLocationEleg,
            appPrivateKey,
            appCertificate);

    final var registrationSiths =
        buildRegistration(
            samlIdpMetadataLocationSiths,
            REGISTRATION_ID_SITHS,
            samlEntityIdSiths,
            assertionConsumerServiceLocationSiths,
            appPrivateKey,
            appCertificate);

    final var registrationSithsNormal =
        buildRegistration(
            samlIdpMetadataLocationSiths,
            REGISTRATION_ID_SITHS_NORMAL,
            samlEntityIdSithsNormal,
            assertionConsumerServiceLocationSithsNormal,
            appPrivateKey,
            appCertificate);

    return new InMemoryRelyingPartyRegistrationRepository(
        List.of(registrationSiths, registrationEleg, registrationSithsNormal));
  }

  /**
   * The bundle's files, a GET or a HEAD under {@code /assets/} or of a public root file ({@link
   * SpaPaths#isBundleFileGet}), have a chain of their own, before the one below. A browser fetches
   * them on every page load, and the one chain would read and write the user's session in Redis for
   * each; here no session is loaded. The chain is stateless, and {@link SessionHidingFilter}, after
   * the port guard, hides the session from the rest of it and from Spring MVC, whose flash maps and
   * request-handled event would otherwise load it. Nor do they need a CSRF token, which the one
   * chain sets as the {@code XSRF-TOKEN} cookie on every response; the app, {@code index.html},
   * still sets it on the one chain. The CSRF filter stays: it asks a token of no GET or HEAD, and
   * loads none, so it reads no session.
   *
   * <p>Whatever the one chain adds to these responses, this chain must carry too: the port guard
   * and the headers, {@code Referrer-Policy}, {@code Permissions-Policy}, HSTS and the frame
   * headers among them. The port guard sits behind the header writer, so its 404 carries the
   * headers, and {@link SessionHidingFilter} right behind the port guard.
   *
   * <p>Only a file that exists is answered here: a missing one's 404 is answered through the error
   * path, {@code /server-error}, on the one chain.
   */
  @Bean
  @Order(1)
  public SecurityFilterChain bundleFileChain(
      HttpSecurity http, FrameAncestorsHeaderWriter frameAncestorsHeaderWriter) {
    http.securityMatcher(SpaPaths::isBundleFileGet)
        .addFilterAfter(new PortGuardFilter(soapPort, internalApiPort), HeaderWriterFilter.class)
        .addFilterAfter(new SessionHidingFilter(), PortGuardFilter.class)
        .authorizeHttpRequests(request -> request.anyRequest().permitAll())
        .sessionManagement(
            sessionConfigurer ->
                sessionConfigurer.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .requestCache(cacheConfigurer -> cacheConfigurer.requestCache(new NullRequestCache()))
        .logout(AbstractHttpConfigurer::disable)
        // The same headers as the main chain's: a header added or changed here is added or
        // changed there and in ErrorDispatchHeadersFilter's writers too
        .headers(
            headersConfigurer ->
                headersConfigurer
                    .referrerPolicy(
                        referrer -> referrer.policy(ErrorDispatchHeadersFilter.REFERRER_POLICY))
                    .permissionsPolicyHeader(
                        permissions ->
                            permissions.policy(ErrorDispatchHeadersFilter.PERMISSIONS_POLICY))
                    .frameOptions(FrameOptionsConfig::disable)
                    .addHeaderWriter(frameAncestorsHeaderWriter));

    return http.build();
  }

  @Bean
  public SecurityFilterChain filterChain(
      HttpSecurity http,
      RelyingPartyRegistrationRepository relyingPartyRegistrationRepository,
      Saml2LogoutRequestResolver logoutRequestResolver,
      CustomAuthenticationEntrypoint customAuthenticationEntrypoint,
      CustomAccessDeniedHandler customAccessDeniedHandler,
      FrameAncestorsHeaderWriter frameAncestorsHeaderWriter,
      RequestCache requestCache,
      FrontendBuild frontendBuild) {

    // Behind the header writer, so its 404 carries the headers, and before any filter that asks
    // for a login. It is in the chain because the chain is the only part of the application the
    // management server runs
    final PortGuardFilter portGuard = new PortGuardFilter(soapPort, internalApiPort);
    http.addFilterAfter(portGuard, HeaderWriterFilter.class);
    // Behind the port guard, which it asks for the application port, and before any filter that
    // asks for a login, so that the login's and the launch's redirects carry it too. Not in
    // bundleFileChain: an asset's answer must not clear the cache it fills
    http.addFilterAfter(
        new FrontendBuildCacheFilter(frontendBuild.id().orElse(""), portGuard),
        PortGuardFilter.class);
    // Behind the port guard, so on the SOAP port it sees only the paths that port serves, and
    // before any filter that asks for a login. Not in bundleFileChain: no bundle file is served on
    // the SOAP port
    http.addFilterAfter(
        new ServiceConsumerAllowListFilter(
            soapPort, serviceConsumerAllowListEnabled, serviceConsumerAllowListHsaIds),
        PortGuardFilter.class);
    // The firewall's and the container's errors reach the application only as an error dispatch
    // to the error path, which the header writer skips and which matches this chain alone
    http.addFilterAfter(
        new ErrorDispatchHeadersFilter(frameAncestorsHeaderWriter), HeaderWriterFilter.class);

    if (environment.matchesProfiles("dev", "testability-api")) {
      configureTestability(http);
    }

    http.authorizeHttpRequests(
            request ->
                request
                    .requestMatchers("/actuator/**")
                    .permitAll()
                    .requestMatchers("/services/**")
                    .permitAll()
                    .requestMatchers("/stubs/**")
                    .permitAll()
                    .requestMatchers("/api/config/**")
                    .permitAll()
                    .requestMatchers("/api/configuration/**")
                    .permitAll()
                    .requestMatchers("/api/log/**")
                    .permitAll()
                    .requestMatchers("/api/session-auth-check/**")
                    .permitAll()
                    .requestMatchers("/internalapi/**")
                    .permitAll()
                    .requestMatchers("/favicon.ico")
                    .permitAll()
                    .requestMatchers("/api/signature/signservice/v1/metadata")
                    .permitAll()
                    .requestMatchers("/api/v1/session/invalidate")
                    .permitAll()
                    // A GET or a HEAD of the frontend, outside the backend's paths
                    .requestMatchers(SpaPaths::isFrontendGet)
                    .permitAll()
                    .requestMatchers(serverErrorPath)
                    .permitAll()
                    .anyRequest()
                    .fullyAuthenticated())
        .saml2Metadata(withDefaults())
        .saml2Login(
            saml2 ->
                saml2
                    .relyingPartyRegistrationRepository(relyingPartyRegistrationRepository)
                    .authenticationManager(
                        new ProviderManager(getOpenSaml5AuthenticationProvider()))
                    .failureHandler(customAuthenticationFailureHandler)
                    .successHandler(customAuthenticationSuccessHandler))
        .saml2Logout(
            saml2 ->
                saml2.logoutRequest(logout -> logout.logoutRequestResolver(logoutRequestResolver)))
        .logout(logout -> logout.logoutSuccessUrl(samlLogoutSuccessUrl))
        .requestCache(cacheConfigurer -> cacheConfigurer.requestCache(requestCache))
        .exceptionHandling(
            exceptionConfigurer ->
                exceptionConfigurer
                    .authenticationEntryPoint(customAuthenticationEntrypoint)
                    .accessDeniedHandler(customAccessDeniedHandler))
        // Spring Security's own frame options are off, so the one X-Frame-Options is the
        // writer's. Its default HSTS stays, written only on a request the ingress marks https.
        // ErrorDispatchHeadersFilter writes the same headers on an error dispatch from a copy of
        // this configuration: a header added or changed here is added or changed in its writers
        // and in bundleFileChain's .headers(...) too
        .headers(
            headersConfigurer ->
                headersConfigurer
                    .referrerPolicy(
                        referrer -> referrer.policy(ErrorDispatchHeadersFilter.REFERRER_POLICY))
                    .permissionsPolicyHeader(
                        permissions ->
                            permissions.policy(ErrorDispatchHeadersFilter.PERMISSIONS_POLICY))
                    .frameOptions(FrameOptionsConfig::disable)
                    .addHeaderWriter(frameAncestorsHeaderWriter))
        .csrf(
            csrfConfigurer ->
                csrfConfigurer
                    .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                    .csrfTokenRequestHandler(new SpaCsrfTokenRequestHandler())
                    .ignoringRequestMatchers(
                        "/v2/visa/intyg/*",
                        "/visa/intyg/*",
                        "/internalapi/**",
                        "/api/signature/**",
                        "/testability/**",
                        "/authtestability/**",
                        "/services/**",
                        "/stubs/**",
                        "/api/v1/session/invalidate"))
        .addFilterAfter(new CsrfCookieFilter(), BasicAuthenticationFilter.class);

    return http.build();
  }

  @Bean
  public DefaultCookieSerializer cookieSerializer() {
    return new IneraCookieSerializer(true);
  }

  @Bean
  public HttpSessionEventPublisher httpSessionEventPublisher() {
    return new HttpSessionEventPublisher();
  }

  @Bean
  Saml2AuthenticationRequestResolver authenticationRequestResolver(
      RelyingPartyRegistrationRepository registrations) {
    final var registrationResolver = new DefaultRelyingPartyRegistrationResolver(registrations);
    final var authenticationRequestResolver =
        new OpenSaml5AuthenticationRequestResolver(registrationResolver);
    authenticationRequestResolver.setAuthnRequestCustomizer(
        context -> context.getAuthnRequest().setAttributeConsumingServiceIndex(1));
    return authenticationRequestResolver;
  }

  @Bean
  Saml2LogoutRequestResolver logoutRequestResolver(
      RelyingPartyRegistrationRepository registrations) {
    final var logoutRequestResolver = new OpenSaml5LogoutRequestResolver(registrations);
    logoutRequestResolver.setParametersConsumer(
        parameters -> {
          final var samlAuthentication =
              (Saml2AssertionAuthentication) parameters.getAuthentication();
          final var registrationId = samlAuthentication.getRelyingPartyRegistrationId();
          final var name = samlAuthentication.getName();
          final var assertion = samlAuthentication.getCredentials();

          final var logoutRequest = parameters.getLogoutRequest();
          final var nameId = logoutRequest.getNameID();
          final var sessionIndex =
              new MySessionIndex(
                  SAML_2_0_PROTOCOL, ELEMENT_LOCAL_NAME_SESSION_INDEX, NAMESPACE_PREFIX_SAML2P);
          final var issuer = logoutRequest.getIssuer();

          nameId.setValue(name);
          nameId.setFormat(SAML_2_0_NAMEID_FORMAT_TRANSIENT);
          sessionIndex.setValue(assertion.getSessionIndexes().getFirst());
          logoutRequest.getSessionIndexes().add(sessionIndex);

          if (registrationId.equals(REGISTRATION_ID_SITHS)
              || registrationId.equals(REGISTRATION_ID_SITHS_NORMAL)) {
            final var issuerValue =
                METADATA_LOCATION_STRING_TEMPLATE.formatted(webcertDomainName, registrationId);
            issuer.setValue(issuerValue);
          }
        });
    return logoutRequestResolver;
  }

  private RelyingPartyRegistration buildRegistration(
      String metadataLocation,
      String registrationId,
      String entityId,
      String assertionConsumerLocation,
      PrivateKey key,
      X509Certificate certificate) {
    return RelyingPartyRegistrations.fromMetadataLocation(metadataLocation)
        .registrationId(registrationId)
        .entityId(entityId)
        .assertionConsumerServiceLocation(assertionConsumerLocation)
        .singleLogoutServiceLocation(singleLogoutServiceLocation)
        .singleLogoutServiceResponseLocation(singleLogoutServiceResponseLocation)
        .signingX509Credentials(
            signing -> signing.add(Saml2X509Credential.signing(key, certificate)))
        .build();
  }

  private void configureTestability(HttpSecurity http) {
    http.authorizeHttpRequests(
        request ->
            request
                .requestMatchers("/testability/**")
                .permitAll()
                .requestMatchers("/api/hsa-api/**")
                .permitAll());
  }

  private OpenSaml5AuthenticationProvider getOpenSaml5AuthenticationProvider() {
    final var authenticationProvider = new OpenSaml5AuthenticationProvider();
    authenticationProvider.setResponseAuthenticationConverter(
        responseToken -> {
          final var authentication = new ResponseAuthenticationConverter().convert(responseToken);

          if (!(authentication instanceof Saml2AssertionAuthentication assertionAuthentication)) {
            throw new IllegalStateException(
                "Expected Saml2AssertionAuthentication from default SAML converter");
          }

          if (!assertionAuthentication.isAuthenticated()) {
            return null;
          }

          final var isElegLogin =
              getRegistrationId(assertionAuthentication).equals(REGISTRATION_ID_ELEG);

          return isElegLogin
              ? elegSaml2Principal(assertionAuthentication)
              : sithsSaml2Principal(assertionAuthentication);
        });

    return authenticationProvider;
  }

  private Saml2AuthenticationToken sithsSaml2Principal(
      Saml2AssertionAuthentication authentication) {
    final var authMethod = getSithsAuthMethod(authentication);
    final var personId = getAttribute(authentication, ATTRIBUTE_EMPLOYEE_HSA_ID);
    final var identityProviderForSign =
        getAttribute(authentication, ATTRIBUTE_IDENTITY_PROVIDER_FOR_SIGN);
    final var principal =
        webcertUserDetailsService.buildUserPrincipal(personId, authMethod, identityProviderForSign);
    final var saml2AuthenticationToken = new Saml2AuthenticationToken(principal, authentication);
    saml2AuthenticationToken.setAuthenticated(true);
    return saml2AuthenticationToken;
  }

  private Saml2AuthenticationToken elegSaml2Principal(Saml2AssertionAuthentication authentication) {
    final var personId = getAttribute(authentication, ATTRIBUTE_SUBJECT_SERIAL_NUMBER);
    final var authScheme = getElegAuthScheme(authentication);
    final var loginMethod = getAttribute(authentication, ATTRIBUTE_LOGIN_METHOD);
    final var authMethod = elegAuthMethodResolver.resolveAuthenticationMethod(loginMethod);
    final var principal =
        elegWebCertUserDetailsService.buildUserPrincipal(personId, authScheme, authMethod);
    final var saml2AuthenticationToken = new Saml2AuthenticationToken(principal, authentication);
    saml2AuthenticationToken.setAuthenticated(true);
    return saml2AuthenticationToken;
  }

  private String getSithsAuthMethod(Saml2AssertionAuthentication authentication) {
    final var saml2Response = authentication.getSaml2Response();
    final var matcher = AUTHN_CONTEXT_CLASS_REF_PATTERN.matcher(saml2Response);
    return matcher.find() ? matcher.group() : null;
  }

  private String getRegistrationId(Saml2AssertionAuthentication saml2Authentication) {
    return saml2Authentication.getRelyingPartyRegistrationId();
  }

  private String getElegAuthScheme(Saml2AssertionAuthentication saml2Authentication) {
    final var securityLevelDescription =
        getAttribute(saml2Authentication, ATTRIBUTE_SECURITY_LEVEL_DESCRIPTION);
    return AuthConstants.ELEG_AUTHN_CLASSES.stream()
        .filter(authClass -> authClass.endsWith(securityLevelDescription))
        .findFirst()
        .orElse(securityLevelDescription);
  }

  private String getAttribute(Saml2AssertionAuthentication samlCredential, String attributeId) {
    final var assertion = samlCredential.getCredentials();
    final var attributes = assertion.getAttributes();
    if (attributes.containsKey(attributeId)) {
      return (String) attributes.get(attributeId).getFirst();
    }
    throw new IllegalArgumentException(
        "Could not extract attribute '%s' from Saml2Authentication.".formatted(attributeId));
  }

  public static class MySessionIndex extends XSStringImpl implements SessionIndex {

    public MySessionIndex(String namespaceURI, String elementLocalName, String namespacePrefix) {
      super(namespaceURI, elementLocalName, namespacePrefix);
    }
  }
}
