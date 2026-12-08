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
package se.inera.intyg.webcert.application.notification.csintegration;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doReturn;
import static se.inera.intyg.common.support.Constants.KV_HANDELSE_CODE_SYSTEM;
import static se.inera.intyg.webcert.application.notification.sender.services.NotificationTypeConverter.toArenden;

import jakarta.xml.bind.JAXBContext;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import se.inera.intyg.common.support.common.enumerations.HandelsekodEnum;
import se.inera.intyg.common.support.facade.model.Certificate;
import se.inera.intyg.common.support.facade.model.Patient;
import se.inera.intyg.common.support.facade.model.PersonId;
import se.inera.intyg.common.support.facade.model.Staff;
import se.inera.intyg.common.support.facade.model.metadata.CertificateMetadata;
import se.inera.intyg.common.support.facade.model.metadata.Unit;
import se.inera.intyg.common.support.facade.model.question.Question;
import se.inera.intyg.common.support.modules.support.api.notification.ArendeCount;
import se.inera.intyg.common.support.modules.support.api.notification.FragorOchSvar;
import se.inera.intyg.common.support.modules.support.api.notification.SchemaVersion;
import se.inera.intyg.common.support.xml.XmlMarshallerHelper;
import se.inera.intyg.webcert.application.message.fragasvar.dto.FrageStallare;
import se.inera.intyg.webcert.application.notification.util.AmneskodCreator;
import se.inera.intyg.webcert.infrastructure.csintegration.CSIntegrationService;
import se.inera.intyg.webcert.infrastructure.persistence.arende.model.ArendeAmne;
import se.riv.clinicalprocess.healthcond.certificate.certificatestatusupdateforcareresponder.v3.CertificateStatusUpdateForCareType;
import se.riv.clinicalprocess.healthcond.certificate.registerCertificate.v3.ObjectFactory;
import se.riv.clinicalprocess.healthcond.certificate.registerCertificate.v3.RegisterCertificateType;
import se.riv.clinicalprocess.healthcond.certificate.types.v3.DatePeriodType;
import se.riv.clinicalprocess.healthcond.certificate.types.v3.IntygId;
import se.riv.clinicalprocess.healthcond.certificate.v3.Intyg;

@ExtendWith(MockitoExtension.class)
class NotificationMessageFactoryTest {

  private static final String ID = "id1";
  private static final String TYPE_1 = "type1";
  private static final String UNIT_ID = "unit1";
  private static final String EXTERNAL_REF = "externalRef";
  private static final String PERSON_ID = "personId";
  private static final String STAFF_ID = "staffId";
  private static final Intyg EXPECTED_INTYG = new Intyg();
  private static final String CERTIFICATE_ID = "certificateId";
  private static final String HSA_ID = "hsaId";
  private static final ArendeCount ARENDE_COUNT = new ArendeCount(1, 1, 1, 1);
  private static final ArendeAmne QUESTION_TYPE = ArendeAmne.KOMPLT;
  private static final LocalDate LAST_DATE_TO_ANSWER = LocalDate.now();
  private static final LocalDateTime EVENT_TIME =
      LocalDateTime.now().minusDays(1).truncatedTo(ChronoUnit.MILLIS);
  private Certificate certificate;
  private String xmlRepresentation;
  private HandelsekodEnum eventType;
  @Mock private CSIntegrationService csIntegrationService;
  @Mock private QuestionCounter questionCounter;
  @InjectMocks private NotificationMessageFactory converter;
  private RegisterCertificateType registerCertificateType;

  @BeforeEach
  void setUp() {
    CertificateMetadata metadata =
        CertificateMetadata.builder()
            .id(ID)
            .type(TYPE_1)
            .unit(Unit.builder().unitId(UNIT_ID).build())
            .issuedBy(Staff.builder().personId(STAFF_ID).build())
            .patient(Patient.builder().personId(PersonId.builder().id(PERSON_ID).build()).build())
            .externalReference(EXTERNAL_REF)
            .build();

    final var intygId = new IntygId();
    intygId.setExtension(CERTIFICATE_ID);
    EXPECTED_INTYG.setIntygsId(intygId);
    certificate = new Certificate();
    certificate.setMetadata(metadata);
    eventType = HandelsekodEnum.SIGNAT;
    registerCertificateType = new RegisterCertificateType();
    registerCertificateType.setIntyg(EXPECTED_INTYG);
    final var marshall = marshall(registerCertificateType);
    xmlRepresentation =
        Base64.getEncoder().encodeToString(marshall.getBytes(StandardCharsets.UTF_8));

    final var questionFromFK =
        Question.builder().author(FrageStallare.FORSAKRINGSKASSAN.getName()).build();
    final var questionFromWC = Question.builder().author(FrageStallare.WEBCERT.getName()).build();

    final var questions = List.of(questionFromFK, questionFromWC);

    doReturn(questions).when(csIntegrationService).getQuestions(ID);
    doReturn(ARENDE_COUNT).when(questionCounter).calculateArendeCount(List.of(questionFromFK));
    doReturn(ARENDE_COUNT).when(questionCounter).calculateArendeCount(List.of(questionFromWC));
  }

