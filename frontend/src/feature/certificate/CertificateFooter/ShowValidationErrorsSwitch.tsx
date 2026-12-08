import { useAppSelector } from '../../../store/store'
import { useState } from 'react'
import { useDispatch } from 'react-redux'
import { hideValidationErrors, showValidationErrors } from '../../../store/certificate/certificateActions'
import { getShowValidationErrors } from '../../../store/certificate/certificateSelectors'

const ShowValidationErrorsSwitch = () => {
  const showErrors = useAppSelector(getShowValidationErrors)
  const dispatch = useDispatch()
  const [toggled, setToggled] = useState(showErrors)

  const handleToggle = () => {
    dispatch(toggled ? hideValidationErrors() : showValidationErrors())
    setToggled(!toggled)
  }

  return (
    <div className="ids-checkbox">
      <input type="checkbox" id="show-validation-errors" name="show-validation-errors" checked={toggled} onChange={handleToggle} />
      <label className="ids-label ids-label--clickable" htmlFor="show-validation-errors">
        Visa vad som saknas
      </label>
    </div>
  )
}

export default ShowValidationErrorsSwitch
