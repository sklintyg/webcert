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
package se.inera.intyg.webcert.application.certificate.csintegration;

import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import se.inera.intyg.webcert.application.certificate.draft.UtkastService;

@Slf4j
@Service
@RequiredArgsConstructor
public class DisposeObsoleteDraftsService {

  private final UtkastService utkastService;
  private final DisposeObsoleteDraftsFromCertificateService
      disposeObsoleteDraftsFromCertificateService;

  public void dispose(LocalDateTime disposeObsoleteDraftsDate, Integer pageSize) {
    log.info("Starting job to dispose obsolete drafts");

    final var obsoleteDraftsWC = utkastService.dispose(disposeObsoleteDraftsDate, pageSize);
    final var obsoleteDraftsCS =
        disposeObsoleteDraftsFromCertificateService.dispose(disposeObsoleteDraftsDate);

    log.info(
        "Successfully disposed {} obsolete drafts - {} in Webcert - {} in CertificateService",
        obsoleteDraftsWC + obsoleteDraftsCS,
        obsoleteDraftsWC,
        obsoleteDraftsCS);
  }
}
