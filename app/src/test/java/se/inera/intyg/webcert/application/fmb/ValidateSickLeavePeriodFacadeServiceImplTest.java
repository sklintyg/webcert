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
package se.inera.intyg.webcert.application.fmb;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValueDateRange;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValueDateRangeList;
import se.inera.intyg.webcert.application.common.exception.WebCertServiceErrorCodeEnum;
import se.inera.intyg.webcert.application.common.exception.WebCertServiceException;
import se.inera.intyg.webcert.application.fmb.dto.MaximalSjukskrivningstidRequest;
import se.inera.intyg.webcert.application.fmb.dto.MaximalSjukskrivningstidResponse;
import se.inera.intyg.webcert.application.fmb.dto.Period;
import se.inera.intyg.webcert.application.fmb.dto.ValidateSickLeavePeriodRequestDTO;

@ExtendWith(MockitoExtension.class)
class ValidateSickLeavePeriodFacadeServiceImplTest {

  @Mock private FmbDiagnosInformationService fmbDiagnosInformationService;

  @InjectMocks
  private ValidateSickLeavePeriodFacadeServiceImpl validateSickLeavePeriodFacadeService;

  private static final String PERSON_ID = "19121212-1212";
  private ValidateSickLeavePeriodRequestDTO request;

  @BeforeEach
  void setUp() {
    request = new ValidateSickLeavePeriodRequestDTO();
    List<CertificateDataValueDateRange> dateRangeList = new ArrayList();
    String[] codes = {"A201"};
    dateRangeList.add(
        CertificateDataValueDateRange.builder()
            .from(LocalDate.now())
            .to(LocalDate.now().plusDays(2))
            .id("EN_FJARDEDEL")
            .build());
    request.setPersonId(PERSON_ID);
    request.setDateRangeList(
        CertificateDataValueDateRangeList.builder().list(dateRangeList).build());
    request.setIcd10Codes(codes);
  }

  @Test
  void shallValidateSickLeavePeriod() {
    final var expectedResponse = new MaximalSjukskrivningstidResponse();
    expectedResponse.setOverskriderRekommenderadSjukskrivningstid(false);
    Mockito.doReturn(expectedResponse)
        .when(fmbDiagnosInformationService)
        .validateSjukskrivningtidForPatient(any());

    final var actualResponse =
        validateSickLeavePeriodFacadeService.validateSickLeavePeriod(request);
    verify(fmbDiagnosInformationService).validateSjukskrivningtidForPatient(any());
    assertNotNull(actualResponse);
  }

  @Test
  void shallNotReturnWarningIfRecommendationIsNotOvercome() {
    final var response = new MaximalSjukskrivningstidResponse();
    response.setOverskriderRekommenderadSjukskrivningstid(false);
    Mockito.doReturn(response)
        .when(fmbDiagnosInformationService)
        .validateSjukskrivningtidForPatient(any());

    final var warning = validateSickLeavePeriodFacadeService.validateSickLeavePeriod(request);
    assertTrue(warning.length() == 0);
  }

  @Test
  void shallReturnWarningIfRecommendationIsOvercome() {
    final var response = new MaximalSjukskrivningstidResponse();
    response.setOverskriderRekommenderadSjukskrivningstid(true);
    Mockito.doReturn(response)
        .when(fmbDiagnosInformationService)
        .validateSjukskrivningtidForPatient(any());

    final var warning = validateSickLeavePeriodFacadeService.validateSickLeavePeriod(request);
    assertTrue(warning.length() > 0);
  }

  @Test
  void shallReturnSpecialStringIfOnlyCurrentCertificateInSickleave() {
    final var response = new MaximalSjukskrivningstidResponse();
    response.setOverskriderRekommenderadSjukskrivningstid(true);
    response.setTotalSjukskrivningstid(3);
    Mockito.doReturn(response)
        .when(fmbDiagnosInformationService)
        .validateSjukskrivningtidForPatient(any());

    final var warning = validateSickLeavePeriodFacadeService.validateSickLeavePeriod(request);
    assertTrue(warning.length() > 0);
    assertTrue(warning.contains("Den föreslagna sjukskrivningsperioden"));
  }

  @Test
  void shallReturnSpecialStringIfNotOnlyCurrentCertificateInSickleave() {
    final var response = new MaximalSjukskrivningstidResponse();
    response.setOverskriderRekommenderadSjukskrivningstid(true);
    response.setTotalSjukskrivningstid(10);
    Mockito.doReturn(response)
        .when(fmbDiagnosInformationService)
        .validateSjukskrivningtidForPatient(any());

    final var warning = validateSickLeavePeriodFacadeService.validateSickLeavePeriod(request);
    assertTrue(warning.length() > 0);
    assertTrue(warning.contains("Den totala sjukskrivningsperioden är"));
  }

