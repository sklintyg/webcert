import { isEqual } from 'lodash-es'
import {
  getCertificateEvents,
  getCertificateMetaData,
  getCertificateResourceLink,
  getCertificateResourceLinks,
  getIsShowSpinner,
  getIsValidating,
  getIsValidForSigning,
  isCertificateFunctionDisabled,
} from '../../../store/certificate/certificateSelectors'
import { getQuestions } from '../../../store/question/questionSelectors'
import { useAppSelector } from '../../../store/store'
import { ResourceLinkType } from '../../../types'
import CreateCertificateFromCandidateModal from '../Modals/CreateCertificateFromCandidateModal'
import CandidateWithMessageModal from '../Modals/CreateCertificateFromCandidateWithMessageModal'
import { SignCertificateModal } from '../Modals/SignCertificateModal'
import CertificateInfo from './CertificateInfo'
import { HeaderButtons } from './HeaderButtons'
import NavigateBackButton from './NavigateBackButton'
import ShowHistory from './ShowHistory'
import CertificateHeaderStatuses from './Status/CertificateHeaderStatuses'
import { SignCertificateErrorModal } from '../Modals/SignCertificateErrorModal'

export function CertificateHeader() {
  const certificateMetadata = useAppSelector(getCertificateMetaData, isEqual)
  const historyEntries = useAppSelector(getCertificateEvents, isEqual)
  const isShowSpinner = useAppSelector(getIsShowSpinner)
  const resourceLinks = useAppSelector(getCertificateResourceLinks, isEqual)
  const candidateResourceLink = useAppSelector(getCertificateResourceLink(ResourceLinkType.CREATE_CERTIFICATE_FROM_CANDIDATE))
  const candidateWithMessageResourceLink = useAppSelector(
    getCertificateResourceLink(ResourceLinkType.CREATE_CERTIFICATE_FROM_CANDIDATE_WITH_MESSAGE)
  )
  const questions = useAppSelector(getQuestions, isEqual)
  const isValidForSigning = useAppSelector(getIsValidForSigning)
  const isValidating = useAppSelector(getIsValidating)
  const functionDisabled = useAppSelector(isCertificateFunctionDisabled)

  if (!certificateMetadata || isShowSpinner) {
    return null
  }

  return (
    <div>
      <CreateCertificateFromCandidateModal resourceLink={candidateResourceLink} />
      <CandidateWithMessageModal resourceLink={candidateWithMessageResourceLink} />
      <SignCertificateModal />
      <SignCertificateErrorModal />
      <div className="ids-py-2 border-0 border-b border-solid border-neutral-40 bg-white">
        {/* The patient header's width and side padding, so the bar lines up with it: `wc-certificate-top-bar` takes the
            header's `--IDS__MAX-WIDTH` (index.css). `\_\_`: Tailwind reads `__` as spaces. */}
        <div className="wc-certificate-top-bar ids-small mx-auto flex max-w-[var(--IDS\_\_MAX-WIDTH)] items-center gap-5 [padding:var(--IDS\_\_CONTAINER-PADDING)]">
          <div className="flex flex-grow flex-wrap items-center gap-5">
            <NavigateBackButton />
            <CertificateHeaderStatuses
              certificateMetadata={certificateMetadata}
              questions={questions}
              isValidForSigning={isValidForSigning}
              isValidating={isValidating}
            />
          </div>
          <ShowHistory historyEntries={historyEntries} certificateMetadata={certificateMetadata} />
        </div>
      </div>
      <CertificateInfo
        certificateMetadata={certificateMetadata}
        buttons={
          <HeaderButtons resourceLinks={resourceLinks} certificateMetadata={certificateMetadata} functionDisabled={functionDisabled} />
        }
      />
    </div>
  )
}
