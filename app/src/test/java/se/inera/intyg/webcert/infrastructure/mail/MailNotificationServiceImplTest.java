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
package se.inera.intyg.webcert.infrastructure.mail;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.spi.LoggingEvent;
import ch.qos.logback.core.Appender;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.io.IOException;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;
import se.inera.intyg.common.fk7263.support.Fk7263EntryPoint;
import se.inera.intyg.common.luse.support.LuseEntryPoint;
import se.inera.intyg.webcert.application.privatepractitioner.PrivatePractitionerService;
import se.inera.intyg.webcert.application.user.EmployeeNameService;
import se.inera.intyg.webcert.infrastructure.integration.hsatk.model.legacy.Vardenhet;
import se.inera.intyg.webcert.infrastructure.integration.hsatk.services.legacy.HsaOrganizationsService;
import se.inera.intyg.webcert.infrastructure.monitoring.MonitoringLogService;
import se.inera.intyg.webcert.infrastructure.persistence.utkast.model.Utkast;
import se.inera.intyg.webcert.infrastructure.persistence.utkast.repository.UtkastRepository;

@ExtendWith(MockitoExtension.class)
class MailNotificationServiceImplTest {

  private static final String SIGNED_BY_HSA_ID = "SIGNED_BY_HSA_ID";
  private static final String EXPECTED_NAME = "ExpectedName";
  private static final String UNIT_ID = "unitId";
  @InjectMocks private MailNotificationServiceImpl mailNotificationService;

  @Mock private JavaMailSender mailSender;

  @Mock private HsaOrganizationsService hsaOrganizationUnitService;

  @Mock private MonitoringLogService monitoringService;

  @Mock private PrivatePractitionerService privatePractitionerService;

  @Mock private UtkastRepository utkastRepository;

  @Mock private EmployeeNameService employeeNameService;

  @Mock private Appender<ILoggingEvent> mockAppender;

  @Captor private ArgumentCaptor<MimeMessage> mimeCaptor;

  @Captor private ArgumentCaptor<LoggingEvent> logCaptor;

  @BeforeEach
  void setUp() {
    ReflectionTestUtils.setField(mailNotificationService, "adminMailAddress", "AdminMail");
    ReflectionTestUtils.setField(mailNotificationService, "fromAddress", "FromAddress");
    ReflectionTestUtils.setField(mailNotificationService, "webCertHostUrl", "WebCertHostUrl");

    final Logger logger = (Logger) LoggerFactory.getLogger(MailNotificationServiceImpl.class);
    logger.addAppender(mockAppender);
  }

  @AfterEach
  void tearDown() {
    final Logger logger = (Logger) LoggerFactory.getLogger(MailNotificationServiceImpl.class);
    logger.detachAppender(mockAppender);
  }

  @Test
  void testSendMailForIncomingQuestionHsaIsCalledIfNotPrivatePractitioner()
      throws MessagingException {
    // Given
    MailNotification mailNotification =
        mailNotification(
            "intygsId",
            "ThisIsNotPp" + MailNotificationServiceImpl.PRIVATE_PRACTITIONER_HSAID_PREFIX + "1234");

    doReturn(createVardenhetWithEmail()).when(hsaOrganizationUnitService).getVardenhet(anyString());

    MimeMessage mimeMessage = new MimeMessage(mock(MimeMessage.class));
    doReturn(mimeMessage).when(mailSender).createMimeMessage();

    // When
    try {
      mailNotificationService.sendMailForIncomingQuestion(mailNotification);
    } catch (IllegalArgumentException _) {
      // Expected
    }

    // Then
    verify(hsaOrganizationUnitService, times(1)).getVardenhet(anyString());
  }

  @Test
  void testSendMailForIncomingAnswerHsaIsCalledIfNotPrivatePractitioner()
      throws MessagingException {
    // Given
    MailNotification mailNotification =
        mailNotification(
            "intygsId",
            "ThisIsNotPp" + MailNotificationServiceImpl.PRIVATE_PRACTITIONER_HSAID_PREFIX + "1234");

    doReturn(createVardenhetWithEmail()).when(hsaOrganizationUnitService).getVardenhet(anyString());

    MimeMessage message = new MimeMessage(mock(MimeMessage.class));
    doReturn(message).when(mailSender).createMimeMessage();

    // When
    try {
      mailNotificationService.sendMailForIncomingAnswer(mailNotification);
    } catch (IllegalArgumentException _) {
      // Expected
    }

    // Then
    verify(hsaOrganizationUnitService, times(1)).getVardenhet(anyString());
  }

  @Test
  void testIntygsUrlUthopp() {
    final String intygsId = "intygsId";
    // Given
    MailNotification mailNotification = mailNotification(intygsId, null);

    when(utkastRepository.findById(intygsId)).thenReturn(Optional.empty());

    // When
    final String url = mailNotificationService.intygsUrl(mailNotification);

    // Then
    assertEquals("WebCertHostUrl/webcert/web/user/certificate/intygsId/questions", url);
    verify(utkastRepository).findById(intygsId);
  }

