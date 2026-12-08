import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { CustomButton } from '../../../components/Inputs/CustomButton'
import { resetForm as resetStep01Form } from '../../../store/pp/ppStep01ReducerSlice'
import { resetForm as resetStep02Form } from '../../../store/pp/ppStep02ReducerSlice'
import { useAppDispatch } from '../../../store/store'
import { PPCancelDialog } from './PPCancelDialog'

/**
 * The steps' button row and its cancel dialog, as the design draws them. "Avbryt" is
 * IDS's tertiary button, built as `PaginationButton` builds it, since `CustomButton` has no
 * tertiary style. The dialog is `PPCancelDialog`, shared with `/edit`.
 */
export function PPRegistrationAction({ prevStep, continueText = 'Fortsätt' }: { prevStep?: number; continueText?: string }) {
  const [showCancelModal, setShowCancelModal] = useState(false)
  const navigate = useNavigate()
  const dispatch = useAppDispatch()

  const stay = () => setShowCancelModal(false)

  const leave = () => {
    setShowCancelModal(false)
    dispatch(resetStep01Form())
    dispatch(resetStep02Form())
    navigate('/')
  }

  return (
    <>
      <PPCancelDialog open={showCancelModal} onStay={stay} onLeave={leave} />

      <div className="flex gap-3">
        <button type="button" className="ids-button ids-button--tertiary" onClick={() => setShowCancelModal(true)}>
          Avbryt
        </button>
        <CustomButton buttonStyle="secondary" onClick={() => navigate(prevStep ? `/register/step-${prevStep}` : '/register')}>
          Tillbaka
        </CustomButton>
        <CustomButton buttonStyle="primary" type="submit">
          {continueText}
        </CustomButton>
      </div>
    </>
  )
}
