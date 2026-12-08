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

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import org.jspecify.annotations.Nullable;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.resource.ResourceHttpRequestHandler;

/**
 * Answers {@code /} with the app's {@code index.html} from its first location, as the {@code /**}
 * handler answers {@code /index.html}: GET and HEAD only, with {@code Last-Modified}, ranges and
 * {@code Content-Length}, and no {@code Cache-Control} of its own. Without an {@code index.html}
 * there, {@code /} resolves to nothing, which is a 404.
 */
public class SpaRootHandler extends ResourceHttpRequestHandler {

  private static final String INDEX = "index.html";

  @Override
  protected @Nullable Resource getResource(HttpServletRequest request) throws IOException {
    final Resource index = getLocations().getFirst().createRelative(INDEX);
    return index.isReadable() ? index : null;
  }
}
