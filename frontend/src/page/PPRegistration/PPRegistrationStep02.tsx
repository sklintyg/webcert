import { useNavigate } from 'react-router-dom'
import { validateData } from '../../store/pp/ppStep02ReducerSlice'
import store, { useAppDispatch } from '../../store/store'
import { AddressLookupStatusBox } from './components/AddressLookupStatusBox'
import { PPForm } from './components/PPForm'
import { PPPage } from './components/PPPage'
import { PPRegistrationAction } from './components/PPRegistrationActions'
import { PPStep02Fields } from './components/PPStep02/PPStep02Fields'
import { PPStep02Intro } from './components/PPStep02/PPStep02Intro'
import { useFocusFirstInvalid } from './hooks/useFocusFirstInvalid'

export function PPRegistrationStep02() {
  const dispatch = useAppDispatch()
  const navigate = useNavigate()
  const focusFirstInvalid = useFocusFirstInvalid()

  return (
    <PPPage>
      <PPStep02Intro />
      <PPForm
        onSubmit={(event) => {
          event.preventDefault()
          dispatch(validateData())
          if (store.getState().ui.pp.step02.errors) {
            focusFirstInvalid()
          } else {
            navigate('/register/step-3')
          }
        }}
        actions={
          <>
            <AddressLookupStatusBox />
            <PPRegistrationAction prevStep={1} />
          </>
        }
      >
        <PPStep02Fields />
      </PPForm>
    </PPPage>
  )
}
