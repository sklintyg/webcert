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
package se.inera.intyg.webcert.application.print.api;

import java.util.List;
import se.inera.intyg.common.support.model.Status;
import se.inera.intyg.common.support.model.UtkastStatus;
import se.inera.intyg.common.support.modules.support.ApplicationOrigin;

/**
 * What a certificate is printed from: its type and text version, its internal JSON model, and how
 * the copy should look (statuses, origin, draft status, employer copy and the optional fields an
 * employer copy keeps).
 */
public record PrintRequest(
    String certificateType,
    String version,
    String jsonModel,
    List<Status> statuses,
    ApplicationOrigin origin,
    UtkastStatus utkastStatus,
    boolean employerCopy,
    List<String> optionalFields) {}
