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
package se.inera.intyg.webcert.application.certificate.draft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static se.inera.intyg.webcert.infrastructure.security.model.UserOriginType.DJUPINTEGRATION;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import se.inera.intyg.common.support.common.enumerations.EventCode;
import se.inera.intyg.common.support.common.enumerations.RelationKod;
import se.inera.intyg.common.support.model.UtkastStatus;
import se.inera.intyg.common.support.model.common.internal.GrundData;
import se.inera.intyg.common.support.model.common.internal.HoSPersonal;
import se.inera.intyg.common.support.model.common.internal.Patient;
import se.inera.intyg.common.support.model.common.internal.Utlatande;
import se.inera.intyg.common.support.model.common.internal.Vardenhet;
import se.inera.intyg.common.support.model.common.internal.Vardgivare;
import se.inera.intyg.common.support.modules.registry.IntygModuleRegistry;
import se.inera.intyg.schemas.contract.Personnummer;
import se.inera.intyg.webcert.application.certificate.access.CertificateAccessServiceHelper;
import se.inera.intyg.webcert.application.certificate.access.DraftAccessServiceHelper;
import se.inera.intyg.webcert.application.certificate.access.LockedDraftAccessServiceHelper;
import se.inera.intyg.webcert.application.certificate.draft.dto.CreateCompletionCopyRequest;
import se.inera.intyg.webcert.application.certificate.draft.dto.CreateCompletionCopyResponse;
import se.inera.intyg.webcert.application.certificate.draft.dto.CreateRenewalCopyRequest;
import se.inera.intyg.webcert.application.certificate.draft.dto.CreateRenewalCopyResponse;
import se.inera.intyg.webcert.application.certificate.draft.dto.CreateReplacementCopyRequest;
import se.inera.intyg.webcert.application.certificate.draft.dto.CreateReplacementCopyResponse;
import se.inera.intyg.webcert.application.certificate.draft.dto.CreateUtkastFromTemplateRequest;
import se.inera.intyg.webcert.application.certificate.draft.dto.CreateUtkastFromTemplateResponse;
import se.inera.intyg.webcert.application.certificate.draft.dto.UtkastBuilderResponse;
import se.inera.intyg.webcert.application.certificate.draft.util.UtkastServiceHelper;
import se.inera.intyg.webcert.application.certificate.event.CertificateEventService;
import se.inera.intyg.webcert.application.certificate.reference.ReferensService;
import se.inera.intyg.webcert.application.certificate.relation.CertificateRelationService;
import se.inera.intyg.webcert.application.certificate.signed.IntygService;
import se.inera.intyg.webcert.application.common.exception.WebCertServiceException;
import se.inera.intyg.webcert.application.common.model.WebcertCertificateRelation;
import se.inera.intyg.webcert.application.integratedunit.IntegreradeEnheterRegistry;
import se.inera.intyg.webcert.application.integratedunit.dto.IntegreradEnhetEntry;
import se.inera.intyg.webcert.application.launch.dto.IntegrationParameters;
import se.inera.intyg.webcert.application.notification.NotificationService;
import se.inera.intyg.webcert.application.patient.PatientDetailsResolver;
import se.inera.intyg.webcert.application.user.WebCertUserService;
import se.inera.intyg.webcert.application.user.dto.WebCertUser;
import se.inera.intyg.webcert.infrastructure.integration.analytics.model.CertificateAnalyticsMessage;
import se.inera.intyg.webcert.infrastructure.integration.analytics.service.CertificateAnalyticsMessageFactory;
import se.inera.intyg.webcert.infrastructure.integration.analytics.service.PublishCertificateAnalyticsMessage;
import se.inera.intyg.webcert.infrastructure.integration.pu.api.model.Person;
import se.inera.intyg.webcert.infrastructure.integration.pu.api.model.PersonSvar;
import se.inera.intyg.webcert.infrastructure.integration.pu.api.services.PUService;
import se.inera.intyg.webcert.infrastructure.logging.HashUtility;
import se.inera.intyg.webcert.infrastructure.monitoring.MonitoringLogService;
import se.inera.intyg.webcert.infrastructure.pdl.LogService;
import se.inera.intyg.webcert.infrastructure.pdl.dto.LogRequest;
import se.inera.intyg.webcert.infrastructure.pdl.factory.LogRequestFactory;
import se.inera.intyg.webcert.infrastructure.persistence.utkast.model.Signatur;
import se.inera.intyg.webcert.infrastructure.persistence.utkast.model.Utkast;
import se.inera.intyg.webcert.infrastructure.persistence.utkast.model.VardpersonReferens;
import se.inera.intyg.webcert.infrastructure.persistence.utkast.repository.UtkastRepository;

@MockitoSettings(strictness = Strictness.LENIENT)
@ExtendWith(MockitoExtension.class)
class CopyUtkastServiceImplTest {

  private static final String INTYG_ID = "abc123";
  private static final String INTYG_COPY_ID = "def456";
  private static final String INTYG_JSON = "A bit of text representing json";
  private static final String INTYG_TYPE = "fk7263";

  private static final String INTYG_TYPE_1 = "db";
  private static final String INTYG_TYPE_2 = "doi";

  private static final Personnummer PATIENT_SSN = createPnr("19121212-1212");
  private static final Personnummer PATIENT_NEW_SSN = createPnr("19121212-1414");

  private static final String PATIENT_FNAME = "Adam";
  private static final String PATIENT_MNAME = "Bertil";
  private static final String PATIENT_LNAME = "Caesarsson";

  private static final String VARDENHET_ID = "SE00001234-5678";
  private static final String VARDENHET_NAME = "Vårdenheten 1";

