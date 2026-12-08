import { useDispatch } from 'react-redux'
import type { ButtonSize } from '../../../components/Inputs/CustomButton'
import ButtonWithConfirmModal from '../../../components/utils/Modal/ButtonWithConfirmModal'
import { copyCertificate } from '../../../store/certificate/certificateActions'
import type { CertificateMetadata } from '../../../types'
import { sanitizeText } from '../../../utils'

interface Props {
  name: string
  description: string
  body?: string
  enabled: boolean
  certificateMetadata: CertificateMetadata
  functionDisabled: boolean
  size?: ButtonSize
}

const CopyCertificateButton = ({ name, description, body, enabled, functionDisabled, size }: Props) => {
  const dispatch = useDispatch()

  const handleConfirm = () => {
    return () => dispatch(copyCertificate())
  }

  return (
    <ButtonWithConfirmModal
      name={name}
      description={description}
      disabled={!enabled}
      icon="copy-file"
      modalTitle="Kopiera låst utkast"
      onConfirm={handleConfirm()}
      confirmButtonText={'Kopiera'}
      confirmButtonDisabled={functionDisabled}
      buttonTestId="copy-certificate-button"
      size={size}
    >
      <div dangerouslySetInnerHTML={sanitizeText(body as string)}></div>
    </ButtonWithConfirmModal>
  )
}

export default CopyCertificateButton
