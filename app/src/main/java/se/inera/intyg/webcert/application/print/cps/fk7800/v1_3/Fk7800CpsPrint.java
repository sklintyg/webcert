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
package se.inera.intyg.webcert.application.print.cps.fk7800.v1_3;

import static se.inera.intyg.webcert.application.print.cps.PrintConstants.ELECTRONIC_COPY_TEXT;

import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import se.inera.intyg.common.fkparent.support.FkAbstractModuleEntryPoint;
import se.inera.intyg.common.luse.v1.model.internal.LuseUtlatandeV1;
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
 * Prints {@code luse} text version {@code 1.3} on FK's FK7800 form through CPS. Fills the patient's
 * personnummer on all six pages, the basis, section 1, and the signature, section 11, on page 4: a
 * draft, locked or not, prints no signer but keeps the signing date and the care unit. Sections
 * 2-10 follow in later slices. Free text beyond its box overflows to continuation pages cloned from
 * page 6, each carrying the patient's personnummer.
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
public class Fk7800CpsPrint implements CpsCertificatePrint {

  private static final String CERTIFICATE_TYPE = "luse";
  private static final String VERSION = "1.3";
  private static final String TITLE = "Läkarutlåtande för sjukersättning";
  // Classpath resources bundled with the module, not URIs, so S1075 does not apply.
  private static final String TEMPLATE_WITH_ADDRESS_PATH =
      "/print/templates/fk7800/v1_3/fk7800_v1.3.pdf"; // NOSONAR
  private static final String TEMPLATE_NO_ADDRESS_PATH =
      "/print/templates/fk7800/v1_3/fk7800_v1.3_no_address.pdf"; // NOSONAR

  // Prefix of common's LuseModuleApiV1.
  private static final String FILENAME_PREFIX = "lakarutlatande_sjukersattning";

  // Inside flt_txtNamnteckning on page 4, 3 points above the box's bottom edge, as FK7802 places
  // it in its own signature box.
  private static final PdfText ELECTRONIC_COPY =
      PdfText.builder()
          .value(ELECTRONIC_COPY_TEXT)
          .x(173)
          .y(333)
          .appearance(new TextAppearance(8, TextStyle.BOLD))
          .pageIndex(3)
          .build();

  private final CertificateModelReader reader;
  private final Fk7800FieldGenerator fieldGenerator;
  private final CpsIntegration cpsIntegration;

  @Value("${certificateprintservice.fk7800.v1_3.active.from}")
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
    final LuseUtlatandeV1 certificate = reader.read(request, LuseUtlatandeV1.class);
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
                    .overflowPageIndex(Fk7800Constants.OVERFLOW_PAGE_INDEX)
                    .personId(new PersonIdField(Fk7800Constants.PERSON_NR_PAGE_6, personnummer))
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
