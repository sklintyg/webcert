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
package se.inera.intyg.webcert.integrationtest.platform;

import static org.assertj.core.api.Assertions.assertThat;
import static se.inera.intyg.webcert.integrationtest.support.IntegrationTestContainers.ACTIVEMQ;
import static se.inera.intyg.webcert.integrationtest.support.IntegrationTestContainers.MYSQL;
import static se.inera.intyg.webcert.integrationtest.support.IntegrationTestContainers.REDIS;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.activemq.autoconfigure.ActiveMQConnectionDetails;
import org.springframework.boot.data.redis.autoconfigure.DataRedisConnectionDetails;
import org.springframework.boot.test.web.server.LocalManagementPort;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.ApplicationContext;
import org.testcontainers.lifecycle.Startable;
import se.inera.intyg.webcert.integrationtest.support.IntegrationTest;

/**
 * The platform the application stands on: the schema Liquibase creates in the MySQL container, the
 * connections to the Redis and ActiveMQ containers, and the health endpoint on a management port of
 * its own. The application is started once and shared by every test, so a bean that cannot be wired
 * fails all of them.
 */
@IntegrationTest
class PlatformIT {

  private static final HttpClient HTTP = HttpClient.newHttpClient();

  @Test
  void liquibaseHasRunOnTheMySqlContainer(@Autowired DataSource dataSource) throws SQLException {
    try (Connection connection = dataSource.getConnection();
        Statement statement = connection.createStatement();
        ResultSet count = statement.executeQuery("SELECT COUNT(*) FROM DATABASECHANGELOG")) {
      count.next();

      assertThat(count.getInt(1)).as("DATABASECHANGELOG rows").isPositive();
      assertThat(connection.getMetaData().getURL())
          .as("the DataSource's URL")
          .startsWith(withoutParameters(MYSQL.getJdbcUrl()));
    }
  }

  @Test
  void connectionsGoToTheContainers(
      @Autowired ActiveMQConnectionDetails activeMq, @Autowired DataRedisConnectionDetails redis) {
    assertThat(activeMq.getBrokerUrl()).as("the broker URL").isEqualTo(ACTIVEMQ.getBrokerUrl());
    assertThat(redis.getStandalone().getHost()).as("the Redis host").isEqualTo(REDIS.getHost());
    assertThat(redis.getStandalone().getPort())
        .as("the Redis port")
        .isEqualTo(REDIS.getMappedPort(6379));
  }

  /**
   * The containers are the JVM's, not a context's: Boot closes a container that is a bean with the
   * context that holds it, which would stop it under the suite's other context.
   */
  @Test
  void noContainerIsABeanOfTheContext(@Autowired ApplicationContext context) {
    assertThat(context.getBeanNamesForType(Startable.class)).as("the container beans").isEmpty();
  }

  @Test
  void healthIsUpOnTheManagementPort(@LocalManagementPort int managementPort)
      throws IOException, InterruptedException {
    final HttpResponse<String> response = get(managementPort, "/actuator/health");

    assertThat(response.statusCode()).isEqualTo(200);
    assertThat(response.body()).contains("\"status\":\"UP\"");
  }

  /**
   * The application port refuses the actuator, to a client with no session as to one with: 404 with
   * an empty body, before the security chain asks for a login. The port matrix pins the other
   * ports.
   */
  @Test
  void healthIsNotOnTheApplicationPort(@LocalServerPort int serverPort)
      throws IOException, InterruptedException {
    final HttpResponse<String> response = get(serverPort, "/actuator/health");

    assertThat(response.statusCode()).isEqualTo(404);
    assertThat(response.body()).isEmpty();
  }

  private static String withoutParameters(String jdbcUrl) {
    final int parameters = jdbcUrl.indexOf('?');
    return parameters < 0 ? jdbcUrl : jdbcUrl.substring(0, parameters);
  }

  private static HttpResponse<String> get(int port, String path)
      throws IOException, InterruptedException {
    return HTTP.send(
        HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).GET().build(),
        BodyHandlers.ofString());
  }
}
