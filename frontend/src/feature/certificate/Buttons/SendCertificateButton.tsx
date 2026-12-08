import { useDispatch } from 'react-redux'
import type { ButtonSize } from '../../../components/Inputs/CustomButton'
import ButtonWithConfirmModal from '../../../components/utils/Modal/ButtonWithConfirmModal'
import { sendCertificate } from '../../../store/certificate/certificateActions'
import type { CertificateMetadata } from '../../../types'
import { sanitizeText } from '../../../utils'

interface Props {
  name: string
  title?: string
  description: string
  body?: string
  enabled: boolean
  certificateMetadata: CertificateMetadata
  functionDisabled: boolean
  size?: ButtonSize
}

const SendCertificateButton = ({ name, title, description, enabled, body, certificateMetadata, functionDisabled, size }: Props) => {
  const dispatch = useDispatch()

  return (
    <ButtonWithConfirmModal
      disabled={!enabled}
      description={description}
      name={name}
      modalTitle={title ?? name}
      icon="email"
      onConfirm={() => {
        dispatch(sendCertificate(certificateMetadata.id))
      }}
      confirmButtonText={name}
      declineButtonText="Avbryt"
      confirmButtonDisabled={functionDisabled}
      buttonTestId="send-certificate-button"
      size={size}
    >
      {body && <div dangerouslySetInnerHTML={sanitizeText(body)} />}{' '}
    </ButtonWithConfirmModal>
  )
}

export default SendCertificateButton