  @Test
  void testIntygsUrlLandsting() {
    final String intygsId = "intygsId";
    // Given
    MailNotification mailNotification = mailNotification(intygsId, null);

    Utkast utkast = new Utkast();
    when(utkastRepository.findById(intygsId)).thenReturn(Optional.of(utkast));

    // When
    final String url = mailNotificationService.intygsUrl(mailNotification);

    // Then
    assertEquals("WebCertHostUrl/webcert/web/user/basic-certificate/intygsId/questions", url);
    verify(utkastRepository).findById(intygsId);
  }

  @Test
  void testIntygsUrlPp() {
    final String intygsId = "intygsId";
    // Given
    MailNotification mailNotification =
        mailNotification(
            intygsId,
            MailNotificationServiceImpl.PRIVATE_PRACTITIONER_HSAID_PREFIX + "AndSomeOtherText");

    // When
    final String url = mailNotificationService.intygsUrl(mailNotification);

    // Then
    assertEquals(
        "WebCertHostUrl/webcert/web/user/pp-certificate/intygsId/questions?enhet="
            + MailNotificationServiceImpl.PRIVATE_PRACTITIONER_HSAID_PREFIX
            + "AndSomeOtherText",
        url);
    verifyNoInteractions(utkastRepository);
  }

  @Test
  void testIntygsUrlUthoppNotFk7263() {
    final String intygsId = "intygsId";
    // Given
    MailNotification mailNotification = mailNotification(intygsId, null, LuseEntryPoint.MODULE_ID);

    when(utkastRepository.findById(intygsId)).thenReturn(Optional.empty());

    // When
    final String url = mailNotificationService.intygsUrl(mailNotification);

    // Then
    assertEquals("WebCertHostUrl/webcert/web/user/certificate/luse/intygsId/questions", url);
    verify(utkastRepository).findById(intygsId);
  }

  @Test
  void testIntygsUrlLandstingNotFk7263() {
    final String intygsId = "intygsId";
    // Given
    MailNotification mailNotification = mailNotification(intygsId, null, LuseEntryPoint.MODULE_ID);

    Utkast utkast = new Utkast();
    when(utkastRepository.findById(intygsId)).thenReturn(Optional.of(utkast));

    // When
    final String url = mailNotificationService.intygsUrl(mailNotification);

    // Then
    assertEquals("WebCertHostUrl/webcert/web/user/basic-certificate/luse/intygsId/questions", url);
    verify(utkastRepository).findById(intygsId);
  }

  @Test
  void testIntygsUrlPpNotFk7263() {
    final String intygsId = "intygsId";
    // Given
    MailNotification mailNotification =
        mailNotification(
            intygsId,
            MailNotificationServiceImpl.PRIVATE_PRACTITIONER_HSAID_PREFIX + "AndSomeOtherText",
            LuseEntryPoint.MODULE_ID);

    // When
    final String url = mailNotificationService.intygsUrl(mailNotification);

    // Then
    assertEquals(
        "WebCertHostUrl/webcert/web/user/pp-certificate/luse/intygsId/questions?enhet="
            + MailNotificationServiceImpl.PRIVATE_PRACTITIONER_HSAID_PREFIX
            + "AndSomeOtherText",
        url);
    verifyNoInteractions(utkastRepository);
  }

  @Test
  void bodyShallContainEmployeeNameAndUnitNameForIncomingQuestions()
      throws MessagingException, IOException {
    final var expectedContent =
        "<p>Försäkringskassan har ställt en fråga på ett intyg utfärdat av <b>ExpectedName</b> på "
            + "<b>ExpectedUnit</b>.<br><a href=\"WebCertHostUrl/webcert/web/user/certificate/intygsId/questions?enhet=unitId\">"
            + "Läs och besvara frågan i Webcert</a></p><p>OBS! Sätt i ditt SITHS-kort innan du klickar på länken.</p>";

    final var mailNotification = mailNotification("intygsId", UNIT_ID);

    doReturn(createVardenhetWithEmail()).when(hsaOrganizationUnitService).getVardenhet(anyString());

    MimeMessage message = new MimeMessage(mock(MimeMessage.class));
    doReturn(message).when(mailSender).createMimeMessage();

    doReturn(EXPECTED_NAME).when(employeeNameService).getEmployeeHsaName(SIGNED_BY_HSA_ID);

    mailNotificationService.sendMailForIncomingQuestion(mailNotification);

    verify(mailSender, times(1)).send(mimeCaptor.capture());
    assertEquals(expectedContent, mimeCaptor.getValue().getContent());
  }

