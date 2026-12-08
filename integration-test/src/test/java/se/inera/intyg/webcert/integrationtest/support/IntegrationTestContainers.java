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
package se.inera.intyg.webcert.integrationtest.support;

import static java.util.Map.entry;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.test.util.TestSocketUtils;
import org.testcontainers.activemq.ActiveMQContainer;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.mockserver.MockServerContainer;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * The containers of the application contexts the integration tests share. {@link Dependencies}
 * starts them before the first context refreshes and gives the application their addresses as
 * properties; Testcontainers' Ryuk removes them when the JVM exits, so a host that disables Ryuk
 * keeps them.
 *
 * <p>No context imports them. Boot closes a container that is a bean of a context when that context
 * closes, and the containers are static, so the first context to close would stop them under the
 * other, whose JMS listeners and Redis client would then fail until it closed too.
 *
 * <p>The application, SOAP, internal and management ports are random in every context. {@code
 * RANDOM_PORT} picks the application's and the management server's; the SOAP port and the internal
 * API are extra connectors, on {@code soap.port} and {@code internal.api.port}, which it does not
 * reach, so {@link RandomPorts} picks them.
 */
public interface IntegrationTestContainers {

  /** Webcert's database; Liquibase creates the schema at startup. */
  MySQLContainer MYSQL = new MySQLContainer("mysql:8.4.8").withDatabaseName("webcert");

  /** The session, the caches and the sign tickets. It has no password. */
  GenericContainer<?> REDIS = new GenericContainer<>("redis:8.8.0-alpine").withExposedPorts(6379);

  /** The broker the notifications and the analytics messages go through. It has no login. */
  ActiveMQContainer ACTIVEMQ = new ActiveMQContainer("apache/activemq-classic:6.2.0");

  /**
   * Every HTTP dependency that has no stub under the profiles.
   *
   * <p>It logs at WARN: at INFO, MockServer writes every request and expectation to its output in
   * full, and after the FK7804 draft's answers a later retrieve of the requests took 45-90 s, past
   * its 90 s limit in two runs; at WARN it took under 2 s. WARN drops the INFO line that the
   * container's default wait strategy watches for, so it waits until {@code PUT /mockserver/status}
   * answers 200 on the mapped port instead, the endpoint and port the fixtures are loaded through.
   * The listening port is not enough: measured under rootless Podman, the mapped port accepted
   * connections about a second before MockServer answered HTTP on it, and a fixture loaded in that
   * second can fail the context. To see each request and the expectation it matched, or why none
   * did, raise the level to INFO.
   */
  MockServerContainer MOCKSERVER =
      new MockServerContainer(DockerImageName.parse("mockserver/mockserver:7.2.0"))
          .withEnv("MOCKSERVER_LOG_LEVEL", "WARN")
          .waitingFor(Wait.forHttp("/mockserver/status").withMethod("PUT"));

  /**
   * The SMTP server the mail is sent to, the devops stack's image. The mail health indicator
   * connects to it, so the health endpoint is UP without a mail server on the host.
   */
  GenericContainer<?> MAILPIT =
      new GenericContainer<>("axllent/mailpit:v1.29.7").withExposedPorts(1025);

