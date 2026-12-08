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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.Base64;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import se.inera.intyg.common.support.model.CertificateState;
import se.inera.intyg.common.support.model.Status;
import se.inera.intyg.common.support.model.UtkastStatus;
import se.inera.intyg.common.support.modules.support.ApplicationOrigin;
import se.inera.intyg.webcert.application.print.api.PrintException;
import se.inera.intyg.webcert.application.print.api.PrintRequest;

class PrintSupportTest {

  private static final String TEMPLATE_PATH = "/print/templates/fk7802/v1_1/fk7802_v1.1.pdf";

  @Test
  void shouldWatermarkALockedDraftLastUtkast() {
    assertEquals(
        PrintConstants.WATERMARK_LOCKED,
        PrintSupport.watermark(request(UtkastStatus.DRAFT_LOCKED, List.of())).text());
  }

  @Test
  void shouldWatermarkALockedRevokedDraftLastUtkast() {
    assertEquals(
        PrintConstants.WATERMARK_LOCKED,
        PrintSupport.watermark(request(UtkastStatus.DRAFT_LOCKED, cancelled())).text());
  }

  @ParameterizedTest
  @EnumSource(
      value = UtkastStatus.class,
      names = {"DRAFT_INCOMPLETE", "DRAFT_COMPLETE"})
  void shouldWatermarkADraftUtkast(UtkastStatus draft) {
    assertEquals(
        PrintConstants.WATERMARK_DRAFT, PrintSupport.watermark(request(draft, List.of())).text());
  }

  @Test
  void shouldWatermarkARevokedSignedCertificateMakulerat() {
    assertEquals(
        PrintConstants.WATERMARK_REVOKED,
        PrintSupport.watermark(request(UtkastStatus.SIGNED, cancelled())).text());
  }

  @Test
  void shouldSendNoWatermarkForASignedCertificate() {
    assertNull(PrintSupport.watermark(request(UtkastStatus.SIGNED, List.of())));
  }

  @Test
  void shouldSendNoWatermarkWhenStatusesAreNull() {
    assertNull(PrintSupport.watermark(request(UtkastStatus.SIGNED, null)));
  }

  @ParameterizedTest
  @EnumSource(
      value = UtkastStatus.class,
      names = {"DRAFT_INCOMPLETE", "DRAFT_COMPLETE", "DRAFT_LOCKED"})
  void shouldNotTreatADraftOrLockedDraftAsSigned(UtkastStatus draft) {
    assertFalse(PrintSupport.isSigned(request(draft, List.of())));
  }

  @Test
  void shouldTreatASignedCertificateAsSigned() {
    assertTrue(PrintSupport.isSigned(request(UtkastStatus.SIGNED, List.of())));
  }

  @Test
  void shouldFindASentStatusToTheRecipient() {
    assertTrue(
        PrintSupport.isSentTo(request(UtkastStatus.SIGNED, sentTo("recipient")), "recipient"));
  }

  @Test
  void shouldNotFindASentStatusToAnotherRecipient() {
    assertFalse(PrintSupport.isSentTo(request(UtkastStatus.SIGNED, sentTo("recipient")), "other"));
  }

  @Test
  void shouldNotTreatAnotherStateToTheRecipientAsSent() {
    assertFalse(
        PrintSupport.isSentTo(
            request(UtkastStatus.SIGNED, List.of(status(CertificateState.CANCELLED, "recipient"))),
            "recipient"));
  }

  @Test
  void shouldNotFindASentStatusWhenStatusesAreNull() {
    assertFalse(PrintSupport.isSentTo(request(UtkastStatus.SIGNED, null), "recipient"));
  }

  @Test
  void shouldWriteTheIdAndWebcertInTheMarginForASignedCertificate() {
    assertEquals(
        "Intygs-ID: certificate-id. " + PrintConstants.PRINTED_FROM_WEBCERT,
        PrintSupport.rightMarginText(
            request(UtkastStatus.SIGNED, List.of(), ApplicationOrigin.WEBCERT), "certificate-id"));
  }

  @Test
  void shouldWrite1177IntygInTheMarginForMinaIntyg() {
    assertEquals(
        "Intygs-ID: certificate-id. " + PrintConstants.PRINTED_FROM_MINA_INTYG,
        PrintSupport.rightMarginText(
            request(UtkastStatus.SIGNED, List.of(), ApplicationOrigin.MINA_INTYG),
            "certificate-id"));
  }

  @Test
  void shouldWriteNoMarginTextForAnUnsignedCertificate() {
    assertNull(
        PrintSupport.rightMarginText(
            request(UtkastStatus.DRAFT_COMPLETE, List.of(), null), "certificate-id"));
  }

  @Test
  void shouldThrowAPrintExceptionForAnUnknownOriginOnASignedCertificate() {
    final var request = request(UtkastStatus.SIGNED, List.of(), null);
    assertThrows(
        PrintException.class, () -> PrintSupport.rightMarginText(request, "certificate-id"));
  }

  @Test
  void shouldLoadATemplateBase64Encoded() throws IOException {
    final byte[] template;
    try (InputStream input = getClass().getResourceAsStream(TEMPLATE_PATH)) {
      template = input.readAllBytes();
    }
    assertEquals(
        Base64.getEncoder().encodeToString(template), PrintSupport.loadTemplate(TEMPLATE_PATH));
  }

  @Test
  void shouldThrowIllegalStateForAMissingTemplate() {
    assertThrows(
        IllegalStateException.class, () -> PrintSupport.loadTemplate("/missing-template.pdf"));
  }

  @Test
  void shouldReturnSentDateForRecipient() {
    final var sentToRecipient =
        new Status(CertificateState.SENT, "recipient", LocalDateTime.of(2026, Month.MAY, 4, 8, 0));
    final var statuses =
        List.of(
            status(CertificateState.SENT, "other"),
            status(CertificateState.RECEIVED, "recipient"),
            sentToRecipient);

    assertEquals(
        sentToRecipient.getTimestamp(),
        PrintSupport.sentDate(request(UtkastStatus.SIGNED, statuses), "recipient"));
  }

  @Test
  void shouldLoadResourceBytes() throws IOException {
    final byte[] template;
    try (InputStream input = getClass().getResourceAsStream(TEMPLATE_PATH)) {
      template = input.readAllBytes();
    }
    assertArrayEquals(template, PrintSupport.loadResource(TEMPLATE_PATH));
  }

  @Test
  void shouldThrowIllegalStateForAMissingResource() {
    assertThrows(
        IllegalStateException.class, () -> PrintSupport.loadResource("/missing-resource.png"));
  }

  @Test
  void shouldNameTheFilePrefixDateAndPdf() {
    assertTrue(PrintSupport.filename("prefix").matches("prefix_\\d{2}-\\d{2}-\\d{2}_\\d{4}\\.pdf"));
  }

  private static PrintRequest request(UtkastStatus utkastStatus, List<Status> statuses) {
    return request(utkastStatus, statuses, ApplicationOrigin.WEBCERT);
  }

  private static PrintRequest request(
      UtkastStatus utkastStatus, List<Status> statuses, ApplicationOrigin origin) {
    return new PrintRequest(
        "luae_fs", "1.1", "{}", statuses, origin, utkastStatus, false, List.of());
  }

  private static List<Status> sentTo(String target) {
    return List.of(status(CertificateState.SENT, target));
  }

  private static List<Status> cancelled() {
    return List.of(status(CertificateState.CANCELLED, "recipient"));
  }

  private static Status status(CertificateState state, String target) {
    return new Status(state, target, LocalDateTime.of(2026, Month.SEPTEMBER, 2, 9, 0));
  }
}
