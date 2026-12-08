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
package se.inera.intyg.webcert.application.print.cps;

import static se.inera.intyg.webcert.application.print.cps.PrintConstants.CHECKED;
import static se.inera.intyg.webcert.application.print.cps.PrintConstants.CODE_BOXES;
import static se.inera.intyg.webcert.application.print.cps.PrintConstants.FILENAME_DATE;
import static se.inera.intyg.webcert.application.print.cps.PrintConstants.LIST_SEPARATOR;
import static se.inera.intyg.webcert.application.print.cps.PrintConstants.MARGIN_FORMAT;
import static se.inera.intyg.webcert.application.print.cps.PrintConstants.MOTIVERING_PREFIX_LUAE;
import static se.inera.intyg.webcert.application.print.cps.PrintConstants.NO;
import static se.inera.intyg.webcert.application.print.cps.PrintConstants.ORIGIN_MINA_INTYG;
import static se.inera.intyg.webcert.application.print.cps.PrintConstants.ORIGIN_WEBCERT;
import static se.inera.intyg.webcert.application.print.cps.PrintConstants.PRINTED_FROM;
import static se.inera.intyg.webcert.application.print.cps.PrintConstants.SIGNING_DATE_FORMAT;
import static se.inera.intyg.webcert.application.print.cps.PrintConstants.UNANSWERED;
import static se.inera.intyg.webcert.application.print.cps.PrintConstants.UNCHECKED;
import static se.inera.intyg.webcert.application.print.cps.PrintConstants.WATERMARK_DRAFT;
import static se.inera.intyg.webcert.application.print.cps.PrintConstants.WATERMARK_LOCKED;
import static se.inera.intyg.webcert.application.print.cps.PrintConstants.WATERMARK_REVOKED;
import static se.inera.intyg.webcert.application.print.cps.PrintConstants.YES;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import se.inera.intyg.common.fkparent.model.internal.Diagnos;
import se.inera.intyg.common.fkparent.model.internal.Underlag;
import se.inera.intyg.common.support.model.CertificateState;
import se.inera.intyg.common.support.model.InternalDate;
import se.inera.intyg.common.support.model.Status;
import se.inera.intyg.common.support.model.UtkastStatus;
import se.inera.intyg.common.support.model.common.internal.GrundData;
import se.inera.intyg.common.support.model.common.internal.HoSPersonal;
import se.inera.intyg.common.support.model.common.internal.Vardenhet;
import se.inera.intyg.common.support.modules.support.ApplicationOrigin;
import se.inera.intyg.webcert.application.print.api.PrintException;
import se.inera.intyg.webcert.application.print.api.PrintRequest;
import se.inera.intyg.webcert.application.print.cps.port.PdfField;
import se.inera.intyg.webcert.application.print.cps.port.PdfFieldOverflow;
import se.inera.intyg.webcert.application.print.cps.port.PdfWatermark;

/** Status, resource, section and signature rules shared by CPS certificate prints. */
public final class PrintSupport {

  private PrintSupport() {}

  public static boolean isSigned(PrintRequest request) {
    final boolean locked = request.utkastStatus() == UtkastStatus.DRAFT_LOCKED;
    final boolean draft = UtkastStatus.getDraftStatuses().contains(request.utkastStatus());
    return !draft && !locked;
  }

  public static PdfWatermark watermark(PrintRequest request) {
    if (request.utkastStatus() == UtkastStatus.DRAFT_LOCKED) {
      return new PdfWatermark(WATERMARK_LOCKED);
    }
    if (UtkastStatus.getDraftStatuses().contains(request.utkastStatus())) {
      return new PdfWatermark(WATERMARK_DRAFT);
    }
    if (isRevoked(request)) {
      return new PdfWatermark(WATERMARK_REVOKED);
    }
    return null;
  }

  public static boolean isSentTo(PrintRequest request, String recipientId) {
    return request.statuses() != null
        && request.statuses().stream().anyMatch(status -> isSentTo(status, recipientId));
  }

  /** The time of the first {@code SENT} status to the recipient, null when there is none. */
  public static LocalDateTime sentDate(PrintRequest request, String recipientId) {
    if (request.statuses() == null) {
      return null;
    }
    return request.statuses().stream()
        .filter(status -> isSentTo(status, recipientId))
        .findFirst()
        .map(Status::getTimestamp)
        .orElse(null);
  }

  public static String rightMarginText(PrintRequest request, String certificateId) {
    if (!isSigned(request)) {
      return null;
    }
    return MARGIN_FORMAT.formatted(certificateId, PRINTED_FROM + originName(request.origin()));
  }

  /** The name a print gives the application it was made from; an origin with none fails it. */
  public static String originName(ApplicationOrigin origin) {
    if (origin == ApplicationOrigin.WEBCERT) {
      return ORIGIN_WEBCERT;
    }
    if (origin == ApplicationOrigin.MINA_INTYG) {
      return ORIGIN_MINA_INTYG;
    }
    throw new PrintException("Unknown application origin " + origin, null);
  }