  private static final String VARDGIVARE_ID = "SE00001234-1234";
  private static final String VARDGIVARE_NAME = "Vårdgivaren 1";

  private static final String HOSPERSON_ID = "SE12345678-0001";
  private static final String HOSPERSON_NAME = "Dr Börje Dengroth";

  private static final String MEDDELANDE_ID = "13";
  private static final String KOMMENTAR = "Kommentar";

  private HoSPersonal hoSPerson;

  private Patient patient;

  @Mock private UtkastServiceHelper utkastServiceHelper;

  @Mock private UtkastRepository mockUtkastRepository;

  @Mock private CertificateEventService certificateEventService;

  @Mock private IntygService intygService;

  @Mock private CertificateRelationService certificateRelationService;

  @Mock private PUService mockPUService;

  @Mock(name = "copyCompletionUtkastBuilder")
  private CopyCompletionUtkastBuilder copyCompletionUtkastBuilder;

  @Mock(name = "createRenewalUtkastBuilder")
  private CreateRenewalCopyUtkastBuilder createRenewalCopyUtkastBuilder;

  @Mock(name = "createReplacementUtkastBuilder")
  private CopyUtkastBuilder<CreateReplacementCopyRequest> createReplacementUtkastBuilder;

  @Mock(name = "createUtkastCopyBuilder")
  private CopyUtkastBuilder<CreateUtkastFromTemplateRequest> createUtkastCopyBuilder;

  @Mock(name = "createUtkastFromTemplateBuilder")
  private CopyUtkastBuilder<CreateUtkastFromTemplateRequest> createUtkastFromTemplateBuilder;

  @Mock private NotificationService mockNotificationService;

  @Mock private LogService logService;

  @Mock private LogRequestFactory logRequestFactory;

  @Mock private WebCertUserService userService;

  @Mock private MonitoringLogService monitoringLogService;

  @Mock private IntegreradeEnheterRegistry mockIntegreradeEnheterRegistry;

  @Mock private ReferensService referensService;

  @Mock private UtkastService utkastService;

  @Mock private IntygModuleRegistry moduleRegistry;

  @Mock private CertificateAccessServiceHelper certificateAccessServiceHelper;

  @Mock private LockedDraftAccessServiceHelper lockedDraftAccessServiceHelper;

  @Mock private DraftAccessServiceHelper draftAccessServiceHelper;

  @Mock private PatientDetailsResolver patientDetailsResolver;

  @Mock private HashUtility hashUtility;

  @Mock private PublishCertificateAnalyticsMessage publishCertificateAnalyticsMessage;

  @Mock private CertificateAnalyticsMessageFactory certificateAnalyticsMessageFactory;

  @InjectMocks private CopyUtkastServiceImpl copyService;

  @BeforeEach
  void initCopyService() {
    copyService =
        new CopyUtkastServiceImpl(
            intygService,
            certificateRelationService,
            mockUtkastRepository,
            mockPUService,
            copyCompletionUtkastBuilder,
            createRenewalCopyUtkastBuilder,
            createReplacementUtkastBuilder,
            createUtkastFromTemplateBuilder,
            createUtkastCopyBuilder,
            mockIntegreradeEnheterRegistry,
            mockNotificationService,
            certificateEventService,
            logService,
            logRequestFactory,
            monitoringLogService,
            userService,
            utkastService,
            referensService,
            utkastServiceHelper,
            certificateAccessServiceHelper,
            draftAccessServiceHelper,
            lockedDraftAccessServiceHelper,
            patientDetailsResolver,
            hashUtility,
            certificateAnalyticsMessageFactory,
            publishCertificateAnalyticsMessage);
  }

  private static Personnummer createPnr(String personId) {
    return Personnummer.createPersonnummer(personId)
        .orElseThrow(
            () -> new IllegalArgumentException("Could not parse passed personnummer: " + personId));
  }

  @BeforeEach
  void setup() {
    hoSPerson = new HoSPersonal();
    hoSPerson.setPersonId(HOSPERSON_ID);
    hoSPerson.setFullstandigtNamn(HOSPERSON_NAME);

    Vardgivare vardgivare = new Vardgivare();
    vardgivare.setVardgivarid(VARDGIVARE_ID);
    vardgivare.setVardgivarnamn(VARDGIVARE_NAME);

    Vardenhet vardenhet = new Vardenhet();
    vardenhet.setEnhetsid(VARDENHET_ID);
    vardenhet.setEnhetsnamn(VARDENHET_NAME);
    vardenhet.setVardgivare(vardgivare);
    hoSPerson.setVardenhet(vardenhet);

    patient = new Patient();
    patient.setPersonId(PATIENT_SSN);

    when(logRequestFactory.createLogRequestFromUtkast(any(Utkast.class)))
        .thenReturn(LogRequest.builder().build());
    when(patientDetailsResolver.isTestIndicator(any())).thenReturn(false);
  }

  @BeforeEach
  void expectCallToPUService() {
    PersonSvar personSvar =
        PersonSvar.found(
            new Person(
                PATIENT_SSN,
                false,
                false,
                "Adam",
                "Bertilsson",
                "Cedergren",
                "Testgatan 12",
                "12345",
                "Testberga",
                false));
    when(mockPUService.getPerson(PATIENT_SSN)).thenReturn(personSvar);
  }

  @BeforeEach
  void expectSaveOfUtkast() {
    when(mockUtkastRepository.save(any(Utkast.class)))
        .thenAnswer(invocation -> invocation.getArguments()[0]);
  }

  @BeforeEach
  void expectIsRevokedCallToIntygService() {
    when(intygService.isRevoked(anyString(), anyString())).thenReturn(false);
  }

