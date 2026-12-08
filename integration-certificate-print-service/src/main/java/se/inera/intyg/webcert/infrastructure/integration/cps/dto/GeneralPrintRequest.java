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
package se.inera.intyg.webcert.infrastructure.integration.cps.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import lombok.Builder;

/**
 * Request to CPS's general print flow, {@code POST /api/print/general}. CPS fails on a null list in
 * any of four places: {@code categories}, a category's {@code questions}, a question's {@code
 * subquestions} and a {@code LabeledList}'s {@code list}. Pass an empty list, which is written as
 * {@code []}.
 */
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record GeneralPrintRequest(
    List<GeneralPrintCategory> categories, GeneralPrintMetadata metadata) {}
