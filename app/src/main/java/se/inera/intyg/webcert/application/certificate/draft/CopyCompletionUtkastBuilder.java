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
package se.inera.intyg.webcert.application.certificate.draft;

import com.google.common.base.Strings;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import se.inera.intyg.common.fk7263.support.Fk7263EntryPoint;
import se.inera.intyg.common.services.texts.IntygTextsService;
import se.inera.intyg.common.support.common.enumerations.RelationKod;
import se.inera.intyg.common.support.model.common.internal.Relation;
import se.inera.intyg.common.support.model.common.internal.Utlatande;
import se.inera.intyg.common.support.modules.registry.IntygModuleRegistry;
import se.inera.intyg.common.support.modules.support.api.ModuleApi;
import se.inera.intyg.common.support.modules.support.api.dto.CreateDraftCopyHolder;
import se.inera.intyg.common.support.modules.support.api.exception.ModuleException;
import se.inera.intyg.webcert.application.certificate.draft.dto.AbstractCreateCopyRequest;
import se.inera.intyg.webcert.application.certificate.draft.dto.CreateCompletionCopyRequest;
import se.inera.intyg.webcert.application.certificate.draft.util.CreateIntygsIdStrategy;
import se.inera.intyg.webcert.application.certificate.facade.util.DefaultTypeAheadProvider;
import se.inera.intyg.webcert.application.certificate.signed.IntygService;
import se.inera.intyg.webcert.application.message.arende.ArendeService;
import se.inera.intyg.webcert.infrastructure.integration.pu.api.model.Person;
import se.inera.intyg.webcert.infrastructure.persistence.arende.model.Arende;
import se.inera.intyg.webcert.infrastructure.persistence.utkast.repository.UtkastRepository;

@Component
public class CopyCompletionUtkastBuilder
    extends AbstractUtkastBuilder<CreateCompletionCopyRequest> {

  private final ArendeService arendeService;

  public CopyCompletionUtkastBuilder(
      IntygModuleRegistry moduleRegistry,
      @Lazy IntygService intygService,
      CreateIntygsIdStrategy intygsIdStrategy,
      UtkastRepository utkastRepository,
      IntygTextsService intygTextsService,
      DefaultTypeAheadProvider defaultTypeAheadProvider,
      ArendeService arendeService) {
    super(
        moduleRegistry,
        intygService,
        intygsIdStrategy,
        utkastRepository,
        intygTextsService,
        defaultTypeAheadProvider);
    this.arendeService = arendeService;
  }

  @Override
  public Relation createRelation(CreateCompletionCopyRequest copyRequest) {
    return createRelation(copyRequest, RelationKod.KOMPLT);
  }

  private Relation createRelation(CreateCompletionCopyRequest request, RelationKod relationKod) {
    Relation relation = new Relation();
    relation.setRelationIntygsId(request.getOriginalIntygId());
    relation.setRelationKod(relationKod);
    relation.setMeddelandeId(request.getMeddelandeId());
    relation.setReferensId(getArendeReferensId(request.getMeddelandeId(), request.getTyp()));
    return relation;
  }

  private String getArendeReferensId(String meddelandeId, String intygsTyp) {
    if (!Strings.isNullOrEmpty(meddelandeId) && !intygsTyp.equals(Fk7263EntryPoint.MODULE_ID)) {
      Arende arende = arendeService.getArende(meddelandeId);
      return arende != null ? arende.getReferensId() : null;
    }
    return null;
  }

  @Override
  protected String getInternalModel(
      Utlatande template,
      ModuleApi moduleApi,
      AbstractCreateCopyRequest copyRequest,
      Person person,
      Relation relation,
      String newDraftCopyId)
      throws ModuleException {
    CreateDraftCopyHolder draftCopyHolder =
        createModuleRequestForCopying(copyRequest, person, relation, newDraftCopyId);
    CreateCompletionCopyRequest retyped = (CreateCompletionCopyRequest) copyRequest;

    return moduleApi.createCompletionFromTemplate(
        draftCopyHolder, template, retyped.getKommentar());
  }
}
