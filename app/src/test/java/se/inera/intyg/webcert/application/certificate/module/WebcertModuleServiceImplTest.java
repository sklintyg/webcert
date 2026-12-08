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
package se.inera.intyg.webcert.application.certificate.module;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import se.inera.intyg.common.support.common.enumerations.Diagnoskodverk;
import se.inera.intyg.webcert.application.diagnosis.DiagnosService;
import se.inera.intyg.webcert.application.diagnosis.dto.DiagnosResponse;
import se.inera.intyg.webcert.application.diagnosis.model.Diagnos;

@ExtendWith(MockitoExtension.class)
class WebcertModuleServiceImplTest {

  @Mock private DiagnosService diagnosService;

  @InjectMocks private WebcertModuleServiceImpl service;

  @Test
  void testValidateDiagnosisCode() {
    final String codeFragment = "code";
    final String codeSystem = "codesystem";
    when(diagnosService.getDiagnosisByCode(codeFragment, codeSystem))
        .thenReturn(DiagnosResponse.ok(new ArrayList<>(), true));
    boolean res = service.validateDiagnosisCode(codeFragment, codeSystem);

    assertTrue(res);
  }

  @Test
  void testValidateDiagnosisCodeFalse() {
    final String codeFragment = "code";
    final String codeSystem = "codesystem";
    when(diagnosService.getDiagnosisByCode(codeFragment, codeSystem))
        .thenReturn(DiagnosResponse.notFound());
    boolean res = service.validateDiagnosisCode(codeFragment, codeSystem);

    assertFalse(res);
  }

  @Test
  void testValidateDiagnosisCodeDiagnoskodverk() {
    final String codeFragment = "code";
    final Diagnoskodverk codeSystem = Diagnoskodverk.ICD_10_SE;
    when(diagnosService.getDiagnosisByCode(codeFragment, codeSystem))
        .thenReturn(DiagnosResponse.ok(new ArrayList<>(), true));
    boolean res = service.validateDiagnosisCode(codeFragment, codeSystem);

    assertTrue(res);
  }

  @Test
  void testValidateDiagnosisCodeDiagnoskodverkFalse() {
    final String codeFragment = "code";
    final Diagnoskodverk codeSystem = Diagnoskodverk.ICD_10_SE;
    when(diagnosService.getDiagnosisByCode(codeFragment, codeSystem))
        .thenReturn(DiagnosResponse.notFound());
    boolean res = service.validateDiagnosisCode(codeFragment, codeSystem);

    assertFalse(res);
  }

  @Test
  void testGetDescriptionFromDiagnosKodNull() {
    final String code = "code";
    final String codeSystemStr = "codesystem";
    when(diagnosService.getDiagnosisByCode(code, codeSystemStr))
        .thenReturn(DiagnosResponse.notFound());
    String res = service.getDescriptionFromDiagnosKod(code, codeSystemStr);

    assertEquals(res, "");
  }

  @Test
  void testGetDescriptionFromDiagnosKod() {
    final String code = "code";
    final String codeSystemStr = "codesystem";
    final String description = "description";
    Diagnos diagnos = new Diagnos();
    diagnos.setBeskrivning(description);

    when(diagnosService.getDiagnosisByCode(code, codeSystemStr))
        .thenReturn(DiagnosResponse.ok(Arrays.asList(diagnos), false));
    String res = service.getDescriptionFromDiagnosKod(code, codeSystemStr);

    assertEquals(description, res);
  }

  @Test
  void testGetDescriptionFromDiagnosKodMoreThanOneResult() {
    final String code = "code";
    final String codeSystemStr = "codesystem";

    when(diagnosService.getDiagnosisByCode(code, codeSystemStr))
        .thenReturn(DiagnosResponse.ok(Arrays.asList(new Diagnos(), new Diagnos()), false));
    String res = service.getDescriptionFromDiagnosKod(code, codeSystemStr);

    assertEquals(res, "");
  }
}