  @BeforeEach
  void byDefaultReturnNoRelationsFromRelationService() {
    when(certificateRelationService.getNewestRelationOfType(
            anyString(), any(RelationKod.class), any(List.class)))
        .thenReturn(Optional.empty());
  }

  @Test
  void testRenewalCopyFailIfSignedReplacementExists() {
    assertThrows(
        WebCertServiceException.class,
        () -> {
          final String reference = "ref";
          WebCertUser user = new WebCertUser();
          user.setParameters(
              new IntegrationParameters(
                  reference, "", "", "", "", "", "", "", "", false, false, false, true, null));

          WebcertCertificateRelation ersattRelation =
              new WebcertCertificateRelation(
                  INTYG_ID, RelationKod.ERSATT, LocalDateTime.now(), UtkastStatus.SIGNED, false);
          when(certificateRelationService.getNewestRelationOfType(
                  INTYG_ID, RelationKod.ERSATT, Collections.singletonList(UtkastStatus.SIGNED)))
              .thenReturn(Optional.of(ersattRelation));

          CreateRenewalCopyRequest renewalCopyRequest = buildRenewalRequest();

          try {
            setupMockForGettingUtlatande();
            CreateRenewalCopyResponse copyResp = copyService.createRenewalCopy(renewalCopyRequest);
            fail("An exception should have been thrown.");
          } catch (Exception e) {
            verifyNoInteractions(mockNotificationService);
            verify(intygService).isRevoked(INTYG_ID, INTYG_TYPE);
            // Assert no pdl logging
            verifyNoInteractions(logService);
            verifyNoInteractions(certificateEventService);
            throw e;
          }
        });
  }

  @Test
  void testRenewalCopyFailIfOriginalNotSigned() {
    assertThrows(
        WebCertServiceException.class,
        () -> {
          final String reference = "ref";

          WebCertUser user = new WebCertUser();
          user.setParameters(
              new IntegrationParameters(
                  reference, "", "", "", "", "", "", "", "", false, false, false, true, null));

          try {
            setupMockForGettingUtlatande();
            copyService.createRenewalCopy(buildRenewalRequest());
            fail("An exception should have been thrown.");
          } catch (Exception e) {
            throw e;
          }
        });
  }

  @Test
  void testReplacementCopyFailIfOriginalNotSigned() {
    assertThrows(
        WebCertServiceException.class,
        () -> {
          final String reference = "ref";

          WebCertUser user = new WebCertUser();
          user.setParameters(
              new IntegrationParameters(
                  reference, "", "", "", "", "", "", "", "", false, false, false, true, null));

          try {
            setupMockForGettingUtlatande();
            copyService.createReplacementCopy(buildReplacementCopyRequest());
            fail("An exception should have been thrown.");
          } catch (Exception e) {
            throw e;
          }
        });
  }

  @Test
  void testCreateReplacementCopy() throws Exception {

    final String reference = "ref";
    WebCertUser user = new WebCertUser();
    user.setParameters(
        new IntegrationParameters(
            reference, "", "", "", "", "", "", "", "", false, false, false, true, null));
    when(userService.getUser()).thenReturn(user);

    when(mockUtkastRepository.existsById(INTYG_ID)).thenReturn(Boolean.FALSE);

    final var analyticsMessage = CertificateAnalyticsMessage.builder().build();
    when(certificateAnalyticsMessageFactory.certificateReplace(any(Utkast.class)))
        .thenReturn(analyticsMessage);

    UtkastBuilderResponse resp = createCopyUtkastBuilderResponse();
    when(createReplacementUtkastBuilder.populateCopyUtkastFromSignedIntyg(
            any(CreateReplacementCopyRequest.class), any(Person.class), eq(true)))
        .thenReturn(resp);

    CreateReplacementCopyRequest copyReq = buildReplacementCopyRequest();
    setupMockForGettingUtlatande(true);
    CreateReplacementCopyResponse copyResp = copyService.createReplacementCopy(copyReq);

    assertNotNull(copyResp);
    assertEquals(INTYG_COPY_ID, copyResp.getNewDraftIntygId());
    assertEquals(INTYG_TYPE, copyResp.getNewDraftIntygType());

    verify(mockPUService).getPerson(PATIENT_SSN);
    verify(createReplacementUtkastBuilder)
        .populateCopyUtkastFromSignedIntyg(
            any(CreateReplacementCopyRequest.class), any(Person.class), any(boolean.class));
    verify(mockUtkastRepository).save(any(Utkast.class));
    verify(referensService).saveReferens(eq(INTYG_COPY_ID), eq(reference));
    verify(mockNotificationService).sendNotificationForDraftCreated(any(Utkast.class));
    verify(logService).logCreateIntyg(any(LogRequest.class));
    verify(certificateEventService)
        .createCertificateEventFromCopyUtkast(
            resp.getUtkast(), user.getHsaId(), EventCode.ERSATTER, INTYG_ID);
    verify(intygService).isRevoked(INTYG_ID, INTYG_TYPE);
    verify(publishCertificateAnalyticsMessage).publishEvent(analyticsMessage);
  }

