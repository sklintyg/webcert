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
package se.inera.intyg.webcert.application.notification;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import se.inera.intyg.webcert.application.notification.dto.CountNotificationResponseDTO;
import se.inera.intyg.webcert.application.notification.dto.CountNotificationsForCareGiverRequestDTO;
import se.inera.intyg.webcert.application.notification.dto.CountNotificationsForCertificatesRequestDTO;
import se.inera.intyg.webcert.application.notification.dto.CountNotificationsForUnitsRequestDTO;
import se.inera.intyg.webcert.application.notification.dto.SendNotificationResponseDTO;
import se.inera.intyg.webcert.application.notification.dto.SendNotificationsForCareGiverRequestDTO;
import se.inera.intyg.webcert.application.notification.dto.SendNotificationsForCertificatesRequestDTO;
import se.inera.intyg.webcert.application.notification.dto.SendNotificationsForUnitsRequestDTO;
import se.inera.intyg.webcert.application.notification.sendnotification.SendNotificationService;
import se.inera.intyg.webcert.application.notification.sendnotification.SendNotificationsForCareGiverService;
import se.inera.intyg.webcert.application.notification.sendnotification.SendNotificationsForCertificatesService;
import se.inera.intyg.webcert.application.notification.sendnotification.SendNotificationsForUnitsService;
import se.inera.intyg.webcert.infrastructure.logging.MdcLogConstants;
import se.inera.intyg.webcert.infrastructure.logging.PerformanceLogging;

@RestController
@RequestMapping("/internalapi/notification")
@RequiredArgsConstructor
public class NotificationController {

  private final SendNotificationsForCertificatesService sendNotificationsForCertificatesService;
  private final SendNotificationService sendNotificationService;
  private final SendNotificationsForUnitsService sendNotificationsForUnitsService;
  private final SendNotificationsForCareGiverService sendNotificationsForCareGiverService;

  @PostMapping("/certificates")
  @PerformanceLogging(
      eventAction = "resend-status-updates-for-certificates",
      eventType = MdcLogConstants.EVENT_TYPE_CHANGE)
  public SendNotificationResponseDTO sendNotificationsForCertificates(
      @RequestBody SendNotificationsForCertificatesRequestDTO request) {
    return sendNotificationsForCertificatesService.send(request);
  }

  @PostMapping("/count/certificates")
  @PerformanceLogging(
      eventAction = "count-status-updates-for-certificates",
      eventType = MdcLogConstants.EVENT_TYPE_ACCESS)
  public CountNotificationResponseDTO countNotificationsForCertificates(
      @RequestBody CountNotificationsForCertificatesRequestDTO request) {
    return sendNotificationsForCertificatesService.count(request);
  }

  @PostMapping("/{notificationId}")
  @PerformanceLogging(
      eventAction = "resend-status-update",
      eventType = MdcLogConstants.EVENT_TYPE_CHANGE)
  public SendNotificationResponseDTO sendNotification(
      @PathVariable("notificationId") String notificationId) {
    return sendNotificationService.send(notificationId);
  }

  @PostMapping("/units")
  @PerformanceLogging(
      eventAction = "resend-status-updates-for-units",
      eventType = MdcLogConstants.EVENT_TYPE_CHANGE)
  public SendNotificationResponseDTO sendNotificationsForUnits(
      @RequestBody SendNotificationsForUnitsRequestDTO request) {
    return sendNotificationsForUnitsService.send(request);
  }

  @PostMapping("/count/units")
  @PerformanceLogging(
      eventAction = "count-status-updates-for-units",
      eventType = MdcLogConstants.EVENT_TYPE_ACCESS)
  public CountNotificationResponseDTO countNotificationsForUnits(
      @RequestBody CountNotificationsForUnitsRequestDTO request) {
    return sendNotificationsForUnitsService.count(request);
  }

  @PostMapping("/caregiver/{careGiverId}")
  @PerformanceLogging(
      eventAction = "resend-status-updates-for-care-giver",
      eventType = MdcLogConstants.EVENT_TYPE_CHANGE)
  public SendNotificationResponseDTO sendNotificationsForCareGiver(
      @PathVariable("careGiverId") String careGiverId,
      @RequestBody SendNotificationsForCareGiverRequestDTO request) {
    return sendNotificationsForCareGiverService.send(careGiverId, request);
  }

  @PostMapping("/count/caregiver/{careGiverId}")
  @PerformanceLogging(
      eventAction = "count-status-updates-for-care-giver",
      eventType = MdcLogConstants.EVENT_TYPE_ACCESS)
  public CountNotificationResponseDTO countNotificationsForCareGiver(
      @PathVariable("careGiverId") String careGiverId,
      @RequestBody CountNotificationsForCareGiverRequestDTO request) {
    return sendNotificationsForCareGiverService.count(careGiverId, request);
  }
}
