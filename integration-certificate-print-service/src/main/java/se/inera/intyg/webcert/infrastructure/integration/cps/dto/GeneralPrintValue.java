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

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import java.util.List;

/**
 * A question's value in the general print flow, written with its CPS type name in {@code type}.
 * Each item of a {@link LabeledList} carries {@code "type":"LABELED_TEXT"} too, as CPS expects.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
  @JsonSubTypes.Type(value = GeneralPrintValue.ListValue.class, name = "LIST"),
  @JsonSubTypes.Type(value = GeneralPrintValue.Text.class, name = "TEXT"),
  @JsonSubTypes.Type(value = GeneralPrintValue.Table.class, name = "TABLE"),
  @JsonSubTypes.Type(value = GeneralPrintValue.LabeledList.class, name = "LABELED_LIST"),
  @JsonSubTypes.Type(value = GeneralPrintValue.LabeledText.class, name = "LABELED_TEXT"),
  @JsonSubTypes.Type(value = GeneralPrintValue.Message.class, name = "MESSAGE")
})
public sealed interface GeneralPrintValue {

  record Text(String text) implements GeneralPrintValue {}

  record ListValue(List<String> list) implements GeneralPrintValue {}

  record Table(List<String> headings, List<List<String>> values) implements GeneralPrintValue {}

  record LabeledList(List<LabeledText> list) implements GeneralPrintValue {}

  record LabeledText(String label, String text) implements GeneralPrintValue {}

  record Message(String text, MessageLevel level) implements GeneralPrintValue {}

  /** A {@link Message}'s level, written by its name: the levels CPS takes. */
  enum MessageLevel {
    INFO,
    OBSERVE
  }
}
