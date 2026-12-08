import { useAppSelector } from '../../../store/store'
import type { ChangeEvent } from 'react'
import { useDispatch } from 'react-redux'
import { updateHasUpdatedAnswers, updateSickLeaveChoice } from '../../../store/srs/srsActions'
import { getIsCertificateRenewed, getSickLeaveChoice } from '../../../store/srs/srsSelectors'
import { SrsSickLeaveChoice } from '../../../types'
import RadioButton from '../../Inputs/RadioButton'
import { getSickLeaveChoicesLabel } from '../srsUtils'

const SrsSickLeaveChoices = () => {
  const buttons = [SrsSickLeaveChoice.NEW, SrsSickLeaveChoice.EXTENSION, SrsSickLeaveChoice.EXTENSION_AFTER_60_DAYS]
  const choice = useAppSelector(getSickLeaveChoice)
  const dispatch = useDispatch()
  const isCertificateRenewal = useAppSelector(getIsCertificateRenewed)

  const onChange = (event: ChangeEvent<HTMLInputElement>) => {
    dispatch(updateSickLeaveChoice(SrsSickLeaveChoice[event.currentTarget.value as keyof typeof SrsSickLeaveChoice]))
    dispatch(updateHasUpdatedAnswers(true))
  }

  // IDS's compact form group, as IDSRadioGroup renders it, the radios stacked as Figma 1098:28770 draws them
  // and one group by name, so Tab stops on it once and the arrow keys choose.
  return (
    <fieldset className="ids-form-group__fieldset ids-form-group__fieldset--compact">
      <legend>Riskberäkningen gäller:</legend>
      <div className="ids-form-group__content">
        {buttons.map((button, index) => {
          return (
            <RadioButton
              label={getSickLeaveChoicesLabel(buttons[index])}
              onChange={onChange}
              key={`srsChoice${index}`}
              id={`srsChoice${index}`}
              name="srsSickLeaveChoice"
              disabled={index === 0 ? isCertificateRenewal : false}
              value={button.toString()}
              checked={button.toString() === choice.toString()}
            />
          )
        })}
      </div>
    </fieldset>
  )
}

export default SrsSickLeaveChoices
