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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.apache.commons.lang3.StringUtils;
import se.inera.intyg.common.support.facade.model.Certificate;
import se.inera.intyg.common.support.facade.model.metadata.Unit;
import se.inera.intyg.common.support.model.common.internal.HoSPersonal;
import se.inera.intyg.common.support.model.common.internal.PaTitle;
import se.inera.intyg.webcert.application.print.api.PrintException;
import se.inera.intyg.webcert.application.print.api.PrintRequest;
import se.inera.intyg.webcert.application.print.cps.PrintSupport;
import se.inera.intyg.webcert.application.print.cps.port.PdfWatermark;
import se.inera.intyg.webcert.application.print.cps.port.PrintMetadata;

/**
 * Builds the general flow's metadata for a certificate from its print request, its facade metadata
 * and its recipient. The type id is the certificate's type name (such as {@code TSTRK1031}), not
 * its type. {@code signed} is set only for a signed certificate, so a draft and a locked draft
 * print as drafts; {@code revoked} is set for any {@code CANCELLED} status, and certificate-print-
 * service prints it over the watermark text. The last page's text is an argument, as it is not the
 * metadata's description; a missing one, or an origin it has no text for, fails the print. The
 * issuer's qualifications come from the internal model's issuer ({@code GrundData.skapadAv}), as
 * the facade's {@code Staff} has none: their befattningar by klartext, then their specialiteter.
 * The left margin's and the draft alert's texts are the registered print's {@link
 * GeneralPrintTexts}, null where it has none.
 */
public final class PrintMetadataFactory {

  private PrintMetadataFactory() {}

  public static PrintMetadata create(
      PrintRequest request,
      Certificate certificate,
      LocalDateTime signingDate,
      HoSPersonal issuer,
      String description,
      PrintRecipient recipient,
      GeneralPrintTexts texts) {
    if (StringUtils.isBlank(description)) {
      throw new PrintException("Missing description for the print's last page", null);
    }
    final var applicationOrigin = PrintSupport.originName(request.origin());
    final var metadata = certificate.getMetadata();
    final var unit = metadata.getUnit();
    return PrintMetadata.builder()
        .name(metadata.getName())
        .fileName(PrintSupport.filename(recipient.fileNamePrefix()))
        .version(metadata.getTypeVersion())
        .typeId(metadata.getTypeName())
        .certificateId(metadata.getId())
        .signed(PrintSupport.isSigned(request) ? signingDate : null)
        .sent(PrintSupport.sentDate(request, recipient.id()))
        .recipientLogo(PrintSupport.loadResource(recipient.logoPath()))
        .recipientName(recipient.name())
        .recipientId(recipient.id())
        .canSendElectronically(recipient.canSendElectronically())
        .applicationOrigin(applicationOrigin)
        .personId(metadata.getPatient().getPersonId().getId())
        .description(description)
        .issuerName(metadata.getIssuedBy().getFullName())
        .issuerQualifications(issuerQualifications(issuer))
        .issuingUnit(unit.getUnitName())
        .unitInformation(unitInformation(unit))
        .leftMarginText(texts.leftMarginText())
        .draftAlertText(texts.draftAlertText())
        .revoked(PrintSupport.isRevoked(request))
        .watermarkText(
            Optional.ofNullable(PrintSupport.watermark(request))
                .map(PdfWatermark::text)
                .orElse(null))
        .build();
  }

  /**
   * The issuer's befattningar by their klartext, then their specialiteter, each in the issuer's
   * order and left out when blank; none without an issuer.
   */
  private static List<String> issuerQualifications(HoSPersonal issuer) {
    if (issuer == null) {
      return List.of();
    }
    return Stream.concat(
            issuer.getBefattningsKoder().stream().map(PaTitle::getKlartext),
            issuer.getSpecialiteter().stream())
        .filter(StringUtils::isNotBlank)
        .toList();
  }

  /** The address, the zip code and city, and the phone number, each left out when blank. */
  private static List<String> unitInformation(Unit unit) {
    final var zipCodeAndCity =
        Stream.of(unit.getZipCode(), unit.getCity())
            .filter(StringUtils::isNotBlank)
            .collect(Collectors.joining(" "));
    return Stream.of(unit.getAddress(), zipCodeAndCity, unit.getPhoneNumber())
        .filter(StringUtils::isNotBlank)
        .toList();
  }
}
