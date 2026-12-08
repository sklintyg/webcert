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

import static org.springframework.boot.tomcat.TomcatWebServerFactory.DEFAULT_PROTOCOL;

import java.net.InetAddress;
import lombok.RequiredArgsConstructor;
import org.apache.catalina.connector.Connector;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import se.inera.intyg.webcert.infrastructure.security.filter.PortGuardFilter;

/**
 * Adds two embedded Tomcat connectors to the application's web server: the SOAP port on {@code
 * soap.port} and the internal API's on {@code internal.api.port}, beside the application port on
 * {@code server.port}. All three serve the same servlet context; {@link PortGuardFilter} keeps each
 * port to its own paths.
 *
 * <p>The two added connectors bind as {@code server.address} says, as Boot binds the application
 * port: to that address when it is set, and to every interface when it is not, as in every
 * deployment today. The address is read when this customizer runs, after Boot's own customizer has
 * applied {@code server.address} to the factory.
 *
 * <p>Spring Boot's management server runs on {@code management.server.port} as a completely
 * separate {@code TomcatWebServer} instance managed by {@code ManagementServerConfiguration} — it
 * does NOT go through this customizer.
 */
@Configuration
@RequiredArgsConstructor
public class TomcatConfig {

  @Value("${soap.port}")
  private int soapPort;

  @Value("${internal.api.port}")
  private int internalPort;

  @Bean
  public WebServerFactoryCustomizer<TomcatServletWebServerFactory>
      additionalConnectorsCustomizer() {
    return factory -> {
      final var address = factory.getAddress();
      factory.addAdditionalConnectors(
          connector(soapPort, address), connector(internalPort, address));
    };
  }

  private static Connector connector(int port, InetAddress address) {
    final var connector = new Connector(DEFAULT_PROTOCOL);
    connector.setPort(port);
    if (address != null) {
      connector.setProperty("address", address.getHostAddress());
    }
    return connector;
  }
}
