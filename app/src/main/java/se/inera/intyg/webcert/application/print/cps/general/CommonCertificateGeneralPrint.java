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

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import se.inera.intyg.common.support.facade.model.Certificate;
import se.inera.intyg.common.support.model.common.internal.Utlatande;
import se.inera.intyg.common.support.modules.registry.IntygModuleRegistry;
import se.inera.intyg.common.support.modules.registry.ModuleNotFoundException;
import se.inera.intyg.common.support.modules.support.api.ModuleApi;
import se.inera.intyg.common.support.modules.support.api.exception.ModuleException;
import se.inera.intyg.common.support.modules.support.facade.TypeAheadProvider;
import se.inera.intyg.webcert.application.config.dynamiclink.service.DynamicLinkService;
import se.inera.intyg.webcert.application.print.api.PrintException;
import se.inera.intyg.webcert.application.print.api.PrintRequest;
import se.inera.intyg.webcert.application.print.api.PrintResult;
import se.inera.intyg.webcert.application.print.cps.CertificateModelReader;
import se.inera.intyg.webcert.application.print.cps.CpsCertificatePrint;
import se.inera.intyg.webcert.application.print.cps.port.CpsIntegration;
import se.inera.intyg.webcert.application.print.cps.port.GeneralPrintJob;

/**
 * Prints one text version of a {@code common} certificate type through CPS's general flow. The
 * certificate is read with the type's {@code getCertificateFromJson}, its categories and questions
 * converted by {@link PrintCategoryConverter} and its metadata built by {@link
 * PrintMetadataFactory}. What differs between types is data, given to the constructor as a {@link
 * Definition}: the type and version, the recipient, the last page's text, the date-time from which
 * the print is active, the print's own texts and its employer copy. It is no component: a
 * configuration registers one bean per type and version, so {@code PrintProvider} finds each
 * version under its own key.
 *
 * <p>The certificate is read with no created date, as {@code common}'s own print reads it. The last
 * page's text is either the version's text under a key, read through the type's {@code
 * getTextProvider}, or a fixed text, for a type whose module has no texts to read; the signing date
 * is the internal model's {@code signeringsdatum} and the issuer its {@code skapadAv}. Each {@code
 * <LINK:key>} in the last page's text, of either form, is written out as the text of the link under
 * that key in Webcert's link registry ({@link DynamicLinkService}), because CPS deletes the
 * placeholder; a key the registry does not have, or whose link has no text, fails the print with a
 * {@link PrintException} before CPS is called.
 *
 * <p>An employer copy is printed only for a definition with an {@link EmployerCopy}; for one
 * without, it fails with a {@link PrintException}, as {@code common} has none for those types. Each
 * of the request's optional fields must be {@code !<field>} with a field the {@code EmployerCopy}
 * maps, or the print fails with a {@link PrintException} before the certificate is read; the
 * question each names is printed with the {@code EmployerCopy}'s replacement text as its value. An
 * employer copy without optional fields prints in full, and a full copy replaces nothing.
 */
public class CommonCertificateGeneralPrint implements CpsCertificatePrint {

  /**
   * What one registered print is: the type and text version it prints, the recipient, the last
   * page's text, the date-time from which it is active, its own texts ({@link
   * GeneralPrintTexts#NONE} for none) and its employer copy, null where the type has none.
   */
  public record Definition(
      String certificateType,
      String version,
      PrintRecipient recipient,
      LastPageText lastPageText,
      LocalDateTime activeFrom,
      GeneralPrintTexts texts,
      EmployerCopy employerCopy) {}

  /**
   * A type's employer copy: the element id of the question each of its optional fields names, by
   * the field without its {@code !}, and the text printed as each named question's value.
   */
  public record EmployerCopy(
      Map<String, String> elementIdByOptionalField, String replacementText) {}

  /**
   * The last page's text: a {@link Key} into the version's texts, read through the type's {@code
   * getTextProvider} when the certificate is printed, or a {@link Fixed} text, which reads no
   * texts.
   */
  public sealed interface LastPageText {

    /** The key of the last page's text in the version's texts. */
    record Key(String key) implements LastPageText {}

    /** The last page's text itself. */
    record Fixed(String text) implements LastPageText {}
  }

  private static final Pattern LINK_PLACEHOLDER = Pattern.compile("<LINK:([^>]+)>");
  private static final String EXCLUDED_FIELD_PREFIX = "!";

