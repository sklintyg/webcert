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
package se.inera.intyg.webcert.application.print.cps.fk7263;

import java.time.LocalDateTime;
import java.util.Optional;
import se.inera.ifv.insuranceprocess.healthreporting.mu7263.v3.MedicinsktTillstandType;
import se.inera.intyg.common.fk7263.model.converter.InternalToTransport;
import se.inera.intyg.common.fk7263.model.internal.Fk7263Utlatande;
import se.inera.intyg.common.support.model.converter.util.ConverterException;
import se.inera.intyg.common.util.integration.json.CustomObjectMapper;
import se.inera.intyg.webcert.application.print.api.PrintException;
import se.inera.intyg.webcert.application.print.api.PrintRequest;
import se.inera.intyg.webcert.application.print.api.PrintResult;
import se.inera.intyg.webcert.application.print.cps.CpsCertificatePrint;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

/**
 * Prints FK7263 through CPS's general flow with its fields folded as intygstjänst holds them.
 * RegisterMedicalCertificate, the contract Webcert stores a signed FK7263 in intygstjänst with, has
 * no elements for several fields, so {@code common}'s {@link InternalToTransport} folds their text
 * into others: 4b, 8b and 10 into field 13 ({@code kommentar}), and diagnosis description 1,
 * samsjuklighet and the bidiagnoses into field 2 ({@code diagnosBeskrivning}).
 *
 * <p>Webcert prints a signed certificate from intygstjänst's copy, folded at signing, and Mina
 * intyg from Webcert's own copy, which is not. This print folds the model by the same rules,
 * through {@link InternalToTransport} itself, before the general print reads it. A folded copy
 * folds to itself, so both copies print the same text, and nothing that has no question in the
 * print (8b, the bidiagnoses, samsjuklighet) is left out of it.
 */
public final class Fk7263CpsPrint implements CpsCertificatePrint {

  private static final ObjectMapper OBJECT_MAPPER = new CustomObjectMapper();

  private final CpsCertificatePrint generalPrint;

  public Fk7263CpsPrint(CpsCertificatePrint generalPrint) {
    this.generalPrint = generalPrint;
  }

  @Override
  public String certificateType() {
    return generalPrint.certificateType();
  }

  @Override
  public String version() {
    return generalPrint.version();
  }

  @Override
  public boolean active(LocalDateTime now) {
    return generalPrint.active(now);
  }

  @Override
  public PrintResult print(PrintRequest request) {
    return generalPrint.print(
        new PrintRequest(
            request.certificateType(),
            request.version(),
            foldFields(request.jsonModel()),
            request.statuses(),
            request.origin(),
            request.utkastStatus(),
            request.employerCopy(),
            request.optionalFields()));
  }

  /**
   * The internal model with field 13 and field 2 as {@link InternalToTransport} writes them, and
   * the fields folded into them, or left out by it, cleared.
   */
  static String foldFields(String jsonModel) {
    try {
      final var utlatande = OBJECT_MAPPER.readValue(jsonModel, Fk7263Utlatande.class);
      final var transport = InternalToTransport.getJaxbObject(utlatande).getLakarutlatande();

      utlatande.setKommentar(transport.getKommentar());
      utlatande.setAnnanReferensBeskrivning(null);
      utlatande.setNedsattMed25Beskrivning(null);
      utlatande.setNedsattMed50Beskrivning(null);
      utlatande.setNedsattMed75Beskrivning(null);
      utlatande.setArbetsformagaPrognosGarInteAttBedomaBeskrivning(null);

      utlatande.setDiagnosBeskrivning(
          Optional.ofNullable(transport.getMedicinsktTillstand())
              .map(MedicinsktTillstandType::getBeskrivning)
              .orElse(null));
      utlatande.setDiagnosBeskrivning1(null);
      utlatande.setSamsjuklighet(null);
      utlatande.setDiagnosKod2(null);
      utlatande.setDiagnosKodsystem2(null);
      utlatande.setDiagnosBeskrivning2(null);
      utlatande.setDiagnosKod3(null);
      utlatande.setDiagnosKodsystem3(null);
      utlatande.setDiagnosBeskrivning3(null);

      return OBJECT_MAPPER.writeValueAsString(utlatande);
    } catch (JacksonException | ConverterException e) {
      throw new PrintException("Could not fold the fields of an fk7263 certificate", e);
    }
  }
}
