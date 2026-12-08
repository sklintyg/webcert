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
package se.inera.intyg.webcert.application.signing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.AdditionalMatchers.or;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static se.inera.intyg.webcert.application.signing.model.SignaturStatus.SIGNERAD;
import static se.inera.intyg.webcert.application.signing.testutil.UnderskriftTestUtil.ENHET_ID;
import static se.inera.intyg.webcert.application.signing.testutil.UnderskriftTestUtil.INTYG_ID;
import static se.inera.intyg.webcert.application.signing.testutil.UnderskriftTestUtil.INTYG_TYP;
import static se.inera.intyg.webcert.application.signing.testutil.UnderskriftTestUtil.PERSON_ID;
import static se.inera.intyg.webcert.application.signing.testutil.UnderskriftTestUtil.TICKET_ID;
import static se.inera.intyg.webcert.application.signing.testutil.UnderskriftTestUtil.USER_IP_ADDRESS;
import static se.inera.intyg.webcert.application.signing.testutil.UnderskriftTestUtil.createSignaturBiljett;
import static se.inera.intyg.webcert.application.signing.testutil.UnderskriftTestUtil.createUtkast;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import jakarta.persistence.OptimisticLockException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import se.inera.intyg.common.doi.support.DoiModuleEntryPoint;
import se.inera.intyg.common.support.common.enumerations.EventCode;
import se.inera.intyg.common.support.model.UtkastStatus;
import se.inera.intyg.common.support.model.common.internal.GrundData;
import se.inera.intyg.common.support.model.common.internal.HoSPersonal;
import se.inera.intyg.common.support.model.common.internal.Utlatande;
import se.inera.intyg.common.support.modules.registry.IntygModuleRegistry;
import se.inera.intyg.common.support.modules.registry.ModuleNotFoundException;
import se.inera.intyg.common.support.modules.support.api.ModuleApi;
import se.inera.intyg.common.support.modules.support.api.dto.ValidateXmlResponse;
import se.inera.intyg.common.support.modules.support.api.dto.ValidationStatus;
import se.inera.intyg.common.support.modules.support.api.exception.ModuleException;
import se.inera.intyg.webcert.application.certificate.access.DraftAccessService;
import se.inera.intyg.webcert.application.certificate.draft.UtkastService;
import se.inera.intyg.webcert.application.certificate.draft.dto.PreviousIntyg;
import se.inera.intyg.webcert.application.certificate.event.CertificateEventService;
import se.inera.intyg.webcert.application.certificate.signed.IntygService;
import se.inera.intyg.webcert.application.common.access.AccessResultExceptionHelper;
import se.inera.intyg.webcert.application.common.exception.WebCertServiceException;
import se.inera.intyg.webcert.application.notification.NotificationService;
import se.inera.intyg.webcert.application.signing.fake.FakeUnderskriftService;
import se.inera.intyg.webcert.application.signing.grp.GrpSignatureServiceImpl;
import se.inera.intyg.webcert.application.signing.model.SignMethod;
import se.inera.intyg.webcert.application.signing.model.SignaturBiljett;
import se.inera.intyg.webcert.application.signing.model.SignaturStatus;
import se.inera.intyg.webcert.application.signing.testutil.UnderskriftTestUtil;
import se.inera.intyg.webcert.application.signing.tracker.RedisTicketTracker;
import se.inera.intyg.webcert.application.signing.validator.DraftModelToXmlValidator;
import se.inera.intyg.webcert.application.signing.xmldsig.UtkastModelToXMLConverter;
import se.inera.intyg.webcert.application.signing.xmldsig.XmlUnderskriftServiceImpl;
import se.inera.intyg.webcert.application.user.WebCertUserService;
import se.inera.intyg.webcert.application.user.dto.WebCertUser;
import se.inera.intyg.webcert.infrastructure.integration.analytics.model.CertificateAnalyticsMessage;
import se.inera.intyg.webcert.infrastructure.integration.analytics.service.CertificateAnalyticsMessageFactory;
import se.inera.intyg.webcert.infrastructure.integration.analytics.service.PublishCertificateAnalyticsMessage;
import se.inera.intyg.webcert.infrastructure.integration.hsatk.model.legacy.Vardenhet;
import se.inera.intyg.webcert.infrastructure.integration.hsatk.model.legacy.Vardgivare;
import se.inera.intyg.webcert.infrastructure.pdl.LogService;
import se.inera.intyg.webcert.infrastructure.pdl.dto.LogRequest;
import se.inera.intyg.webcert.infrastructure.pdl.factory.LogRequestFactory;
import se.inera.intyg.webcert.infrastructure.persistence.utkast.model.Utkast;
import se.inera.intyg.webcert.infrastructure.persistence.utkast.model.VardpersonReferens;
import se.inera.intyg.webcert.infrastructure.persistence.utkast.repository.UtkastRepository;
import se.inera.intyg.webcert.infrastructure.security.auth.bootstrap.AuthoritiesConfigurationTestSetup;
import se.inera.intyg.webcert.infrastructure.security.authorities.AuthoritiesResolverUtil;
import se.inera.intyg.webcert.infrastructure.security.model.AuthenticationMethod;
import se.inera.intyg.webcert.infrastructure.security.model.AuthoritiesConstants;
import se.inera.intyg.webcert.infrastructure.security.model.Feature;
import se.inera.intyg.webcert.infrastructure.security.model.Privilege;
import se.inera.intyg.webcert.infrastructure.security.model.Role;

