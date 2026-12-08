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
package se.inera.intyg.webcert.application.certificate.sender.testconfig;

import static org.mockito.Mockito.mock;

import org.apache.camel.spring.spi.SpringTransactionPolicy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ImportResource;
import org.springframework.jms.connection.JmsTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import se.inera.intyg.clinicalprocess.healthcond.certificate.registerapprovedreceivers.v1.RegisterApprovedReceiversResponderInterface;
import se.inera.intyg.common.support.modules.registry.IntygModuleRegistry;
import se.inera.intyg.webcert.application.certificate.sender.services.mock.MockSendCertificateServiceClientImpl;
import se.inera.intyg.webcert.infrastructure.logging.MdcHelper;
import se.riv.clinicalprocess.healthcond.certificate.sendMessageToRecipient.v2.SendMessageToRecipientResponderInterface;

@ImportResource(locations = "classpath:certificates/unit-test-certificate-sender-config.xml")
public class CertificateCamelTestConfig {

  // Presence of below bean definitions is required during setup of routes for the imported camel
  // context.
  // Since the beans are mocked during testing the return values have intentionally been set to null
  // to
  // avoid having to import further dependencies.

  @Bean
  public IntygModuleRegistry intygModuleRegistry() {
    return mock(IntygModuleRegistry.class);
  }

  @Bean
  public MdcHelper mdcHelper() {
    return new MdcHelper();
  }

  @Bean
  public SendMessageToRecipientResponderInterface sendMessageToRecipientResponderInterface() {
    return mock(SendMessageToRecipientResponderInterface.class);
  }

  @Bean
  public RegisterApprovedReceiversResponderInterface registerApprovedReceiversResponderInterface() {
    return mock(RegisterApprovedReceiversResponderInterface.class);
  }

  @Bean
  public PlatformTransactionManager transactionManager() {
    return mock(JmsTransactionManager.class);
  }

  @Bean
  public SpringTransactionPolicy txTemplate(PlatformTransactionManager transactionManager) {
    return new SpringTransactionPolicy(transactionManager);
  }

  @Bean
  public MockSendCertificateServiceClientImpl mockSendCertificateServiceClient() {
    return new MockSendCertificateServiceClientImpl();
  }
}