  @Test
  void testCreateReplacementCopyFailedIfAlreadyReplacedBySignedIntyg() {
    assertThrows(
        WebCertServiceException.class,
        () -> {
          final String reference = "ref";
          WebCertUser user = new WebCertUser();
          user.setParameters(
              new IntegrationParameters(
                  reference, "", "", "", "", "", "", "", "", false, false, false, true, null));
          when(userService.getUser()).thenReturn(user);

          UtkastBuilderResponse resp = createCopyUtkastBuilderResponse();

          WebcertCertificateRelation ersattRelation =
              new WebcertCertificateRelation(
                  INTYG_ID, RelationKod.ERSATT, LocalDateTime.now(), UtkastStatus.SIGNED, false);
          when(certificateRelationService.getNewestRelationOfType(
                  INTYG_ID, RelationKod.ERSATT, Arrays.asList(UtkastStatus.values())))
              .thenReturn(Optional.of(ersattRelation));

          setupMockForGettingUtlatande();

          CreateReplacementCopyRequest copyReq = buildReplacementCopyRequest();

          CreateReplacementCopyResponse copyResp = copyService.createReplacementCopy(copyReq);

          assertNotNull(copyResp);
          assertEquals(INTYG_COPY_ID, copyResp.getNewDraftIntygId());
          assertEquals(INTYG_TYPE, copyResp.getNewDraftIntygType());

          verify(mockPUService).getPerson(PATIENT_SSN);
          verify(createReplacementUtkastBuilder)
              .populateCopyUtkastFromSignedIntyg(
                  any(CreateReplacementCopyRequest.class), any(Person.class), any(boolean.class));
          verify(mockUtkastRepository).save(any(Utkast.class));
          verify(mockNotificationService).sendNotificationForDraftCreated(any(Utkast.class));
          verify(certificateEventService)
              .createCertificateEventFromCopyUtkast(
                  resp.getUtkast(), user.getHsaId(), EventCode.ERSATTER, INTYG_ID);
          verify(userService).getUser();
          verify(logService).logCreateIntyg(any(LogRequest.class));
          verify(intygService).isRevoked(INTYG_ID, INTYG_TYPE);
        });
  }

  @Test
  void testCreateCompletion() throws Exception {

    final String reference = "ref";
    WebCertUser user = new WebCertUser();
    user.setParameters(
        new IntegrationParameters(
            reference, "", "", "", "", "", "", "", "", true, false, false, true, null));
    when(userService.getUser()).thenReturn(user);

    when(mockUtkastRepository.existsById(INTYG_ID)).thenReturn(Boolean.TRUE);

    UtkastBuilderResponse resp = createCopyUtkastBuilderResponse();
    when(copyCompletionUtkastBuilder.populateCopyUtkastFromOrignalUtkast(
            any(CreateCompletionCopyRequest.class), any(Person.class), any(boolean.class)))
        .thenReturn(resp);
    final var message = CertificateAnalyticsMessage.builder().build();
    when(certificateAnalyticsMessageFactory.certificateComplemented(any(Utkast.class)))
        .thenReturn(message);

    CreateCompletionCopyRequest copyReq = buildCompletionRequest();
    setupMockForGettingUtlatande();
    CreateCompletionCopyResponse copyResp = copyService.createCompletion(copyReq);

    assertNotNull(copyResp);
    assertEquals(INTYG_COPY_ID, copyResp.getNewDraftIntygId());
    assertEquals(INTYG_TYPE, copyResp.getNewDraftIntygType());
    assertEquals(INTYG_ID, copyResp.getOriginalIntygId());

    verify(mockPUService).getPerson(PATIENT_SSN);
    verify(copyCompletionUtkastBuilder)
        .populateCopyUtkastFromOrignalUtkast(
            any(CreateCompletionCopyRequest.class), any(Person.class), any(boolean.class));
    verify(mockUtkastRepository).save(any(Utkast.class));
    verify(referensService).saveReferens(eq(INTYG_COPY_ID), eq(reference));
    verify(mockNotificationService).sendNotificationForDraftCreated(any(Utkast.class));
    verify(certificateEventService)
        .createCertificateEventFromCopyUtkast(
            resp.getUtkast(), user.getHsaId(), EventCode.KOMPLETTERAR, INTYG_ID);
    verify(intygService).isRevoked(INTYG_ID, INTYG_TYPE);
    verify(publishCertificateAnalyticsMessage).publishEvent(message);
  }

  @Test
  void testCreateRenewal() throws Exception {

    final String reference = "ref";
    WebCertUser user = new WebCertUser();
    user.setParameters(
        new IntegrationParameters(
            reference, "", "", "", "", "", "", "", "", false, false, false, true, null));
    when(userService.getUser()).thenReturn(user);

    when(mockUtkastRepository.existsById(INTYG_ID)).thenReturn(Boolean.TRUE);

    UtkastBuilderResponse resp = createCopyUtkastBuilderResponse();
    when(createRenewalCopyUtkastBuilder.populateCopyUtkastFromOrignalUtkast(
            any(CreateRenewalCopyRequest.class), any(Person.class), any(boolean.class)))
        .thenReturn(resp);

    when(certificateRelationService.getNewestRelationOfType(
            INTYG_ID, RelationKod.ERSATT, Collections.singletonList(UtkastStatus.SIGNED)))
        .thenReturn(Optional.empty());

    final var analyticsMessage = CertificateAnalyticsMessage.builder().build();
    when(certificateAnalyticsMessageFactory.certificateRenewed(any(Utkast.class)))
        .thenReturn(analyticsMessage);

    CreateRenewalCopyRequest copyReq = buildRenewalRequest();

    setupMockForGettingUtlatande(true);

    CreateRenewalCopyResponse renewalResponse = copyService.createRenewalCopy(copyReq);

    assertNotNull(renewalResponse);
    assertEquals(INTYG_COPY_ID, renewalResponse.getNewDraftIntygId());
    assertEquals(INTYG_TYPE, renewalResponse.getNewDraftIntygType());
    assertEquals(INTYG_ID, renewalResponse.getOriginalIntygId());

    verify(mockPUService).getPerson(PATIENT_SSN);
    verify(createRenewalCopyUtkastBuilder)
        .populateCopyUtkastFromOrignalUtkast(
            any(CreateRenewalCopyRequest.class), any(Person.class), any(boolean.class));
    verify(mockUtkastRepository).save(any(Utkast.class));
    verify(referensService).saveReferens(eq(INTYG_COPY_ID), eq(reference));
    verify(mockNotificationService).sendNotificationForDraftCreated(any(Utkast.class));
    verify(certificateEventService)
        .createCertificateEventFromCopyUtkast(
            resp.getUtkast(), user.getHsaId(), EventCode.FORLANGER, INTYG_ID);
    verify(intygService).isRevoked(INTYG_ID, INTYG_TYPE);
    verify(publishCertificateAnalyticsMessage).publishEvent(analyticsMessage);
  }

