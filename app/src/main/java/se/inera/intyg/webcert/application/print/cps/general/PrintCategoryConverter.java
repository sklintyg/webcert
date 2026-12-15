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
package se.inera.intyg.webcert.application.print.cps.general;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.apache.commons.lang3.StringUtils;
import se.inera.intyg.common.support.facade.model.Certificate;
import se.inera.intyg.common.support.facade.model.CertificateDataElement;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfig;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigCategory;
import se.inera.intyg.common.support.facade.model.config.CertificateDataConfigDropdown;
import se.inera.intyg.common.support.facade.model.value.CertificateDataValueCode;
import se.inera.intyg.webcert.application.print.api.PrintException;
import se.inera.intyg.webcert.application.print.cps.port.PrintCategory;
import se.inera.intyg.webcert.application.print.cps.port.PrintQuestion;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue;
import se.inera.intyg.webcert.application.print.cps.port.PrintValue.Text;

/**
 * Converts a {@code common} facade certificate into the general flow's categories and questions:
 * siblings in {@code index} order, a question's subquestions nested under it, each answer as {@link
 * PrintValueConverter} prints it. An element whose {@code visible} is false is left out with
 * everything below it; one whose {@code visible} is null or true is printed. A parentless element
 * that is not a category fails the print. A {@code Header} prints as its name over an empty text,
 * its children nested under it.
 *
 * <p>A question is named by its config's {@code text} and carries its config's {@code header},
 * printed as a heading above the name, when it has one; a null or blank header is sent as none. A
 * category's header is not printed: a category is named by its {@code text} alone.
 *
 * <p>A {@code Dropdown} below a parent without a chosen item, its value missing or its code's id
 * blank, is left out with everything below it, as certificate-service's general print leaves out an
 * unanswered dropdown; its parent and its siblings print as before. AG7804's prognosis time period
 * is such a dropdown, a child of the prognosis that only one of the prognosis's options enables, so
 * it prints under the prognosis when chosen and not at all otherwise.
 */
public final class PrintCategoryConverter {

  private PrintCategoryConverter() {}

  public static List<PrintCategory> convert(Certificate certificate) {
    return convert(certificate, Map.of());
  }

  /**
   * Converts the certificate as {@link #convert(Certificate)} does, but prints each question whose
   * id is a key of {@code replacementTextByElementId} with that key's text as its value, in place
   * of its answer. The question keeps its id, its heading and its subquestions. An id matches
   * whole, never as a prefix.
   */
  public static List<PrintCategory> convert(
      Certificate certificate, Map<String, String> replacementTextByElementId) {
    final var elements = certificate.getData().values();
    return childrenOf(null, elements).stream()
        .map(element -> category(element, elements, replacementTextByElementId))
        .toList();
  }

  private static PrintCategory category(
      CertificateDataElement element,
      Collection<CertificateDataElement> elements,
      Map<String, String> replacements) {
    if (!(element.getConfig() instanceof CertificateDataConfigCategory config)) {
      throw new PrintException(
          "Certificate element %s is not a category".formatted(element.getId()), null);
    }
    return new PrintCategory(
        element.getId(), config.getText(), questions(element, elements, replacements));
  }

  private static List<PrintQuestion> questions(
      CertificateDataElement parent,
      Collection<CertificateDataElement> elements,
      Map<String, String> replacements) {
    return childrenOf(parent.getId(), elements).stream()
        .map(
            element ->
                new PrintQuestion(
                    element.getId(),
                    header(element.getConfig()),
                    element.getConfig().getText(),
                    value(element, replacements),
                    questions(element, elements, replacements)))
        .toList();
  }

  private static String header(CertificateDataConfig config) {
    return StringUtils.isBlank(config.getHeader()) ? null : config.getHeader();
  }

  private static PrintValue value(
      CertificateDataElement element, Map<String, String> replacements) {
    final var replacement = replacements.get(element.getId());
    return replacement != null ? new Text(replacement) : PrintValueConverter.convert(element);
  }

  private static List<CertificateDataElement> childrenOf(
      String parentId, Collection<CertificateDataElement> elements) {
    return elements.stream()
        .filter(element -> Objects.equals(parentId, element.getParent()))
        .filter(element -> !Boolean.FALSE.equals(element.getVisible()))
        .filter(element -> parentId == null || !isUnansweredDropdown(element))
        .sorted(Comparator.comparingInt(CertificateDataElement::getIndex))
        .toList();
  }

  private static boolean isUnansweredDropdown(CertificateDataElement element) {
    return element.getConfig() instanceof CertificateDataConfigDropdown
        && !(element.getValue() instanceof CertificateDataValueCode code
            && PrintValueConverter.isChosen(code));
  }
}
