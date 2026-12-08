import { useState } from 'react'
import { CauseOfDeathLetter } from '../../../../components/UnifiedView/UvCauseOfDeath/CauseOfDeathLetter'
import { updateCertificateDataElement } from '../../../../store/certificate/certificateActions'
import { getVisibleValidationErrors } from '../../../../store/certificate/certificateSelectors'
import { useAppDispatch, useAppSelector } from '../../../../store/store'
import type { CertificateDataElement, ConfigUeCauseOfDeath, ValueCauseOfDeath } from '../../../../types'
import UeCauseOfDeathControl from './UeCauseOfDeathControl'

interface Props {
  disabled?: boolean
  question: CertificateDataElement
}

const UeCauseOfDeath = ({ disabled, question }: Props) => {
  const dispatch = useAppDispatch()
  const config = question.config as ConfigUeCauseOfDeath
  const validationErrors = useAppSelector(getVisibleValidationErrors(question.id))
  const [currentValue, setCurrentValue] = useState<ValueCauseOfDeath>(question.value as ValueCauseOfDeath)

  const handleChange = (value: ValueCauseOfDeath) => {
    setCurrentValue(value)
    dispatch(
      updateCertificateDataElement({
        ...question,
        value,
      })
    )
  }

  return (
    // 20 px above each form group but its parent's first: the draft form's spacing between groups
    <div className="mt-5 first:mt-0">
      {config.title}
      <div className="flex">
        {config.label && <CauseOfDeathLetter data-testid="cause-of-death-letter">{config.label}</CauseOfDeathLetter>}
        <div className="min-w-0 flex-1">
          <UeCauseOfDeathControl
            config={config.causeOfDeath}
            value={currentValue}
            disabled={disabled}
            onChange={handleChange}
            validation={question.validation}
            validationErrors={validationErrors}
          />
        </div>
      </div>
    </div>
  )
}

export default UeCauseOfDeath