  @Test
  void testCreateRenewalFailsWhenReplacedBySignedIntyg() {
    assertThrows(
        WebCertServiceException.class,
        () -> {
          final String reference = "ref";

          WebcertCertificateRelation ersattRelation =
              new WebcertCertificateRelation(
                  INTYG_ID, RelationKod.ERSATT, LocalDateTime.now(), UtkastStatus.SIGNED, false);
          when(certificateRelationService.getNewestRelationOfType(
                  INTYG_ID, RelationKod.ERSATT, Collections.singletonList(UtkastStatus.SIGNED)))
              .thenReturn(Optional.of(ersattRelation));

          CreateRenewalCopyRequest copyReq = buildRenewalRequest();

          try {
            setupMockForGettingUtlatande();
            copyService.createRenewalCopy(copyReq);
            fail("An exception should have been thrown.");
          } catch (Exception e) {
            verifyNoInteractions(mockNotificationService);
            verify(intygService).isRevoked(INTYG_ID, INTYG_TYPE);
            // Assert no pdl logging
            verifyNoInteractions(logService);
            verifyNoInteractions(certificateEventService);
            throw e;
          }
        });
  }

  @Test
  void testCreateRenewalWhenIntegratedAndSjfTrue() throws Exception {

    final String reference = "ref";
    WebCertUser user = new WebCertUser();
    user.setOrigin(DJUPINTEGRATION.name());
    user.setParameters(
        new IntegrationParameters(
            reference, "", "", "", "", "", "", "", "", true, false, false, true, null));
    when(userService.getUser()).thenReturn(user);

    when(mockUtkastRepository.existsById(INTYG_ID)).thenReturn(Boolean.TRUE);

    final var analyticsMessage = CertificateAnalyticsMessage.builder().build();
    when(certificateAnalyticsMessageFactory.certificateRenewed(any(Utkast.class)))
        .thenReturn(analyticsMessage);

    UtkastBuilderResponse resp = createCopyUtkastBuilderResponse();
    when(createRenewalCopyUtkastBuilder.populateCopyUtkastFromOrignalUtkast(
            any(CreateRenewalCopyRequest.class), isNull(), any(boolean.class)))
        .thenReturn(resp);

    CreateRenewalCopyRequest copyReq = buildRenewalRequest();
    copyReq.setDjupintegrerad(true);

    setupMockForGettingUtlatande(true);
    CreateRenewalCopyResponse renewalResponse = copyService.createRenewalCopy(copyReq);

    assertNotNull(renewalResponse);
    assertEquals(INTYG_COPY_ID, renewalResponse.getNewDraftIntygId());
    assertEquals(INTYG_TYPE, renewalResponse.getNewDraftIntygType());
    assertEquals(INTYG_ID, renewalResponse.getOriginalIntygId());

    verify(createRenewalCopyUtkastBuilder)
        .populateCopyUtkastFromOrignalUtkast(
            any(CreateRenewalCopyRequest.class), isNull(), any(boolean.class));
    verify(mockUtkastRepository).save(any(Utkast.class));
    verify(mockNotificationService).sendNotificationForDraftCreated(any(Utkast.class));
    verify(certificateEventService)
        .createCertificateEventFromCopyUtkast(
            resp.getUtkast(), user.getHsaId(), EventCode.FORLANGER, INTYG_ID);
    verify(userService).getUser();
    verify(intygService).isRevoked(INTYG_ID, INTYG_TYPE);
    verify(mockIntegreradeEnheterRegistry)
        .addIfSameVardgivareButDifferentUnits(
            any(String.class), any(IntegreradEnhetEntry.class), anyString());
    verify(publishCertificateAnalyticsMessage).publishEvent(analyticsMessage);
  }

