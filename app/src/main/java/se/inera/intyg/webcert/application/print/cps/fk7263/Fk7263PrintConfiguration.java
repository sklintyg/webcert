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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import se.inera.intyg.common.fk7263.support.Fk7263EntryPoint;
import se.inera.intyg.common.support.modules.registry.IntygModuleRegistry;
import se.inera.intyg.common.support.modules.support.facade.TypeAheadProvider;
import se.inera.intyg.webcert.application.config.dynamiclink.service.DynamicLinkService;
import se.inera.intyg.webcert.application.print.cps.CertificateModelReader;
import se.inera.intyg.webcert.application.print.cps.CpsCertificatePrint;
import se.inera.intyg.webcert.application.print.cps.general.CommonCertificateGeneralPrint;
import se.inera.intyg.webcert.application.print.cps.general.CommonCertificateGeneralPrint.LastPageText;
import se.inera.intyg.webcert.application.print.cps.general.GeneralPrintTexts;
import se.inera.intyg.webcert.application.print.cps.port.CpsIntegration;

/**
 * Registers FK7263 ({@code fk7263}) text version 1.0, its only one, for CPS's general flow as a
 * {@link CommonCertificateGeneralPrint} bean. It is active from {@code
 * certificateprintservice.fk7263.v1_0.active.from}, which has no default: Webcert does not start
 * without it. fk7263's module has no texts to read, so the last page's text is the fixed text of
 * {@link Fk7263EntryPoint#MODULE_DETAILED_DESCRIPTION}. The print is wrapped in an {@link
 * Fk7263CpsPrint}, which folds the fields as intygstjänst holds them before the general print reads
 * the model.
 */
@Configuration(proxyBeanMethods = false)
public class Fk7263PrintConfiguration {

  @Bean
  public CpsCertificatePrint fk7263V10Print(
      @Value("${certificateprintservice.fk7263.v1_0.active.from}") LocalDateTime activeFrom,
      IntygModuleRegistry moduleRegistry,
      TypeAheadProvider typeAheadProvider,
      CertificateModelReader reader,
      CpsIntegration cpsIntegration,
      DynamicLinkService dynamicLinkService) {
    return new Fk7263CpsPrint(
        new CommonCertificateGeneralPrint(
            new CommonCertificateGeneralPrint.Definition(
                Fk7263EntryPoint.MODULE_ID,
                "1.0",
                Fk7263Recipient.FORSAKRINGSKASSAN,
                new LastPageText.Fixed(Fk7263EntryPoint.MODULE_DETAILED_DESCRIPTION),
                activeFrom,
                GeneralPrintTexts.NONE,
                null),
            moduleRegistry,
            typeAheadProvider,
            reader,
            cpsIntegration,
            dynamicLinkService));
  }
}
