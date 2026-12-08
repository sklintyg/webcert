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
package se.inera.intyg.webcert.infrastructure.pdl;

import static java.time.LocalDateTime.now;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.only;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.jms.Session;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jms.JmsException;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.core.MessageCreator;
import org.springframework.jms.support.destination.DestinationResolutionException;
import org.springframework.test.util.ReflectionTestUtils;
import se.inera.intyg.common.util.integration.json.CustomObjectMapper;
import se.inera.intyg.schemas.contract.Personnummer;
import se.inera.intyg.webcert.application.user.WebCertUserService;
import se.inera.intyg.webcert.application.user.dto.WebCertUser;
import se.inera.intyg.webcert.infrastructure.integration.hsatk.model.legacy.Vardenhet;
import se.inera.intyg.webcert.infrastructure.integration.hsatk.model.legacy.Vardgivare;
import se.inera.intyg.webcert.infrastructure.pdl.dto.LogRequest;
import se.inera.intyg.webcert.infrastructure.pdl.factory.LogRequestFactory;
import se.inera.intyg.webcert.infrastructure.pdl.logmessages.ActivityPurpose;
import se.inera.intyg.webcert.infrastructure.pdl.logmessages.ActivityType;
import se.inera.intyg.webcert.infrastructure.pdl.logmessages.PdlLogMessage;
import se.inera.intyg.webcert.infrastructure.security.auth.bootstrap.AuthoritiesConfigurationTestSetup;
import se.inera.intyg.webcert.infrastructure.security.authorities.AuthoritiesResolverUtil;
import se.inera.intyg.webcert.infrastructure.security.model.AuthoritiesConstants;
import se.inera.intyg.webcert.infrastructure.security.model.Privilege;
import se.inera.intyg.webcert.infrastructure.security.model.Role;
import tools.jackson.databind.ObjectMapper;

/** Created by pehr on 13/11/13. */
@ExtendWith(MockitoExtension.class)
class LogServiceImplTest extends AuthoritiesConfigurationTestSetup {

  private static final int DELAY = 10;

  @Mock private JmsTemplate template = mock(JmsTemplate.class);

  @Mock private ObjectProvider<JmsTemplate> jmsTemplateProvider;

  @Mock private WebCertUserService userService = mock(WebCertUserService.class);

  @Mock private LogRequestFactory logRequestFactory;

  private LogServiceImpl logService;

  private ObjectMapper objectMapper = new CustomObjectMapper();

  @BeforeEach
  void setup() {
    LogMessagePopulator logMessagePopulator = new LogMessagePopulatorImpl();
    ReflectionTestUtils.setField(logMessagePopulator, "systemId", "webcert");
    ReflectionTestUtils.setField(logMessagePopulator, "systemName", "WebCert");
    logService =
        new LogServiceImpl(
            jmsTemplateProvider, userService, logMessagePopulator, logRequestFactory);
  }

  @Test
  void serviceSendsDocumentAndIdForCreate() throws Exception {
    when(userService.getUser()).thenReturn(createUser());
    when(jmsTemplateProvider.getIfAvailable()).thenReturn(template);

    ArgumentCaptor<MessageCreator> messageCreatorCaptor =
        ArgumentCaptor.forClass(MessageCreator.class);

    final var logRequest =
        LogRequest.builder()
            .intygId("abc123")
            .patientId(createPnr("19121212-1212"))
            .patientName("Hans Olof van der Test")
            .testIntyg(false)
            .build();

    logService.logReadIntyg(logRequest);

    verify(template, only()).send(messageCreatorCaptor.capture());

    MessageCreator messageCreator = messageCreatorCaptor.getValue();

    Session session = mock(Session.class);
    ArgumentCaptor<String> intygReadMessageCaptor = ArgumentCaptor.forClass(String.class);
    when(session.createTextMessage(intygReadMessageCaptor.capture())).thenReturn(null);

    messageCreator.createMessage(session);

    String body = intygReadMessageCaptor.getValue();

    PdlLogMessage intygReadMessage = objectMapper.readValue(body, PdlLogMessage.class);
    assertNotNull(intygReadMessage.getLogId());
    assertEquals(ActivityType.READ, intygReadMessage.getActivityType());
    assertEquals(ActivityPurpose.CARE_TREATMENT, intygReadMessage.getPurpose());
    assertEquals(intygReadMessage.getPdlResourceList().get(0).getResourceType(), "Intyg");
    assertEquals(intygReadMessage.getActivityLevel(), "abc123");

    assertEquals(intygReadMessage.getUserId(), "HSAID");
    assertEquals(intygReadMessage.getUserName(), "");
    assertEquals(intygReadMessage.getUserAssignment(), "Läkare på vårdcentralen");
    assertEquals(intygReadMessage.getUserTitle(), "Överläkare");

    assertEquals(intygReadMessage.getUserCareUnit().getEnhetsId(), "VARDENHET_ID");
    assertEquals(intygReadMessage.getUserCareUnit().getEnhetsNamn(), "Vårdenheten");
    assertEquals(intygReadMessage.getUserCareUnit().getVardgivareId(), "VARDGIVARE_ID");
    assertEquals(intygReadMessage.getUserCareUnit().getVardgivareNamn(), "Vårdgivaren");

    assertEquals(
        intygReadMessage.getPdlResourceList().get(0).getPatient().getPatientId(), "191212121212");
    assertEquals(intygReadMessage.getPdlResourceList().get(0).getPatient().getPatientNamn(), "");

    assertTrue(intygReadMessage.getTimestamp().minusSeconds(DELAY).isBefore(now()));
    assertTrue(intygReadMessage.getTimestamp().plusSeconds(DELAY).isAfter(now()));

    assertEquals(intygReadMessage.getSystemId(), "webcert");
    assertEquals(intygReadMessage.getSystemName(), "WebCert");
  }

