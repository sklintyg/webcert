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
package se.inera.intyg.webcert.application.certificate.function;

import java.util.Optional;
import org.springframework.stereotype.Component;
import se.inera.intyg.common.support.facade.model.Certificate;
import se.inera.intyg.common.support.facade.model.CertificateStatus;
import se.inera.intyg.webcert.application.common.resourcelink.dto.ResourceLinkDTO;
import se.inera.intyg.webcert.application.common.resourcelink.dto.ResourceLinkTypeDTO;
import se.inera.intyg.webcert.application.user.dto.WebCertUser;
import se.inera.intyg.webcert.infrastructure.security.model.AuthoritiesConstants;
import se.inera.intyg.webcert.infrastructure.security.model.Feature;

@Component
public class SrsFunctionImpl implements SrsFunction {

  @Override
  public Optional<ResourceLinkDTO> getSRSFullView(Certificate certificate, WebCertUser user) {
    return isDraft(certificate) && isSRSActive(certificate, user)
        ? Optional.of(getResourceLink(true))
        : Optional.empty();
  }

  @Override
  public Optional<ResourceLinkDTO> getSRSMinimizedView(Certificate certificate, WebCertUser user) {
    return isSignedCertificate(certificate) && isSRSActive(certificate, user)
        ? Optional.of(getSRSRecommendationsResourceLink(true))
        : Optional.empty();
  }

  private ResourceLinkDTO getResourceLink(boolean enabled) {
    return ResourceLinkDTO.create(
        ResourceLinkTypeDTO.SRS_FULL_VIEW, "Risk och råd", "Risk och råd", enabled);
  }

  private ResourceLinkDTO getSRSRecommendationsResourceLink(boolean enabled) {
    return ResourceLinkDTO.create(
        ResourceLinkTypeDTO.SRS_MINIMIZED_VIEW, "Risk och råd", "Risk och råd", enabled);
  }

  private boolean isSRSActive(Certificate certificate, WebCertUser user) {
    final var feature = user.getFeatures().get(AuthoritiesConstants.FEATURE_SRS);
    if (feature == null) {
      return false;
    }

    return isFeatureActive(certificate.getMetadata().getType(), feature);
  }

  private static boolean isDraft(Certificate certificate) {
    return certificate.getMetadata().getStatus() == CertificateStatus.UNSIGNED;
  }

  private static boolean isSignedCertificate(Certificate certificate) {
    return certificate.getMetadata().getStatus() == CertificateStatus.SIGNED;
  }

  private static boolean isFeatureActive(String certificateType, Feature feature) {
    return isCertificateTypeDefined(certificateType, feature) && feature.getGlobal();
  }

  private static boolean isCertificateTypeDefined(String certificateType, Feature feature) {
    return feature.getIntygstyper().isEmpty() || feature.getIntygstyper().contains(certificateType);
  }
}