@MockitoSettings(strictness = Strictness.LENIENT)
@ExtendWith(MockitoExtension.class)
class UnderskriftServiceImplTest extends AuthoritiesConfigurationTestSetup {

  @Mock private WebCertUserService webCertUserService;

  @Mock private GrpSignatureServiceImpl grpUnderskriftService;

  @Mock private XmlUnderskriftServiceImpl xmlUnderskriftService;

  @Mock private UtkastRepository utkastRepository;

  @Mock private CertificateEventService certificateEventService;

  @Mock private UtkastService utkastService;

  @Mock private IntygModuleRegistry moduleRegistry;

  @Mock private FakeUnderskriftService fakeUnderskriftService;

  @Mock private NotificationService notificationService;

  @Mock private LogService logService;

  @Mock private LogRequestFactory logRequestFactory;

  @Mock private IntygService intygService;

  @Mock private RedisTicketTracker redisTicketTracker;

  @Mock private DraftAccessService draftAccessService;

  @Mock private AccessResultExceptionHelper accessResultExceptionHelper;

  @Mock private DraftModelToXmlValidator draftModelToXMLValidator;

  @Mock private UtkastModelToXMLConverter utkastModelToXMLConverter;

  @Mock private PublishCertificateAnalyticsMessage publishCertificateAnalyticsMessage;

  @Mock private CertificateAnalyticsMessageFactory certificateAnalyticsMessageFactory;

  @InjectMocks private UnderskriftServiceImpl testee;

  private HoSPersonal hoSPerson;
  private VardpersonReferens vardperson;
  private Vardenhet vardenhet;
  private Vardgivare vardgivare;
  private WebCertUser user;
  private ModuleApi moduleApi = mock(ModuleApi.class);

  @BeforeEach
  void init() throws IOException, ModuleNotFoundException, ModuleException {
    vardperson = UnderskriftTestUtil.createVardperson();
    vardenhet = new Vardenhet(ENHET_ID, "testNamn");
    vardgivare = new Vardgivare("123", "vardgivare");
    vardgivare.setVardenheter(Collections.singletonList(vardenhet));

    user = createWebCertUser(true);
    when(webCertUserService.getUser()).thenReturn(user);

    when(moduleRegistry.getModuleApi(or(isNull(), anyString()), or(isNull(), anyString())))
        .thenReturn(moduleApi);

    Utlatande utlatande = mock(Utlatande.class);
    GrundData grunddata = new GrundData();
    grunddata.setSkapadAv(new HoSPersonal());
    when(utlatande.getGrundData()).thenReturn(grunddata);
    when(moduleApi.getUtlatandeFromJson(anyString())).thenReturn(utlatande);
    when(moduleApi.updateBeforeSigning(anyString(), any(), any(LocalDateTime.class)))
        .thenReturn("json");

    when(utkastService.checkIfPersonHasExistingIntyg(any(), any(), any()))
        .thenReturn(
            ImmutableMap.of(
                "utkast", ImmutableMap.of(),
                "intyg", ImmutableMap.of()));

    when(logRequestFactory.createLogRequestFromUtkast(any(Utkast.class)))
        .thenReturn(LogRequest.builder().build());
  }

