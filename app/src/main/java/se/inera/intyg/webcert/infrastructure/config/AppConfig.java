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
package se.inera.intyg.webcert.infrastructure.config;

import jakarta.persistence.EntityManagerFactory;
import org.apache.cxf.Bus;
import org.apache.cxf.bus.spring.SpringBus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.PropertySource;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import se.inera.intyg.common.support.modules.converter.SummaryConverter;
import se.inera.intyg.common.support.modules.registry.IntygModuleRegistry;
import se.inera.intyg.common.support.modules.registry.IntygModuleRegistryImpl;
import se.inera.intyg.common.support.modules.support.ApplicationOrigin;
import se.inera.intyg.common.support.services.BefattningService;
import se.inera.intyg.webcert.infrastructure.persistence.arende.repository.ArendeRepository;
import se.inera.intyg.webcert.infrastructure.persistence.fragasvar.repository.FragaSvarRepository;
import se.inera.intyg.webcert.infrastructure.persistence.integreradenhet.repository.IntegreradEnhetRepository;
import se.inera.intyg.webcert.infrastructure.persistence.utkast.repository.UtkastRepository;
import se.inera.intyg.webcert.testability.bootstrap.FragaSvarBootstrapBean;
import se.inera.intyg.webcert.testability.bootstrap.IntegreradeEnheterBootstrapBean;
import se.inera.intyg.webcert.testability.bootstrap.UtkastBootstrapBean;

@Configuration
@DependsOn("liquibase")
@EnableTransactionManagement
@PropertySource(value = "classpath:version.properties", ignoreResourceNotFound = true)
@PropertySource(
    value = "classpath:webcert-notification-route-params.properties",
    ignoreResourceNotFound = true)
@ComponentScan("se.inera.intyg.common")
public class AppConfig {

  @Bean
  @Primary
  public JpaTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
    return new JpaTransactionManager(entityManagerFactory);
  }

  @Bean(name = Bus.DEFAULT_BUS_ID)
  public SpringBus springBus() {
    return new SpringBus();
  }

  @Bean
  public IntygModuleRegistry moduleRegistry() {
    final var registry = new IntygModuleRegistryImpl();
    registry.setOrigin(ApplicationOrigin.WEBCERT);
    return registry;
  }

  @Bean
  public BefattningService befattningService() {
    return new BefattningService();
  }

  @Bean
  public SummaryConverter summaryConverter() {
    return new SummaryConverter();
  }

  @Bean
  @Profile("dev")
  public FragaSvarBootstrapBean fragaSvarBootstrapBean(FragaSvarRepository fragaSvarRepository) {
    return new FragaSvarBootstrapBean(fragaSvarRepository);
  }

  @Bean
  @Profile("dev")
  public IntegreradeEnheterBootstrapBean integreradeEnheterBootstrapBean(
      IntegreradEnhetRepository integreradEnhetRepository) {
    return new IntegreradeEnheterBootstrapBean(integreradEnhetRepository);
  }

  @Bean
  @Profile("dev")
  public UtkastBootstrapBean utkastBootstrapBean(
      IntygModuleRegistry registry,
      UtkastRepository utkastRepo,
      FragaSvarRepository fragaRepo,
      ArendeRepository arendeRepo) {
    return new UtkastBootstrapBean(registry, utkastRepo, fragaRepo, arendeRepo);
  }
}
