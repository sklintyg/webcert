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
package se.inera.intyg.webcert.application.print.cps;

import java.time.LocalDateTime;
import se.inera.intyg.webcert.application.print.api.CertificatePrint;

/**
 * A {@link CertificatePrint} that prints one certificate type and version through the certificate
 * print service. {@code PrintProvider} chooses it only while {@link #active(LocalDateTime)} is
 * true, so each type and version is switched on by itself.
 */
public interface CpsCertificatePrint extends CertificatePrint {

  /** The certificate type this print handles, e.g. {@code luae_fs}. */
  String certificateType();

  /**
   * The exact version this print is registered for, e.g. {@code 1.2}. A print that serves several
   * versions is registered once per version, one bean each, so {@code PrintProvider} finds every
   * version under its own key and each is activated by itself.
   */
  String version();

  /** Whether {@code PrintProvider} may choose this print at {@code now}. */
  boolean active(LocalDateTime now);
}
