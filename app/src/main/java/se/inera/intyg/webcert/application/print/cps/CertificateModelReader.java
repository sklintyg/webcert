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

import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import se.inera.intyg.common.support.model.common.internal.Utlatande;
import se.inera.intyg.common.support.modules.registry.IntygModuleRegistry;
import se.inera.intyg.common.support.modules.registry.ModuleNotFoundException;
import se.inera.intyg.common.support.modules.support.api.exception.ModuleException;
import se.inera.intyg.webcert.application.print.api.PrintException;
import se.inera.intyg.webcert.application.print.api.PrintRequest;

/**
 * Reads the internal model of a {@link PrintRequest} through the certificate type's module API.
 * Shared by every CPS print.
 */
@Component
@RequiredArgsConstructor
public class CertificateModelReader {

  private final IntygModuleRegistry moduleRegistry;

  /**
   * Parses the request's JSON model with the module API of its type and version.
   *
   * @throws PrintException if the model cannot be parsed, or is not of the given type
   */
  public <T extends Utlatande> T read(PrintRequest request, Class<T> type) {
    final Utlatande utlatande;
    try {
      utlatande =
          moduleRegistry
              .getModuleApi(request.certificateType(), request.version())
              .getUtlatandeFromJson(request.jsonModel());
    } catch (ModuleException | ModuleNotFoundException | IOException e) {
      throw new PrintException(errorMessage(request), e);
    }

    if (!type.isInstance(utlatande)) {
      throw new PrintException(
          errorMessage(request),
          new IllegalStateException(
              "Expected a " + type.getSimpleName() + " but was " + utlatande.getClass().getName()));
    }

    return type.cast(utlatande);
  }

  private static String errorMessage(PrintRequest request) {
    return "Could not print certificate of type '%s' version '%s'"
        .formatted(request.certificateType(), request.version());
  }
}
