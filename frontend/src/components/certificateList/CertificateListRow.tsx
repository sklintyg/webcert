import { LinkButton, Tooltip, TooltipContent, TooltipTrigger } from '../../commonComponents'
import { getByType } from '@frontend/utils'
import { useState } from 'react'
import styled from 'styled-components'
import { ConfirmationModal } from '../../feature/certificate/Modals/ConfirmationModal'
import { LuaenaConfirmModal } from '../../feature/certificate/Modals/LuaenaConfirmModal'
import { MissingRelatedCertificateModal } from '../../feature/certificate/Modals/MissingRelatedCertificateModal'
import { StarFilledIcon, StarIcon } from '../../images'
import { createNewCertificate } from '../../store/certificate/certificateActions'
import { loadingCertificateTypes } from '../../store/patient/patientSelectors'
import { useAppDispatch, useAppSelector } from '../../store/store'
import type { Patient, ResourceLink } from '../../types'
import { ResourceLinkType } from '../../types'
import type { CertificateConfirmationModal } from '../../types/confirmModal'
import TextWithDynamicLinks from '../../utils/TextWithDynamicLinks'
import InfoBox from '../utils/InfoBox'
import TextWithInfoModal from '../utils/Modal/TextWithInfoModal'
import { CreateCertificateButton } from './CreateCertificateButton'
import { CertificateTypeInfoModal } from '../utils/Modal/CertificateTypeInfoModal'

const Star = styled.button`
  border: none;
  background: transparent;
  color: var(--ids-color-interactive-text-default);
`

const CertificateName = styled.div`
  flex: 1;
`

const ModalContent = styled.div`
  white-space: pre-line;
`

const UnderlinedLinkButton = styled(LinkButton)`
  text-decoration: underline !important;
  cursor: pointer;
`

export function CertificateListRow({
  certificateName,
  certificateInfo,
  id,
  issuerTypeId,
  preferenceClick,
  favorite,
  message,
  patient,
  links,
  confirmationModal,
  modalLink,
}: {
  certificateName: string
  certificateInfo: string
  id: string
  issuerTypeId: string
  preferenceClick: (...args: string[]) => void
  favorite: boolean
  message?: string
  patient?: Patient
  links: ResourceLink[]
  confirmationModal: CertificateConfirmationModal | null
  modalLink: string | null
}) {
  const dispatch = useAppDispatch()

  const isLoadingCertificateTypes = useAppSelector(loadingCertificateTypes)
  const [showMissingRelatedCertificateModal, setShowMissingRelatedCertificateModal] = useState(false)
  const [showLuaenaModal, setShowLuaenaModal] = useState(false)
  const [showConfirmModal, setShowConfirmModal] = useState(false)
  const [showCertificateTypeInfoModal, setShowCertificateTypeInfoModal] = useState(false)

  const createCertificateLink = getByType(links, ResourceLinkType.CREATE_CERTIFICATE)
  const missingRelatedCertificateLink = getByType(links, ResourceLinkType.MISSING_RELATED_CERTIFICATE_CONFIRMATION)

  const favoriteText = favorite ? 'Ta bort som favoritmarkerat intyg.' : 'Markera intyget som favorit och fäst högst upp i listan.'
  const onPreferenceClick = () => {
    preferenceClick(id)
  }

  const handleInfoModalClick = () => {
    setShowCertificateTypeInfoModal(true)
  }

  const handleCreateCertificate = (certificateType: string, patientId: string, links: ResourceLink[]) => {
    const createLuaena = links.some((link) => link.type === ResourceLinkType.CREATE_LUAENA_CONFIRMATION)
    const hasMissingRelatedCertificate = links.some((link) => link.type === ResourceLinkType.MISSING_RELATED_CERTIFICATE_CONFIRMATION)

    if (confirmationModal) {
      return setShowConfirmModal(true)
    }
    if (createLuaena) {
      return setShowLuaenaModal(true)
    }
    if (hasMissingRelatedCertificate) {
      return setShowMissingRelatedCertificateModal(true)
    }
    return dispatch(createNewCertificate({ certificateType, patientId }))
  }

  return (
    <>
      {patient && (
        <>
          {confirmationModal && (
            <ConfirmationModal
              open={showConfirmModal}
              setOpen={setShowConfirmModal}
              certificateType={id}
              patientId={patient.personId.id}
              {...confirmationModal}
            />
          )}
          <LuaenaConfirmModal patient={patient} setOpen={setShowLuaenaModal} open={showLuaenaModal} />
          {missingRelatedCertificateLink?.type !== undefined && (
            <MissingRelatedCertificateModal
              createCertificateType={id}
              confirmButtonText={'Skapa intyg'}
              patient={patient}
              setOpen={setShowMissingRelatedCertificateModal}
              open={showMissingRelatedCertificateModal}
              {...missingRelatedCertificateLink}
            />
          )}
          {modalLink && (
            <CertificateTypeInfoModal
              certificateType={id}
              patientId={patient.personId.id}
              open={showCertificateTypeInfoModal}
              setOpen={setShowCertificateTypeInfoModal}
            />
          )}
        </>
      )}
      <div data-testid={`certificate-list-row-${id}`}>
        <div className="flex items-center">
          <Tooltip>
            <TooltipTrigger asChild>
              <Star className="ids-mr-2" tabIndex={0} onClick={onPreferenceClick} aria-label={favoriteText}>
                {favorite ? <StarFilledIcon /> : <StarIcon />}
              </Star>
            </TooltipTrigger>
            <TooltipContent small>{favoriteText}</TooltipContent>
          </Tooltip>

          <CertificateName>
            <span className="font-bold">{certificateName}</span> {issuerTypeId}
          </CertificateName>
          <TextWithInfoModal text="Om intyget" modalTitle={`Om ${certificateName}`} className="ids-mr-3">
            <ModalContent>
              <TextWithDynamicLinks text={certificateInfo} />
            </ModalContent>
          </TextWithInfoModal>
          {patient && createCertificateLink && (
            <CreateCertificateButton
              id={id}
              onClick={(certificateType: string) => {
                handleCreateCertificate(certificateType, patient.personId.id, links)
              }}
              disabled={isLoadingCertificateTypes}
              {...createCertificateLink}
            />
          )}
        </div>
        {message && (
          <div className="ids-pt-1">
            <InfoBox type="observe">
              {message}{' '}
              {modalLink && (
                <UnderlinedLinkButton
                  tabIndex={0}
                  role="button"
                  onClick={handleInfoModalClick}
                  onKeyDown={(e) => {
                    if (e.key === 'Enter' || e.key === ' ') {
                      e.preventDefault()
                      handleInfoModalClick()
                    }
                  }}
                >
                  {modalLink}
                </UnderlinedLinkButton>
              )}
            </InfoBox>
          </div>
        )}
        <div className="ids-divider mt-[0.55rem] mb-[0.8rem]" />
      </div>
    </>
  )
}
