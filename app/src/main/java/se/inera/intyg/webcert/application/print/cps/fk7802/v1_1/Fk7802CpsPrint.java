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
package se.inera.intyg.webcert.application.print.cps.fk7802.v1_1;

import static se.inera.intyg.webcert.application.print.cps.PrintConstants.ELECTRONIC_COPY_TEXT;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import se.inera.intyg.common.fkparent.support.FkAbstractModuleEntryPoint;
import se.inera.intyg.common.luae_fs.v1.model.internal.LuaefsUtlatandeV1;
import se.inera.intyg.webcert.application.print.api.PrintRequest;
import se.inera.intyg.webcert.application.print.api.PrintResult;
import se.inera.intyg.webcert.application.print.cps.CertificateModelReader;
import se.inera.intyg.webcert.application.print.cps.CpsCertificatePrint;
import se.inera.intyg.webcert.application.print.cps.PrintSupport;
import se.inera.intyg.webcert.application.print.cps.port.AccessibilityInfo;
import se.inera.intyg.webcert.application.print.cps.port.CpsIntegration;
import se.inera.intyg.webcert.application.print.cps.port.CpsPrintRequest;
import se.inera.intyg.webcert.application.print.cps.port.PdfField;
import se.inera.intyg.webcert.application.print.cps.port.PdfMetadata;
import se.inera.intyg.webcert.application.print.cps.port.PdfText;
import se.inera.intyg.webcert.application.print.cps.port.PersonIdField;
import se.inera.intyg.webcert.application.print.cps.port.TextAppearance;
import se.inera.intyg.webcert.application.print.cps.port.TextStyle;

/**
 * Prints {@code luae_fs} text version {@code 1.1} on the FK7802 form through CPS. Fills the
 * patient's personnummer and sections 1-7; free text beyond its box overflows to continuation pages
 * cloned from the last one.
 *
 * <p>Status rules follow {@code common}'s {@code LuaefsPdfDefinitionBuilder} and are shared with
 * other CPS prints through {@code PrintSupport}: a draft is watermarked {@code UTKAST}, a locked
 * draft {@code LÅST UTKAST}, a revoked certificate {@code MAKULERAT}. A signed certificate, revoked
 * or not, gets the Intygs-ID and origin in the right margin and the electronic-copy text in the
 * physician's-signature box on page 1, placed as certificate-service does, since CPS cannot draw
 * {@code common}'s red box. FK's address is left out once the certificate is sent to FK, as {@code
 * common} does.
 */
@Component
@RequiredArgsConstructor
public class Fk7802CpsPrint implements CpsCertificatePrint {

  private static final String CERTIFICATE_TYPE = "luae_fs";
  private static final String VERSION = "1.1";
  private static final String TITLE =
      "Läkarutlåtande för aktivitetsersättning vid förlängd skolgång";
  // Classpath resources bundled with the module, not URIs, so S1075 does not apply.
  private static final String TEMPLATE_WITH_ADDRESS_PATH =
      "/print/templates/fk7802/v1_1/fk7802_v1.1.pdf"; // NOSONAR
  // A copy of the with-address form until FK delivers the one without its address.
  private static final String TEMPLATE_NO_ADDRESS_PATH =
      "/print/templates/fk7802/v1_1/fk7802_v1.1_no_address.pdf"; // NOSONAR

  // Prefix of common's LuaefsModuleApiV1.
  private static final String FILENAME_PREFIX = "lakarutlatande_aktivitetsersattning";

  // Inside flt_txtNamnteckning on page 1, as certificate-service places it on FK7804 (D-01).
  private static final PdfText ELECTRONIC_COPY =
      PdfText.builder()
          .value(ELECTRONIC_COPY_TEXT)
          .x(173)
          .y(244)
          .appearance(new TextAppearance(8, TextStyle.BOLD))
          .pageIndex(1)
          .build();

  private final CertificateModelReader reader;
  private final Fk7802FieldGenerator fieldGenerator;
  private final CpsIntegration cpsIntegration;

  @Value("${certificateprintservice.fk7802.v1_1.active.from}")
  private LocalDateTime activeFrom;

  @Override
  public String certificateType() {
    return CERTIFICATE_TYPE;
  }

  @Override
  public String version() {
    return VERSION;
  }

  @Override
  public boolean active(LocalDateTime now) {
    return !now.isBefore(activeFrom);
  }

  @Override
  public PrintResult print(PrintRequest request) {
    final LuaefsUtlatandeV1 certificate = reader.read(request, LuaefsUtlatandeV1.class);
    final Map<String, PdfField> fields =
        fieldGenerator.generate(certificate, request.utkastStatus());
    final String personnummer =
        certificate.getGrundData().getPatient().getPersonId().getPersonnummer();
    final boolean signed = PrintSupport.isSigned(request);

    final CpsPrintRequest printJob =
        CpsPrintRequest.builder()
            .template(PrintSupport.loadTemplate(templatePath(request)))
            .metadata(
                PdfMetadata.builder()
                    .customTexts(signed ? List.of(ELECTRONIC_COPY) : List.of())
                    .rightMarginText(PrintSupport.rightMarginText(request, certificate.getId()))
                    .watermark(PrintSupport.watermark(request))
                    .accessibilityMetadata(new AccessibilityInfo(TITLE))
                    .overflowPageIndex(Fk7802Constants.OVERFLOW_PAGE_INDEX)
                    .personId(new PersonIdField(Fk7802Constants.PERSON_NR_PAGE_3, personnummer))
                    .build())
            .fields(fields)
            .build();

    final byte[] pdf = cpsIntegration.print(printJob);
    return new PrintResult(PrintSupport.filename(FILENAME_PREFIX), pdf);
  }

  static String templatePath(PrintRequest request) {
    return PrintSupport.isSentTo(request, FkAbstractModuleEntryPoint.DEFAULT_RECIPIENT_ID)
        ? TEMPLATE_NO_ADDRESS_PATH
        : TEMPLATE_WITH_ADDRESS_PATH;
  }
}
