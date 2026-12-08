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
package se.inera.intyg.webcert.application.certificate.sender.services;

import static com.google.common.base.Preconditions.checkArgument;

import com.google.common.base.Strings;
import lombok.RequiredArgsConstructor;
import org.apache.camel.Body;
import org.apache.camel.Header;
import org.slf4j.MDC;
import se.inera.intyg.common.support.modules.registry.IntygModuleRegistry;
import se.inera.intyg.common.support.modules.support.api.ModuleApi;
import se.inera.intyg.webcert.application.common.Constants;
import se.inera.intyg.webcert.application.common.exception.TemporaryException;
import se.inera.intyg.webcert.infrastructure.logging.MdcHelper;
import se.inera.intyg.webcert.infrastructure.logging.MdcLogConstants;

@RequiredArgsConstructor
public class CertificateRevokeProcessor {

  private final IntygModuleRegistry registry;
  private final MdcHelper mdcHelper;

  public void process(
      @Body String xmlBody,
      @Header(Constants.INTYGS_ID) String intygsId,
      @Header(Constants.LOGICAL_ADDRESS) String logicalAddress,
      @Header(Constants.INTYGS_TYP) String intygsTyp,
      @Header(Constants.INTYGS_TYP_VERSION) String intygsTypVersion)
      throws TemporaryException {

    final var errorTemplate = "Message of type %s does not have a %s header.";
    checkArgument(
        !Strings.isNullOrEmpty(intygsId),
        errorTemplate,
        Constants.REVOKE_MESSAGE,
        Constants.INTYGS_ID);
    checkArgument(
        !Strings.isNullOrEmpty(logicalAddress),
        errorTemplate,
        Constants.REVOKE_MESSAGE,
        Constants.LOGICAL_ADDRESS);
    checkArgument(
        !Strings.isNullOrEmpty(intygsTyp),
        errorTemplate,
        Constants.REVOKE_MESSAGE,
        Constants.INTYGS_TYP);
    checkArgument(
        !Strings.isNullOrEmpty(intygsTypVersion),
        errorTemplate,
        Constants.REVOKE_MESSAGE,
        Constants.INTYGS_TYP_VERSION);

    try {
      MDC.put(MdcLogConstants.TRACE_ID_KEY, mdcHelper.traceId());
      MDC.put(MdcLogConstants.SPAN_ID_KEY, mdcHelper.spanId());
      MDC.put(MdcLogConstants.EVENT_CERTIFICATE_ID, intygsId);
      MDC.put(MdcLogConstants.EVENT_CERTIFICATE_TYPE, intygsTyp);
      MDC.put(MdcLogConstants.EVENT_LOGICAL_ADDRESS, logicalAddress);

      ModuleApi moduleApi = registry.getModuleApi(intygsTyp, intygsTypVersion);
      moduleApi.revokeCertificate(xmlBody, logicalAddress);
    } catch (Exception e) {
      throw new TemporaryException(
          "Failed to revoke certificate with id '%s' of type '%s' at logical address '%s'"
              .formatted(intygsId, intygsTyp, logicalAddress),
          e);
    } finally {
      MDC.clear();
    }
  }
}
