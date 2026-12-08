import { useDispatch } from 'react-redux'
import { CustomButton } from '../../../components/Inputs/CustomButton'
import type { ButtonSize } from '../../../components/Inputs/CustomButton'
import { showRelatedCertificate } from '../../../store/certificate/certificateActions'

interface Props {
  name: string
  description: string
  enabled: boolean
  certificateId: string
  functionDisabled: boolean
  size?: ButtonSize
}

const ShowRelatedCertificateButton = ({ name, description, enabled, certificateId, size }: Props) => {
  const dispatch = useDispatch()

  const handleClick = () => {
    dispatch(showRelatedCertificate({ certificateId: certificateId }))
  }

  return (
    <CustomButton
      tooltip={description}
      disabled={!enabled}
      icon="visibility"
      buttonStyle="primary"
      text={name}
      onClick={handleClick}
      size={size}
    />
  )
}

export default ShowRelatedCertificateButton
