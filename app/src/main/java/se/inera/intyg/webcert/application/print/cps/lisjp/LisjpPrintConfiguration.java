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
package se.inera.intyg.webcert.application.print.cps.lisjp;

import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import se.inera.intyg.common.lisjp.support.LisjpEntryPoint;
import se.inera.intyg.common.support.modules.registry.IntygModuleRegistry;
import se.inera.intyg.common.support.modules.support.facade.TypeAheadProvider;
import se.inera.intyg.webcert.application.config.dynamiclink.service.DynamicLinkService;
import se.inera.intyg.webcert.application.print.cps.CertificateModelReader;
import se.inera.intyg.webcert.application.print.cps.CpsCertificatePrint;
import se.inera.intyg.webcert.application.print.cps.general.CommonCertificateGeneralPrint;
import se.inera.intyg.webcert.application.print.cps.general.CommonCertificateGeneralPrint.Definition;
import se.inera.intyg.webcert.application.print.cps.general.CommonCertificateGeneralPrint.LastPageText;
import se.inera.intyg.webcert.application.print.cps.general.GeneralPrintTexts;
import se.inera.intyg.webcert.application.print.cps.port.CpsIntegration;

/**
 * Registers LISJP ({@code lisjp}) text versions 1.0, 1.1, 1.2 and 1.3 for CPS's general flow, one
 * {@link CommonCertificateGeneralPrint} bean per version. Each is active from its own property
 * {@code certificateprintservice.lisjp.v<major>_<minor>.active.from}, which has no default: Webcert
 * does not start without it. LISJP's last page carries a fixed text, the same for every version,
 * because no key in LISJP's texts holds it. It prints with certificate-print-service's own left
 * margin and draft alert, and has no employer copy: one fails the print.
 *
 * <p>Every version prints through a {@link LisjpCpsIntegration} wrapped around the {@link
 * CpsIntegration} it is given, which prints two questions as {@code common}'s print did: the
 * motivations {@code 1.2} and {@code 32.1} in Övriga upplysningar {@code 25}, each after its prefix
 * in a paragraph of its own and not under its own question, and the prognosis time period {@code
 * 39.1} in days. Only these beans are given the wrapper, so no other certificate type's print
 * passes through it.
 */
@Configuration(proxyBeanMethods = false)
public class LisjpPrintConfiguration {

  /**
   * The text on LISJP's last page: the first paragraph of FK7804 2.0's description in
   * certificate-service ({@code CertificateModelFactoryFK7804.DESCRIPTION}), without that one's
   * {@code <b>} markup.
   */
  private static final String LAST_PAGE_TEXT =
      "Vad är sjukpenning?\n"
          + "Sjukpenning är en ersättning för personer som arbetar i Sverige och har en nedsatt"
          + " arbetsförmåga på grund av sjukdom. Beroende på hur mycket arbetsförmågan är nedsatt"
          + " kan man få en fjärdedels, halv, tre fjärdedels eller hel sjukpenning.";

  @Bean
  public CpsCertificatePrint lisjpV10Print(
      @Value("${certificateprintservice.lisjp.v1_0.active.from}") LocalDateTime activeFrom,
      IntygModuleRegistry moduleRegistry,
      TypeAheadProvider typeAheadProvider,
      CertificateModelReader reader,
      CpsIntegration cpsIntegration,
      DynamicLinkService dynamicLinkService) {
    return print(
        "1.0",
        activeFrom,
        moduleRegistry,
        typeAheadProvider,
        reader,
        cpsIntegration,
        dynamicLinkService);
  }

  @Bean
  public CpsCertificatePrint lisjpV11Print(
      @Value("${certificateprintservice.lisjp.v1_1.active.from}") LocalDateTime activeFrom,
      IntygModuleRegistry moduleRegistry,
      TypeAheadProvider typeAheadProvider,
      CertificateModelReader reader,
      CpsIntegration cpsIntegration,
      DynamicLinkService dynamicLinkService) {
    return print(
        "1.1",
        activeFrom,
        moduleRegistry,
        typeAheadProvider,
        reader,
        cpsIntegration,
        dynamicLinkService);
  }

  @Bean
  public CpsCertificatePrint lisjpV12Print(
      @Value("${certificateprintservice.lisjp.v1_2.active.from}") LocalDateTime activeFrom,
      IntygModuleRegistry moduleRegistry,
      TypeAheadProvider typeAheadProvider,
      CertificateModelReader reader,
      CpsIntegration cpsIntegration,
      DynamicLinkService dynamicLinkService) {
    return print(
        "1.2",
        activeFrom,
        moduleRegistry,
        typeAheadProvider,
        reader,
        cpsIntegration,
        dynamicLinkService);
  }

  @Bean
  public CpsCertificatePrint lisjpV13Print(
      @Value("${certificateprintservice.lisjp.v1_3.active.from}") LocalDateTime activeFrom,
      IntygModuleRegistry moduleRegistry,
      TypeAheadProvider typeAheadProvider,
      CertificateModelReader reader,
      CpsIntegration cpsIntegration,
      DynamicLinkService dynamicLinkService) {
    return print(
        "1.3",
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
        new Definition(
            LisjpEntryPoint.MODULE_ID,
            version,
            LisjpRecipient.FORSAKRINGSKASSAN,
            new LastPageText.Fixed(LAST_PAGE_TEXT),
            activeFrom,
            GeneralPrintTexts.NONE,
            null),
        moduleRegistry,
        typeAheadProvider,
        reader,
        new LisjpCpsIntegration(cpsIntegration),
        dynamicLinkService);
  }
}
