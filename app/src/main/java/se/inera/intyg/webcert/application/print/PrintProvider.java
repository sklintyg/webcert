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
package se.inera.intyg.webcert.application.print;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import se.inera.intyg.webcert.application.print.api.CertificatePrint;
import se.inera.intyg.webcert.application.print.cps.CpsCertificatePrint;
import se.inera.intyg.webcert.application.print.legacy.CommonPrintService;

/**
 * Chooses how a certificate is printed, by its type and version. When a {@link CpsCertificatePrint}
 * is registered for the type and exact version and is {@link
 * CpsCertificatePrint#active(LocalDateTime) active} now, that print is chosen; in every other case
 * {@link CommonPrintService}.
 */
@Component
class PrintProvider {

  private final CommonPrintService commonPrintService;
  private final Map<CertificateTypeVersionKey, CpsCertificatePrint> cpsPrints = new HashMap<>();

  PrintProvider(
      CommonPrintService commonPrintService,
      ObjectProvider<CpsCertificatePrint> cpsCertificatePrints) {
    this.commonPrintService = commonPrintService;
    cpsCertificatePrints
        .orderedStream()
        .forEach(
            cpsPrint -> {
              final var key =
                  new CertificateTypeVersionKey(cpsPrint.certificateType(), cpsPrint.version());
              if (cpsPrints.putIfAbsent(key, cpsPrint) != null) {
                throw new IllegalStateException(
                    "More than one CpsCertificatePrint for type '%s' and version '%s'"
                        .formatted(key.certificateType(), key.version()));
              }
            });
  }

  CertificatePrint get(String certificateType, String version) {
    final CpsCertificatePrint cpsPrint =
        cpsPrints.get(new CertificateTypeVersionKey(certificateType, version));
    return cpsPrint != null && cpsPrint.active(LocalDateTime.now(ZoneId.systemDefault()))
        ? cpsPrint
        : commonPrintService;
  }

  private record CertificateTypeVersionKey(String certificateType, String version) {}
}
