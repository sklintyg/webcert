import { useState } from 'react'
import { CustomButton } from '../../../components/Inputs/CustomButton'
import { ConfirmModal } from '../../../components/utils/Modal/ConfirmModal'
import { startSignCertificate } from '../../../store/certificate/certificateActions'
import { getIsValidating, getIsValidForSigning, getSigningStatus } from '../../../store/certificate/certificateSelectors'
import { useAppDispatch, useAppSelector } from '../../../store/store'
import type { ResourceLink } from '../../../types'
import { CertificateSignStatus, ResourceLinkType } from '../../../types'
import type { CertificateConfirmationModal } from '../../../types/confirmModal'
import { ConfirmationModal } from '../Modals/ConfirmationModal'

interface Props extends ResourceLink {
  canSign: boolean
  signConfirmationModal?: CertificateConfirmationModal | null
  functionDisabled: boolean
}

const SignAndSendButton = ({ name, canSign, title, description, enabled, body, type, functionDisabled, signConfirmationModal }: Props) => {
  const dispatch = useAppDispatch()
  const isValidForSigning = useAppSelector(getIsValidForSigning)
  const isValidating = useAppSelector(getIsValidating)
  const signingStatus = useAppSelector(getSigningStatus)
  const isSigning = signingStatus === CertificateSignStatus.PROCESSING || signingStatus === CertificateSignStatus.WAIT_FOR_SIGN
  const [confirmModalOpen, setConfirmModalOpen] = useState(false)
  const [confirmationModalOpen, setConfirmationModalOpen] = useState(false)
  const disabled = isValidating || isSigning || !enabled || functionDisabled
  const showMetaConfirmationModal = canSign && signConfirmationModal

  return (
    <>
      {signConfirmationModal && (
        <ConfirmationModal open={confirmationModalOpen} setOpen={setConfirmationModalOpen} {...signConfirmationModal} />
      )}
      <ConfirmModal
        modalTitle={title ?? name}
        onConfirm={() => (showMetaConfirmationModal ? setConfirmationModalOpen(true) : dispatch(startSignCertificate()))}
        disabled={disabled}
        confirmButtonText={showMetaConfirmationModal ? 'Fortsätt signering' : name}
        open={confirmModalOpen}
        hideConfirmButton={!canSign}
        setOpen={setConfirmModalOpen}
        declineButtonText={canSign ? 'Avbryt' : 'Stäng'}
      >
        <div>
          <p>{body}</p>
        </div>
      </ConfirmModal>
      <CustomButton
        tooltip={description}
        buttonStyle={'primary'}
        disabled={confirmModalOpen || disabled}
        icon="edit"
        data-testid="sign-certificate-button"
        onClick={() => {
          if (isValidForSigning && (type === ResourceLinkType.SIGN_CERTIFICATE_CONFIRMATION || Boolean(signConfirmationModal))) {
            if (type === ResourceLinkType.SIGN_CERTIFICATE_CONFIRMATION) {
              setConfirmModalOpen(true)
            } else if (showMetaConfirmationModal) {
              setConfirmationModalOpen(true)
            }
          } else {
            dispatch(startSignCertificate())
          }
        }}
        text={name}
      />
    </>
  )
}

export default SignAndSendButton
