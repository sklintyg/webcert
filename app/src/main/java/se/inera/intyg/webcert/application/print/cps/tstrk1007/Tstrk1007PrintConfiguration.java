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
package se.inera.intyg.webcert.application.print.cps.tstrk1007;

import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import se.inera.intyg.common.support.modules.registry.IntygModuleRegistry;
import se.inera.intyg.common.support.modules.support.facade.TypeAheadProvider;
import se.inera.intyg.common.ts_bas.support.TsBasEntryPoint;
import se.inera.intyg.webcert.application.config.dynamiclink.service.DynamicLinkService;
import se.inera.intyg.webcert.application.print.cps.CertificateModelReader;
import se.inera.intyg.webcert.application.print.cps.CpsCertificatePrint;
import se.inera.intyg.webcert.application.print.cps.general.CommonCertificateGeneralPrint;
import se.inera.intyg.webcert.application.print.cps.general.CommonCertificateGeneralPrint.LastPageText;
import se.inera.intyg.webcert.application.print.cps.general.GeneralPrintTexts;
import se.inera.intyg.webcert.application.print.cps.port.CpsIntegration;

/**
 * Registers TSTRK1007 ({@code ts-bas}) text versions 6.7, 6.8 and 7.0 for CPS's general flow, one
 * {@link CommonCertificateGeneralPrint} bean per version. Each is active from its own property
 * {@code certificateprintservice.tstrk1007.v<major>_<minor>.active.from}, which has no default:
 * Webcert does not start without it.
 */
@Configuration(proxyBeanMethods = false)
public class Tstrk1007PrintConfiguration {

  @Bean
  public CpsCertificatePrint tstrk1007V67Print(
      @Value("${certificateprintservice.tstrk1007.v6_7.active.from}") LocalDateTime activeFrom,
      IntygModuleRegistry moduleRegistry,
      TypeAheadProvider typeAheadProvider,
      CertificateModelReader reader,
      CpsIntegration cpsIntegration,
      DynamicLinkService dynamicLinkService) {
    return print(
        "6.7",
        activeFrom,
        moduleRegistry,
        typeAheadProvider,
        reader,
        cpsIntegration,
        dynamicLinkService);
  }

  @Bean
  public CpsCertificatePrint tstrk1007V68Print(
      @Value("${certificateprintservice.tstrk1007.v6_8.active.from}") LocalDateTime activeFrom,
      IntygModuleRegistry moduleRegistry,
      TypeAheadProvider typeAheadProvider,
      CertificateModelReader reader,
      CpsIntegration cpsIntegration,
      DynamicLinkService dynamicLinkService) {
    return print(
        "6.8",
        activeFrom,
        moduleRegistry,
        typeAheadProvider,
        reader,
        cpsIntegration,
        dynamicLinkService);
  }

  @Bean
  public CpsCertificatePrint tstrk1007V70Print(
      @Value("${certificateprintservice.tstrk1007.v7_0.active.from}") LocalDateTime activeFrom,
      IntygModuleRegistry moduleRegistry,
      TypeAheadProvider typeAheadProvider,
      CertificateModelReader reader,
      CpsIntegration cpsIntegration,
      DynamicLinkService dynamicLinkService) {
    return print(
        "7.0",
        activeFrom,
        moduleRegistry,
        typeAheadProvider,
        reader,
        cpsIntegration,
        dynamicLinkService);
  }

  private static CommonCertificateGeneralPrint print(
      String version,
      LocalDateTime activeFrom,
      IntygModuleRegistry moduleRegistry,
      TypeAheadProvider typeAheadProvider,
      CertificateModelReader reader,
      CpsIntegration cpsIntegration,
      DynamicLinkService dynamicLinkService) {
    return new CommonCertificateGeneralPrint(
        new CommonCertificateGeneralPrint.Definition(
            TsBasEntryPoint.MODULE_ID,
            version,
            Tstrk1007Recipient.TRANSPORTSTYRELSEN,
            new LastPageText.Key(TsBasEntryPoint.DESCRIPTION_TEXT_KEY),
            activeFrom,
            GeneralPrintTexts.NONE,
            null),
        moduleRegistry,
        typeAheadProvider,
        reader,
        cpsIntegration,
        dynamicLinkService);
  }
}
