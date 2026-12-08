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
package se.inera.intyg.webcert.application.certificate.signed;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import se.inera.intyg.common.fk7263.model.internal.Fk7263Utlatande;
import se.inera.intyg.common.services.texts.IntygTextsService;
import se.inera.intyg.common.support.common.enumerations.RelationKod;
import se.inera.intyg.common.support.model.CertificateState;
import se.inera.intyg.common.support.model.Status;
import se.inera.intyg.common.support.model.common.internal.Patient;
import se.inera.intyg.common.support.model.common.internal.Utlatande;
import se.inera.intyg.common.support.modules.registry.IntygModuleRegistry;
import se.inera.intyg.common.support.modules.support.api.ModuleApi;
import se.inera.intyg.common.support.modules.support.api.dto.CertificateMetaData;
import se.inera.intyg.common.support.modules.support.api.dto.CertificateResponse;
import se.inera.intyg.common.util.integration.json.CustomObjectMapper;
import se.inera.intyg.schemas.contract.Personnummer;
import se.inera.intyg.webcert.application.certificate.access.CertificateAccessServiceHelper;
import se.inera.intyg.webcert.application.certificate.dto.Relations;
import se.inera.intyg.webcert.application.certificate.event.CertificateEventService;
import se.inera.intyg.webcert.application.certificate.relation.CertificateRelationService;
import se.inera.intyg.webcert.application.certificate.sender.CertificateSenderService;
import se.inera.intyg.webcert.application.certificate.signed.converter.IntygModuleFacade;
import se.inera.intyg.webcert.application.certificate.signed.decorator.IntygRelationHelper;
import se.inera.intyg.webcert.application.certificate.signed.decorator.UtkastIntygDecorator;
import se.inera.intyg.webcert.application.message.arende.ArendeService;
import se.inera.intyg.webcert.application.notification.NotificationService;
import se.inera.intyg.webcert.application.patient.PatientDetailsResolver;
import se.inera.intyg.webcert.application.user.WebCertUserService;
import se.inera.intyg.webcert.infrastructure.csintegration.CSIntegrationService;
import se.inera.intyg.webcert.infrastructure.integration.analytics.service.CertificateAnalyticsMessageFactory;
import se.inera.intyg.webcert.infrastructure.integration.analytics.service.PublishCertificateAnalyticsMessage;
import se.inera.intyg.webcert.infrastructure.monitoring.MonitoringLogService;
import se.inera.intyg.webcert.infrastructure.pdl.LogService;
import se.inera.intyg.webcert.infrastructure.pdl.dto.LogRequest;
import se.inera.intyg.webcert.infrastructure.pdl.factory.LogRequestFactory;
import se.inera.intyg.webcert.infrastructure.persistence.utkast.repository.UtkastRepository;
import se.inera.intyg.webcert.infrastructure.security.auth.bootstrap.AuthoritiesConfigurationTestSetup;
import tools.jackson.databind.json.JsonMapper;

public abstract class AbstractIntygServiceTest extends AuthoritiesConfigurationTestSetup {

  protected static final String INTYG_ID = "intyg-1";

  protected static final String INTYG_TYP_FK = "fk7263";

  @Mock protected CSIntegrationService csIntegrationService;

  @Mock protected IntygModuleFacade moduleFacade;

  @Mock protected UtkastRepository intygRepository;

  @Mock protected WebCertUserService webCertUserService;

  @Mock protected LogService logService;

  @Mock private CertificateEventService certificateEventService;

  @Mock protected LogRequestFactory logRequestFactory;

  @Mock protected NotificationService notificationService;

  @Mock protected ArendeService arendeService;

  @Mock protected UtkastIntygDecorator utkastIntygDecorator;

  @Mock protected MonitoringLogService monitoringService;

  @Mock protected CertificateRelationService certificateRelationService;

  @Mock protected CertificateSenderService certificateSenderService;

  @Mock protected IntygRelationHelper intygRelationHelper;

  @Mock protected PatientDetailsResolver patientDetailsResolver;

  @Mock protected ModuleApi moduleApi;

  @Mock protected IntygModuleRegistry moduleRegistry;

  @Spy protected JsonMapper objectMapper = new CustomObjectMapper();

  @Mock protected CertificateAccessServiceHelper certificateAccessServiceHelper;

  @Mock protected IntygTextsService intygTextsService;

  @Mock protected PublishCertificateAnalyticsMessage publishCertificateAnalyticsMessage;

  @Mock protected CertificateAnalyticsMessageFactory certificateAnalyticsMessageFactory;

  @InjectMocks protected IntygServiceImpl intygService;

  protected String json;
  protected Fk7263Utlatande utlatande;
  protected CertificateResponse certificateResponse;

  @BeforeEach
  void setupMocks() throws Exception {
    json =
        Files.readString(
            Path.of(ClassLoader.getSystemResource("IntygServiceTest/utlatande.json").toURI()));
    utlatande = objectMapper.readValue(json, Fk7263Utlatande.class);
    CertificateMetaData metaData = buildCertificateMetaData();
    certificateResponse = new CertificateResponse(json, utlatande, metaData, false);
    when(moduleFacade.getCertificate(any(String.class), any(String.class), anyString()))
        .thenReturn(certificateResponse);
    when(certificateRelationService.getNewestRelationOfType(
            anyString(), any(RelationKod.class), any(List.class)))
        .thenReturn(Optional.empty());
    when(intygRelationHelper.getRelationsForIntyg(anyString())).thenReturn(new Relations());

    when(patientDetailsResolver.resolvePatient(any(Personnummer.class), anyString(), anyString()))
        .thenReturn(buildPatient(false, false));
    when(moduleRegistry.getModuleApi(anyString(), anyString())).thenReturn(moduleApi);
    when(moduleApi.getUtlatandeFromJson(anyString())).thenReturn(utlatande);
    when(moduleApi.updateBeforeViewing(anyString(), any(Patient.class), any())).thenReturn("MODEL");

    when(logRequestFactory.createLogRequestFromUtlatande(any(Utlatande.class), anyString()))
        .thenReturn(LogRequest.builder().build());
    when(intygTextsService.isLatestMajorVersion(any(String.class), any(String.class)))
        .thenReturn(true);
  }

  protected CertificateMetaData buildCertificateMetaData() {
    CertificateMetaData metaData = new CertificateMetaData();
    metaData.setStatus(new ArrayList<>());
    Status statusSigned = new Status(CertificateState.RECEIVED, "FKASSA", LocalDateTime.now());
    metaData.getStatus().add(statusSigned);
    metaData.setSignDate(LocalDateTime.now());
    return metaData;
  }

  protected Patient buildPatient(boolean sekretessMarkering, boolean avliden) {
    Patient patient = new Patient();
    patient.setPersonId(Personnummer.createPersonnummer("19121212-1212").get());
    patient.setFornamn("fornamn");
    patient.setMellannamn("mellannamn");
    patient.setEfternamn("efternamn");
    patient.setSekretessmarkering(sekretessMarkering);
    patient.setAvliden(avliden);

    return patient;
  }
}
