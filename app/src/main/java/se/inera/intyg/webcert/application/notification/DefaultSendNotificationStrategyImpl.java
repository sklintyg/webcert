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
package se.inera.intyg.webcert.application.notification;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import se.inera.intyg.common.support.model.common.internal.Utlatande;
import se.inera.intyg.common.support.modules.support.api.notification.SchemaVersion;
import se.inera.intyg.webcert.application.integratedunit.IntegreradeEnheterRegistry;
import se.inera.intyg.webcert.infrastructure.persistence.utkast.model.Utkast;

@Component
@RequiredArgsConstructor
public class DefaultSendNotificationStrategyImpl implements SendNotificationStrategy {

  private static final Logger LOG = LoggerFactory.getLogger(SendNotificationStrategy.class);

  private final IntegreradeEnheterRegistry integreradeEnheterRegistry;

  @Override
  public Optional<SchemaVersion> decideNotificationForIntyg(Utkast utkast) {

    Optional<SchemaVersion> schemaVersion =
        integreradeEnheterRegistry.getSchemaVersion(utkast.getEnhetsId(), utkast.getIntygsTyp());
    if (!schemaVersion.isPresent()) {
      LOG.debug(
          "Utkast '{}' (type = '{}', unit = '{}') will not spawn notifications",
          utkast.getIntygsId(),
          utkast.getIntygsTyp(),
          utkast.getEnhetsId());
    }
    return schemaVersion;
  }

  @Override
  public Optional<SchemaVersion> decideNotificationForIntyg(Utlatande certificate) {
    final var unitId = certificate.getGrundData().getSkapadAv().getVardenhet().getEnhetsid();
    final var certificateId = certificate.getId();
    final var certificateType = certificate.getTyp();
    final Optional<SchemaVersion> schemaVersion =
        integreradeEnheterRegistry.getSchemaVersion(unitId, certificateType);
    if (!schemaVersion.isPresent()) {
      LOG.debug(
          "Certificate '{}' (type = '{}', unit = '{}') will not spawn notifications",
          certificateId,
          certificateType,
          unitId);
    }
    return schemaVersion;
  }
}