  @Test
  void shallConvertId() {
    final var result =
        converter.create(
            certificate,
            xmlRepresentation,
            EVENT_TIME,
            eventType,
            HSA_ID,
            QUESTION_TYPE,
            LAST_DATE_TO_ANSWER);
    assertEquals(ID, result.getIntygsId());
  }

  @Test
  void shallConvertType() {
    final var result =
        converter.create(
            certificate,
            xmlRepresentation,
            EVENT_TIME,
            eventType,
            HSA_ID,
            QUESTION_TYPE,
            LAST_DATE_TO_ANSWER);
    assertEquals(TYPE_1, result.getIntygsTyp());
  }

  @Test
  void shallSetEventTimestamp() {
    final var result =
        converter.create(
            certificate,
            xmlRepresentation,
            EVENT_TIME,
            eventType,
            HSA_ID,
            QUESTION_TYPE,
            LAST_DATE_TO_ANSWER);
    assertEquals(EVENT_TIME, result.getHandelseTid());
  }

  @Test
  void shallConvertEventType() {
    final var result =
        converter.create(
            certificate,
            xmlRepresentation,
            EVENT_TIME,
            eventType,
            HSA_ID,
            QUESTION_TYPE,
            LAST_DATE_TO_ANSWER);
    assertEquals(eventType, result.getHandelse());
  }

  @Test
  void shallConvertUnitId() {
    final var result =
        converter.create(
            certificate,
            xmlRepresentation,
            EVENT_TIME,
            eventType,
            HSA_ID,
            QUESTION_TYPE,
            LAST_DATE_TO_ANSWER);
    assertEquals(UNIT_ID, result.getLogiskAdress());
  }

  @Test
  void shallConvertFragorOchSvar() {
    final var result =
        converter.create(
            certificate,
            xmlRepresentation,
            EVENT_TIME,
            eventType,
            HSA_ID,
            QUESTION_TYPE,
            LAST_DATE_TO_ANSWER);
    assertEquals(FragorOchSvar.getEmpty().getAntalFragor(), result.getFragaSvar().getAntalFragor());
    assertEquals(FragorOchSvar.getEmpty().getAntalSvar(), result.getFragaSvar().getAntalSvar());
    assertEquals(
        FragorOchSvar.getEmpty().getAntalHanteradeSvar(),
        result.getFragaSvar().getAntalHanteradeSvar());
    assertEquals(
        FragorOchSvar.getEmpty().getAntalHanteradeFragor(),
        result.getFragaSvar().getAntalHanteradeFragor());
  }

  @Test
  void shallConvertMottagnaFragor() {
    final var result =
        converter.create(
            certificate,
            xmlRepresentation,
            EVENT_TIME,
            eventType,
            HSA_ID,
            QUESTION_TYPE,
            LAST_DATE_TO_ANSWER);
    assertEquals(ARENDE_COUNT.getBesvarade(), result.getSkickadeFragor().getBesvarade());
    assertEquals(ARENDE_COUNT.getHanterade(), result.getSkickadeFragor().getHanterade());
    assertEquals(ARENDE_COUNT.getEjBesvarade(), result.getSkickadeFragor().getEjBesvarade());
    assertEquals(ARENDE_COUNT.getTotalt(), result.getSkickadeFragor().getTotalt());
  }

  @Test
  void shallConvertSkickadeFragor() {
    final var result =
        converter.create(
            certificate,
            xmlRepresentation,
            EVENT_TIME,
            eventType,
            HSA_ID,
            QUESTION_TYPE,
            LAST_DATE_TO_ANSWER);
    assertEquals(ARENDE_COUNT.getBesvarade(), result.getSkickadeFragor().getBesvarade());
    assertEquals(ARENDE_COUNT.getHanterade(), result.getSkickadeFragor().getHanterade());
    assertEquals(ARENDE_COUNT.getEjBesvarade(), result.getSkickadeFragor().getEjBesvarade());
    assertEquals(ARENDE_COUNT.getTotalt(), result.getSkickadeFragor().getTotalt());
  }

