import { useAppSelector } from '../../../store/store'
import type { ChangeEvent } from 'react'
import { useState } from 'react'
import { useDispatch } from 'react-redux'
import Checkbox from '../../../components/Inputs/Checkbox'
import { CustomButton } from '../../../components/Inputs/CustomButton'
import InfoBox from '../../../components/utils/InfoBox'
import ModalBase from '../../../components/utils/Modal/ModalBase'
import { throwError } from '../../../store/error/errorActions'
import { ErrorCode, ErrorType } from '../../../store/error/errorReducer'
import { setUserPreference } from '../../../store/user/userActions'
import { isDoctor } from '../../../store/user/userSelectors'

interface Props {
  showModal: boolean
  preferenceKey: string
}

const ProtectedUserApprovalModal = ({ showModal, preferenceKey }: Props) => {
  const dispatch = useDispatch()
  const [approved, setApproved] = useState(false)
  const isUserDoctor = useAppSelector(isDoctor)
  const [open, setOpen] = useState(true)

  if (!showModal) {
    return null
  }

  const onCheckboxChange = (event: ChangeEvent<HTMLInputElement>) => {
    setApproved(event.target.checked)
  }

  const onCancel = () => {
    dispatch(throwError({ type: ErrorType.ROUTE, errorCode: ErrorCode.NOT_APPROVED_PROTECTED_PERSON_AGREEMENT }))
  }

  const onConfirm = () => {
    if (approved) {
      setOpen(false)
      dispatch(setUserPreference({ key: preferenceKey, value: 'true' }))
    }
  }

  return (
    <ModalBase
      open={open}
      handleClose={onCancel}
      closeOnBackdropClick={false}
      title={'Användning av Webcert med skyddade personuppgifter'}
      buttons={
        <>
          <CustomButton buttonStyle={'primary'} disabled={!approved} text={'Till Webcert'} onClick={onConfirm} />
          <CustomButton text={'Avbryt'} onClick={onCancel} />
        </>
      }
      content={
        <>
          <InfoBox type={'observe'}>
            <p>Du har skyddade personuppgifter.</p>
          </InfoBox>
          <p className="font-bold ids-py-2"> Att använda Webcert med en skyddade personuppgifter innebär:</p>
          <ul>
            {isUserDoctor && (
              <li>
                När du signerar ett intyg kommer ditt namn och information om den vårdgivare och vårdenhet intyget är utfärdat på, vara
                synligt.
              </li>
            )}
            <li>
              Vid kommunikation med Försäkringskassan kring ett intyg, kommer ditt namn att vara synligt. Detta kan göra att information om
              dig och var du arbetar kan spridas.
            </li>
          </ul>
          <p className="ids-py-2">
            Vill du ändå gå vidare och använda Webcert kan du göra det, efter att du godkänt att du tagit del av denna information. Detta
            godkännande behöver du bara göra en gång.
          </p>
          <p>Vill du inte använda Webcert, eller av annan anledning väljer att avbryta, så kommer Webcert att avslutas.</p>
          <Checkbox onChange={onCheckboxChange} label={'Jag förstår och godkänner.'} checked={approved} />
        </>
      }
    />
  )
}

export default ProtectedUserApprovalModal
