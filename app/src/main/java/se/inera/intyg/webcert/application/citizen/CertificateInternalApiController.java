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
package se.inera.intyg.webcert.application.citizen;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.ResourceAccessException;
import se.inera.intyg.webcert.application.citizen.binarycertificate.model.GetBinaryCertificateResponseDTO;
import se.inera.intyg.webcert.application.citizen.dto.CertificatePdfRequestDTO;
import se.inera.intyg.webcert.application.citizen.dto.CertificatePdfResponseDTO;
import se.inera.intyg.webcert.application.citizen.dto.GetCertificateIntegrationRequestDTO;
import se.inera.intyg.webcert.application.citizen.dto.GetCertificateResponse;
import se.inera.intyg.webcert.application.citizen.service.GetBinaryCertificate;
import se.inera.intyg.webcert.application.citizen.service.GetCertificateInteralApi;
import se.inera.intyg.webcert.application.citizen.service.GetCertificatePdfService;
import se.inera.intyg.webcert.application.common.exception.WebCertServiceException;
import se.inera.intyg.webcert.infrastructure.logging.MdcLogConstants;
import se.inera.intyg.webcert.infrastructure.logging.PerformanceLogging;

@RestController
@RequestMapping("/internalapi/certificate")
public class CertificateInternalApiController {

  private final GetCertificateInteralApi getCertificateInternalAggregator;
  private final GetCertificatePdfService getCertificateInternalPdfAggregator;
  private final GetBinaryCertificate getBinaryCertificate;
  private final WebCertServiceExceptionResponseMapper webCertServiceExceptionResponseMapper;

  public CertificateInternalApiController(
      @Qualifier("getCertificateInternalAggregator") GetCertificateInteralApi getCertificateInternalAggregator,
      @Qualifier("getCertificateInternalPdfAggregator") GetCertificatePdfService getCertificateInternalPdfAggregator,
      @Qualifier("getBinaryCertificateInternalAggregator") GetBinaryCertificate getBinaryCertificate,
      WebCertServiceExceptionResponseMapper webCertServiceExceptionResponseMapper) {
    this.getCertificateInternalAggregator = getCertificateInternalAggregator;
    this.getCertificateInternalPdfAggregator = getCertificateInternalPdfAggregator;
    this.getBinaryCertificate = getBinaryCertificate;
    this.webCertServiceExceptionResponseMapper = webCertServiceExceptionResponseMapper;
  }

  @PostMapping("/{certificateId}")
  @PerformanceLogging(
      eventAction = "certificate-internal-get-certificate",
      eventType = MdcLogConstants.EVENT_TYPE_ACCESS)
  public GetCertificateResponse getCertificate(
      @RequestBody GetCertificateIntegrationRequestDTO request,
      @PathVariable("certificateId") String certificateId) {
    return getCertificateInternalAggregator.get(certificateId, request.getPersonId());
  }

  @PostMapping("/{certificateId}/pdf")
  @PerformanceLogging(
      eventAction = "certificate-internal-get-pdf-data",
      eventType = MdcLogConstants.EVENT_TYPE_ACCESS)
  public CertificatePdfResponseDTO getPdfData(
      @RequestBody CertificatePdfRequestDTO request,
      @PathVariable("certificateId") String certificateId) {
    return getCertificateInternalPdfAggregator.get(
        request.getCustomizationId(), certificateId, request.getPersonId());
  }

  @GetMapping("/{certificateId}/binary")
  @PerformanceLogging(
      eventAction = "certificate-internal-get-binary-certificate",
      eventType = MdcLogConstants.EVENT_TYPE_ACCESS)
  public ResponseEntity<GetBinaryCertificateResponseDTO> getBinaryCertificateData(
      @PathVariable("certificateId") String certificateId) {
    final GetBinaryCertificateResponseDTO binaryCertificateResponseDTO;
    try {
      binaryCertificateResponseDTO = getBinaryCertificate.get(certificateId);
    } catch (WebCertServiceException | ResourceAccessException e) {
      return webCertServiceExceptionResponseMapper.toResponseEntity(e);
    }
    if (binaryCertificateResponseDTO == null) {
      return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(binaryCertificateResponseDTO);
  }
}