  @Test
  void testCreateRenewalWhenIntegrated() throws Exception {

    final String reference = "ref";
    WebCertUser user = new WebCertUser();
    user.setParameters(
        new IntegrationParameters(
            reference, "", "", "", "", "", "", "", "", false, false, false, true, null));
    when(userService.getUser()).thenReturn(user);

    when(mockUtkastRepository.existsById(INTYG_ID)).thenReturn(Boolean.FALSE);

    UtkastBuilderResponse resp = createCopyUtkastBuilderResponse();
    when(createRenewalCopyUtkastBuilder.populateCopyUtkastFromSignedIntyg(
            any(CreateRenewalCopyRequest.class), isNull(), eq(false)))
        .thenReturn(resp);

    final var analyticsMessage = CertificateAnalyticsMessage.builder().build();
    when(certificateAnalyticsMessageFactory.certificateRenewed(any(Utkast.class)))
        .thenReturn(analyticsMessage);

    CreateRenewalCopyRequest renewRequest = buildRenewalRequest();
    renewRequest.setDjupintegrerad(true);
    setupMockForGettingUtlatande(true);
    CreateRenewalCopyResponse renewalCopyResponse = copyService.createRenewalCopy(renewRequest);

    assertNotNull(renewalCopyResponse);
    assertEquals(INTYG_COPY_ID, renewalCopyResponse.getNewDraftIntygId());
    assertEquals(INTYG_TYPE, renewalCopyResponse.getNewDraftIntygType());

    verifyNoInteractions(mockPUService);
    verify(createRenewalCopyUtkastBuilder)
        .populateCopyUtkastFromSignedIntyg(
            any(CreateRenewalCopyRequest.class), isNull(), eq(false));
    verify(mockUtkastRepository).save(any(Utkast.class));
    verify(referensService).saveReferens(eq(INTYG_COPY_ID), eq(reference));
    verify(mockIntegreradeEnheterRegistry)
        .addIfSameVardgivareButDifferentUnits(
            any(String.class), any(IntegreradEnhetEntry.class), anyString());
    verify(mockNotificationService).sendNotificationForDraftCreated(any(Utkast.class));
    verify(certificateEventService)
        .createCertificateEventFromCopyUtkast(
            resp.getUtkast(), user.getHsaId(), EventCode.FORLANGER, INTYG_ID);
    verify(userService).getUser();
    verify(intygService).isRevoked(INTYG_ID, INTYG_TYPE);
    // Assert pdl log
    verify(logService).logCreateIntyg(any(LogRequest.class));
    verify(publishCertificateAnalyticsMessage).publishEvent(analyticsMessage);
  }

  @Test
  void testCreateCopyWhenIntegratedAndWithUpdatedSSN() throws Exception {
    final String reference = "ref";
    WebCertUser user = new WebCertUser();
    user.setParameters(
        new IntegrationParameters(
            reference, "", "", "", "", "", "", "", "", false, false, false, true, null));
    when(userService.getUser()).thenReturn(user);

    when(mockUtkastRepository.existsById(INTYG_ID)).thenReturn(Boolean.FALSE);

    UtkastBuilderResponse resp = createCopyUtkastBuilderResponse();
    when(createRenewalCopyUtkastBuilder.populateCopyUtkastFromSignedIntyg(
            any(CreateRenewalCopyRequest.class), isNull(), eq(false)))
        .thenReturn(resp);

    final var analyticsMessage = CertificateAnalyticsMessage.builder().build();
    when(certificateAnalyticsMessageFactory.certificateRenewed(any(Utkast.class)))
        .thenReturn(analyticsMessage);

    CreateRenewalCopyRequest copyReq = buildRenewalRequest();
    copyReq.setNyttPatientPersonnummer(PATIENT_NEW_SSN);
    copyReq.setDjupintegrerad(true);

    setupMockForGettingUtlatande(true);
    CreateRenewalCopyResponse renewalCopyResponse = copyService.createRenewalCopy(copyReq);

    assertNotNull(renewalCopyResponse);
    assertEquals(INTYG_COPY_ID, renewalCopyResponse.getNewDraftIntygId());
    assertEquals(INTYG_TYPE, renewalCopyResponse.getNewDraftIntygType());

    verifyNoInteractions(mockPUService);
    verify(createRenewalCopyUtkastBuilder)
        .populateCopyUtkastFromSignedIntyg(
            any(CreateRenewalCopyRequest.class), isNull(), eq(false));
    verify(mockUtkastRepository).save(any(Utkast.class));
    verify(mockIntegreradeEnheterRegistry)
        .addIfSameVardgivareButDifferentUnits(
            any(String.class), any(IntegreradEnhetEntry.class), anyString());
    verify(mockNotificationService).sendNotificationForDraftCreated(any(Utkast.class));
    verify(certificateEventService)
        .createCertificateEventFromCopyUtkast(
            resp.getUtkast(), user.getHsaId(), EventCode.FORLANGER, INTYG_ID);
    verify(userService).getUser();
    verify(intygService).isRevoked(INTYG_ID, INTYG_TYPE);
    // Assert pdl log
    verify(logService).logCreateIntyg(any(LogRequest.class));
    verify(publishCertificateAnalyticsMessage).publishEvent(analyticsMessage);
  }

  @Test
  void testCreateUtkastFromTemplate() throws Exception {

    final String reference = "ref";
    WebCertUser user = new WebCertUser();
    user.setParameters(
        new IntegrationParameters(
            reference, "", "", "", "", "", "", "", "", false, false, false, true, null));
    when(userService.getUser()).thenReturn(user);

    final var analyticsMessage = CertificateAnalyticsMessage.builder().build();
    when(certificateAnalyticsMessageFactory.draftCreatedFromCertificate(any(Utkast.class)))
        .thenReturn(analyticsMessage);

    UtkastBuilderResponse resp = createCopyUtkastBuilderResponse();
    when(createUtkastFromTemplateBuilder.populateCopyUtkastFromSignedIntyg(
            any(CreateUtkastFromTemplateRequest.class), any(Person.class), any(boolean.class)))
        .thenReturn(resp);

    CreateUtkastFromTemplateRequest copyReq = buildUtkastFromTemplateRequest();

    setupMockForGettingUtlatande(true);
    CreateUtkastFromTemplateResponse utkastCopyResponse =
        copyService.createUtkastFromSignedTemplate(copyReq);

    assertNotNull(utkastCopyResponse);
    assertEquals(INTYG_COPY_ID, utkastCopyResponse.getNewDraftIntygId());
    assertEquals(INTYG_TYPE, utkastCopyResponse.getNewDraftIntygType());
    assertEquals(INTYG_ID, utkastCopyResponse.getOriginalIntygId());

    verify(mockPUService).getPerson(PATIENT_SSN);
    verify(createUtkastFromTemplateBuilder)
        .populateCopyUtkastFromSignedIntyg(
            any(CreateUtkastFromTemplateRequest.class), any(Person.class), any(boolean.class));
    verify(mockUtkastRepository).save(any(Utkast.class));
    verify(referensService).saveReferens(eq(INTYG_COPY_ID), eq(reference));
    verify(mockNotificationService).sendNotificationForDraftCreated(any(Utkast.class));
    verify(certificateEventService)
        .createCertificateEventFromCopyUtkast(
            resp.getUtkast(), user.getHsaId(), EventCode.SKAPATFRAN, INTYG_ID);
    verify(intygService).isRevoked(INTYG_ID, INTYG_TYPE_2);
    verify(publishCertificateAnalyticsMessage).publishEvent(analyticsMessage);
  }

