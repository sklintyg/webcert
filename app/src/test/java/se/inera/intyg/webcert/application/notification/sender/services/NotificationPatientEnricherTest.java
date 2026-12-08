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
package se.inera.intyg.webcert.application.notification.sender.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import se.inera.intyg.schemas.contract.Personnummer;
import se.inera.intyg.webcert.infrastructure.integration.pu.api.model.Person;
import se.inera.intyg.webcert.infrastructure.integration.pu.api.model.PersonSvar;
import se.inera.intyg.webcert.infrastructure.integration.pu.api.services.PUService;
import se.inera.intyg.webcert.infrastructure.logging.HashUtility;
import se.riv.clinicalprocess.healthcond.certificate.types.v3.PersonId;
import se.riv.clinicalprocess.healthcond.certificate.types.v3.TypAvIntyg;
import se.riv.clinicalprocess.healthcond.certificate.v3.Intyg;
import se.riv.clinicalprocess.healthcond.certificate.v3.Patient;

/** Created by eriklupander on 2017-08-18. */
@ExtendWith(MockitoExtension.class)
class NotificationPatientEnricherTest {

  private static final String PERSNR = "191212121212";

  @Mock private PUService puService;
  @Mock private HashUtility hashUtility;

  @InjectMocks private NotificationPatientEnricher testee;

  @Test
  void testFk7263IsNotEnriched() {
    testee.enrichWithPatient(buildIntyg("fk7263"));
    verifyNoInteractions(puService);
  }

  @Test
  void testExceptionIsThrownWhenPuInvocationFails() {
    assertThrows(
        IllegalStateException.class,
        () -> {
          when(puService.getPerson(any(Personnummer.class))).thenReturn(PersonSvar.error());
          try {
            testee.enrichWithPatient(buildIntyg("lisjp"));
          } catch (Exception e) {
            verify(puService, times(1)).getPerson(any(Personnummer.class));
            throw e;
          }
        });
  }

  @Test
  void testLuaeFsIsEnriched() {
    when(puService.getPerson(any(Personnummer.class))).thenReturn(buildPersonSvar(false));
    Intyg intyg = buildIntyg("luae_fs");
    testee.enrichWithPatient(intyg);
    verify(puService, times(1)).getPerson(any(Personnummer.class));

    Patient p = intyg.getPatient();
    assertEquals(p.getFornamn(), "Tolvan");
    assertEquals(p.getMellannamn(), "Mellis");
    assertEquals(p.getEfternamn(), "Tolvansson");
    assertEquals(p.getPostadress(), "Tolvgatan 12");
    assertEquals(p.getPostnummer(), "12121");
    assertEquals(p.getPostort(), "Tolvhult");
  }

  @Test
  void testSekretessmarkeradPatientIsNotUpdated() {
    when(puService.getPerson(any(Personnummer.class))).thenReturn(buildPersonSvar(true));
    Intyg intyg = buildIntyg("luae_fs");
    testee.enrichWithPatient(intyg);
    verify(puService, times(1)).getPerson(any(Personnummer.class));

    Patient p = intyg.getPatient();

    assertEquals(p.getPersonId().getExtension(), "191212121212");
    assertEquals(p.getFornamn(), "");
    assertEquals(p.getMellannamn(), "");
    assertEquals(p.getEfternamn(), "Skyddade personuppgifter");
    assertEquals(p.getPostadress(), "");
    assertEquals(p.getPostnummer(), "");
    assertEquals(p.getPostort(), "");
  }

  private Intyg buildIntyg(String intygsTyp) {
    Intyg intyg = new Intyg();
    TypAvIntyg typAvIntyg = new TypAvIntyg();
    typAvIntyg.setCode(intygsTyp);
    intyg.setTyp(typAvIntyg);
    intyg.setPatient(buildPatient());
    return intyg;
  }

  private PersonSvar buildPersonSvar(boolean sekretessmarkering) {
    return PersonSvar.found(buildPerson(sekretessmarkering));
  }

  private static Person buildPerson(boolean sekretessmarkering) {
    return new Person(
        Personnummer.createPersonnummer(PERSNR).get(),
        sekretessmarkering,
        false,
        "Tolvan",
        "Mellis",
        "Tolvansson",
        "Tolvgatan 12",
        "12121",
        "Tolvhult",
        false);
  }

  private static Patient buildPatient() {
    PersonId personId = new PersonId();
    personId.setExtension(PERSNR);

    Patient patient = new Patient();
    patient.setPersonId(personId);
    patient.setFornamn("");
    patient.setMellannamn("");
    patient.setEfternamn("");
    patient.setPostadress("");
    patient.setPostnummer("");
    patient.setPostort("");

    return patient;
  }
}