  @Test
  void bodyShallContainEmployeeNameAndUnitNameForIncomingAnswer()
      throws MessagingException, IOException {
    final var expectedContent =
        "<p>Det har kommit ett svar från Försäkringskassan på en fråga som <b>ExpectedName</b> på "
            + "<b>ExpectedUnit</b> har ställt. har ställt."
            + "<br><a href=\"WebCertHostUrl/webcert/web/user/certificate/intygsId/questions?enhet=unitId\">"
            + "Läs svaret i Webcert</a></p><p>OBS! Sätt i ditt SITHS-kort innan du klickar på länken.</p>";

    final var mailNotification = mailNotification("intygsId", UNIT_ID);

    MimeMessage message = new MimeMessage(mock(MimeMessage.class));
    doReturn(message).when(mailSender).createMimeMessage();

    doReturn(createVardenhetWithEmail()).when(hsaOrganizationUnitService).getVardenhet(anyString());

    doReturn(EXPECTED_NAME).when(employeeNameService).getEmployeeHsaName(SIGNED_BY_HSA_ID);

    mailNotificationService.sendMailForIncomingAnswer(mailNotification);

    verify(mailSender, times(1)).send(mimeCaptor.capture());
    assertEquals(expectedContent, mimeCaptor.getValue().getContent());
  }

  @Test
  void shouldUsePrivatePractitionerServiceToGetRecipient() {
    final var mailNotification =
        mailNotification(
            "intygsId", MailNotificationServiceImpl.PRIVATE_PRACTITIONER_HSAID_PREFIX + "1234");

    mailNotificationService.sendMailForIncomingQuestion(mailNotification);

    verify(privatePractitionerService).getPrivatePractitioner(SIGNED_BY_HSA_ID);
  }

  @Test
  void shouldLogErrorWhenRuntimeExceptionOccursForIncomingQuestion() throws MessagingException {
    final var mailNotification = mailNotification("intygsId", UNIT_ID);

    doReturn(createVardenhetWithEmail()).when(hsaOrganizationUnitService).getVardenhet(anyString());

    MimeMessage message = new MimeMessage(mock(MimeMessage.class));
    doReturn(message).when(mailSender).createMimeMessage();
    doReturn(EXPECTED_NAME).when(employeeNameService).getEmployeeHsaName(SIGNED_BY_HSA_ID);

    doThrow(new RuntimeException("Test runtime exception")).when(mailSender).send(message);

    assertDoesNotThrow(() -> mailNotificationService.sendMailForIncomingQuestion(mailNotification));

    verify(mailSender, times(1)).send(message);

    assertMailErrorLog(logCaptor);
  }

  @Test
  void shouldLogErrorWhenRuntimeExceptionOccursForIncomingAnswer() throws MessagingException {
    final var mailNotification = mailNotification("intygsId", UNIT_ID);

    doReturn(createVardenhetWithEmail()).when(hsaOrganizationUnitService).getVardenhet(anyString());

    MimeMessage message = new MimeMessage(mock(MimeMessage.class));
    doReturn(message).when(mailSender).createMimeMessage();
    doReturn(EXPECTED_NAME).when(employeeNameService).getEmployeeHsaName(SIGNED_BY_HSA_ID);

    doThrow(new RuntimeException("Test runtime exception")).when(mailSender).send(message);

    assertDoesNotThrow(() -> mailNotificationService.sendMailForIncomingAnswer(mailNotification));

    verify(mailSender, times(1)).send(message);

    assertMailErrorLog(logCaptor);
  }

  private MailNotification mailNotification(String intygsId, String enhetsId) {
    return mailNotification(intygsId, enhetsId, Fk7263EntryPoint.MODULE_ID);
  }

  private MailNotification mailNotification(String intygsId, String enhetsId, String intygsTyp) {
    return new MailNotification(null, intygsId, intygsTyp, enhetsId, null, SIGNED_BY_HSA_ID);
  }

  private Vardenhet createVardenhetWithEmail() {
    Vardenhet vardenhet =
        new Vardenhet("aflkjdsalkjjlk", "ExpectedUnit", null, null, "adsflkjasdflkjadfsjlk");
    vardenhet.setEpost("epost@mockadress.net");
    return vardenhet;
  }

  private void assertMailErrorLog(ArgumentCaptor<LoggingEvent> logCaptor) {
    verify(mockAppender, atLeastOnce()).doAppend(logCaptor.capture());
    final LoggingEvent errorLog =
        logCaptor.getAllValues().stream()
            .filter(log -> log.getLevel() == Level.ERROR)
            .findFirst()
            .orElseThrow(() -> new AssertionError("No ERROR level log found"));

    assertEquals(Level.ERROR, errorLog.getLevel());
    assertEquals(
        "Notification mail for {} '{}' concerning certificate '{}' couldn't be sent to {} ({}) due to reason '{}'",
        errorLog.getMessage());
  }
}
