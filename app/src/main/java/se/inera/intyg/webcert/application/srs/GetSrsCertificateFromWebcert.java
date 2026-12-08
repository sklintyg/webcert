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
package se.inera.intyg.webcert.application.srs;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import se.inera.intyg.common.lisjp.support.LisjpEntryPoint;
import se.inera.intyg.common.lisjp.v1.model.internal.LisjpUtlatandeV1;
import se.inera.intyg.common.support.common.enumerations.RelationKod;
import se.inera.intyg.common.support.model.common.internal.Utlatande;
import se.inera.intyg.common.support.model.converter.util.ConverterException;
import se.inera.intyg.webcert.application.certificate.signed.IntygService;
import se.inera.intyg.webcert.application.certificate.signed.converter.IntygModuleFacade;
import se.inera.intyg.webcert.application.certificate.signed.dto.IntygContentHolder;
import se.inera.intyg.webcert.infrastructure.integration.srs.model.SrsCertificate;

@Slf4j
@RequiredArgsConstructor
@Service("GetSrsCertificateFromWC")
public class GetSrsCertificateFromWebcert implements GetSrsCertificate {

  private final IntygModuleFacade intygModuleFacade;
  private final IntygService intygService;

  @Override
  public SrsCertificate getSrsCertificate(String certificateId) {
    log.debug("getExtensionChain(certificateId:{})", certificateId);
    try {
      final var currentModel = getModelForCertificateId(certificateId);
      if (currentModel == null) {
        log.debug("No model found for certificate id {}", certificateId);
        return null;
      }
      final var lisjpUtlatandeV1 = getLispjV1UtlatandeFromModel(currentModel);
      return buildSrsCertFromUtlatande(lisjpUtlatandeV1);
    } catch (ConverterException e) {
      log.error(
          "Couldn't convert certificate to correct type while decorating extension chain for SRS",
          e);
      return null;
    }
  }

  /**
   * Use certificate service to look for a certificate. Uses fetchIntygWithRelations that will PDL
   * log the access to certificates in the extension chain.
   */
  private IntygContentHolder getCertificate(String certificateId) {
    return intygService.fetchIntygDataWithRelations(certificateId, LisjpEntryPoint.MODULE_ID);
  }

  /**
   * Checks first in Webcert draft repo and then in the certificate service to find. the given
   * certificate and returns the model.
   *
   * @param certificateId the certificate to look for
   * @return the model of the draft or intyg, or null if no certificate was found
   */
  private String getModelForCertificateId(String certificateId) {
    if (StringUtils.isBlank(certificateId)) {
      return null;
    }
    IntygContentHolder currentCert = getCertificate(certificateId);
    return currentCert != null ? currentCert.getContents() : null;
  }

  /**
   * // * Uses IntygModuleFacade for LISJP/FK7804 to decode the internal model of the LISJP
   * certificate/draft. // * // * @param model model of the certificate/draft // * @return A
   * LisjpUtlatandeV1 filled with info from the model of the certificate/draft // * @throws
   * ConverterException if the model is not a lisjp model //
   */
  private LisjpUtlatandeV1 getLispjV1UtlatandeFromModel(String model) throws ConverterException {
    Utlatande utlatande =
        intygModuleFacade.getUtlatandeFromInternalModel(LisjpEntryPoint.MODULE_ID, model);
    if (!(utlatande instanceof LisjpUtlatandeV1)) {
      throw new ConverterException(
          "Utlatande is not of type LisjpUtlatandeV1, utlatande: " + utlatande);
    }
    return (LisjpUtlatandeV1) utlatande;
  }

  /**
   * // * Uses a LISJP/FK7804 utlatande to gather certificate information for SRS. // * // * @param
   * lisjpUtlatandeV1 a LISJP/FK7804 utlatande // * @return An object holding certificate info to be
   * used by SRS // * @throws ConverterException if the utlatande is null //
   */
  private SrsCertificate buildSrsCertFromUtlatande(LisjpUtlatandeV1 lisjpUtlatandeV1)
      throws ConverterException {
    if (lisjpUtlatandeV1 == null) {
      throw new ConverterException("Utlatande to convert to SrsCert was null");
    }
    SrsCertificate srsCert = new SrsCertificate(lisjpUtlatandeV1.getId());
    if (lisjpUtlatandeV1.getGrundData() != null
        && lisjpUtlatandeV1.getGrundData().getSigneringsdatum() != null) {
      srsCert.setSignedDate(lisjpUtlatandeV1.getGrundData().getSigneringsdatum().toLocalDate());
    }
    if (lisjpUtlatandeV1.getDiagnoser() != null && !lisjpUtlatandeV1.getDiagnoser().isEmpty()) {
      srsCert.setMainDiagnosisCode(lisjpUtlatandeV1.getDiagnoser().getFirst().getDiagnosKod());
    }
    if (lisjpUtlatandeV1.getGrundData() != null
        && lisjpUtlatandeV1.getGrundData().getRelation() != null
        && !lisjpUtlatandeV1.getGrundData().getRelation().getRelationIntygsId().isEmpty()
        && lisjpUtlatandeV1.getGrundData().getRelation().getRelationKod() == RelationKod.FRLANG) {
      srsCert.setExtendsCertificateId(
          lisjpUtlatandeV1.getGrundData().getRelation().getRelationIntygsId());
    }
    log.debug(
        "SrsCertificate(id:{}, mainDiagCode:{}, signedDate:{})",
        srsCert.getCertificateId(),
        srsCert.getMainDiagnosisCode(),
        srsCert.getSignedDate());
    return srsCert;
  }
}