  @Test
  void testStartSigning() throws ModuleNotFoundException, ModuleException {
    when(utkastRepository.findById(INTYG_ID))
        .thenReturn(
            Optional.of(
                createUtkast(
                    INTYG_ID,
                    1L,
                    INTYG_TYP,
                    UtkastStatus.DRAFT_COMPLETE,
                    "model",
                    vardperson,
                    ENHET_ID,
                    PERSON_ID)));

    when(xmlUnderskriftService.skapaSigneringsBiljettMedDigest(
            anyString(),
            anyString(),
            anyLong(),
            any(),
            any(SignMethod.class),
            anyString(),
            any(),
            any()))
        .thenReturn(createSignaturBiljett(SignaturStatus.BEARBETAR));

    when(draftModelToXMLValidator.validateDraftModelAsXml(any()))
        .thenReturn(ValidateXmlResponse.createValidResponse());

    SignaturBiljett sb =
        testee.startSigningProcess(
            INTYG_ID, INTYG_TYP, 1L, SignMethod.NETID_PLUGIN, TICKET_ID, USER_IP_ADDRESS);
    assertNotNull(sb.getIntygSignature());
    assertNotNull(sb.getHash());
  }

  @Test
  void testStartSignNoUtkastFound() {
    assertThrows(
        WebCertServiceException.class,
        () -> {
          when(utkastRepository.findById(INTYG_ID)).thenReturn(Optional.empty());
          testee.startSigningProcess(
              INTYG_ID, INTYG_TYP, 1L, SignMethod.FAKE, TICKET_ID, USER_IP_ADDRESS);
        });
  }

  @Test
  void testStartSignUtkastVersionsDifferFound() {
    assertThrows(
        OptimisticLockException.class,
        () -> {
          when(utkastRepository.findById(INTYG_ID))
              .thenReturn(
                  Optional.of(
                      createUtkast(
                          INTYG_ID,
                          2L,
                          INTYG_TYP,
                          UtkastStatus.DRAFT_COMPLETE,
                          "model",
                          vardperson,
                          ENHET_ID,
                          PERSON_ID)));
          testee.startSigningProcess(
              INTYG_ID, INTYG_TYP, 1L, SignMethod.FAKE, TICKET_ID, USER_IP_ADDRESS);
        });
  }

  @Test
  void testStartSignUtkastNotReadyForSign() {
    assertThrows(
        WebCertServiceException.class,
        () -> {
          when(utkastRepository.findById(INTYG_ID))
              .thenReturn(
                  Optional.of(
                      createUtkast(
                          INTYG_ID,
                          1L,
                          INTYG_TYP,
                          UtkastStatus.DRAFT_INCOMPLETE,
                          "model",
                          vardperson,
                          ENHET_ID,
                          PERSON_ID)));
          testee.startSigningProcess(
              INTYG_ID, INTYG_TYP, 1L, SignMethod.FAKE, TICKET_ID, USER_IP_ADDRESS);
        });
  }

