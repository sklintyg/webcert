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

import java.io.IOException;
import java.util.Set;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.resource.PathResourceResolver;

/**
 * Resolves a request for the Webcert frontend as nginx's {@code try_files} does: the bundle's file
 * if there is one, and otherwise the app's {@code index.html}, so that the app's own router serves
 * its routes. A path under {@code assets}, where the bundle's hashed files are and no route is, or
 * under a backend prefix of {@link SpaPaths} resolves to nothing, which is a 404: a missing script
 * gets no HTML, and an unknown backend path no app.
 *
 * <p>A route the app is withheld for, by its first segment, whole, resolves to nothing too. {@code
 * WebMvcConfiguration} withholds the fake login's {@code welcome} without {@code testability-api}.
 */
public class SpaFallbackResourceResolver extends PathResourceResolver {

  private static final String INDEX = "index.html";
  private static final String ASSETS = "assets";

  private final Set<String> withheldRoutes;

  /**
   * @param withheldRoutes the first segments, without a slash, of the routes the app is not served
   *     for
   */
  public SpaFallbackResourceResolver(Set<String> withheldRoutes) {
    this.withheldRoutes = Set.copyOf(withheldRoutes);
  }

  @Override
  protected Resource getResource(String resourcePath, Resource location) throws IOException {
    final Resource file = super.getResource(resourcePath, location);
    if (file != null) {
      return file;
    }
    if (isUnderAssets(resourcePath)
        || SpaPaths.isBackendPath(resourcePath)
        || withheldRoutes.contains(firstSegment(resourcePath))) {
      return null;
    }
    return super.getResource(INDEX, location);
  }

  /** Whether the path's first segment, whole, is {@code assets}. */
  private static boolean isUnderAssets(String resourcePath) {
    return resourcePath.equals(ASSETS) || resourcePath.startsWith(ASSETS + "/");
  }

  private static String firstSegment(String resourcePath) {
    final int endOfFirstSegment = resourcePath.indexOf('/');
    return endOfFirstSegment < 0 ? resourcePath : resourcePath.substring(0, endOfFirstSegment);
  }
}
