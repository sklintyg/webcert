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

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

/**
 * An integration test of the application as production runs it: {@link IntegrationTest} with {@code
 * prod} in place of {@code dev} and {@code testability-api}. It is the one context in which {@code
 * /testability}, which needs {@code dev} or {@code testability-api}, and {@code /authtestability},
 * which every profile but {@code prod} has, are absent.
 *
 * <p>devops/dev's properties are imported by name, because the file is {@code
 * application-dev.properties} and Spring loads it from the suite's config location only under
 * {@code dev}. The containers and the random ports are {@link IntegrationTest}'s, so this context
 * shares the containers and binds ports of its own.
 *
 * <p>It turns the service consumer allow list on, with two HSA-IDs, as an environment behind the
 * mTLS proxy does. No test here sends the proxy's headers but {@code ServiceConsumerAllowListIT},
 * so every other test also shows that a request without them, as an application inside the cluster
 * sends it, is served with the list on.
 *
 * <p>Every class with this annotation shares one application context, the second of the suite.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(
    webEnvironment = WebEnvironment.RANDOM_PORT,
    properties = {
      "spring.config.import=file:${application.dir}/config/application-dev.properties",
      "app.security.service-consumer-allow-list.enabled=true",
      "app.security.service-consumer-allow-list.hsa-ids=T-ALLOWED-1,T-ALLOWED-2"
    })
@ActiveProfiles({"prod", "caching-enabled", "ia-stub", "certificate-analytics-service-active"})
@ContextConfiguration(
    initializers = {
      IntegrationTestContainers.RandomPorts.class,
      IntegrationTestContainers.Dependencies.class
    })
public @interface ProdIntegrationTest {}
