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
package se.inera.intyg.webcert.application.signing;

import java.util.Optional;
import se.inera.intyg.webcert.application.signing.csintegration.FinalizedCertificateSignature;
import se.inera.intyg.webcert.application.signing.model.SignMethod;
import se.inera.intyg.webcert.application.signing.model.SignaturBiljett;
import se.inera.intyg.webcert.application.user.dto.WebCertUser;
import se.inera.intyg.webcert.infrastructure.persistence.utkast.model.Utkast;

public interface CommonUnderskriftService {

  SignaturBiljett skapaSigneringsBiljettMedDigest(
      String intygsId,
      String intygsTyp,
      long version,
      Optional<String> intygJson,
      SignMethod signMethod,
      String ticketId,
      String userIpAddress,
      String certificateXml);

  SignaturBiljett finalizeSignature(
      SignaturBiljett biljett, byte[] signatur, String certifikat, Utkast utkast, WebCertUser user);

  FinalizedCertificateSignature finalizeSignatureForCS(
      SignaturBiljett ticket, byte[] signatur, String certifikat);
}
