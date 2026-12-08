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

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

/**
 * The build of the Webcert frontend the jar serves: the id the frontend's build writes into the
 * bundle's {@code index.html} as {@code <meta name="webcert-build" content="…">}, a hash of the
 * names of the bundle's files ({@code frontend/vite.config.ts}). It is read once, at startup.
 *
 * <p>It is empty when the jar carries no bundle, as a build with {@code -PskipFrontendBuild} on a
 * clean tree, or a bundle without the meta, or a meta whose content is not letters and digits
 * alone; the id goes into a cookie as it is.
 */
@Slf4j
@Component
public class FrontendBuild {

  private static final Pattern META =
      Pattern.compile("<meta\\s+name=\"webcert-build\"\\s+content=\"([^\"]*)\"");

  private static final Pattern LETTERS_AND_DIGITS = Pattern.compile("[A-Za-z0-9]+");

  private final Optional<String> id;

  public FrontendBuild(@Value("classpath:static/index.html") Resource indexHtml) {
    this.id = read(indexHtml);
    log.info(
        "The frontend's build: {}",
        id.orElse("none, no webcert-build meta in " + indexHtml.getDescription()));
  }

  /** The id, or empty without a bundle or its meta. */
  public Optional<String> id() {
    return id;
  }

  private static Optional<String> read(Resource indexHtml) {
    if (!indexHtml.exists()) {
      return Optional.empty();
    }
    try (InputStream index = indexHtml.getInputStream()) {
      final Matcher meta = META.matcher(new String(index.readAllBytes(), UTF_8));
      return meta.find() && LETTERS_AND_DIGITS.matcher(meta.group(1)).matches()
          ? Optional.of(meta.group(1))
          : Optional.empty();
    } catch (IOException e) {
      throw new UncheckedIOException("Could not read " + indexHtml.getDescription(), e);
    }
  }
}
