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
package se.inera.intyg.webcert.application.certificate.listforcarewithqa;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import se.inera.intyg.common.support.common.enumerations.HandelsekodEnum;
import se.inera.intyg.common.support.modules.support.api.notification.ArendeCount;
import se.inera.intyg.schemas.contract.Personnummer;
import se.inera.intyg.webcert.application.certificate.signed.IntygService;
import se.inera.intyg.webcert.application.certificate.signed.dto.IntygWithNotificationsRequest;
import se.inera.intyg.webcert.application.certificate.signed.dto.IntygWithNotificationsResponse;
import se.inera.intyg.webcert.application.notification.NotificationService;
import se.inera.intyg.webcert.application.patient.csintegration.GetCertificatesWithQAFromCertificateService;
import se.inera.intyg.webcert.infrastructure.logging.HashUtility;
import se.inera.intyg.webcert.infrastructure.persistence.arende.model.ArendeAmne;
import se.inera.intyg.webcert.infrastructure.persistence.handelse.model.Handelse;
import se.riv.clinicalprocess.healthcond.certificate.listCertificatesForCareWithQA.v3.ListCertificatesForCareWithQAType;
import se.riv.clinicalprocess.healthcond.certificate.listCertificatesForCareWithQA.v3.ListItem;
import se.riv.clinicalprocess.healthcond.certificate.types.v3.HsaId;
import se.riv.clinicalprocess.healthcond.certificate.types.v3.IntygId;
import se.riv.clinicalprocess.healthcond.certificate.types.v3.PersonId;
import se.riv.clinicalprocess.healthcond.certificate.v3.Intyg;

@ExtendWith(MockitoExtension.class)
class ListCertificatesForCareWithQAResponderImplTest {

  private static final String CERTIFICATE_ID_FROM_CS = "certificateIdFromCS";
  private static final String CERTIFICATE_ID_FROM_WC = "certificateIdFromWC";
  private static final String REFERENCE = "reference";

  @Mock private NotificationService notificationService;

  @Mock
  private GetCertificatesWithQAFromCertificateService getCertificatesWithQAFromCertificateService;

  @Mock private IntygService intygService;
  @Mock private HashUtility hashUtility;

  @InjectMocks private ListCertificatesForCareWithQAResponderImpl responder;

  @Test
  void testListCertificatesForCareWithQA() {
    final var personnummer = Personnummer.createPersonnummer("191212121212").orElseThrow();
    final var deadline = LocalDate.of(2017, 1, 1);
    Handelse handelse = new Handelse();
    handelse.setCode(HandelsekodEnum.SKAPAT);
    handelse.setTimestamp(LocalDateTime.now());
    handelse.setAmne(ArendeAmne.AVSTMN);
    handelse.setSistaDatumForSvar(deadline);
    handelse.setIntygsId(CERTIFICATE_ID_FROM_WC);
    final var notifications = List.of(handelse);

    doReturn(notifications)
        .when(notificationService)
        .findNotifications(any(IntygWithNotificationsRequest.class));
    doReturn(
            List.of(
                new IntygWithNotificationsResponse(
                    null,
                    List.of(handelse),
                    new ArendeCount(1, 1, 1, 1),
                    new ArendeCount(2, 2, 2, 2),
                    REFERENCE)))
        .when(intygService)
        .listCertificatesForCareWithQA(notifications);

    final var request = getListCertificatesForCareWithQATypeRequest(personnummer);

    final var response = responder.listCertificatesForCareWithQA("logicalAdress", request);

    assertNotNull(response);
    assertNotNull(response.getList());
    assertNotNull(response.getList().getItem());
    assertEquals(1, response.getList().getItem().size());
    assertEquals(1, response.getList().getItem().getFirst().getHandelser().getHandelse().size());

    assertEquals(REFERENCE, response.getList().getItem().getFirst().getRef());
    assertEquals(
        deadline,
        response
            .getList()
            .getItem()
            .getFirst()
            .getHandelser()
            .getHandelse()
            .getFirst()
            .getSistaDatumForSvar());
    assertEquals(
        HandelsekodEnum.SKAPAT.name(),
        response
            .getList()
            .getItem()
            .getFirst()
            .getHandelser()
            .getHandelse()
            .getFirst()
            .getHandelsekod()
            .getCode());
    assertEquals(
        ArendeAmne.AVSTMN.name(),
        response
            .getList()
            .getItem()
            .getFirst()
            .getHandelser()
            .getHandelse()
            .getFirst()
            .getAmne()
            .getCode());
  }

  @Test
  void testListCertificatesForCareWithQAFromCertificateService() {
    final var expectedListItem = new ListItem();
    final var personnummer = Personnummer.createPersonnummer("191212121212").orElseThrow();
    final var deadline = LocalDate.of(2017, 1, 1);
    Handelse handelse = new Handelse();
    handelse.setCode(HandelsekodEnum.SKAPAT);
    handelse.setTimestamp(LocalDateTime.now());
    handelse.setAmne(ArendeAmne.AVSTMN);
    handelse.setSistaDatumForSvar(deadline);
    handelse.setIntygsId(CERTIFICATE_ID_FROM_WC);
    final var notifications = List.of(handelse);

    final var intyg = new Intyg();
    final var intygsId = new IntygId();
    intygsId.setExtension(CERTIFICATE_ID_FROM_CS);
    intyg.setIntygsId(intygsId);

    expectedListItem.setIntyg(intyg);

    doReturn(notifications)
        .when(notificationService)
        .findNotifications(any(IntygWithNotificationsRequest.class));
    doReturn(List.of(expectedListItem))
        .when(getCertificatesWithQAFromCertificateService)
        .get(notifications);

    final var request = getListCertificatesForCareWithQATypeRequest(personnummer);

    final var response = responder.listCertificatesForCareWithQA("logicalAdress", request);

    assertEquals(expectedListItem, response.getList().getItem().getFirst());
  }

