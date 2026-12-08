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
package se.inera.intyg.webcert.application.print.cps.ag114;

import java.time.LocalDateTime;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import se.inera.intyg.common.ag114.support.Ag114EntryPoint;
import se.inera.intyg.common.support.modules.registry.IntygModuleRegistry;
import se.inera.intyg.common.support.modules.support.facade.TypeAheadProvider;
import se.inera.intyg.webcert.application.config.dynamiclink.service.DynamicLinkService;
import se.inera.intyg.webcert.application.print.cps.CertificateModelReader;
import se.inera.intyg.webcert.application.print.cps.CpsCertificatePrint;
import se.inera.intyg.webcert.application.print.cps.general.CommonCertificateGeneralPrint;
import se.inera.intyg.webcert.application.print.cps.general.CommonCertificateGeneralPrint.Definition;
import se.inera.intyg.webcert.application.print.cps.general.CommonCertificateGeneralPrint.EmployerCopy;
import se.inera.intyg.webcert.application.print.cps.general.CommonCertificateGeneralPrint.LastPageText;
import se.inera.intyg.webcert.application.print.cps.general.GeneralPrintTexts;
import se.inera.intyg.webcert.application.print.cps.port.CpsIntegration;

/**
 * Registers AG1-14 ({@code ag114}) text version 1.0 for CPS's general flow, as one {@link
 * CommonCertificateGeneralPrint} bean, active from the property {@code
 * certificateprintservice.ag114.v1_0.active.from}, which has no default: Webcert does not start
 * without it. It prints with certificate-service's AG1-14 texts: its left margin, which names the
 * recipient's id, and "arbetsgivaren" in a draft's alert. Its employer copy prints the diagnoses
 * ({@code diagnoser}, question 4) and whether the patient wishes to share them ({@code
 * onskarFormedlaDiagnos}, question 3) as "På patientens begäran uppges inte diagnos" when the
 * request names them.
 */
@Configuration(proxyBeanMethods = false)
public class Ag114PrintConfiguration {

  /** {@code common}'s key of AG1-14's description, the text of the last page. */
  static final String LAST_PAGE_TEXT_KEY = "FRM_1.RBK";

  @Bean
  public CpsCertificatePrint ag114V10Print(
      @Value("${certificateprintservice.ag114.v1_0.active.from}") LocalDateTime activeFrom,
      IntygModuleRegistry moduleRegistry,
      TypeAheadProvider typeAheadProvider,
      CertificateModelReader reader,
      CpsIntegration cpsIntegration,
      DynamicLinkService dynamicLinkService) {
    return new CommonCertificateGeneralPrint(
        definition(activeFrom),
        moduleRegistry,
        typeAheadProvider,
        reader,
        cpsIntegration,
        dynamicLinkService);
  }

  static Definition definition(LocalDateTime activeFrom) {
    return new Definition(
        Ag114EntryPoint.MODULE_ID,
        "1.0",
        Ag114Recipient.SKR,
        new LastPageText.Key(LAST_PAGE_TEXT_KEY),
        activeFrom,
        new GeneralPrintTexts("%s %s %s - Fastställd av %s", "arbetsgivaren"),
        new EmployerCopy(
            Map.of("diagnoser", "4", "onskarFormedlaDiagnos", "3"),
            "På patientens begäran uppges inte diagnos"));
  }
}