  /**
   * devops/dev's properties set the SOAP port and the internal API's port, {@code soap.port} and
   * {@code internal.api.port}, to 8320 and 8120; the application's port is random by the test's web
   * environment. The web server reads them while the context refreshes, before a dynamic property
   * source of this interface would be applied, so they are set before the refresh. Each context
   * picks its own, so a second context does not bind the port a cached one holds.
   *
   * <p>Every connector, the management server's included, is bound to loopback, not to every
   * interface. When Tomcat stops a connector it connects to its own port to wake the acceptor
   * thread ({@code AbstractEndpoint.unlockAccept}); with a wildcard bind that connection does not
   * land, and the stop waits out about 2 s. With four connectors a context and two contexts, that
   * was 14 of the 16 s between the last test and the end of the run; bound to loopback, each stop
   * takes milliseconds. certificate-service's suite found the same and binds to loopback for it.
   */
  class RandomPorts implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    @Override
    public void initialize(ConfigurableApplicationContext context) {
      context
          .getEnvironment()
          .getPropertySources()
          .addFirst(
              new MapPropertySource(
                  "integrationTestPorts",
                  Map.of(
                      "server.address",
                      "127.0.0.1",
                      "management.server.address",
                      "127.0.0.1",
                      "soap.port",
                      TestSocketUtils.findAvailableTcpPort(),
                      "internal.api.port",
                      TestSocketUtils.findAvailableTcpPort())));
    }
  }

  /**
   * Starts the containers and points the application at them: the DataSource at {@link #MYSQL},
   * Redis at {@link #REDIS}, the broker at {@link #ACTIVEMQ}, the HTTP dependencies that have no
   * stub under the profiles at {@link #MOCKSERVER}, each with the path devops/dev's value has after
   * its host, so that an expectation sees the path the real service is called on, and the mail at
   * {@link #MAILPIT}. Each value replaces devops/dev's, its credentials included: the Redis
   * password and the broker login are empty, because the containers have none.
   *
   * <p>The properties are set before the refresh, as {@link RandomPorts} sets the ports: a client
   * that reads its base URL while its bean is built reads it before a dynamic property source of
   * this interface would be applied, as the HSA client did, which called devops/dev's {@code
   * http://localhost:18020}. A context after the first finds the containers running, and their
   * start does nothing.
   *
   * <p>The MockServer answers the fake login from {@code fixtures/fake-login}, the doctor's, {@code
   * fixtures/fake-login-nurse}, the browser tests' nurse's, and {@code fixtures/fake-login-admin},
   * their care administrator's, loaded once per JVM, because every {@link IntegrationTest} class
   * logs in and the MockServer outlives the contexts. They count as loaded once the MockServer has
   * accepted all three, so a context after a failed load tries again.
   */
  class Dependencies implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    private static final AtomicBoolean FAKE_LOGINS_LOADED = new AtomicBoolean();

    @Override
    public void initialize(ConfigurableApplicationContext context) {
      MYSQL.start();
      REDIS.start();
      ACTIVEMQ.start();
      MOCKSERVER.start();
      MAILPIT.start();
      if (!FAKE_LOGINS_LOADED.get()) {
        final MockServerFixtures fixtures = new MockServerFixtures(MOCKSERVER);
        fixtures.load("fake-login", "intyg-proxy-service");
        fixtures.load("fake-login-nurse", "intyg-proxy-service");
        fixtures.load("fake-login-admin", "intyg-proxy-service");
        FAKE_LOGINS_LOADED.set(true);
      }
      final String mockServer = MOCKSERVER.getEndpoint();
      context
          .getEnvironment()
          .getPropertySources()
          .addFirst(
              new MapPropertySource(
                  "integrationTestDependencies",
                  Map.ofEntries(
                      entry("spring.datasource.url", MYSQL.getJdbcUrl()),
                      entry("spring.datasource.username", MYSQL.getUsername()),
                      entry("spring.datasource.password", MYSQL.getPassword()),
                      entry("spring.data.redis.host", REDIS.getHost()),
                      entry("spring.data.redis.port", REDIS.getMappedPort(6379)),
                      entry("spring.data.redis.password", ""),
                      entry("spring.activemq.broker-url", ACTIVEMQ.getBrokerUrl()),
                      entry("spring.activemq.user", Objects.toString(ACTIVEMQ.getUser(), "")),
                      entry(
                          "spring.activemq.password", Objects.toString(ACTIVEMQ.getPassword(), "")),
                      entry("certificateservice.base.url", mockServer),
                      entry("certificateprintservice.base-url", mockServer),
                      entry("intygstjanst.base.url", mockServer + "/inera-certificate"),
                      entry(
                          "privatepractitionerservice.base.url",
                          mockServer + "/internalapi/privatepractitioner"),
                      entry(
                          "certificatestatusupdateforcare.ws.endpoint.v3.url",
                          mockServer
                              + "/services/clinicalprocess/healthcond/certificate/CertificateStatusUpdateForCare/3/rivtabp21"),
                      entry("integration.intygproxyservice.baseurl", mockServer),
                      entry("spring.mail.host", MAILPIT.getHost()),
                      entry("spring.mail.port", MAILPIT.getMappedPort(1025)))));
    }
  }
}
