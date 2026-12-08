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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import se.inera.intyg.common.luae_fs.v1.model.internal.LuaefsUtlatandeV1;
import se.inera.intyg.common.support.model.UtkastStatus;
import se.inera.intyg.common.support.model.common.internal.Utlatande;
import se.inera.intyg.common.support.modules.registry.IntygModuleRegistry;
import se.inera.intyg.common.support.modules.support.ApplicationOrigin;
import se.inera.intyg.common.support.modules.support.api.ModuleApi;
import se.inera.intyg.common.support.modules.support.api.exception.ModuleException;
import se.inera.intyg.webcert.application.print.api.PrintException;
import se.inera.intyg.webcert.application.print.api.PrintRequest;

@ExtendWith(MockitoExtension.class)
class CertificateModelReaderTest {

  private static final String TYPE = "luae_fs";
  private static final String VERSION = "1.1";
  private static final String JSON_MODEL = "{\"id\":\"certificate-id\"}";

  @Mock private IntygModuleRegistry moduleRegistry;
  @Mock private ModuleApi moduleApi;
  @Mock private LuaefsUtlatandeV1 certificate;
  @Mock private Utlatande otherCertificate;

  private CertificateModelReader reader;

  @BeforeEach
  void setUp() {
    reader = new CertificateModelReader(moduleRegistry);
  }

  @Test
  void shouldReturnTheModelTheModuleApiParsesAsTheRequestedType() throws Exception {
    when(moduleRegistry.getModuleApi(TYPE, VERSION)).thenReturn(moduleApi);
    when(moduleApi.getUtlatandeFromJson(JSON_MODEL)).thenReturn(certificate);

    final LuaefsUtlatandeV1 read = reader.read(request(), LuaefsUtlatandeV1.class);

    assertSame(certificate, read);
  }

  @Test
  void shouldWrapAModuleExceptionInAPrintExceptionNamingTypeAndVersion() throws Exception {
    final ModuleException cause = new ModuleException("broken model");
    when(moduleRegistry.getModuleApi(TYPE, VERSION)).thenReturn(moduleApi);
    when(moduleApi.getUtlatandeFromJson(JSON_MODEL)).thenThrow(cause);

    final PrintRequest request = request();

    final PrintException thrown =
        assertThrows(PrintException.class, () -> reader.read(request, LuaefsUtlatandeV1.class));

    assertEquals(
        "Could not print certificate of type 'luae_fs' version '1.1'", thrown.getMessage());
    assertSame(cause, thrown.getCause());
  }

  @Test
  void shouldThrowAPrintExceptionNamingBothClassesForAModelOfAnotherType() throws Exception {
    when(moduleRegistry.getModuleApi(TYPE, VERSION)).thenReturn(moduleApi);
    when(moduleApi.getUtlatandeFromJson(JSON_MODEL)).thenReturn(otherCertificate);

    final PrintRequest request = request();

    final PrintException thrown =
        assertThrows(PrintException.class, () -> reader.read(request, LuaefsUtlatandeV1.class));

    final IllegalStateException cause =
        assertInstanceOf(IllegalStateException.class, thrown.getCause());
    assertEquals(
        "Expected a LuaefsUtlatandeV1 but was " + otherCertificate.getClass().getName(),
        cause.getMessage());
  }

  private static PrintRequest request() {
    return new PrintRequest(
        TYPE,
        VERSION,
        JSON_MODEL,
        List.of(),
        ApplicationOrigin.WEBCERT,
        UtkastStatus.SIGNED,
        false,
        List.of());
  }
}
