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
package se.inera.intyg.webcert.application.launch;

import com.google.common.base.Strings;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import se.inera.intyg.schemas.contract.Personnummer;
import se.inera.intyg.webcert.application.certificate.access.DraftAccessServiceHelper;
import se.inera.intyg.webcert.application.certificate.draft.UtkastService;
import se.inera.intyg.webcert.application.certificate.draft.UtkastServiceImpl;
import se.inera.intyg.webcert.application.certificate.draft.dto.UpdatePatientOnDraftRequest;
import se.inera.intyg.webcert.application.certificate.reference.ReferensService;
import se.inera.intyg.webcert.application.certificate.signed.IntygService;
import se.inera.intyg.webcert.application.patient.PatientDetailsResolver;
import se.inera.intyg.webcert.application.user.dto.WebCertUser;
import se.inera.intyg.webcert.infrastructure.monitoring.MonitoringLogService;
import se.inera.intyg.webcert.infrastructure.persistence.utkast.model.Utkast;
import se.inera.intyg.webcert.infrastructure.persistence.utkast.repository.UtkastRepository;
import se.inera.intyg.webcert.infrastructure.security.model.AuthoritiesConstants;

/**
 * @author Magnus Ekstrand on 2017-10-09.
 */
@Service("integrationServiceForWC")
public class IntygIntegrationServiceImpl extends IntegrationServiceImpl {

  private final MonitoringLogService monitoringLog;

  private final UtkastService utkastService;

  private final DraftAccessServiceHelper draftAccessServiceHelper;

  public IntygIntegrationServiceImpl(
      @Lazy IntygService intygService,
      PatientDetailsResolver patientDetailsResolver,
      UtkastRepository utkastRepository,
      ReferensService referensService,
      MonitoringLogService monitoringLog,
      UtkastService utkastService,
      DraftAccessServiceHelper draftAccessServiceHelper) {
    super(intygService, patientDetailsResolver, utkastRepository, referensService);
    this.monitoringLog = monitoringLog;
    this.utkastService = utkastService;
    this.draftAccessServiceHelper = draftAccessServiceHelper;
  }

  @Override
  void ensurePreparation(
      String intygTyp,
      String intygId,
      Utkast utkast,
      WebCertUser user,
      Personnummer prepareBeforeAlternateSsn) {
    if (utkast != null) {
      // INTYG-4086: If the intyg / utkast is authored in webcert, we can check for
      // sekretessmarkering here.
      // If the intyg was authored elsewhere, the check has to be performed after the redirect when
      // the actual intyg
      // is loaded from Intygstjänsten.
      verifySekretessmarkering(utkast, user);

      // INTYG-3212: ArendeDraft patient info should always be up-to-date with the patient info
      // supplied by the
      // integrating journaling system
      if (UtkastServiceImpl.isEditableUtkast(utkast)
          && draftAccessServiceHelper.isAllowToEditUtkast(utkast)) {
        ensureDraftPatientInfoUpdated(
            intygTyp, intygId, utkast.getVersion(), user, prepareBeforeAlternateSsn);
      }

      logSammanhallenSjukforing(intygTyp, intygId, utkast, user);
    }
  }

  /** Updates Patient section of a draft with updated patient details for selected types. */
  void ensureDraftPatientInfoUpdated(
      String intygsType,
      String draftId,
      long draftVersion,
      WebCertUser user,
      Personnummer prepareBeforeAlternateSsn) {

    // To be allowed to update utkast, we need to have the same authority as when saving a draft..
    authoritiesValidator
        .given(user, intygsType)
        .features(AuthoritiesConstants.FEATURE_HANTERA_INTYGSUTKAST)
        .privilege(AuthoritiesConstants.PRIVILEGE_SKRIVA_INTYG)
        .orThrow();

    String alternatePatientSsn = user.getParameters().getAlternateSsn();
    if (!Strings.isNullOrEmpty(alternatePatientSsn)) {
      Personnummer pnr = Personnummer.createPersonnummer(alternatePatientSsn).orElse(null);

      UpdatePatientOnDraftRequest request;
      if (prepareBeforeAlternateSsn != null) {
        request =
            new UpdatePatientOnDraftRequest(pnr, prepareBeforeAlternateSsn, draftId, draftVersion);
      } else {
        request = new UpdatePatientOnDraftRequest(pnr, draftId, draftVersion);
      }

      utkastService.updatePatientOnDraft(request);
    }
  }

  private void logSammanhallenSjukforing(
      String intygsTyp, String intygsId, Utkast utkast, WebCertUser user) {
    if (!user.getParameters().isSjf()) {
      return;
    }

    final var draftCareProviderId = utkast.getVardgivarId();
    final var draftCareUnitId = utkast.getEnhetsId();
    final var userCareProviderId = user.getValdVardgivare().getId();
    final var userCareUnitId = user.getValdVardenhet().getId();

    if (!draftCareProviderId.equals(userCareProviderId)) {
      monitoringLog.logIntegratedOtherCaregiver(
          intygsId,
          intygsTyp,
          draftCareProviderId,
          draftCareUnitId,
          userCareProviderId,
          userCareUnitId);
    } else if (!user.getValdVardenhet().getHsaIds().contains(draftCareUnitId)) {
      monitoringLog.logIntegratedOtherUnit(
          intygsId,
          intygsTyp,
          draftCareProviderId,
          draftCareUnitId,
          userCareProviderId,
          userCareUnitId);
    }
  }
}
