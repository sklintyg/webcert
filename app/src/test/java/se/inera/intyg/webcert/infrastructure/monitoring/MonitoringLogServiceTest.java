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
package se.inera.intyg.webcert.infrastructure.monitoring;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.mockito.Mockito.verify;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.spi.LoggingEvent;
import ch.qos.logback.core.Appender;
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
import se.inera.intyg.webcert.application.user.WebCertUserService;
import se.inera.intyg.webcert.infrastructure.logging.HashUtility;
import se.inera.intyg.webcert.infrastructure.security.model.UserOriginType;

/**
 * Unit test to assure that the monitoring log produces relevant messages.
 *
 * @author npet
 */
@ExtendWith(MockitoExtension.class)
class MonitoringLogServiceTest {

  @Mock private Appender<ILoggingEvent> mockAppender;

  @Captor private ArgumentCaptor<LoggingEvent> captorLoggingEvent;

  @Mock private WebCertUserService webCertUserService;

  @Mock private HashUtility hashUtility;

  @InjectMocks private MonitoringLogServiceImpl monitoringLogService;

  @BeforeEach
  void setup() {
    final Logger logger = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
    logger.addAppender(mockAppender);
  }

  @AfterEach
  void teardown() {
    final Logger logger = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
    logger.detachAppender(mockAppender);
  }

  @Test
  void testThatMonitoringLogProducesLogMessage() {
    monitoringLogService.logUserLogin(
        "ABC123", "user-role", "role-type-name", "test-scheme", UserOriginType.NORMAL.name());

    verify(mockAppender).doAppend(captorLoggingEvent.capture());

    final LoggingEvent loggingEvent = captorLoggingEvent.getValue();

    assertThat(loggingEvent.getLevel(), equalTo(Level.INFO));

    // assert that messages contains log event message and args
    assertThat(loggingEvent.getFormattedMessage(), containsString("USER_LOGIN"));
    assertThat(loggingEvent.getFormattedMessage(), containsString("ABC123"));
    assertThat(loggingEvent.getFormattedMessage(), containsString("test-scheme"));
    assertThat(loggingEvent.getFormattedMessage(), containsString("user-role"));
    assertThat(loggingEvent.getFormattedMessage(), containsString("role-type-name"));
    assertThat(loggingEvent.getFormattedMessage(), containsString(UserOriginType.NORMAL.name()));
  }
}