  @Test
  void testListCertificatesForCareWithQAWithMergedResult() {
    final var expectedListItem = new ListItem();
    final var personnummer = Personnummer.createPersonnummer("191212121212").orElseThrow();
    final var deadline = LocalDate.of(2017, 1, 1);
    Handelse handelse = new Handelse();
    handelse.setCode(HandelsekodEnum.SKAPAT);
    handelse.setTimestamp(LocalDateTime.now());
    handelse.setAmne(ArendeAmne.AVSTMN);
    handelse.setSistaDatumForSvar(deadline);
    handelse.setIntygsId(CERTIFICATE_ID_FROM_WC);
    final var notifications = List.of(handelse);

    final var intyg = new Intyg();
    final var intygsId = new IntygId();
    intygsId.setExtension(CERTIFICATE_ID_FROM_CS);
    intyg.setIntygsId(intygsId);

    expectedListItem.setIntyg(intyg);

    doReturn(notifications)
        .when(notificationService)
        .findNotifications(any(IntygWithNotificationsRequest.class));
    doReturn(List.of(expectedListItem))
        .when(getCertificatesWithQAFromCertificateService)
        .get(notifications);
    doReturn(
            List.of(
                new IntygWithNotificationsResponse(
                    null,
                    List.of(handelse),
                    new ArendeCount(1, 1, 1, 1),
                    new ArendeCount(2, 2, 2, 2),
                    REFERENCE)))
        .when(intygService)
        .listCertificatesForCareWithQA(notifications);

    final var request = getListCertificatesForCareWithQATypeRequest(personnummer);

    final var response = responder.listCertificatesForCareWithQA("logicalAdress", request);

    assertNotNull(response);
    assertNotNull(response.getList());
    assertNotNull(response.getList().getItem());
    assertEquals(2, response.getList().getItem().size());
    assertEquals(1, response.getList().getItem().getFirst().getHandelser().getHandelse().size());
    assertEquals(REFERENCE, response.getList().getItem().getFirst().getRef());
    assertEquals(
        deadline,
        response
            .getList()
            .getItem()
            .getFirst()
            .getHandelser()
            .getHandelse()
            .getFirst()
            .getSistaDatumForSvar());
    assertEquals(
        HandelsekodEnum.SKAPAT.name(),
        response
            .getList()
            .getItem()
            .getFirst()
            .getHandelser()
            .getHandelse()
            .getFirst()
            .getHandelsekod()
            .getCode());
    assertEquals(
        ArendeAmne.AVSTMN.name(),
        response
            .getList()
            .getItem()
            .getFirst()
            .getHandelser()
            .getHandelse()
            .getFirst()
            .getAmne()
            .getCode());
  }

  private static ListCertificatesForCareWithQAType getListCertificatesForCareWithQATypeRequest(
      Personnummer personnummer) {
    ListCertificatesForCareWithQAType request = new ListCertificatesForCareWithQAType();
    PersonId personId = new PersonId();
    personId.setExtension(personnummer.getPersonnummer());
    request.setPersonId(personId);
    HsaId hsaId = new HsaId();
    hsaId.setExtension("enhetHsaId");
    request.getEnhetsId().add(hsaId);
    return request;
  }

  @Test
  void missingBothEnhetAndVardgivareShouldThrow() {
    assertThrows(
        IllegalArgumentException.class,
        () -> {
          ListCertificatesForCareWithQAType request = new ListCertificatesForCareWithQAType();
          PersonId personId = new PersonId();
          personId.setExtension("191212121212");
          request.setPersonId(personId);

          responder.listCertificatesForCareWithQA("logicalAdress", request);
        });
  }

  @Test
  void bothEnhetAndVardgivareExistingShouldNotThrow() {
    ListCertificatesForCareWithQAType request = new ListCertificatesForCareWithQAType();
    PersonId personId = new PersonId();
    personId.setExtension("191212121212");
    request.setPersonId(personId);
    HsaId hsaId = new HsaId();
    hsaId.setExtension("enhetId");
    request.getEnhetsId().add(hsaId);
    HsaId vardgivarId = new HsaId();
    hsaId.setExtension("vardgivarId");
    request.setVardgivarId(vardgivarId);

    assertDoesNotThrow(() -> responder.listCertificatesForCareWithQA("logicalAdress", request));
  }

  @Test
  void missingPersonnummerShouldThrow() {
    assertThrows(
        IllegalArgumentException.class,
        () -> {
          ListCertificatesForCareWithQAType request = new ListCertificatesForCareWithQAType();
          HsaId hsaId = new HsaId();
          hsaId.setExtension("enhetId");
          request.getEnhetsId().add(hsaId);
          HsaId vardgivarId = new HsaId();
          hsaId.setExtension("vardgivarId");
          request.setVardgivarId(vardgivarId);

          responder.listCertificatesForCareWithQA("logicalAdress", request);
        });
  }
}