  private final String certificateType;
  private final String version;
  private final PrintRecipient recipient;
  private final LastPageText lastPageText;
  private final LocalDateTime activeFrom;
  private final GeneralPrintTexts texts;
  private final EmployerCopy employerCopy;
  private final IntygModuleRegistry moduleRegistry;
  private final TypeAheadProvider typeAheadProvider;
  private final CertificateModelReader reader;
  private final CpsIntegration cpsIntegration;
  private final DynamicLinkService dynamicLinkService;

  public CommonCertificateGeneralPrint(
      Definition definition,
      IntygModuleRegistry moduleRegistry,
      TypeAheadProvider typeAheadProvider,
      CertificateModelReader reader,
      CpsIntegration cpsIntegration,
      DynamicLinkService dynamicLinkService) {
    this.certificateType = definition.certificateType();
    this.version = definition.version();
    this.recipient = definition.recipient();
    this.lastPageText = definition.lastPageText();
    this.activeFrom = definition.activeFrom();
    this.texts = definition.texts();
    this.employerCopy = definition.employerCopy();
    this.moduleRegistry = moduleRegistry;
    this.typeAheadProvider = typeAheadProvider;
    this.reader = reader;
    this.cpsIntegration = cpsIntegration;
    this.dynamicLinkService = dynamicLinkService;
  }

  @Override
  public String certificateType() {
    return certificateType;
  }

  @Override
  public String version() {
    return version;
  }

  @Override
  public boolean active(LocalDateTime now) {
    return !now.isBefore(activeFrom);
  }

  @Override
  public PrintResult print(PrintRequest request) {
    final var replacements = replacements(request);

    final ModuleApi moduleApi;
    final Certificate certificate;
    try {
      moduleApi = moduleRegistry.getModuleApi(certificateType, version);
      certificate = moduleApi.getCertificateFromJson(request.jsonModel(), typeAheadProvider, null);
    } catch (ModuleNotFoundException | ModuleException | IOException e) {
      throw new PrintException(
          "Could not print certificate of type '%s' version '%s'"
              .formatted(certificateType, version),
          e);
    }

    final var grundData = reader.read(request, Utlatande.class).getGrundData();
    final var description = writeOutLinks(readLastPageText(moduleApi));
    final var metadata =
        PrintMetadataFactory.create(
            request,
            certificate,
            grundData.getSigneringsdatum(),
            grundData.getSkapadAv(),
            description,
            recipient,
            texts);

    final var pdf =
        cpsIntegration.printGeneral(
            new GeneralPrintJob(
                PrintCategoryConverter.convert(certificate, replacements), metadata));
    return new PrintResult(metadata.fileName(), pdf);
  }

  /**
   * The replacement text by element id for the request: none for a full copy; for an employer copy,
   * one for each of its optional fields, each of which must be {@code !<field>} with a field the
   * definition's {@link EmployerCopy} maps.
   */
  private Map<String, String> replacements(PrintRequest request) {
    if (!request.employerCopy()) {
      return Map.of();
    }
    if (employerCopy == null) {
      throw new PrintException(
          "Employer copy is not supported for certificate of type '%s' version '%s'"
              .formatted(certificateType, version),
          null);
    }
    final var replacements = new HashMap<String, String>();
    for (final var optionalField : request.optionalFields()) {
      final var elementId =
          optionalField.startsWith(EXCLUDED_FIELD_PREFIX)
              ? employerCopy
                  .elementIdByOptionalField()
                  .get(optionalField.substring(EXCLUDED_FIELD_PREFIX.length()))
              : null;
      if (elementId == null) {
        throw new PrintException(
            "Unknown optional field '%s' in an employer copy of certificate of type '%s' version '%s'"
                .formatted(optionalField, certificateType, version),
            null);
      }
      replacements.put(elementId, employerCopy.replacementText());
    }
    return replacements;
  }

  private String readLastPageText(ModuleApi moduleApi) {
    return switch (lastPageText) {
      case LastPageText.Key key ->
          moduleApi.getTextProvider(certificateType, version).getOrNull(key.key());
      case LastPageText.Fixed fixed -> fixed.text();
    };
  }

  private String writeOutLinks(String text) {
    if (text == null) {
      return null;
    }
    return LINK_PLACEHOLDER
        .matcher(text)
        .replaceAll(link -> Matcher.quoteReplacement(linkText(link.group(1))));
  }

  private String linkText(String key) {
    final var link = dynamicLinkService.get(key);
    if (link == null || link.getText() == null) {
      throw new PrintException(
          "Unknown link '%s' in the last page's text of certificate of type '%s' version '%s'"
              .formatted(key, certificateType, version),
          null);
    }
    return link.getText();
  }
}
