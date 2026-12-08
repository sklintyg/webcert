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
package se.inera.intyg.webcert.infrastructure.web;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.AbstractResource;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;

class FrontendBuildTest {

  @Test
  void readsTheIdFromTheMeta() {
    final FrontendBuild build =
        new FrontendBuild(
            index(
                """
                <head><meta charset="UTF-8" />
                <meta name="webcert-build" content="7c0168f0e7e77642"></head>"""));

    assertThat(build.id()).hasValue("7c0168f0e7e77642");
  }

  @Test
  void isEmptyWithoutABundle() {
    assertThat(new FrontendBuild(new ClassPathResource("no-such-bundle/index.html")).id())
        .isEmpty();
  }

  @Test
  void isEmptyWithoutTheMeta() {
    assertThat(new FrontendBuild(index("<head><meta charset=\"UTF-8\" /></head>")).id()).isEmpty();
  }

  /** The id goes into a cookie as it is, so only letters and digits are taken. */
  @Test
  void isEmptyWhenTheMetaIsNoId() {
    assertThat(new FrontendBuild(index("<meta name=\"webcert-build\" content=\"a b;c\">")).id())
        .isEmpty();
  }

  /** A bundle that is there but cannot be read fails the startup, not turns the filter off. */
  @Test
  void failsWhenTheIndexCannotBeRead() {
    final AbstractResource unreadable =
        new AbstractResource() {
          @Override
          public boolean exists() {
            return true;
          }

          @Override
          public String getDescription() {
            return "an unreadable index.html";
          }

          @Override
          public InputStream getInputStream() throws IOException {
            throw new IOException("unreadable");
          }
        };

    assertThatThrownBy(() -> new FrontendBuild(unreadable))
        .isInstanceOf(UncheckedIOException.class)
        .hasMessage("Could not read an unreadable index.html");
  }

  private static ByteArrayResource index(String html) {
    return new ByteArrayResource(html.getBytes(UTF_8));
  }
}