  @Test
  void logServiceJmsException() {
    when(jmsTemplateProvider.getIfAvailable()).thenReturn(template);
    assertThrows(
        JmsException.class,
        () -> {
          when(userService.getUser()).thenReturn(createUser());
          doThrow(new DestinationResolutionException(""))
              .when(template)
              .send(any(MessageCreator.class));

          final var logRequest =
              LogRequest.builder()
                  .intygId("abc123")
                  .patientId(createPnr("19121212-1212"))
                  .patientName("Hans Olof van der Test")
                  .testIntyg(false)
                  .build();

          try {
            logService.logReadIntyg(logRequest);
          } finally {
            verify(template, times(1)).send(any(MessageCreator.class));
          }
        });
  }

  void testActivityArgsAreIdenticalToAdditionalInfo() {
    final var logRequest =
        LogRequest.builder()
            .intygId("abc123")
            .patientId(createPnr("19121212-1212"))
            .patientName("Hans Olof van der Test")
            .additionalInfo("this is additional")
            .testIntyg(false)
            .build();

    logService.logPrintIntygAsPDF(logRequest);
  }

  @Test
  void logServiceTestIntygShouldNotBeLogged() throws Exception {
    when(userService.getUser()).thenReturn(createUser());

    final var logRequest =
        LogRequest.builder()
            .intygId("abc123")
            .patientId(createPnr("19121212-1212"))
            .patientName("Hans Olof van der Test")
            .testIntyg(true)
            .build();

    logService.logReadIntyg(logRequest);

    verify(template, times(0)).send(any(MessageCreator.class));
  }

  @Test
  void shouldLogReadLevelOne() {
    final var user = createUser();
    final var patientId = "191212121212";
    final var populatedMessage = mock(PdlLogMessage.class);
    final var logRequest = mock(LogRequest.class);

    when(logRequest.getPatientId()).thenReturn(createPnr(patientId));
    when(logRequestFactory.createLogRequestFromUser(user, patientId)).thenReturn(logRequest);
    when(jmsTemplateProvider.getIfAvailable()).thenReturn(template);

    logService.logReadLevelOne(user, patientId);

    verify(template, only()).send(any(MessageCreator.class));
  }

  private WebCertUser createUser() {
    Role role = AUTHORITIES_RESOLVER.getRole(AuthoritiesConstants.ROLE_LAKARE);

    Vardenhet ve = new Vardenhet("VARDENHET_ID", "Vårdenheten");

    Vardgivare vg = new Vardgivare("VARDGIVARE_ID", "Vårdgivaren");
    vg.setVardenheter(Collections.singletonList(ve));

    WebCertUser user = new WebCertUser();
    user.setRoles(AuthoritiesResolverUtil.toMap(role));
    user.setAuthorities(AuthoritiesResolverUtil.toMap(role.getPrivileges(), Privilege::getName));
    user.setHsaId("HSAID");
    user.setNamn("Markus Gran");
    user.setVardgivare(Collections.singletonList(vg));
    user.changeValdVardenhet("VARDENHET_ID");
    user.setTitel("Överläkare");
    user.setMiuNamnPerEnhetsId(buildMiUMap());

    return user;
  }

  private Map<String, String> buildMiUMap() {
    Map<String, String> map = new HashMap<>();
    map.put("VARDENHET_ID", "Läkare på vårdcentralen");
    return map;
  }

  private Personnummer createPnr(String personId) {
    return Personnummer.createPersonnummer(personId)
        .orElseThrow(() -> new IllegalArgumentException("Could not parse passed personnummer"));
  }
}
