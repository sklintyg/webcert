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
package se.inera.intyg.webcert.application.certificate.modal.typeinfo;

import java.util.Optional;
import se.inera.intyg.webcert.application.certificate.facade.CertificateTypeInfoModal;
import se.inera.intyg.webcert.application.certificate.facade.PreviousCertificateInfo;

public class DoiTypeInfoModalProvider implements CertificateTypeInfoModalProvider {

  @Override
  public Optional<CertificateTypeInfoModal> create(
      PreviousCertificateInfo previousCertificateInfo) {
    if (previousCertificateInfo.isSameCareProvider() && previousCertificateInfo.isSameUnit()) {
      return Optional.empty();
    }

    return Optional.of(
        CertificateTypeInfoModal.builder()
            .title(
                getTitle(
                    previousCertificateInfo.isDraft(),
                    previousCertificateInfo.isSameCareProvider()))
            .description(buildDescription(previousCertificateInfo))
            .link("Visa vårdenhetens namn och HSA-id")
            .build());
  }

  private String getTitle(boolean isDraft, boolean sameVardgivare) {
    if (sameVardgivare) {
      return isDraft
          ? "Utkast på dödsorsaksintyg på annan vårdenhet"
          : "Signerat dödsorsaksintyg på annan vårdenhet";
    } else {
      return isDraft
          ? "Utkast på dödsorsaksintyg hos annan vårdgivare"
          : "Signerat dödsorsaksintyg hos annan vårdgivare";
    }
  }

  private String buildDescription(PreviousCertificateInfo previousCertificateInfo) {
    return "<p><strong>Vårdgivare</strong><br/>"
        + previousCertificateInfo.getCareProviderName()
        + "</p>"
        + "<p><strong>Vårdenhet</strong><br/>"
        + previousCertificateInfo.getCareUnitName()
        + "</p>"
        + "<p><strong>Vårdenhetens HSA-id</strong><br/>"
        + previousCertificateInfo.getCareUnitHsaId()
        + "</p>";
  }
}
