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
package se.inera.intyg.webcert.infrastructure.web.handler;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toCollection;
import static java.util.stream.Collectors.toList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.annotation.Annotation;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.core.type.classreading.CachingMetadataReaderFactory;
import org.springframework.core.type.classreading.MetadataReader;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.stereotype.Controller;
import org.springframework.util.ClassUtils;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.method.ControllerAdviceBean;

/**
 * Pins which {@code @ControllerAdvice} Spring applies to each controller. The advices bind by
 * package name, so a controller moved without updating an advice's {@code basePackages} silently
 * loses or gains its error handling; this test fails instead.
 *
 * <p>Every concrete {@code @Controller} (and so {@code @RestController}) class below the root
 * package on the classpath is found, profile-gated or not, and Spring's own {@link
 * ControllerAdviceBean#isApplicableToBeanType(Class)} decides the coverage. The expectations are
 * keyed by simple class name, and the test names no package below the root and imports no
 * controller or advice, so moving a class never edits this test: the move updates the advice.
 *
 * <p>A concrete {@code @Controller} in a test source set below the root is found too, so such a
 * fixture needs its own entry in the expected map.
 */
class ControllerAdviceCoverageTest {

  private static final String ROOT_PACKAGE = "se.inera.intyg.webcert";

  private static final String REST_ADVICE = "WebcertRestExceptionHandlerAdvice";
  private static final String REDIRECT_ADVICE = "WebcertRedirectExceptionHandlerAdvice";

  private static final Set<String> REST = Set.of(REST_ADVICE);
  private static final Set<String> REDIRECT = Set.of(REDIRECT_ADVICE);
  private static final Set<String> NONE = Set.of();

  private static final int CONTROLLER_COUNT = 61;

  private static final Map<String, Set<String>> EXPECTED =
      Map.ofEntries(
          Map.entry("ArendeResource", REST),
          Map.entry("CertificateController", REST),
          Map.entry("CertificateInternalApiController", REST),
          Map.entry("CertificateTestabilityController", REST),
          Map.entry("CertificateTypeController", REST),
          Map.entry("ConfigApiController", REST),
          Map.entry("ConfigController", REST),
          Map.entry("ConfigurationResource", REST),
          Map.entry("DiagnosModuleApiController", REST),
          Map.entry("EraseApiController", REST),
          Map.entry("EventResource", REST),
          Map.entry("FakeLoginTestabilityController", REST),
          Map.entry("FakeSignatureApiController", REST),
          Map.entry("FMBController", REST),
          Map.entry("FmbResource", REST),
          Map.entry("FragaSvarResource", REST),
          Map.entry("IcfController", REST),
          Map.entry("IntegratedUnitsApiController", REST),
          Map.entry("IntegreradEnhetResource", REST),
          Map.entry("IntygInfoApiController", REST),
          Map.entry("IntygModuleApiController", REST),
          Map.entry("IntygResource", REST),
          Map.entry("InvalidateSessionApiController", REST),
          Map.entry("JsLogApiController", REST),
          Map.entry("ListConfigController", REST),
          Map.entry("ListController", REST),
          Map.entry("LogController", REST),
          Map.entry("LogResource", REST),
          Map.entry("NotificationController", REST),
          Map.entry("PatientController", REST),
          Map.entry("PrivatePractitionerApiController", REST),
          Map.entry("QuestionController", REST),
          Map.entry("ReferensResource", REST),
          Map.entry("SessionStatusController", REST),
          Map.entry("SignatureApiController", REST),
          Map.entry("SrsApiController", REST),
          Map.entry("StatModuleApiController", REST),
          Map.entry("SubscriptionController", REST),
          Map.entry("TermsApiController", REST),
          Map.entry("TestCertificateController", REST),
          Map.entry("UnansweredCommunicationController", REST),
          Map.entry("UserAgreementResource", REST),
          Map.entry("UserApiController", REST),
          Map.entry("UserController", REST),
          Map.entry("UserResource", REST),
          Map.entry("CertificateIntegrationController", REDIRECT),
          Map.entry("FragaSvarUthoppController", REDIRECT),
          Map.entry("IntygIntegrationController", REDIRECT),
          Map.entry("LaunchIntegrationController", REDIRECT),
          Map.entry("PrivatePractitionerFragaSvarUthoppController", REDIRECT),
          Map.entry("UserIntegrationController", REDIRECT),
          Map.entry("FmbStub", NONE),
          Map.entry("IAStubRestApi", NONE),
          Map.entry("MailStubRestApi", NONE),
          Map.entry("NotificationStubRestApi", NONE),
          Map.entry("PageController", NONE),
          Map.entry("ServerErrorController", NONE),
          Map.entry("ServiceNowStubRestApi", NONE),
          Map.entry("ServiceNowStubSettingsApi", NONE),
          Map.entry("StatisticsImageStub", NONE),
          Map.entry("TestController", NONE));

