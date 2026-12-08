import { useAppSelector } from '../../../store/store'
import { getByType } from '@frontend/utils'
import ForwardCertificateButton from '../../../feature/certificate/Buttons/ForwardCertificateButton'
import SidePanelFooter from '../../../feature/certificate/CertificateSidePanel/Footer/SidePanelFooter'
import { getCertificateMetaData } from '../../../store/certificate/certificateSelectors'
import type { Question } from '../../../types'
import { ResourceLinkType } from '../../../types'
import { CannotComplementButton } from './CannotComplementButton'
import { ComplementButton } from './ComplementButton'

/**
 * The Ärenden panel's actions, Figma 78:4525: full width at size s, stacked 10 px apart, Kan ej
 * komplettera and Vidarebefordra secondary above the primary Komplettera, pinned at the panel's
 * bottom. `ids-button--block` fills its `CustomButton` wrapper, which is only as wide as its
 * content, so the column stretches each wrapper to its own width.
 */
export function QuestionPanelFooter({ questions }: { questions: Question[] }) {
  const certificateMetadata = useAppSelector(getCertificateMetaData)

  const links = questions.map(({ links }) => links).flat()

  const complementLink = getByType(links, ResourceLinkType.COMPLEMENT_CERTIFICATE)
  const cannotComplementLink = getByType(links, ResourceLinkType.CANNOT_COMPLEMENT_CERTIFICATE)
  const cannotComplementOnlyMessageLink = getByType(links, ResourceLinkType.CANNOT_COMPLEMENT_CERTIFICATE_ONLY_MESSAGE)
  const forwardQuestionLink = getByType(links, ResourceLinkType.FORWARD_QUESTION)

  const showQuestionPanelFooter = [complementLink, cannotComplementLink, cannotComplementOnlyMessageLink, forwardQuestionLink].some(Boolean)

  if (!showQuestionPanelFooter) {
    return null
  }

  return (
    <SidePanelFooter>
      <div className="flex w-full flex-col gap-2.5 [&>.custom-button]:w-full">
        {cannotComplementLink && <CannotComplementButton link={cannotComplementLink} />}
        {cannotComplementOnlyMessageLink && <CannotComplementButton link={cannotComplementOnlyMessageLink} />}
        {forwardQuestionLink && certificateMetadata && (
          <ForwardCertificateButton
            name={forwardQuestionLink.name}
            description={forwardQuestionLink.description}
            functionDisabled={false}
            enabled={forwardQuestionLink.enabled}
            forwarded={certificateMetadata.forwarded}
            unitName={certificateMetadata.unit.unitName}
            careProviderName={certificateMetadata.careProvider.unitName}
            certificateId={certificateMetadata.id}
            certificateType={certificateMetadata.type}
            type={forwardQuestionLink.type}
            buttonStyle="secondary"
            size="s"
            buttonClasses="ids-button--block"
          />
        )}
        {complementLink && <ComplementButton link={complementLink} />}
      </div>
    </SidePanelFooter>
  )
}
