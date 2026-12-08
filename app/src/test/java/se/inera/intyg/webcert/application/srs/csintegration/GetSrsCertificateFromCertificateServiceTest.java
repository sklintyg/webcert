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
package se.inera.intyg.webcert.application.srs.csintegration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import se.inera.intyg.webcert.infrastructure.csintegration.CSIntegrationService;
import se.inera.intyg.webcert.infrastructure.csintegration.dto.GetSickLeaveCertificateInternalResponseDTO;
import se.inera.intyg.webcert.infrastructure.csintegration.dto.SickLeaveCertificateDTO;

@ExtendWith(MockitoExtension.class)
class GetSrsCertificateFromCertificateServiceTest {

  @Mock private CSIntegrationService csIntegrationService;

  private GetSrsCertificateFromCertificateService getSrsCertificateFromCertificateService;

  @BeforeEach
  void setUp() {
    getSrsCertificateFromCertificateService =
        new GetSrsCertificateFromCertificateService(csIntegrationService);
  }

  @Test
  void shouldReturnNullWhenCsIntegrationServiceReturnsEmptyOptional() {
    when(csIntegrationService.getSickLeaveCertificate("cert-1")).thenReturn(Optional.empty());

    final var result = getSrsCertificateFromCertificateService.getSrsCertificate("cert-1");

    assertNull(result);
    verify(csIntegrationService).getSickLeaveCertificate("cert-1");
  }

  @Test
  void shouldReturnNullWhenCertificateIsNotAvailable() {
    final var response =
        GetSickLeaveCertificateInternalResponseDTO.builder()
            .available(false)
            .sickLeaveCertificate(
                SickLeaveCertificateDTO.builder().id("cert-1").diagnoseCode("F438A").build())
            .build();

    when(csIntegrationService.getSickLeaveCertificate("cert-1")).thenReturn(Optional.of(response));

    final var result = getSrsCertificateFromCertificateService.getSrsCertificate("cert-1");

    assertNull(result);
  }

  @Test
  void shouldReturnSrsCertificateWhenCertificateIsAvailable() {
    final var signingDateTime = LocalDateTime.of(2025, 10, 30, 10, 30);
    final var sickLeaveCert =
        SickLeaveCertificateDTO.builder()
            .id("cert-1")
            .diagnoseCode("F438A")
            .signingDateTime(signingDateTime)
            .extendsCertificateId("parent-cert-1")
            .build();

    final var response =
        GetSickLeaveCertificateInternalResponseDTO.builder()
            .available(true)
            .sickLeaveCertificate(sickLeaveCert)
            .build();

    when(csIntegrationService.getSickLeaveCertificate("cert-1")).thenReturn(Optional.of(response));

    final var result = getSrsCertificateFromCertificateService.getSrsCertificate("cert-1");

    assertNotNull(result);
    assertEquals(result.getCertificateId(), "cert-1");
    assertEquals(result.getMainDiagnosisCode(), "F438A");
    assertEquals(signingDateTime.toLocalDate(), result.getSignedDate());
    assertEquals(result.getExtendsCertificateId(), "parent-cert-1");
  }

  @Test
  void shouldReturnSrsCertificateWithNullSigningDateTimeWhenNotProvided() {
    final var sickLeaveCert =
        SickLeaveCertificateDTO.builder()
            .id("cert-1")
            .diagnoseCode("F438A")
            .signingDateTime(null)
            .extendsCertificateId("parent-cert-1")
            .build();

    final var response =
        GetSickLeaveCertificateInternalResponseDTO.builder()
            .available(true)
            .sickLeaveCertificate(sickLeaveCert)
            .build();

    when(csIntegrationService.getSickLeaveCertificate("cert-1")).thenReturn(Optional.of(response));

    final var result = getSrsCertificateFromCertificateService.getSrsCertificate("cert-1");

    assertNotNull(result);
    assertEquals(result.getCertificateId(), "cert-1");
    assertEquals(result.getMainDiagnosisCode(), "F438A");
    assertNull(result.getSignedDate());
    assertEquals(result.getExtendsCertificateId(), "parent-cert-1");
  }

  @Test
  void shouldReturnSrsCertificateWithNullExtendsCertificateIdWhenNotProvided() {
    final var signingDateTime = LocalDateTime.of(2025, 10, 30, 10, 30);
    SickLeaveCertificateDTO sickLeaveCert =
        SickLeaveCertificateDTO.builder()
            .id("cert-1")
            .diagnoseCode("F438A")
            .signingDateTime(signingDateTime)
            .extendsCertificateId(null)
            .build();

    final var response =
        GetSickLeaveCertificateInternalResponseDTO.builder()
            .available(true)
            .sickLeaveCertificate(sickLeaveCert)
            .build();

    when(csIntegrationService.getSickLeaveCertificate("cert-1")).thenReturn(Optional.of(response));

    final var result = getSrsCertificateFromCertificateService.getSrsCertificate("cert-1");

    assertNotNull(result);
    assertEquals(result.getCertificateId(), "cert-1");
    assertEquals(result.getMainDiagnosisCode(), "F438A");
    assertEquals(signingDateTime.toLocalDate(), result.getSignedDate());
    assertNull(result.getExtendsCertificateId());
  }

  @Test
  void shouldReturnSrsCertificateWithAllNullableFieldsNull() {
    final var sickLeaveCert =
        SickLeaveCertificateDTO.builder()
            .id("cert-1")
            .diagnoseCode("F438A")
            .signingDateTime(null)
            .extendsCertificateId(null)
            .build();

    final var response =
        GetSickLeaveCertificateInternalResponseDTO.builder()
            .available(true)
            .sickLeaveCertificate(sickLeaveCert)
            .build();

    when(csIntegrationService.getSickLeaveCertificate("cert-1")).thenReturn(Optional.of(response));

    final var result = getSrsCertificateFromCertificateService.getSrsCertificate("cert-1");

    assertNotNull(result);
    assertEquals(result.getCertificateId(), "cert-1");
    assertEquals(result.getMainDiagnosisCode(), "F438A");
    assertNull(result.getSignedDate());
    assertNull(result.getExtendsCertificateId());
  }
}