  @Test
  void testCreateUtkastCopy() throws Exception {

    final String reference = "ref";
    WebCertUser user = new WebCertUser();
    user.setParameters(
        new IntegrationParameters(
            reference, "", "", "", "", "", "", "", "", false, false, false, true, null));
    when(userService.getUser()).thenReturn(user);

    when(mockUtkastRepository.existsById(INTYG_ID)).thenReturn(Boolean.TRUE);

    UtkastBuilderResponse resp = createCopyUtkastBuilderResponse();
    when(createUtkastCopyBuilder.populateCopyUtkastFromOrignalUtkast(
            any(CreateUtkastFromTemplateRequest.class), any(Person.class), any(boolean.class)))
        .thenReturn(resp);

    Utkast utkast = new Utkast();
    utkast.setStatus(UtkastStatus.DRAFT_LOCKED);
    utkast.setPatientPersonnummer(Personnummer.createPersonnummer("191212121212").orElse(null));

    when(utkastService.getDraft(INTYG_ID, INTYG_TYPE, false)).thenReturn(utkast);

    CreateUtkastFromTemplateRequest copyReq = buildUtkastCopyRequest();
    setupMockForGettingUtlatande();
    CreateUtkastFromTemplateResponse utkastCopyResponse = copyService.createUtkastCopy(copyReq);

    assertNotNull(utkastCopyResponse);
    assertEquals(INTYG_COPY_ID, utkastCopyResponse.getNewDraftIntygId());
    assertEquals(INTYG_TYPE, utkastCopyResponse.getNewDraftIntygType());
    assertEquals(INTYG_ID, utkastCopyResponse.getOriginalIntygId());

    verify(mockPUService).getPerson(PATIENT_SSN);
    verify(createUtkastCopyBuilder)
        .populateCopyUtkastFromOrignalUtkast(
            any(CreateUtkastFromTemplateRequest.class), any(Person.class), any(boolean.class));
    verify(mockUtkastRepository).save(any(Utkast.class));
    verify(referensService).saveReferens(eq(INTYG_COPY_ID), eq(reference));
    verify(mockNotificationService).sendNotificationForDraftCreated(any(Utkast.class));
    verify(certificateEventService)
        .createCertificateEventFromCopyUtkast(
            resp.getUtkast(), user.getHsaId(), EventCode.KOPIERATFRAN, INTYG_ID);
    verify(intygService).isRevoked(INTYG_ID, INTYG_TYPE);
  }

  @Test
  void testCreateUtkastCopyWhenStatusNotLocked() {
    assertThrows(
        WebCertServiceException.class,
        () -> {
          Utkast utkast = new Utkast();
          utkast.setStatus(UtkastStatus.DRAFT_COMPLETE);
          utkast.setPatientPersonnummer(
              Personnummer.createPersonnummer("191212121212").orElse(null));

          when(utkastService.getDraft(INTYG_ID, INTYG_TYPE, false)).thenReturn(utkast);

          CreateUtkastFromTemplateRequest copyReq = buildUtkastCopyRequest();
          setupMockForGettingUtlatande();
          copyService.createUtkastCopy(copyReq);
        });
  }

  @Test
  void testCreateUtkastCopyWhenRevoked() {
    assertThrows(
        WebCertServiceException.class,
        () -> {
          Utkast utkast = new Utkast();
          utkast.setStatus(UtkastStatus.DRAFT_LOCKED);
          utkast.setAterkalladDatum(LocalDateTime.now());
          utkast.setPatientPersonnummer(
              Personnummer.createPersonnummer("191212121212").orElse(null));

          when(utkastService.getDraft(INTYG_ID, INTYG_TYPE, false)).thenReturn(utkast);

          CreateUtkastFromTemplateRequest copyReq = buildUtkastCopyRequest();
          setupMockForGettingUtlatande();
          copyService.createUtkastCopy(copyReq);
        });
  }

  @Test
  void testCreateUtkastCopyWhenCopyAlreadyExists() {
    assertThrows(
        WebCertServiceException.class,
        () -> {
          Utkast utkast = new Utkast();
          utkast.setStatus(UtkastStatus.DRAFT_LOCKED);
          utkast.setPatientPersonnummer(
              Personnummer.createPersonnummer("191212121212").orElse(null));

          when(utkastService.getDraft(INTYG_ID, INTYG_TYPE, false)).thenReturn(utkast);

          WebcertCertificateRelation webcertRelation =
              new WebcertCertificateRelation(
                  INTYG_COPY_ID,
                  RelationKod.KOPIA,
                  LocalDateTime.now(),
                  UtkastStatus.DRAFT_INCOMPLETE,
                  false);
          when(certificateRelationService.getNewestRelationOfType(
                  eq(INTYG_ID), eq(RelationKod.KOPIA), any()))
              .thenReturn(Optional.of(webcertRelation));

          CreateUtkastFromTemplateRequest copyReq = buildUtkastCopyRequest();
          setupMockForGettingUtlatande();
          copyService.createUtkastCopy(copyReq);
        });
  }

