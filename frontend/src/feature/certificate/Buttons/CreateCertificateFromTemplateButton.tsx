import { useDispatch } from 'react-redux'
import type { ButtonSize } from '../../../components/Inputs/CustomButton'
import ButtonWithConfirmModal from '../../../components/utils/Modal/ButtonWithConfirmModal'
import { createCertificateFromTemplate } from '../../../store/certificate/certificateActions'
import type { CertificateMetadata } from '../../../types'
import { sanitizeText } from '../../../utils'

interface Props {
  name: string
  title?: string
  description: string
  enabled: boolean
  body?: string
  certificateMetadata: CertificateMetadata
  size?: ButtonSize
}

const CreateCertificateFromTemplateButton = ({ name, title, description, enabled, body, size }: Props) => {
  const dispatch = useDispatch()

  const handleConfirm = () => {
    dispatch(createCertificateFromTemplate())
  }

  return (
    <ButtonWithConfirmModal
      disabled={!enabled}
      onConfirm={handleConfirm}
      modalTitle={title ?? name}
      confirmButtonText={name}
      name={name}
      description={description}
      icon="document"
      buttonTestId="create-certificate-from-template-button"
      size={size}
    >
      <div className={'ids-pb-4'} dangerouslySetInnerHTML={sanitizeText(body as string)}></div>
    </ButtonWithConfirmModal>
  )
}

export default CreateCertificateFromTemplateButton
