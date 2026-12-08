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
 * An integration test: the application started whole, on random ports, against the containers of
 * {@link IntegrationTestContainers}, with the profiles {@code bootRun} starts it with ({@code
 * app/build.gradle}) and the configuration under {@code devops/dev} that the suite's Gradle task
 * points it at.
 *
 * <p>Every integration test class carries this annotation, or {@link ProdIntegrationTest}, and no
 * other context configuration, so Spring's test context cache gives the suite two application
 * contexts, one per annotation. A class that adds or changes any of it starts a context of its own.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles({
  "dev",
  "testability-api",
  "caching-enabled",
  "ia-stub",
  "certificate-analytics-service-active"
})
@ContextConfiguration(
    initializers = {
      IntegrationTestContainers.RandomPorts.class,
      IntegrationTestContainers.Dependencies.class
    })
public @interface IntegrationTest {}
