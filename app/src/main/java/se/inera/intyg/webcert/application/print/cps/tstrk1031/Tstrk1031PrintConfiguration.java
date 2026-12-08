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
package se.inera.intyg.webcert.application.print.cps.tstrk1031;

import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import se.inera.intyg.common.support.modules.registry.IntygModuleRegistry;
import se.inera.intyg.common.support.modules.support.facade.TypeAheadProvider;
import se.inera.intyg.common.ts_diabetes.support.TsDiabetesEntryPoint;
import se.inera.intyg.webcert.application.config.dynamiclink.service.DynamicLinkService;
import se.inera.intyg.webcert.application.print.cps.CertificateModelReader;
import se.inera.intyg.webcert.application.print.cps.CpsCertificatePrint;
import se.inera.intyg.webcert.application.print.cps.general.CommonCertificateGeneralPrint;
import se.inera.intyg.webcert.application.print.cps.general.CommonCertificateGeneralPrint.LastPageText;
import se.inera.intyg.webcert.application.print.cps.general.GeneralPrintTexts;
import se.inera.intyg.webcert.application.print.cps.port.CpsIntegration;

/**
 * Registers TSTRK1031 ({@code ts-diabetes}) text versions 2.6, 2.8, 3.0, 4.0, 4.1 and 4.2 for CPS's
 * general flow, one {@link CommonCertificateGeneralPrint} bean per version. Each is active from its
 * own property {@code certificateprintservice.tstrk1031.v<major>_<minor>.active.from}, which has no
 * default: Webcert does not start without it.
 */
@Configuration(proxyBeanMethods = false)
public class Tstrk1031PrintConfiguration {

  @Bean
  public CpsCertificatePrint tstrk1031V26Print(
      @Value("${certificateprintservice.tstrk1031.v2_6.active.from}") LocalDateTime activeFrom,
      IntygModuleRegistry moduleRegistry,
      TypeAheadProvider typeAheadProvider,
      CertificateModelReader reader,
      CpsIntegration cpsIntegration,
      DynamicLinkService dynamicLinkService) {
    return print(
        "2.6",
        activeFrom,
        moduleRegistry,
        typeAheadProvider,
        reader,
        cpsIntegration,
        dynamicLinkService);
  }

  @Bean
  public CpsCertificatePrint tstrk1031V28Print(
      @Value("${certificateprintservice.tstrk1031.v2_8.active.from}") LocalDateTime activeFrom,
      IntygModuleRegistry moduleRegistry,
      TypeAheadProvider typeAheadProvider,
      CertificateModelReader reader,
      CpsIntegration cpsIntegration,
      DynamicLinkService dynamicLinkService) {
    return print(
        "2.8",
        activeFrom,
        moduleRegistry,
        typeAheadProvider,
        reader,
        cpsIntegration,
        dynamicLinkService);
  }

  @Bean
  public CpsCertificatePrint tstrk1031V30Print(
      @Value("${certificateprintservice.tstrk1031.v3_0.active.from}") LocalDateTime activeFrom,
      IntygModuleRegistry moduleRegistry,
      TypeAheadProvider typeAheadProvider,
      CertificateModelReader reader,
      CpsIntegration cpsIntegration,
      DynamicLinkService dynamicLinkService) {
    return print(
        "3.0",
        activeFrom,
        moduleRegistry,
        typeAheadProvider,
        reader,
        cpsIntegration,
        dynamicLinkService);
  }

  @Bean
  public CpsCertificatePrint tstrk1031V40Print(
      @Value("${certificateprintservice.tstrk1031.v4_0.active.from}") LocalDateTime activeFrom,
      IntygModuleRegistry moduleRegistry,
      TypeAheadProvider typeAheadProvider,
      CertificateModelReader reader,
      CpsIntegration cpsIntegration,
      DynamicLinkService dynamicLinkService) {
    return print(
        "4.0",
        activeFrom,
        moduleRegistry,
        typeAheadProvider,
        reader,
        cpsIntegration,
        dynamicLinkService);
  }

  @Bean
  public CpsCertificatePrint tstrk1031V41Print(
      @Value("${certificateprintservice.tstrk1031.v4_1.active.from}") LocalDateTime activeFrom,
      IntygModuleRegistry moduleRegistry,
      TypeAheadProvider typeAheadProvider,
      CertificateModelReader reader,
      CpsIntegration cpsIntegration,
      DynamicLinkService dynamicLinkService) {
    return print(
        "4.1",
        activeFrom,
        moduleRegistry,
        typeAheadProvider,
        reader,
        cpsIntegration,
        dynamicLinkService);
  }

  @Bean
  public CpsCertificatePrint tstrk1031V42Print(
      @Value("${certificateprintservice.tstrk1031.v4_2.active.from}") LocalDateTime activeFrom,
      IntygModuleRegistry moduleRegistry,
      TypeAheadProvider typeAheadProvider,
      CertificateModelReader reader,
      CpsIntegration cpsIntegration,
      DynamicLinkService dynamicLinkService) {
    return print(
        "4.2",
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
            TsDiabetesEntryPoint.MODULE_ID,
            version,
            Tstrk1031Recipient.TRANSPORTSTYRELSEN,
            new LastPageText.Key(TsDiabetesEntryPoint.DESCRIPTION_TEXT_KEY),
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