  @Test
  void shallFindExactlyTheTwoAdvices() throws IOException {
    final var adviceNames =
        scan(ControllerAdvice.class).stream()
            .map(ClassUtils::getShortName)
            .collect(toCollection(TreeSet::new));

    assertEquals(new TreeSet<>(Set.of(REDIRECT_ADVICE, REST_ADVICE)), adviceNames);
  }

  @Test
  void shallApplyToEachControllerTheAdvicesItHasOnTheBase() throws IOException {
    final var controllers = scan(Controller.class);
    final var duplicates = duplicateSimpleNames(controllers);
    assertTrue(duplicates.isEmpty(), () -> "Controllers share a simple name: " + duplicates);

    final var actual = coverage(controllers, adviceBeans(scan(ControllerAdvice.class)));
    final var differences = differences(actual);

    assertEquals(
        CONTROLLER_COUNT,
        actual.size(),
        () -> "Controllers found, differences:\n" + String.join("\n", differences));
    assertTrue(
        differences.isEmpty(),
        () -> "Advice coverage differs from the base:\n" + String.join("\n", differences));
  }

  private static SortedSet<String> scan(Class<? extends Annotation> annotation) throws IOException {
    final var resolver = new PathMatchingResourcePatternResolver();
    final var readerFactory = new CachingMetadataReaderFactory(resolver);
    final var filter = new AnnotationTypeFilter(annotation);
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

  private static SortedMap<String, List<String>> duplicateSimpleNames(Set<String> classNames) {
    final var bySimpleName =
        classNames.stream().collect(groupingBy(ClassUtils::getShortName, TreeMap::new, toList()));
    bySimpleName.values().removeIf(sameName -> sameName.size() < 2);
    return bySimpleName;
  }

  private static SortedMap<String, ControllerAdviceBean> adviceBeans(Set<String> adviceClassNames) {
    final var beanFactory = new DefaultListableBeanFactory();
    adviceClassNames.forEach(
        className ->
            beanFactory.registerBeanDefinition(
                ClassUtils.getShortName(className), new RootBeanDefinition(load(className))));
    final var adviceBeans = new TreeMap<String, ControllerAdviceBean>();
    for (final var beanName : beanFactory.getBeanDefinitionNames()) {
      adviceBeans.put(
          beanName,
          new ControllerAdviceBean(
              beanName,
              beanFactory,
              beanFactory.findAnnotationOnBean(beanName, ControllerAdvice.class)));
    }
    return adviceBeans;
  }

  private static SortedMap<String, Set<String>> coverage(
      Set<String> controllerClassNames, Map<String, ControllerAdviceBean> advices) {
    final var coverage = new TreeMap<String, Set<String>>();
    for (final var className : controllerClassNames) {
      final var controller = load(className);
      coverage.put(
          ClassUtils.getShortName(className),
          advices.entrySet().stream()
              .filter(advice -> advice.getValue().isApplicableToBeanType(controller))
              .map(Map.Entry::getKey)
              .collect(toCollection(TreeSet::new)));
    }
    return coverage;
  }

  private static List<String> differences(Map<String, Set<String>> actual) {
    final var controllers = new TreeSet<>(EXPECTED.keySet());
    controllers.addAll(actual.keySet());
    return controllers.stream()
        .filter(controller -> !Objects.equals(EXPECTED.get(controller), actual.get(controller)))
        .map(
            controller ->
                controller
                    + ": expected "
                    + describe(EXPECTED.get(controller))
                    + ", actual "
                    + describe(actual.get(controller)))
        .toList();
  }

  private static String describe(Set<String> advices) {
    if (advices == null) {
      return "no such controller";
    }
    return advices.isEmpty() ? "none" : String.join(" + ", new TreeSet<>(advices));
  }

  private static Class<?> load(String className) {
    try {
      return ClassUtils.forName(className, ControllerAdviceCoverageTest.class.getClassLoader());
    } catch (ClassNotFoundException e) {
      throw new IllegalStateException("Cannot load " + className, e);
    }
  }
}
