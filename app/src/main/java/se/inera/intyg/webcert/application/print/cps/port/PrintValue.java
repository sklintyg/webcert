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

import java.util.List;

/** A question's answer as the general flow prints it: one of the shapes below. */
public sealed interface PrintValue {

  /** A single text. */
  record Text(String text) implements PrintValue {}

  /** A list of texts, printed as one comma-separated paragraph. */
  record TextList(List<String> list) implements PrintValue {}

  /** A table: its column headings and its rows, each row one value per column. */
  record Table(List<String> headings, List<List<String>> values) implements PrintValue {}

  /** A list of labeled texts. */
  record LabeledList(List<LabeledText> list) implements PrintValue {}

  /** A text with a label before it. */
  record LabeledText(String label, String text) implements PrintValue {}

  /** A message: its text and its level. */
  record Message(String text, MessageLevel level) implements PrintValue {}

  /** A message's level: the levels the general flow prints. */
  enum MessageLevel {
    INFO,
    OBSERVE
  }
}
