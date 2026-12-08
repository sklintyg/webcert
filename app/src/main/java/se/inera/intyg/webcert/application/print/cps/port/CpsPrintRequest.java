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

import java.util.Map;
import lombok.Builder;

/**
 * A print module's own description of a custom PDF to print: the base64 template, its metadata and
 * its field values. {@link CpsIntegration} turns this into whatever request its backing print
 * service needs; {@code fields} is kept as given, so pass a {@link java.util.LinkedHashMap} when
 * order matters.
 */
@Builder
public record CpsPrintRequest(
    String template, PdfMetadata metadata, Map<String, PdfField> fields) {}