  @Test
  void shallConvertSchemaVersion() {
    final var result =
        converter.create(
            certificate,
            xmlRepresentation,
            EVENT_TIME,
            eventType,
            HSA_ID,
            QUESTION_TYPE,
            LAST_DATE_TO_ANSWER);
    assertEquals(SchemaVersion.VERSION_3, result.getVersion());
  }

  @Test
  void shallConvertExternalReference() {
    final var result =
        converter.create(
            certificate,
            xmlRepresentation,
            EVENT_TIME,
            eventType,
            HSA_ID,
            QUESTION_TYPE,
            LAST_DATE_TO_ANSWER);
    assertEquals(EXTERNAL_REF, result.getReference());
  }

  @Test
  void shallIncludeSubjectCode() {
    final var result =
        converter.create(
            certificate,
            xmlRepresentation,
            EVENT_TIME,
            eventType,
            HSA_ID,
            QUESTION_TYPE,
            LAST_DATE_TO_ANSWER);
    final var subjectCode =
        AmneskodCreator.create(QUESTION_TYPE.name(), QUESTION_TYPE.getDescription());

    assertAll(
        () -> assertEquals(subjectCode.getCode(), result.getAmne().getCode()),
        () -> assertEquals(subjectCode.getCodeSystem(), result.getAmne().getCodeSystem()),
        () ->
            assertEquals(
                subjectCode.getCodeSystemVersion(), result.getAmne().getCodeSystemVersion()),
        () -> assertEquals(subjectCode.getDisplayName(), result.getAmne().getDisplayName()));
  }

  @Test
  void shallIncludeLastDateToAnswer() {
    final var result =
        converter.create(
            certificate,
            xmlRepresentation,
            EVENT_TIME,
            eventType,
            HSA_ID,
            QUESTION_TYPE,
            LAST_DATE_TO_ANSWER);
    assertEquals(LAST_DATE_TO_ANSWER, result.getSistaSvarsDatum());
  }

  @Nested
  class StatusUpdateXmlTest {

    @Test
    void shallIncludeIntygIdInStatusUpdateXml() {
      final var result =
          converter.create(
              certificate,
              xmlRepresentation,
              EVENT_TIME,
              eventType,
              HSA_ID,
              QUESTION_TYPE,
              LAST_DATE_TO_ANSWER);
      final var careType = unmarshall(result.getStatusUpdateXml());
      assertEquals(
          EXPECTED_INTYG.getIntygsId().getExtension(),
          careType.getIntyg().getIntygsId().getExtension());
    }

    @Test
    void shallIncludeHandelseInStatusUpdateXml() {
      final var result =
          converter.create(
              certificate,
              xmlRepresentation,
              EVENT_TIME,
              eventType,
              HSA_ID,
              QUESTION_TYPE,
              LAST_DATE_TO_ANSWER);
      final var careType = unmarshall(result.getStatusUpdateXml());
      assertEquals(eventType.value(), careType.getHandelse().getHandelsekod().getCode());
    }

    @Test
    void shallIncludeHandelseCodeSystemInStatusUpdateXml() {
      final var result =
          converter.create(
              certificate,
              xmlRepresentation,
              EVENT_TIME,
              eventType,
              HSA_ID,
              QUESTION_TYPE,
              LAST_DATE_TO_ANSWER);
      final var careType = unmarshall(result.getStatusUpdateXml());
      assertEquals(
          KV_HANDELSE_CODE_SYSTEM, careType.getHandelse().getHandelsekod().getCodeSystem());
    }

    @Test
    void shallIncludeHandelseTidpunktInStatusUpdateXml() {
      final var result =
          converter.create(
              certificate,
              xmlRepresentation,
              EVENT_TIME,
              eventType,
              HSA_ID,
              QUESTION_TYPE,
              LAST_DATE_TO_ANSWER);
      final var careType = unmarshall(result.getStatusUpdateXml());
      assertEquals(EVENT_TIME, careType.getHandelse().getTidpunkt());
    }

    @Test
    void shallIncludeHanteratAvInStatusUpdateXml() {
      final var result =
          converter.create(
              certificate,
              xmlRepresentation,
              EVENT_TIME,
              eventType,
              HSA_ID,
              QUESTION_TYPE,
              LAST_DATE_TO_ANSWER);
      final var careType = unmarshall(result.getStatusUpdateXml());
      assertEquals(HSA_ID, careType.getHanteratAv().getExtension());
    }

