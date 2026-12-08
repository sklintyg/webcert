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

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodIntrospector;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.core.type.classreading.CachingMetadataReaderFactory;
import org.springframework.core.type.classreading.MetadataReader;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.stereotype.Controller;
import org.springframework.util.ClassUtils;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Pins that every controller's paths are the backend's by {@link SpaPaths}. A GET outside its
 * prefixes needs no login and, where no file answers it, gets the Webcert frontend's {@code
 * index.html}, so a controller mapped outside them would be open to anyone and shadowed by the
 * fallback; this test fails instead.
 *
 * <p>Every concrete {@code @Controller} (and so {@code @RestController}) class below the root
 * package on the classpath is found, profile-gated or not, as {@code ControllerAdviceCoverageTest}
 * finds them. Each of a controller's paths joins its class-level path, empty when it has none, with
 * a method-level one, a relative method path such as {@code "area/{zipcode}"} included, as Spring
 * joins them. A controller with no mapping has no path, and passes.
 */
class SpaPathsCoverageTest {

  private static final String ROOT_PACKAGE = "se.inera.intyg.webcert";

  private static final int MAIN_CONTROLLERS_WITH_A_MAPPING = 60;

  @Test
  void shallFindEveryControllerPathUnderABackendPrefix() throws IOException {
    final var outsideTheBackend =
        controllerPaths().entrySet().stream()
            .flatMap(
                controller ->
                    controller.getValue().stream()
                        .filter(path -> !SpaPaths.isBackendPath(path))
                        .map(path -> controller.getKey() + ": " + path))
            .toList();

    assertThat(outsideTheBackend).as("Controller paths outside every SpaPaths prefix").isEmpty();
  }

  @Test
  void shallFindAtLeastTheMainControllersThatCarryAMapping() throws IOException {
    final var controllersWithAMapping =
        controllerPaths().entrySet().stream()
            .filter(controller -> !controller.getValue().isEmpty())
            .map(Map.Entry::getKey)
            .toList();

    assertThat(controllersWithAMapping)
        .as("Controllers with a mapping found by the scan")
        .hasSizeGreaterThanOrEqualTo(MAIN_CONTROLLERS_WITH_A_MAPPING);
  }

  private static SortedMap<String, SortedSet<String>> controllerPaths() throws IOException {
    final var paths = new TreeMap<String, SortedSet<String>>();
    for (final var className : scan()) {
      paths.put(ClassUtils.getShortName(className), paths(load(className)));
    }
    return paths;
  }

  private static SortedSet<String> scan() throws IOException {
    final var resolver = new PathMatchingResourcePatternResolver();
    final var readerFactory = new CachingMetadataReaderFactory(resolver);
    final var filter = new AnnotationTypeFilter(Controller.class);
    final var pattern =
        ResourcePatternResolver.CLASSPATH_ALL_URL_PREFIX
            + ClassUtils.convertClassNameToResourcePath(ROOT_PACKAGE)
            + "/**/*.class";

    final var classNames = new TreeSet<String>();
    for (final Resource resource : resolver.getResources(pattern)) {
      final MetadataReader reader = readerFactory.getMetadataReader(resource);
      if (reader.getClassMetadata().isConcrete() && filter.match(reader, readerFactory)) {
        classNames.add(reader.getClassMetadata().getClassName());
      }
    }
    return classNames;
  }

  private static SortedSet<String> paths(Class<?> controller) {
    final var classPaths =
        pathsOf(AnnotatedElementUtils.findMergedAnnotation(controller, RequestMapping.class));
    final var methodMappings =
        MethodIntrospector.selectMethods(
            controller,
            (MethodIntrospector.MetadataLookup<RequestMapping>)
                method -> AnnotatedElementUtils.findMergedAnnotation(method, RequestMapping.class));

    final var paths = new TreeSet<String>();
    for (final RequestMapping methodMapping : methodMappings.values()) {
      for (final var classPath : classPaths) {
        for (final var methodPath : pathsOf(methodMapping)) {
          paths.add(join(classPath, methodPath));
        }
      }
    }
    return paths;
  }

  private static List<String> pathsOf(RequestMapping mapping) {
    if (mapping == null || mapping.path().length == 0) {
      return List.of("");
    }
    return List.of(mapping.path());
  }

  private static String join(String classPath, String methodPath) {
    final var joined = withLeadingSlash(classPath) + withLeadingSlash(methodPath);
    return joined.isEmpty() ? "/" : joined;
  }

  private static String withLeadingSlash(String path) {
    return path.isEmpty() || path.startsWith("/") ? path : "/" + path;
  }

  private static Class<?> load(String className) {
    try {
      return ClassUtils.forName(className, SpaPathsCoverageTest.class.getClassLoader());
    } catch (ClassNotFoundException e) {
      throw new IllegalStateException("Cannot load " + className, e);
    }
  }
}