  @Test
  void testStartSignUtkastWithUndantagUnikOmSenaste() {
    final LocalDateTime ogIntygSkapad = LocalDateTime.of(2018, 5, 5, 5, 5);
    final LocalDateTime ersattandeIntygSkapad = ogIntygSkapad.plusDays(1);
    final String doiTyp = "doi";

    when(utkastRepository.findById(INTYG_ID))
        .thenReturn(
            Optional.of(
                createUtkast(
                    INTYG_ID,
                    1L,
                    doiTyp,
                    UtkastStatus.DRAFT_COMPLETE,
                    "model",
                    vardperson,
                    ENHET_ID,
                    PERSON_ID,
                    ersattandeIntygSkapad)));

    when(xmlUnderskriftService.skapaSigneringsBiljettMedDigest(
            anyString(),
            anyString(),
            anyLong(),
            any(),
            any(SignMethod.class),
            anyString(),
            any(),
            any()))
        .thenReturn(createSignaturBiljett(SignaturStatus.BEARBETAR));

    when(utkastService.checkIfPersonHasExistingIntyg(any(), any(), any()))
        .thenReturn(
            ImmutableMap.of(
                "utkast", ImmutableMap.of(),
                "intyg",
                    ImmutableMap.of(
                        doiTyp, PreviousIntyg.of(true, true, true, "name", "id", ogIntygSkapad))));

    Feature feature = new Feature();
    feature.setName(AuthoritiesConstants.FEATURE_UNIKT_UNDANTAG_OM_SENASTE_INTYG);
    feature.setIntygstyper(ImmutableList.of(DoiModuleEntryPoint.MODULE_ID));
    feature.setGlobal(true);

    user.setFeatures(ImmutableMap.of(feature.getName(), feature));

    testee.startSigningProcess(
        INTYG_ID, INTYG_TYP, 1L, SignMethod.FAKE, TICKET_ID, USER_IP_ADDRESS);
  }

  @Test
  void testStartSignUtkastAlreadySigned() {
    assertThrows(
        WebCertServiceException.class,
        () -> {
          when(utkastRepository.findById(INTYG_ID))
              .thenReturn(
                  Optional.of(
                      createUtkast(
                          INTYG_ID,
                          1L,
                          INTYG_TYP,
                          UtkastStatus.SIGNED,
                          "model",
                          vardperson,
                          ENHET_ID,
                          PERSON_ID)));
          testee.startSigningProcess(
              INTYG_ID, INTYG_TYP, 1L, SignMethod.FAKE, TICKET_ID, USER_IP_ADDRESS);
        });
  }

  @Test
  void testStartSignInvalidDraft() {
    assertThrows(
        WebCertServiceException.class,
        () -> {
          when(utkastRepository.findById(INTYG_ID))
              .thenReturn(
                  Optional.of(
                      createUtkast(
                          INTYG_ID,
                          1L,
                          INTYG_TYP,
                          UtkastStatus.SIGNED,
                          "model",
                          vardperson,
                          ENHET_ID,
                          PERSON_ID)));

          when(draftModelToXMLValidator.validateDraftModelAsXml(any()))
              .thenReturn(
                  new ValidateXmlResponse(
                      ValidationStatus.INVALID, Collections.singletonList("Error")));

          testee.startSigningProcess(
              INTYG_ID, INTYG_TYP, 1L, SignMethod.FAKE, TICKET_ID, USER_IP_ADDRESS);
        });
  }

  @Test
  void testGetSigneringsStatus() {
    when(redisTicketTracker.findBiljett(TICKET_ID))
        .thenReturn(createSignaturBiljett(SignaturStatus.BEARBETAR));

    SignaturBiljett signaturBiljett = testee.signeringsStatus(TICKET_ID);
    assertNotNull(signaturBiljett);
  }

  @Test
  void testGetSigneringsStatusNoTicketFound() {
    assertThrows(
        WebCertServiceException.class,
        () -> {
          when(redisTicketTracker.findBiljett(TICKET_ID)).thenReturn(null);

          SignaturBiljett signaturBiljett = testee.signeringsStatus(TICKET_ID);
          assertNotNull(signaturBiljett);
        });
  }

  @Test
  void testNetidSignature() {
    Utkast utkast =
        createUtkast(
            INTYG_ID,
            1L,
            INTYG_TYP,
            UtkastStatus.DRAFT_COMPLETE,
            "model",
            vardperson,
            ENHET_ID,
            PERSON_ID);
    when(utkastRepository.findById(INTYG_ID)).thenReturn(Optional.of(utkast));
    SignaturBiljett signaturBiljett = createSignaturBiljett(SignaturStatus.BEARBETAR);
    when(redisTicketTracker.findBiljett(TICKET_ID)).thenReturn(signaturBiljett);
    when(xmlUnderskriftService.finalizeSignature(
            any(SignaturBiljett.class),
            any(byte[].class),
            anyString(),
            any(Utkast.class),
            any(WebCertUser.class)))
        .thenReturn(createSignaturBiljett(SIGNERAD));

    SignaturBiljett sb =
        testee.netidSignature(TICKET_ID, "signatur".getBytes(StandardCharsets.UTF_8), "certifikat");
    assertNotNull(sb);
    assertEquals(SIGNERAD, sb.getStatus());
    verify(certificateEventService)
        .createCertificateEvent(anyString(), anyString(), eq(EventCode.SIGNAT), anyString());
  }

