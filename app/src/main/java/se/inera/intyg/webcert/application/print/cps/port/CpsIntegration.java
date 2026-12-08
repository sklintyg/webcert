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
package se.inera.intyg.webcert.application.print.cps.port;

/**
 * Port for printing a {@link CpsPrintRequest} or a {@link GeneralPrintJob} as a PDF. Implemented by
 * the {@code integration-certificate-print-service} module, which depends on this module — not the
 * other way around.
 */
public interface CpsIntegration {

  /**
   * Prints the job as a PDF through CPS's custom flow.
   *
   * @throws se.inera.intyg.webcert.application.print.api.PrintException if CPS could not produce
   *     the PDF
   */
  byte[] print(CpsPrintRequest job);

  /**
   * Prints the job as a PDF through CPS's general flow.
   *
   * @throws se.inera.intyg.webcert.application.print.api.PrintException if CPS could not produce
   *     the PDF
   */
  byte[] printGeneral(GeneralPrintJob job);
}
