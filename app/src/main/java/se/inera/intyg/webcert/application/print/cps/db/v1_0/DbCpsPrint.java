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
package se.inera.intyg.webcert.application.print.cps.db.v1_0;

import static se.inera.intyg.webcert.application.print.cps.PrintConstants.ELECTRONIC_COPY_LINE_1;
import static se.inera.intyg.webcert.application.print.cps.PrintConstants.ELECTRONIC_COPY_LINE_2;

import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import se.inera.intyg.common.db.support.DbModuleEntryPoint;
import se.inera.intyg.common.db.v1.model.internal.DbUtlatandeV1;
import se.inera.intyg.common.support.modules.support.ApplicationOrigin;
import se.inera.intyg.webcert.application.print.api.PrintException;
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
import se.inera.intyg.webcert.application.print.cps.port.TextAppearance;
import se.inera.intyg.webcert.application.print.cps.port.TextStyle;

/**
 * Prints {@code db} text version {@code 1.0} on Socialstyrelsen's dödsbevis form,
 * Blankett-Dodsbevis-2018-54, through CPS. Fills the fields {@code common}'s {@code DbPdfGenerator}
 * fills, through {@code DbFieldGenerator}.
 *
 * <p>Status rules are shared with other CPS prints through {@code PrintSupport}: a draft is
 * watermarked {@code UTKAST}, a locked draft {@code LÅST UTKAST}, a revoked certificate {@code
 * MAKULERAT}. A signed certificate, revoked or not, gets the Intygs-ID and origin in the right
 * margin and the electronic-copy text in the physician's-signature box on page 1. As {@code
 * common}'s {@code DbModuleApiV1}, it prints for Webcert only and has no employer copy: either
 * request fails with a {@link PrintException} before the model is read.
 */
@Component
@RequiredArgsConstructor
public class DbCpsPrint implements CpsCertificatePrint {

  private static final String VERSION = "1.0";
  // Classpath resource bundled with the module, not a URI, so S1075 does not apply.
  private static final String TEMPLATE_PATH = "/print/templates/db/v1_0/db_v1.0.pdf"; // NOSONAR

  // Prefix of common's DbModuleApiV1.
  private static final String FILENAME_PREFIX = "dodsbevis";

  // Inside the form's "Läkarens namnteckning" box on page 1, right of the Ort och datum field and
  // below the box's label, as the FK prints place the text in their own signature boxes. One
  // sentence per line: the whole text is wider than the box.
  private static final List<PdfText> ELECTRONIC_COPY =
      List.of(
          electronicCopyLine(ELECTRONIC_COPY_LINE_1, 165.5f),
          electronicCopyLine(ELECTRONIC_COPY_LINE_2, 157.5f));

  private final CertificateModelReader reader;
  private final DbFieldGenerator fieldGenerator;
  private final CpsIntegration cpsIntegration;

  @Value("${certificateprintservice.db.v1_0.active.from}")
  private LocalDateTime activeFrom;

  @Override
  public String certificateType() {
    return DbModuleEntryPoint.MODULE_ID;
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
    rejectUnsupportedRequest(request);
    final DbUtlatandeV1 certificate = reader.read(request, DbUtlatandeV1.class);
    final boolean signed = PrintSupport.isSigned(request);

    final CpsPrintRequest printJob =
        CpsPrintRequest.builder()
            .template(PrintSupport.loadTemplate(TEMPLATE_PATH))
            .metadata(
                PdfMetadata.builder()
                    .customTexts(signed ? ELECTRONIC_COPY : List.of())
                    .rightMarginText(PrintSupport.rightMarginText(request, certificate.getId()))
                    .watermark(PrintSupport.watermark(request))
                    .accessibilityMetadata(new AccessibilityInfo(DbModuleEntryPoint.MODULE_NAME))
                    .build())
            .fields(fieldGenerator.generate(certificate))
            .build();

    final byte[] pdf = cpsIntegration.print(printJob);
    return new PrintResult(PrintSupport.filename(FILENAME_PREFIX), pdf);
  }

  // common's DbModuleApiV1 throws for an origin other than Webcert, and for an employer copy.
  private static void rejectUnsupportedRequest(PrintRequest request) {
    if (request.origin() != ApplicationOrigin.WEBCERT) {
      throw new PrintException(
          "A dödsbevis is printed for Webcert only, not for origin " + request.origin(), null);
    }
    if (request.employerCopy()) {
      throw new PrintException("A dödsbevis has no employer copy", null);
    }
  }

  private static PdfText electronicCopyLine(String value, float y) {
    return PdfText.builder()
        .value(value)
        .x(286)
        .y(y)
        .appearance(new TextAppearance(8, TextStyle.BOLD))
        .pageIndex(0)
        .build();
  }
}