  public static String loadTemplate(String path) {
    return Base64.getEncoder().encodeToString(loadResource(path));
  }

  public static byte[] loadResource(String path) {
    try (InputStream in = PrintSupport.class.getResourceAsStream(path)) {
      if (in == null) {
        throw new IllegalStateException("CPS resource missing from classpath: " + path);
      }
      return in.readAllBytes();
    } catch (IOException e) {
      throw new IllegalStateException("Could not read CPS resource " + path, e);
    }
  }

  public static String filename(String prefix) {
    return prefix + "_" + LocalDateTime.now(ZoneId.systemDefault()).format(FILENAME_DATE) + ".pdf";
  }

  public static boolean isRevoked(PrintRequest request) {
    return request.statuses() != null
        && request.statuses().stream()
            .anyMatch(status -> status.getType() == CertificateState.CANCELLED);
  }

  /**
   * Puts a form's signature section into its field map, at the form's IDs: the signing date, the
   * signer's name, befattningar, specialiteter and HSA-id, the arbetsplatskod and the care unit. A
   * draft, locked included, blanks the signer and the arbetsplatskod and keeps the signing date and
   * the care unit.
   */
  public static void putSignature(
      Map<String, PdfField> fields,
      SignatureFields ids,
      GrundData grundData,
      UtkastStatus utkastStatus) {
    final boolean draft = isDraft(utkastStatus);
    final HoSPersonal signer = grundData.getSkapadAv();
    final Vardenhet careUnit = signer.getVardenhet();
    fields.put(ids.signingDate(), field(signingDate(grundData.getSigneringsdatum())));
    fields.put(ids.signerName(), field(draft ? "" : nullSafe(signer.getFullstandigtNamn())));
    fields.put(
        ids.jobTitles(),
        field(draft ? "" : String.join(LIST_SEPARATOR, signer.getBefattningarAsCode())));
    fields.put(
        ids.specialities(),
        field(draft ? "" : String.join(LIST_SEPARATOR, signer.getSpecialiteter())));
    fields.put(ids.hsaId(), field(draft ? "" : nullSafe(signer.getPersonId())));
    fields.put(ids.workplaceCode(), field(draft ? "" : nullSafe(careUnit.getArbetsplatsKod())));
    fields.put(ids.careUnit(), verbatimField(careUnitText(careUnit)));
  }

  /** The value, or an empty string for null. */
  public static String nullSafe(String value) {
    return value == null ? "" : value;
  }

  // common's FkBasePdfDefinitionBuilder.nullSafeString(InternalDate).
  /** The date's text, or an empty string for null. */
  public static String date(InternalDate date) {
    return date == null ? "" : nullSafe(date.getDate());
  }

  /** A field the print service may fit to its box. */
  public static PdfField field(String value) {
    return PdfField.builder().value(value).build();
  }

  /** A value already laid out here, which the print service must not reflow or truncate. */
  public static PdfField verbatimField(String value) {
    return PdfField.builder().value(value).skipTextFitting(true).build();
  }

  // As common's FkCheckbox, ticked when the basis's date is set.
  /** A checkbox, ticked for a date and unticked for null. */
  public static PdfField checkbox(InternalDate date) {
    return field(date == null ? UNCHECKED : CHECKED);
  }

  // CPS measures the fit against the box itself and overflows what does not fit.
  /** A free-text field that overflows to the form's continuation field under its question. */
  public static PdfField freeText(String value, String overflowFieldId, String label) {
    return PdfField.builder()
        .value(value)
        .overflow(new PdfFieldOverflow(overflowFieldId, label))
        .build();
  }

  /**
   * The field IDs of one of a form's underlag rows, which {@link PrintSupport#putUnderlag} fills.
   *
   * @param type the underlag's type, an editable combo box
   * @param date the underlag's date
   * @param source where the underlag can be obtained
   */
  public record UnderlagRowFields(String type, String date, String source) {}

  /**
   * The field IDs of one of a form's diagnosis rows, which {@link PrintSupport#putDiagnoses} fills.
   *
   * @param description the diagnosis's description
   * @param codeBoxes the {@link PrintConstants#CODE_BOXES} boxes of its code, one character each
   */
  public record DiagnosisRowFields(String description, List<String> codeBoxes) {

    public DiagnosisRowFields {
      codeBoxes = List.copyOf(codeBoxes);
    }

    /**
     * A row on the page whose IDs start with {@code pagePrefix}: its description, and its code
     * boxes from {@code flt_txtDiaKod<firstBox>[0]} on, as the FK forms name them.
     */
    public static DiagnosisRowFields of(String pagePrefix, String description, int firstBox) {
      final List<String> codeBoxes = new ArrayList<>();
      for (int box = firstBox; box < firstBox + CODE_BOXES; box++) {
        codeBoxes.add(pagePrefix + "flt_txtDiaKod" + box + "[0]");
      }
      return new DiagnosisRowFields(pagePrefix + description, codeBoxes);
    }
  }

