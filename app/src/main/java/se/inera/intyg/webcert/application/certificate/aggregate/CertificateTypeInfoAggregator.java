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
package se.inera.intyg.webcert.application.certificate.aggregate;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import se.inera.intyg.schemas.contract.Personnummer;
import se.inera.intyg.webcert.application.certificate.dto.CertificateTypeInfoDTO;
import se.inera.intyg.webcert.application.certificate.facade.GetCertificateTypesFacadeService;

@Service("certificateTypeInfoAggregator")
public class CertificateTypeInfoAggregator implements GetCertificateTypesFacadeService {

  private final GetCertificateTypesFacadeService getCertificateTypeInfoFromWebcert;
  private final GetCertificateTypesFacadeService getCertificateTypeInfoFromCertificateService;

  public CertificateTypeInfoAggregator(
      @Qualifier("getCertificateTypeInfoFromWebcert") GetCertificateTypesFacadeService getCertificateTypeInfoFromWebcert,
      @Qualifier("getCertificateTypeInfoFromCertificateService") GetCertificateTypesFacadeService getCertificateTypeInfoFromCertificateService) {
    this.getCertificateTypeInfoFromWebcert = getCertificateTypeInfoFromWebcert;
    this.getCertificateTypeInfoFromCertificateService =
        getCertificateTypeInfoFromCertificateService;
  }

  @Override
  public List<CertificateTypeInfoDTO> get(Personnummer patientId) {
    final var typesFromWebcert = getCertificateTypeInfoFromWebcert.get(patientId);
    final var typesFromCertificateService =
        getCertificateTypeInfoFromCertificateService.get(patientId);
    final var filteredTypesFromWebcert =
        typesFromWebcert.stream()
            .filter(
                wcType ->
                    typesFromCertificateService.stream()
                        .noneMatch(
                            csType ->
                                wcType
                                    .getCertificateServiceTypeId()
                                    .equalsIgnoreCase(csType.getId())))
            .toList();

    return Stream.concat(typesFromCertificateService.stream(), filteredTypesFromWebcert.stream())
        .sorted(Comparator.comparing(CertificateTypeInfoDTO::getLabel))
        .toList();
  }
}
