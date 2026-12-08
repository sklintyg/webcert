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
package se.inera.intyg.webcert.infrastructure.intygstjanst.dto;

import java.time.LocalDateTime;
import se.inera.intyg.webcert.application.intyginfo.dto.IntygInfo;

public class ItIntygInfo extends IntygInfo {

  private LocalDateTime receivedDate;

  private int numberOfRecipients;

  public LocalDateTime getReceivedDate() {
    return receivedDate;
  }

  public void setReceivedDate(LocalDateTime receivedDate) {
    this.receivedDate = receivedDate;
  }

  public int getNumberOfRecipients() {
    return numberOfRecipients;
  }

  public void setNumberOfRecipients(int numberOfRecipients) {
    this.numberOfRecipients = numberOfRecipients;
  }
}