  /**
   * Puts a form's underlag section into its field map: the Ja/Nej radio at {@code finnsId}, then
   * the type, date and source of each of the form's {@code rows}. The type is sent as its label:
   * the forms' type boxes are editable and print the value as written. Underlag past the form's
   * rows is not printed, as in common.
   */
  public static void putUnderlag(
      Map<String, PdfField> fields,
      String finnsId,
      List<UnderlagRowFields> rows,
      Boolean underlagFinns,
      List<Underlag> underlag) {
    fields.put(finnsId, field(yesNo(underlagFinns)));
    for (int row = 0; row < rows.size(); row++) {
      final Underlag item = row < underlag.size() ? underlag.get(row) : null;
      putUnderlagRow(fields, rows.get(row), item);
    }
  }

  /**
   * Puts a form's diagnosis rows into its field map: the description, then the code one character
   * per box, for each of the form's {@code rows}. Diagnoses past the form's rows are not printed,
   * as in common's safeGetDiagnos; a code longer than the boxes fails the print, as in common's
   * FkDiagnosKodField.
   */
  public static void putDiagnoses(
      Map<String, PdfField> fields, List<DiagnosisRowFields> rows, List<Diagnos> diagnoser) {
    for (int row = 0; row < rows.size(); row++) {
      final Diagnos item = row < diagnoser.size() ? diagnoser.get(row) : null;
      putDiagnosisRow(fields, rows.get(row), item);
    }
  }

  // common's LuaefsPdfDefinitionBuilder and LuaenaPdfDefinitionBuilder, which test each part with
  // isNullOrEmpty, so a part of spaces is printed.
  /**
   * Övrigt as {@code luae_fs} and {@code luae_na} print it: övrigt and a blank line, then the
   * motivering after {@link PrintConstants#MOTIVERING_PREFIX_LUAE}, each only when set.
   */
  public static String luaeOvrigt(String ovrigt, String motivering) {
    final StringBuilder text = new StringBuilder();
    if (!nullSafe(ovrigt).isEmpty()) {
      text.append(ovrigt).append("\n\n");
    }
    if (!nullSafe(motivering).isEmpty()) {
      text.append(MOTIVERING_PREFIX_LUAE).append(motivering);
    }
    return text.toString();
  }

  // As common's pair of FkCheckboxes for Ja and Nej: only TRUE ticks Ja, only FALSE ticks Nej.
  /** The value of a Ja/Nej radio group for an answer: Ja, Nej, or neither for null. */
  public static String yesNo(Boolean answer) {
    if (answer == null) {
      return UNANSWERED;
    }
    return answer ? YES : NO;
  }

  private static void putUnderlagRow(
      Map<String, PdfField> fields, UnderlagRowFields ids, Underlag item) {
    fields.put(
        ids.type(), field(item == null || item.getTyp() == null ? "" : item.getTyp().getLabel()));
    fields.put(ids.date(), field(item == null ? "" : date(item.getDatum())));
    fields.put(ids.source(), field(item == null ? "" : nullSafe(item.getHamtasFran())));
  }

  private static void putDiagnosisRow(
      Map<String, PdfField> fields, DiagnosisRowFields ids, Diagnos item) {
    fields.put(
        ids.description(), field(item == null ? "" : nullSafe(item.getDiagnosBeskrivning())));
    final String code = item == null ? "" : nullSafe(item.getDiagnosKod());
    if (code.length() > CODE_BOXES) {
      throw new PrintException(
          "Diagnosis code of length "
              + code.length()
              + " exceeds the form's "
              + CODE_BOXES
              + " boxes",
          new IllegalArgumentException("diagnosKod length " + code.length()));
    }
    // The raw code, one character per box, as common's FkDiagnosKodField.
    for (int box = 0; box < CODE_BOXES; box++) {
      fields.put(
          ids.codeBoxes().get(box),
          field(box < code.length() ? String.valueOf(code.charAt(box)) : ""));
    }
  }

  // As common's clearSkapadAvForUtkast: a draft prints no signer.
  private static boolean isDraft(UtkastStatus utkastStatus) {
    return UtkastStatus.getDraftStatuses().contains(utkastStatus);
  }

  private static String signingDate(LocalDateTime signeringsdatum) {
    return signeringsdatum == null ? "" : signeringsdatum.format(SIGNING_DATE_FORMAT);
  }

  // Matches certificate-service's UnitContactInformationPdfFieldsProvider contact layout.
  private static String careUnitText(Vardenhet careUnit) {
    final String address =
        nullSafe(careUnit.getPostadress())
            + ", "
            + nullSafe(careUnit.getPostnummer())
            + " "
            + nullSafe(careUnit.getPostort());
    final StringBuilder text =
        new StringBuilder(nullSafe(careUnit.getEnhetsnamn())).append('\n').append(address);
    final String phoneNumber = nullSafe(careUnit.getTelefonnummer());
    if (!phoneNumber.isEmpty()) {
      text.append('\n').append("Telefon: ").append(phoneNumber);
    }
    return text.toString();
  }

  private static boolean isSentTo(Status status, String recipientId) {
    return status.getType() == CertificateState.SENT && recipientId.equals(status.getTarget());
  }
}
