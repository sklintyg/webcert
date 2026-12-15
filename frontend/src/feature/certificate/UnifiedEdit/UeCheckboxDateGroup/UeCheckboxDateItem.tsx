import { format } from 'date-fns'
import styled from 'styled-components'
import Checkbox from '../../../../components/Inputs/Checkbox'
import DatePickerCustom from '../../../../components/Inputs/DatePickerCustom/DatePickerCustom'
import QuestionValidationTexts from '../../../../components/Validation/QuestionValidationTexts'
import type { ValidationError, ValueDate } from '../../../../types'
import { _format } from '../../../../utils'
import { DATES_UNDER_CHECKBOX } from '../datesUnderCheckbox'

const Wrapper = styled.div`
  display: flex;
  flex-wrap: wrap;
  align-items: baseline;
  column-gap: 1.5rem;
  :not(:last-child) {
    padding-bottom: 0.9375rem;
  }

  /* The checkbox's flex is set here and nowhere else: a Tailwind flex utility on it is !important and
     would win over both layouts. */

  /* Beside: the checkbox takes the row's free width and wraps a long label 24 px before the date field,
     which stays at the row's right end. */
  justify-content: space-between;
  > .ids-checkbox {
    flex: 1 1 0%;
    min-width: 0;
  }

  /* Under, at the breakpoint Bedömning shares: the checkbox fills its row, so the field starts the row
     below, left-aligned with the checkbox. */
  ${DATES_UNDER_CHECKBOX} {
    > .ids-checkbox {
      flex: 0 0 100%;
      margin-bottom: 0.5rem;
    }
  }
`

const ValidationWrapper = styled.div`
  flex: 0 !important;
  flex-basis: 100% !important;
  margin-top: 0;
`

export const UeCheckboxDateItem = ({
  value,
  onChange,
  disabled,
  validationErrors,
  hasValidationError,
  maxDate,
  minDate,
  label,
  id,
}: {
  value: ValueDate
  onChange: (val: ValueDate) => void
  disabled: boolean
  validationErrors: ValidationError[]
  hasValidationError: boolean
  maxDate?: string
  minDate?: string
  label: string
  id: string
}) => {
  const handleDatepickerChange = (date: string) => onChange({ ...value, date })

  return (
    <Wrapper>
      <Checkbox
        id={`checkbox_${id}`}
        label={label}
        checked={value.date ? value.date.length > 0 : false}
        vertical={true}
        disabled={disabled}
        onChange={(event) => {
          onChange({ ...value, date: event.target.checked ? format(new Date(), _format) : undefined })
        }}
        hasValidationError={hasValidationError}
      />
      <DatePickerCustom
        disabled={disabled}
        textInputOnChange={handleDatepickerChange}
        setDate={handleDatepickerChange}
        inputString={value.date ? value.date : null}
        displayValidationErrorOutline={hasValidationError || validationErrors.length > 0}
        max={maxDate}
        min={minDate}
      />
      <ValidationWrapper>
        <QuestionValidationTexts validationErrors={validationErrors} />
      </ValidationWrapper>
    </Wrapper>
  )
}
