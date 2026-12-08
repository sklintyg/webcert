import { useState } from 'react'
import { useDispatch } from 'react-redux'
import { logSrsInteraction } from '../../../store/srs/srsActions'
import type { SrsQuestion } from '../../../types'
import { SrsEvent } from '../../../types'
import { classNames } from '../../../commonComponents'
import RadioButton from '../../Inputs/RadioButton'

interface Props {
  question: SrsQuestion
  onChange: (questionId: string, answerId: string) => void
  checkedOption: string
}

const SrsRiskFormQuestion = ({ question, onChange, checkedOption }: Props) => {
  const [currentValue, setCurrentValue] = useState(checkedOption ? checkedOption : '')
  const dispatch = useDispatch()

  const handleOnChange = (event: React.ChangeEvent<HTMLInputElement>) => {
    setCurrentValue(event.currentTarget.value)
    onChange(question.questionId, event.currentTarget.value)
    dispatch(logSrsInteraction(SrsEvent.SRS_QUESTION_ANSWERED))
  }

  // IDS's compact form group, the question its legend, its radios one group by name. Figma 1098:28770
  // draws a yes/no pair side by side and longer lists stacked.
  const isPair = question.answerOptions.length === 2

  return (
    <fieldset
      className={classNames('ids-form-group__fieldset ids-form-group__fieldset--compact', isPair && 'ids-form-group__fieldset--horizontal')}
    >
      <legend>{question.text}</legend>
      <div className="ids-form-group__content">
        {question.answerOptions.map((option) => {
          const key = `${question.questionId}-option-${option.id}`
          return (
            <RadioButton
              label={option.text}
              onChange={(event) => handleOnChange(event)}
              checked={currentValue === option.id}
              value={option.id}
              id={key}
              name={`srsQuestion-${question.questionId}`}
              key={key}
            />
          )
        })}
      </div>
    </fieldset>
  )
}

export default SrsRiskFormQuestion
