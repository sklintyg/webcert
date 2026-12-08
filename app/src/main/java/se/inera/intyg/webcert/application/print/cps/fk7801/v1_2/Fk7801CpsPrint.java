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
package se.inera.intyg.webcert.application.print.cps.fk7801.v1_2;

import static se.inera.intyg.webcert.application.print.cps.PrintConstants.ELECTRONIC_COPY_TEXT;

import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import se.inera.intyg.common.fkparent.support.FkAbstractModuleEntryPoint;
import se.inera.intyg.common.luae_na.v1.model.internal.LuaenaUtlatandeV1;
import se.inera.intyg.common.support.modules.support.ApplicationOrigin;
import se.inera.intyg.webcert.application.print.api.PrintRequest;
import se.inera.intyg.webcert.application.print.api.PrintResult;
import se.inera.intyg.webcert.application.print.cps.CertificateModelReader;
import se.inera.intyg.webcert.application.print.cps.CpsCertificatePrint;
import se.inera.intyg.webcert.application.print.cps.PrintSupport;
import se.inera.intyg.webcert.application.print.cps.port.AccessibilityInfo;
import se.inera.intyg.webcert.application.print.cps.port.CpsIntegration;
import se.inera.intyg.webcert.application.print.cps.port.CpsPrintRequest;
import se.inera.intyg.webcert.application.print.cps.port.PdfMetadata;
import se.inera.intyg.webcert.application.print.cps.port.PdfText;
import se.inera.intyg.webcert.application.print.cps.port.PersonIdField;
import se.inera.intyg.webcert.application.print.cps.port.TextAppearance;
import se.inera.intyg.webcert.application.print.cps.port.TextStyle;

/**
 * Prints {@code luae_na} text version {@code 1.2} on FK's FK7801 form through CPS. Fills the
 * patient's personnummer on all six pages and sections 1 to 11. Free text beyond its box overflows
 * to continuation pages cloned from page 6, each carrying the patient's personnummer.
 *
 * <p>Status rules are shared with other CPS prints through {@code PrintSupport}: a draft is
 * watermarked {@code UTKAST}, a locked draft {@code LÅST UTKAST}, a revoked certificate {@code
 * MAKULERAT}. A signed certificate, revoked or not, gets the Intygs-ID and origin in the right
 * margin and the electronic-copy text in the physician's-signature box on page 4. FK's address is
 * left out once the certificate is sent to FK, and in a print for 1177 intyg, as {@code common}
 * does.
 */
@Component
@RequiredArgsConstructor
public class Fk7801CpsPrint implements CpsCertificatePrint {

  private static final String CERTIFICATE_TYPE = "luae_na";
  private static final String VERSION = "1.2";
  private static final String TITLE =
      "Läkarutlåtande för aktivitetsersättning vid nedsatt arbetsförmåga";
  // Classpath resources bundled with the module, not URIs, so S1075 does not apply.
  private static final String TEMPLATE_WITH_ADDRESS_PATH =
      "/print/templates/fk7801/v1_2/fk7801_v1.2.pdf"; // NOSONAR
  private static final String TEMPLATE_NO_ADDRESS_PATH =
      "/print/templates/fk7801/v1_2/fk7801_v1.2_no_address.pdf"; // NOSONAR

  // Prefix of common's LuaenaModuleApiV1.
  private static final String FILENAME_PREFIX = "lakarutlatande_aktivitetsersattning";

  // Inside flt_txtNamnteckning on page 4, 3 points above the box's bottom edge, as FK7800 and
  // FK7802 place it in their own signature boxes.
  private static final PdfText ELECTRONIC_COPY =
      PdfText.builder()
          .value(ELECTRONIC_COPY_TEXT)
          .x(173)
          .y(275.6f)
          .appearance(new TextAppearance(8, TextStyle.BOLD))
          .pageIndex(3)
          .build();

  private final CertificateModelReader reader;
  private final Fk7801FieldGenerator fieldGenerator;
  private final CpsIntegration cpsIntegration;

  @Value("${certificateprintservice.fk7801.v1_2.active.from}")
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
    final LuaenaUtlatandeV1 certificate = reader.read(request, LuaenaUtlatandeV1.class);
    final boolean signed = PrintSupport.isSigned(request);
    final String personnummer =
        certificate.getGrundData().getPatient().getPersonId().getPersonnummer();

    final CpsPrintRequest printJob =
        CpsPrintRequest.builder()
            .template(PrintSupport.loadTemplate(templatePath(request)))
            .metadata(
                PdfMetadata.builder()
                    .customTexts(signed ? List.of(ELECTRONIC_COPY) : List.of())
                    .rightMarginText(PrintSupport.rightMarginText(request, certificate.getId()))
                    .watermark(PrintSupport.watermark(request))
                    .accessibilityMetadata(new AccessibilityInfo(TITLE))
                    .overflowPageIndex(Fk7801Constants.OVERFLOW_PAGE_INDEX)
                    .personId(new PersonIdField(Fk7801Constants.PERSON_NR_PAGE_6, personnummer))
                    .build())
            .fields(fieldGenerator.generate(certificate, request.utkastStatus()))
            .build();

    final byte[] pdf = cpsIntegration.print(printJob);
    return new PrintResult(PrintSupport.filename(FILENAME_PREFIX), pdf);
  }

  static String templatePath(PrintRequest request) {
    final boolean sentToFk =
        PrintSupport.isSentTo(request, FkAbstractModuleEntryPoint.DEFAULT_RECIPIENT_ID);
    return sentToFk || request.origin() == ApplicationOrigin.MINA_INTYG
        ? TEMPLATE_NO_ADDRESS_PATH
        : TEMPLATE_WITH_ADDRESS_PATH;
  }
}