  @Test
  void shallReturnErrorMessageIfExceptionIsThrown() {
    Mockito.doThrow(
            new WebCertServiceException(
                WebCertServiceErrorCodeEnum.EXTERNAL_SYSTEM_PROBLEM, "Failed"))
        .when(fmbDiagnosInformationService)
        .validateSjukskrivningtidForPatient(any());

    final var warning = validateSickLeavePeriodFacadeService.validateSickLeavePeriod(request);
    assertTrue(warning.length() > 0);
    assertTrue(
        warning.contains(
            "På grund av ett tekniskt fel kan vi just nu inte räkna ut om patienten överskrider FMB:s rekommenderade sjukskrivningslängd."));
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(strings = {"OKAND"})
  void shallThrowWithoutCallingFmbIfSickLeaveDegreeIsUnknown(String id) {
    setDateRanges(dateRange(id));

    final var exception =
        assertThrows(
            IllegalArgumentException.class,
            () -> validateSickLeavePeriodFacadeService.validateSickLeavePeriod(request));

    assertTrue(exception.getMessage().contains(String.valueOf(id)));
    verify(fmbDiagnosInformationService, never()).validateSjukskrivningtidForPatient(any());
  }

  @Test
  void shallThrowWithoutCallingFmbIfOneOfSeveralSickLeaveDegreesIsUnknown() {
    setDateRanges(dateRange("HELT_NEDSATT"), dateRange("OKAND"));

    final var exception =
        assertThrows(
            IllegalArgumentException.class,
            () -> validateSickLeavePeriodFacadeService.validateSickLeavePeriod(request));

    assertTrue(exception.getMessage().contains("OKAND"));
    verify(fmbDiagnosInformationService, never()).validateSjukskrivningtidForPatient(any());
  }

  @Test
  void shallSendPartialSickLeaveDegreeToFmbAsFiftyPercent() {
    final var partial = dateRange("DELVIS_NEDSATT");
    setDateRanges(partial);
    final var response = new MaximalSjukskrivningstidResponse();
    response.setOverskriderRekommenderadSjukskrivningstid(true);
    response.setTotalSjukskrivningstid(3);
    final var captor = ArgumentCaptor.forClass(MaximalSjukskrivningstidRequest.class);
    Mockito.doReturn(response)
        .when(fmbDiagnosInformationService)
        .validateSjukskrivningtidForPatient(captor.capture());

    final var warning = validateSickLeavePeriodFacadeService.validateSickLeavePeriod(request);

    verify(fmbDiagnosInformationService).validateSjukskrivningtidForPatient(any());
    final var periods = captor.getValue().getPeriods();
    assertEquals(1, periods.size());
    assertEquals(partial.getFrom(), periods.get(0).getFrom());
    assertEquals(partial.getTo(), periods.get(0).getTom());
    assertEquals(50, periods.get(0).getNedsattning());
    assertTrue(warning.contains("Den föreslagna sjukskrivningsperioden"));
  }

  @Test
  void shallSendPartialSickLeaveDegreeAsFiftyPercentBesideKnownDegree() {
    setDateRanges(dateRange("HELT_NEDSATT"), dateRange(" DELVIS_NEDSATT "));
    final var response = new MaximalSjukskrivningstidResponse();
    response.setOverskriderRekommenderadSjukskrivningstid(false);
    final var captor = ArgumentCaptor.forClass(MaximalSjukskrivningstidRequest.class);
    Mockito.doReturn(response)
        .when(fmbDiagnosInformationService)
        .validateSjukskrivningtidForPatient(captor.capture());

    validateSickLeavePeriodFacadeService.validateSickLeavePeriod(request);

    verify(fmbDiagnosInformationService).validateSjukskrivningtidForPatient(any());
    assertEquals(
        List.of(100, 50),
        captor.getValue().getPeriods().stream().map(Period::getNedsattning).toList());
  }

  @ParameterizedTest
  @CsvSource({"HELT_NEDSATT, 100", "TRE_FJARDEDEL, 75", "HALFTEN, 50", "EN_FJARDEDEL, 25"})
  void shallSendSickLeaveDegreeToFmbAsItsPercentage(String id, int expectedNedsattning) {
    setDateRanges(dateRange(id));
    final var response = new MaximalSjukskrivningstidResponse();
    response.setOverskriderRekommenderadSjukskrivningstid(false);
    final var captor = ArgumentCaptor.forClass(MaximalSjukskrivningstidRequest.class);
    Mockito.doReturn(response)
        .when(fmbDiagnosInformationService)
        .validateSjukskrivningtidForPatient(captor.capture());

    validateSickLeavePeriodFacadeService.validateSickLeavePeriod(request);

    assertEquals(
        List.of(expectedNedsattning),
        captor.getValue().getPeriods().stream().map(Period::getNedsattning).toList());
  }

  private static CertificateDataValueDateRange dateRange(String id) {
    return CertificateDataValueDateRange.builder()
        .from(LocalDate.now())
        .to(LocalDate.now().plusDays(2))
        .id(id)
        .build();
  }

  private void setDateRanges(CertificateDataValueDateRange... dateRanges) {
    request.setDateRangeList(
        CertificateDataValueDateRangeList.builder().list(List.of(dateRanges)).build());
  }
}
