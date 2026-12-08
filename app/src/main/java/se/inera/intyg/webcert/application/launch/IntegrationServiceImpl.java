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

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import se.inera.intyg.schemas.contract.Personnummer;
import se.inera.intyg.webcert.application.certificate.draft.UtkastServiceImpl;
import se.inera.intyg.webcert.application.certificate.dto.IntygTypeInfo;
import se.inera.intyg.webcert.application.certificate.reference.ReferensService;
import se.inera.intyg.webcert.application.certificate.signed.IntygService;
import se.inera.intyg.webcert.application.common.exception.WebCertServiceErrorCodeEnum;
import se.inera.intyg.webcert.application.common.exception.WebCertServiceException;
import se.inera.intyg.webcert.application.common.model.SekretessStatus;
import se.inera.intyg.webcert.application.launch.dto.PrepareRedirectToIntyg;
import se.inera.intyg.webcert.application.patient.PatientDetailsResolver;
import se.inera.intyg.webcert.application.user.dto.WebCertUser;
import se.inera.intyg.webcert.infrastructure.persistence.utkast.model.Utkast;
import se.inera.intyg.webcert.infrastructure.persistence.utkast.repository.UtkastRepository;
import se.inera.intyg.webcert.infrastructure.security.authorities.validation.AuthoritiesValidator;
import se.inera.intyg.webcert.infrastructure.security.model.AuthoritiesConstants;

/**
 * @author Magnus Ekstrand on 2017-10-24.
 */
@Service
public abstract class IntegrationServiceImpl implements IntegrationService {

  protected AuthoritiesValidator authoritiesValidator = new AuthoritiesValidator();

  @Lazy protected final IntygService intygService;
  protected final PatientDetailsResolver patientDetailsResolver;
  protected final UtkastRepository utkastRepository;
  protected final ReferensService referensService;

  protected IntegrationServiceImpl(
      @Lazy IntygService intygService,
      PatientDetailsResolver patientDetailsResolver,
      UtkastRepository utkastRepository,
      ReferensService referensService) {
    this.intygService = intygService;
    this.patientDetailsResolver = patientDetailsResolver;
    this.utkastRepository = utkastRepository;
    this.referensService = referensService;
  }

  // api

  @Override
  public PrepareRedirectToIntyg prepareRedirectToIntyg(String intygId, WebCertUser user) {
    return prepareRedirectToIntyg(intygId, user, null);
  }

  @Override
  public PrepareRedirectToIntyg prepareRedirectToIntyg(
      final String intygId, final WebCertUser user, final Personnummer prepareBeforeAlternateSsn) {

    if (user.getParameters() != null) {
      handleReference(intygId, user.getParameters().getReference());
    }

    Utkast utkast = utkastRepository.findById(intygId).orElse(null);

    // INTYG-7088: since we now always need intygTypeVersion we always fetch intygTypeInfo for the
    // intyg,
    // either from WC or IT.
    final IntygTypeInfo intygTypeInfo = intygService.getIntygTypeInfo(intygId, utkast);

    ensurePreparation(
        intygTypeInfo.getIntygType(), intygId, utkast, user, prepareBeforeAlternateSsn);

    return createPrepareRedirectToIntyg(intygTypeInfo, UtkastServiceImpl.isUtkast(utkast));
  }

  private void handleReference(String intygId, String reference) {
    if (reference != null && !referensService.referensExists(intygId)) {
      referensService.saveReferens(intygId, reference);
    }
  }

  // protected scope

  abstract void ensurePreparation(
      String intygTyp,
      String intygId,
      Utkast utkast,
      WebCertUser user,
      Personnummer prepareBeforeAlternateSsn);

  // default scope

  void verifySekretessmarkering(Utkast utkast, WebCertUser user) {
    SekretessStatus sekretessStatus =
        patientDetailsResolver.getSekretessStatus(utkast.getPatientPersonnummer());
    if (SekretessStatus.UNDEFINED.equals(sekretessStatus)) {
      throw new WebCertServiceException(
          WebCertServiceErrorCodeEnum.PU_PROBLEM,
          "Could not fetch sekretesstatus for patient from PU service");
    }

    authoritiesValidator
        .given(user, utkast.getIntygsTyp())
        .privilegeIf(
            AuthoritiesConstants.PRIVILEGE_HANTERA_SEKRETESSMARKERAD_PATIENT,
            sekretessStatus == SekretessStatus.TRUE)
        .orThrow(
            new WebCertServiceException(
                WebCertServiceErrorCodeEnum.AUTHORIZATION_PROBLEM_SEKRETESSMARKERING,
                "User missing required privilege or cannot handle sekretessmarkerad patient"));
  }

  // private scope

  private PrepareRedirectToIntyg createPrepareRedirectToIntyg(
      IntygTypeInfo intygTypeInfo, boolean isUtkast) {
    PrepareRedirectToIntyg prepareRedirectToIntyg = new PrepareRedirectToIntyg();
    prepareRedirectToIntyg.setIntygTyp(intygTypeInfo.getIntygType());
    prepareRedirectToIntyg.setIntygTypeVersion(intygTypeInfo.getIntygTypeVersion());
    prepareRedirectToIntyg.setIntygId(intygTypeInfo.getIntygId());
    prepareRedirectToIntyg.setUtkast(isUtkast);
    return prepareRedirectToIntyg;
  }
}
