import { useAppSelector } from '../../../store/store'
import { isEqual } from 'lodash-es'
import React from 'react'
import { useDispatch } from 'react-redux'
import Checkbox from '../../../components/Inputs/Checkbox'
import { CustomButton } from '../../../components/Inputs/CustomButton'
import type { ButtonSize } from '../../../components/Inputs/CustomButton'
import ButtonWithConfirmModal from '../../../components/utils/Modal/ButtonWithConfirmModal'
import { renewCertificate } from '../../../store/certificate/certificateActions'
import { setUserPreference } from '../../../store/user/userActions'
import { getUser } from '../../../store/user/userSelectors'
import { sanitizeText } from '../../../utils'

interface Props {
  name: string
  description: string
  enabled: boolean
  body?: string
  certificateId: string
  functionDisabled: boolean
  /** The button's look; primary when left out, as on the certificate page. */
  buttonStyle?: 'primary' | 'secondary'
  size?: ButtonSize
}

const RenewCertificateButton = ({
  name,
  description,
  enabled,
  body,
  functionDisabled,
  certificateId,
  buttonStyle = 'primary',
  size,
}: Props) => {
  const dispatch = useDispatch()
  const [checked, setChecked] = React.useState(false)
  const user = useAppSelector(getUser, isEqual)
  const dontShowFornyaDialog = 'wc.dontShowFornyaDialog'
  const showModal = user?.preferences?.[dontShowFornyaDialog] !== 'true'

  const handleConfirm = () => {
    if (checked) {
      dispatch(setUserPreference({ key: dontShowFornyaDialog, value: 'true' }))
    }
    dispatch(renewCertificate({ certificateId: certificateId }))
  }

  const handleClick = () => {
    dispatch(renewCertificate({ certificateId: certificateId }))
  }

  const onCheckboxChange: React.ChangeEventHandler<HTMLInputElement> = (event) => {
    setChecked(event.currentTarget.checked)
  }

  const getButton = () => {
    if (showModal) {
      return (
        <ButtonWithConfirmModal
          disabled={!enabled}
          onConfirm={handleConfirm}
          modalTitle={'Förnya intyg'}
          confirmButtonText={'Förnya'}
          name={name}
          description={description}
          buttonStyle={buttonStyle}
          icon="reload"
          confirmButtonDisabled={functionDisabled}
          buttonTestId="renew-certificate-button"
          size={size}
        >
          <div className={'ids-pb-4'} dangerouslySetInnerHTML={sanitizeText(body as string)} />
          <Checkbox id={'renew-modal-checkbox'} disabled={false} onChange={onCheckboxChange} label={'Visa inte igen.'} checked={checked} />
        </ButtonWithConfirmModal>
      )
    }
    return (
      <CustomButton
        tooltip={description}
        disabled={!enabled}
        text={name}
        buttonStyle={buttonStyle}
        data-testid="renew-certificate-button"
        icon="reload"
        onClick={handleClick}
        size={size}
      />
    )
  }

  return getButton()
}

export default RenewCertificateButton