  @Test
  void testRenewThrowsExceptionWhenOriginalCertificateIsRevoked() {
    assertThrows(
        WebCertServiceException.class,
        () -> {
          when(intygService.isRevoked(anyString(), anyString())).thenReturn(true);

          CreateRenewalCopyRequest copyReq = buildRenewalRequest();
          setupMockForGettingUtlatande();
          copyService.createRenewalCopy(copyReq);
        });
  }

  @Test
  void testCompletionThrowsExceptionWhenOriginalCertificateIsRevoked() {
    assertThrows(
        WebCertServiceException.class,
        () -> {
          when(intygService.isRevoked(anyString(), anyString())).thenReturn(true);

          CreateCompletionCopyRequest completionRequest = buildCompletionRequest();
          setupMockForGettingUtlatande();
          copyService.createCompletion(completionRequest);
        });
  }

  @Test
  void testRenewalThrowsExceptionWhenOriginalCertificateIsRevoked() {
    assertThrows(
        WebCertServiceException.class,
        () -> {
          when(intygService.isRevoked(anyString(), anyString())).thenReturn(true);

          CreateRenewalCopyRequest renewalRequest = buildRenewalRequest();
          setupMockForGettingUtlatande();
          copyService.createRenewalCopy(renewalRequest);
        });
  }

  @Test
  void testUtkastFromTemplateThrowsExceptionWhenOriginalCertificateIsRevoked() {
    assertThrows(
        WebCertServiceException.class,
        () -> {
          when(intygService.isRevoked(anyString(), anyString())).thenReturn(true);

          CreateUtkastFromTemplateRequest renewalRequest = buildUtkastFromTemplateRequest();
          copyService.createUtkastFromSignedTemplate(renewalRequest);
        });
  }

  @Test
  void testUtkastCopyThrowsExceptionWhenOriginalCertificateIsRevoked() {
    assertThrows(
        WebCertServiceException.class,
        () -> {
          when(intygService.isRevoked(anyString(), anyString())).thenReturn(true);

          CreateUtkastFromTemplateRequest renewalRequest = buildUtkastCopyRequest();
          copyService.createUtkastCopy(renewalRequest);
        });
  }

  private UtkastBuilderResponse createCopyUtkastBuilderResponse() {
    UtkastBuilderResponse resp = new UtkastBuilderResponse();
    resp.setOrginalEnhetsId(VARDENHET_ID);
    resp.setUtkast(createCopyUtkast());
    return resp;
  }

  private Utkast createCopyUtkast() {

    Utkast utkast = new Utkast();
    utkast.setIntygsId(INTYG_COPY_ID);
    utkast.setIntygsTyp(INTYG_TYPE);
    utkast.setPatientPersonnummer(PATIENT_SSN);
    utkast.setPatientFornamn(PATIENT_FNAME);
    utkast.setPatientMellannamn(PATIENT_MNAME);
    utkast.setPatientEfternamn(PATIENT_LNAME);
    utkast.setEnhetsId(VARDENHET_ID);
    utkast.setEnhetsNamn(VARDENHET_NAME);
    utkast.setVardgivarId(VARDGIVARE_ID);
    utkast.setVardgivarNamn(VARDGIVARE_NAME);
    utkast.setModel(INTYG_JSON);

    VardpersonReferens vpRef = new VardpersonReferens();
    vpRef.setHsaId(HOSPERSON_ID);
    vpRef.setNamn(HOSPERSON_NAME);

    utkast.setSenastSparadAv(vpRef);
    utkast.setSkapadAv(vpRef);

    return utkast;
  }

  private Utkast createSignedUtkast() {
    Signatur signatur = new Signatur(LocalDateTime.now(), "Ay karamba", INTYG_ID, "", "", "Heyo");
    Utkast utkast = createCopyUtkast();
    utkast.setIntygsId(INTYG_ID);
    utkast.setSignatur(signatur);
    return utkast;
  }

  private CreateCompletionCopyRequest buildCompletionRequest() {
    return new CreateCompletionCopyRequest(
        INTYG_ID, INTYG_TYPE, MEDDELANDE_ID, patient, hoSPerson, KOMMENTAR);
  }

  private CreateRenewalCopyRequest buildRenewalRequest() {
    return new CreateRenewalCopyRequest(INTYG_ID, INTYG_TYPE, patient, hoSPerson);
  }

  private CreateReplacementCopyRequest buildReplacementCopyRequest() {
    return new CreateReplacementCopyRequest(INTYG_ID, INTYG_TYPE, patient, hoSPerson);
  }

  private CreateUtkastFromTemplateRequest buildUtkastFromTemplateRequest() {
    return new CreateUtkastFromTemplateRequest(
        INTYG_ID, INTYG_TYPE_1, patient, hoSPerson, INTYG_TYPE_2);
  }

  private CreateUtkastFromTemplateRequest buildUtkastCopyRequest() {
    return new CreateUtkastFromTemplateRequest(
        INTYG_ID, INTYG_TYPE, patient, hoSPerson, INTYG_TYPE);
  }

  private void setupMockForGettingUtlatande() {
    setupMockForGettingUtlatande(false);
  }

  private void setupMockForGettingUtlatande(boolean signed) {
    final Utlatande utlatande = mock(Utlatande.class);
    final GrundData grundData = new GrundData();

    try {
      doReturn(utlatande)
          .when(utkastServiceHelper)
          .getUtlatande(anyString(), anyString(), anyBoolean());
      if (signed) {
        grundData.setSigneringsdatum(LocalDateTime.now());
      }
      doReturn(grundData).when(utlatande).getGrundData();

    } catch (Exception _) {
      fail();
    }
  }
}
