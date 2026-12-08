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
package se.inera.intyg.webcert.application.certificate.access.data;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import se.inera.intyg.webcert.infrastructure.security.model.AuthoritiesConstants;

public class DoiAccessServiceTestData implements AccessServiceTestData {

  private static List<String> FEATURES =
      Arrays.asList(
          AuthoritiesConstants.FEATURE_HANTERA_INTYGSUTKAST,
          AuthoritiesConstants.FEATURE_FORNYA_INTYG,
          AuthoritiesConstants.FEATURE_MAKULERA_INTYG,
          AuthoritiesConstants.FEATURE_SKAPA_NYFRAGA,
          // TODO verifiera hurvida det skall gå att skicka intygstypen eller inte
          // AuthoritiesConstants.FEATURE_SKICKA_INTYG,
          AuthoritiesConstants.FEATURE_SIGNERA_SKICKA_DIREKT,
          AuthoritiesConstants.FEATURE_UTSKRIFT,
          AuthoritiesConstants.FEATURE_HANTERA_INTYGSUTKAST_AVLIDEN,
          AuthoritiesConstants.FEATURE_TAK_KONTROLL,
          AuthoritiesConstants.FEATURE_UNIKT_INTYG_INOM_VG,
          AuthoritiesConstants.FEATURE_UNIKT_UTKAST_INOM_VG,
          AuthoritiesConstants.FEATURE_UNIKT_UNDANTAG_OM_SENASTE_INTYG);
  private static List<String> PRIVILEGES =
      Arrays.asList(
          AuthoritiesConstants.PRIVILEGE_SKRIVA_INTYG,
          AuthoritiesConstants.PRIVILEGE_SIGNERA_INTYG,
          AuthoritiesConstants.PRIVILEGE_VISA_INTYG,
          AuthoritiesConstants.PRIVILEGE_VIDAREBEFORDRA_UTKAST,
          AuthoritiesConstants.PRIVILEGE_NOTIFIERING_UTKAST,
          AuthoritiesConstants.PRIVILEGE_MAKULERA_INTYG,
          AuthoritiesConstants.PRIVILEGE_ERSATTA_INTYG,
          AuthoritiesConstants.PRIVILEGE_KOPIERA_LAST_UTKAST);

  @Override
  public List<String> getFeatures() {
    return Collections.unmodifiableList(FEATURES);
  }

  @Override
  public List<String> getPrivileges() {
    return Collections.unmodifiableList(PRIVILEGES);
  }
}