    @Test
    void shallIncludeRef() {
      final var result =
          converter.create(
              certificate,
              xmlRepresentation,
              EVENT_TIME,
              eventType,
              HSA_ID,
              QUESTION_TYPE,
              LAST_DATE_TO_ANSWER);
      final var careType = unmarshall(result.getStatusUpdateXml());
      assertEquals(EXTERNAL_REF, careType.getRef());
    }

    @Test
    void shallIncludeSentQuestions() {
      final var arenden = toArenden(ARENDE_COUNT);
      final var result =
          converter.create(
              certificate,
              xmlRepresentation,
              EVENT_TIME,
              eventType,
              HSA_ID,
              QUESTION_TYPE,
              LAST_DATE_TO_ANSWER);
      final var careType = unmarshall(result.getStatusUpdateXml());
      assertEquals(arenden.getBesvarade(), careType.getSkickadeFragor().getBesvarade());
      assertEquals(arenden.getHanterade(), careType.getSkickadeFragor().getHanterade());
      assertEquals(arenden.getEjBesvarade(), careType.getSkickadeFragor().getEjBesvarade());
      assertEquals(arenden.getTotalt(), careType.getSkickadeFragor().getTotalt());
    }

    @Test
    void shallIncludeRecievedQuestions() {
      final var arenden = toArenden(ARENDE_COUNT);
      final var result =
          converter.create(
              certificate,
              xmlRepresentation,
              EVENT_TIME,
              eventType,
              HSA_ID,
              QUESTION_TYPE,
              LAST_DATE_TO_ANSWER);
      final var careType = unmarshall(result.getStatusUpdateXml());
      assertEquals(arenden.getBesvarade(), careType.getSkickadeFragor().getBesvarade());
      assertEquals(arenden.getHanterade(), careType.getSkickadeFragor().getHanterade());
      assertEquals(arenden.getEjBesvarade(), careType.getSkickadeFragor().getEjBesvarade());
      assertEquals(arenden.getTotalt(), careType.getSkickadeFragor().getTotalt());
    }

    @Test
    void shallIncludeQuestionType() {
      eventType = HandelsekodEnum.NYFRFM;

      final var result =
          converter.create(
              certificate,
              xmlRepresentation,
              EVENT_TIME,
              eventType,
              HSA_ID,
              QUESTION_TYPE,
              LAST_DATE_TO_ANSWER);
      final var careType = unmarshall(result.getStatusUpdateXml());
      final var subjectCode =
          AmneskodCreator.create(QUESTION_TYPE.name(), QUESTION_TYPE.getDescription());

      assertAll(
          () -> assertEquals(subjectCode.getCode(), careType.getHandelse().getAmne().getCode()),
          () ->
              assertEquals(
                  subjectCode.getCodeSystem(), careType.getHandelse().getAmne().getCodeSystem()),
          () ->
              assertEquals(
                  subjectCode.getCodeSystemVersion(),
                  careType.getHandelse().getAmne().getCodeSystemVersion()),
          () ->
              assertEquals(
                  subjectCode.getDisplayName(), careType.getHandelse().getAmne().getDisplayName()));
    }

    @Test
    void shallIncludeLastDateToAnswer() {
      eventType = HandelsekodEnum.NYFRFM;
      final var result =
          converter.create(
              certificate,
              xmlRepresentation,
              EVENT_TIME,
              eventType,
              HSA_ID,
              QUESTION_TYPE,
              LAST_DATE_TO_ANSWER);
      final var careType = unmarshall(result.getStatusUpdateXml());

      assertEquals(LAST_DATE_TO_ANSWER, careType.getHandelse().getSistaDatumForSvar());
    }
  }

  private static String marshall(RegisterCertificateType registerCertificateType) {
    final var factory = new ObjectFactory();
    final var element = factory.createRegisterCertificate(registerCertificateType);
    try {
      final var context =
          JAXBContext.newInstance(RegisterCertificateType.class, DatePeriodType.class);
      final var writer = new StringWriter();
      context.createMarshaller().marshal(element, writer);
      return writer.toString();
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }

  private static CertificateStatusUpdateForCareType unmarshall(byte[] registerCertificateType) {
    final var type =
        XmlMarshallerHelper.unmarshal(new String(registerCertificateType, StandardCharsets.UTF_8));
    return (CertificateStatusUpdateForCareType) type.getValue();
  }
}