  @Test
  void testGrpSignature() {
    Utkast utkast =
        createUtkast(
            INTYG_ID,
            1L,
            INTYG_TYP,
            UtkastStatus.DRAFT_COMPLETE,
            "model",
            vardperson,
            ENHET_ID,
            PERSON_ID);
    when(utkastRepository.findById(INTYG_ID)).thenReturn(Optional.of(utkast));
    SignaturBiljett signaturBiljett = createSignaturBiljett(SignaturStatus.BEARBETAR);
    when(redisTicketTracker.findBiljett(TICKET_ID)).thenReturn(signaturBiljett);
    when(grpUnderskriftService.finalizeSignature(
            any(SignaturBiljett.class),
            any(byte[].class),
            ArgumentMatchers.isNull(),
            any(Utkast.class),
            any(WebCertUser.class)))
        .thenReturn(createSignaturBiljett(SIGNERAD));

    SignaturBiljett sb =
        testee.grpSignature(TICKET_ID, "signatur".getBytes(StandardCharsets.UTF_8));
    assertNotNull(sb);
    assertEquals(SIGNERAD, sb.getStatus());
    verify(certificateEventService)
        .createCertificateEvent(anyString(), anyString(), eq(EventCode.SIGNAT), anyString());
  }

  @Test
  void shallPublishAnalyticsMessageWhenSigningIsFinalized() {
    final var utkast =
        createUtkast(
            INTYG_ID,
            1L,
            INTYG_TYP,
            UtkastStatus.DRAFT_COMPLETE,
            "model",
            vardperson,
            ENHET_ID,
            PERSON_ID);
    when(utkastRepository.findById(INTYG_ID)).thenReturn(Optional.of(utkast));
    final var signaturBiljett = createSignaturBiljett(SignaturStatus.BEARBETAR);
    when(redisTicketTracker.findBiljett(TICKET_ID)).thenReturn(signaturBiljett);
    when(xmlUnderskriftService.finalizeSignature(
            any(SignaturBiljett.class),
            any(byte[].class),
            anyString(),
            any(Utkast.class),
            any(WebCertUser.class)))
        .thenReturn(createSignaturBiljett(SIGNERAD));
    final var analyticsMessage = CertificateAnalyticsMessage.builder().build();
    when(certificateAnalyticsMessageFactory.certificateSigned(utkast)).thenReturn(analyticsMessage);

    testee.netidSignature(TICKET_ID, "signatur".getBytes(StandardCharsets.UTF_8), "certifikat");
    verify(publishCertificateAnalyticsMessage).publishEvent(analyticsMessage);
    verify(certificateAnalyticsMessageFactory).certificateSigned(utkast);
  }

  private WebCertUser createWebCertUser(boolean doctor) {
    Role role = AUTHORITIES_RESOLVER.getRole(AuthoritiesConstants.ROLE_LAKARE);
    if (!doctor) {
      role = AUTHORITIES_RESOLVER.getRole(AuthoritiesConstants.ROLE_ADMIN);
    }

    HoSPersonal hoSPerson = UnderskriftTestUtil.createHoSPerson();

    WebCertUser user = new WebCertUser();
    user.setRoles(AuthoritiesResolverUtil.toMap(role));
    user.setAuthorities(AuthoritiesResolverUtil.toMap(role.getPrivileges(), Privilege::getName));
    user.setNamn(hoSPerson.getFullstandigtNamn());
    user.setHsaId(hoSPerson.getPersonId());
    user.setVardgivare(Collections.singletonList(vardgivare));
    user.setValdVardenhet(vardenhet);
    user.setValdVardgivare(vardgivare);
    user.setAuthenticationMethod(AuthenticationMethod.SITHS);
    user.setPersonId(hoSPerson.getPersonId());

    return user;
  }
}
