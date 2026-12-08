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
package se.inera.intyg.webcert.application.certificate.sender.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.xml.ws.WebServiceException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import se.inera.intyg.common.support.integration.converter.util.ResultTypeUtil;
import se.inera.intyg.webcert.application.common.exception.TemporaryException;
import se.inera.intyg.webcert.infrastructure.logging.MdcHelper;
import se.riv.clinicalprocess.healthcond.certificate.sendMessageToRecipient.v2.SendMessageToRecipientResponderInterface;
import se.riv.clinicalprocess.healthcond.certificate.sendMessageToRecipient.v2.SendMessageToRecipientResponseType;
import se.riv.clinicalprocess.healthcond.certificate.sendMessageToRecipient.v2.SendMessageToRecipientType;
import se.riv.clinicalprocess.healthcond.certificate.v3.ErrorIdType;
import se.riv.clinicalprocess.healthcond.certificate.v3.ResultType;

@ExtendWith(MockitoExtension.class)
class SendMessageToRecipientProcessorTest {

  private static final String INTYG_ID = "intyg-id";
  private static final String LOGICAL_ADDRESS = "logicalAddress";
  private static final String MESSAGE_ID = "b7360a70-80a3-4d24-b10e-621c3c0c826a";
  private static final String XML_BODY =
      "<SendMessageToRecipient xmlns=\"urn:riv:clinicalprocess:healthcond:certificate:SendMessageToRecipientResponder:2\"><meddelande-id>"
          + MESSAGE_ID
          + "</meddelande-id></SendMessageToRecipient>";

  @Spy private MdcHelper mdcHelper;
  @Mock private SendMessageToRecipientResponderInterface sendMessageToRecipientResponder;

  @InjectMocks private SendMessageToRecipientProcessor sendMessageProcessor;

  @Test
  void processTest() throws Exception {
    when(sendMessageToRecipientResponder.sendMessageToRecipient(
            anyString(), any(SendMessageToRecipientType.class)))
        .thenReturn(buildResponse(ResultTypeUtil.okResult()));
    sendMessageProcessor.process(XML_BODY, INTYG_ID, LOGICAL_ADDRESS);

    ArgumentCaptor<SendMessageToRecipientType> requestCaptor =
        ArgumentCaptor.forClass(SendMessageToRecipientType.class);
    verify(sendMessageToRecipientResponder)
        .sendMessageToRecipient(eq(LOGICAL_ADDRESS), requestCaptor.capture());

    assertNotNull(requestCaptor.getValue());
    assertEquals(MESSAGE_ID, requestCaptor.getValue().getMeddelandeId());
  }

  @Test
  void processInfoResponseTest() throws Exception {
    when(sendMessageToRecipientResponder.sendMessageToRecipient(
            anyString(), any(SendMessageToRecipientType.class)))
        .thenReturn(buildResponse(ResultTypeUtil.infoResult("info")));
    sendMessageProcessor.process(XML_BODY, INTYG_ID, LOGICAL_ADDRESS);

    ArgumentCaptor<SendMessageToRecipientType> requestCaptor =
        ArgumentCaptor.forClass(SendMessageToRecipientType.class);
    verify(sendMessageToRecipientResponder)
        .sendMessageToRecipient(eq(LOGICAL_ADDRESS), requestCaptor.capture());

    assertNotNull(requestCaptor.getValue());
    assertEquals(MESSAGE_ID, requestCaptor.getValue().getMeddelandeId());
  }

  @Test
  void processJaxbExceptionTest() {
    assertThrows(
        TemporaryException.class,
        () -> {
          sendMessageProcessor.process("invalid-xml", INTYG_ID, LOGICAL_ADDRESS);
        });
  }

  @Test
  void processWebServiceExceptionTest() {
    assertThrows(
        TemporaryException.class,
        () -> {
          when(sendMessageToRecipientResponder.sendMessageToRecipient(
                  anyString(), any(SendMessageToRecipientType.class)))
              .thenThrow(new WebServiceException());
          sendMessageProcessor.process(XML_BODY, INTYG_ID, LOGICAL_ADDRESS);
        });
  }

  @Test
  void processErrorIdRevokedTest() {
    assertThrows(
        TemporaryException.class,
        () -> {
          when(sendMessageToRecipientResponder.sendMessageToRecipient(
                  anyString(), any(SendMessageToRecipientType.class)))
              .thenReturn(buildResponse(ResultTypeUtil.errorResult(ErrorIdType.REVOKED, "")));
          sendMessageProcessor.process(XML_BODY, INTYG_ID, LOGICAL_ADDRESS);
        });
  }

  @Test
  void processErrorIdValidationErrorTest() {
    assertThrows(
        TemporaryException.class,
        () -> {
          when(sendMessageToRecipientResponder.sendMessageToRecipient(
                  anyString(), any(SendMessageToRecipientType.class)))
              .thenReturn(
                  buildResponse(ResultTypeUtil.errorResult(ErrorIdType.VALIDATION_ERROR, "")));
          sendMessageProcessor.process(XML_BODY, INTYG_ID, LOGICAL_ADDRESS);
        });
  }

  @Test
  void processErrorIdApplicationErrorTest() {
    assertThrows(
        TemporaryException.class,
        () -> {
          when(sendMessageToRecipientResponder.sendMessageToRecipient(
                  anyString(), any(SendMessageToRecipientType.class)))
              .thenReturn(
                  buildResponse(ResultTypeUtil.errorResult(ErrorIdType.APPLICATION_ERROR, "")));
          sendMessageProcessor.process(XML_BODY, INTYG_ID, LOGICAL_ADDRESS);
        });
  }

  @Test
  void processErrorIdTechnicalErrorTest() {
    assertThrows(
        TemporaryException.class,
        () -> {
          when(sendMessageToRecipientResponder.sendMessageToRecipient(
                  anyString(), any(SendMessageToRecipientType.class)))
              .thenReturn(
                  buildResponse(ResultTypeUtil.errorResult(ErrorIdType.TECHNICAL_ERROR, "")));
          sendMessageProcessor.process(XML_BODY, INTYG_ID, LOGICAL_ADDRESS);
        });
  }

  private SendMessageToRecipientResponseType buildResponse(ResultType result) {
    SendMessageToRecipientResponseType response = new SendMessageToRecipientResponseType();
    response.setResult(result);
    return response;
  }
}
