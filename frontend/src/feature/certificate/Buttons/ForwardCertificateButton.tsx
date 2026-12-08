import { useDispatch } from 'react-redux'
import { CustomButton } from '../../../components/Inputs/CustomButton'
import ButtonWithConfirmModal from '../../../components/utils/Modal/ButtonWithConfirmModal'
import { forwardCertificate } from '../../../store/certificate/certificateActions'
import { useAppSelector } from '../../../store/store'
import { getConfig } from '../../../store/utils/utilsSelectors'
import { ResourceLinkType } from '../../../types'

interface Props {
  name: string
  description: string
  enabled: boolean
  unitName: string
  careProviderName: string
  forwarded: boolean
  certificateId: string
  type: ResourceLinkType
  certificateType: string
  functionDisabled: boolean
  /** The button's look; primary at size m when left out, as on the certificate page. */
  buttonStyle?: 'primary' | 'secondary'
  size?: 's' | 'm' | 'l'
  /** Classes added to its button, in either state, as `CustomButton`'s `buttonClasses`. */
  buttonClasses?: string
}

function ForwardCertificateButton({
  name,
  description,
  enabled,
  functionDisabled,
  unitName,
  careProviderName,
  forwarded,
  certificateId,
  type,
  buttonStyle = 'primary',
  size,
  buttonClasses,
}: Readonly<Props>) {
  const dispatch = useDispatch()
  const config = useAppSelector(getConfig)

  const subject = encodeURIComponent(
    type === ResourceLinkType.FORWARD_CERTIFICATE
      ? `Du har blivit tilldelad ett ej signerat utkast i Webcert på enhet ${unitName} för vårdgivare ${careProviderName}`
      : `Ett ärende ska hanteras i Webcert på enhet ${unitName} för vårdgivare ${careProviderName}`
  )
  const url = `${config.forwardDraftOrQuestionUrl}${certificateId}${type !== ResourceLinkType.FORWARD_CERTIFICATE ? '/questions' : ''}`

  const body = encodeURIComponent(
    `Klicka på länken för att ${
      type === ResourceLinkType.FORWARD_CERTIFICATE ? 'gå till utkastet' : 'hantera ärendet'
    }: ${url}\r\nOBS! Sätt i ditt SITHS-kort innan du klickar på länken.`
  )

  const handleEmailSend = () => {
    window.open(`mailto:?subject=${subject}&body=${body}`, '_blank')
  }

  if (forwarded) {
    return (
      <CustomButton
        buttonStyle={buttonStyle}
        size={size}
        buttonClasses={buttonClasses}
        disabled={!enabled}
        onClick={handleEmailSend}
        tooltip={description}
        data-testid="forward-certificate-button"
        icon="share"
      >
        {name}
      </CustomButton>
    )
  }

  return (
    <ButtonWithConfirmModal
      disabled={!enabled}
      description={description}
      name={name}
      buttonStyle={buttonStyle}
      size={size}
      buttonClasses={buttonClasses}
      icon="share"
      modalTitle="Markera som vidarebefordrad?"
      onConfirm={() => dispatch(forwardCertificate({ certificateId: certificateId, forward: true }))}
      onClick={handleEmailSend}
      confirmButtonText="Ja"
      declineButtonText="Nej"
      buttonTestId="forward-certificate-button"
      confirmButtonDisabled={functionDisabled}
    >
      <p>Vill du markera {type === ResourceLinkType.FORWARD_CERTIFICATE ? 'utkastet' : 'ärendet'} som vidarebefordrat?</p>
    </ButtonWithConfirmModal>
  )
}

export default ForwardCertificateButton
