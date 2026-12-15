import { addDays, isValid } from 'date-fns'
import { useCallback, useEffect, useRef, useState } from 'react'
import styled from 'styled-components'
import Checkbox from '../../../../components/Inputs/Checkbox'
import DatePickerCustom from '../../../../components/Inputs/DatePickerCustom/DatePickerCustom'
import QuestionValidationTexts from '../../../../components/Validation/QuestionValidationTexts'
import type { ValidationError, ValueDateRange } from '../../../../types'
import {
  _dateReg,
  _dateRegDashesOptional,
  dayCodeReg,
  formatDateToString,
  getPeriodWorkDays,
  getPeriodWorkHours,
  getValidDate,
  monthCodeReg,
  parseDayCodes,
  weekCodeReg,
} from '../../../../utils'
import { DATES_UNDER_CHECKBOX } from '../datesUnderCheckbox'

const regexArray = [dayCodeReg, weekCodeReg, monthCodeReg]

const FROM_LABEL = 'Fr.o.m'

const DatesWrapper = styled.div`
  display: flex;
  align-items: center;

  p {
    margin-right: 8px;
  }

  label {
    margin-right: 0.625em;
  }

  /* A date field as wide as a full date beside IDS's calendar button, not half the row, so the row's
     free width falls between the period's label and "Fr.o.m": IDS sets the field 100% of this wrapper,
     with 4.25rem on its right for the button; --ids-120 holds the 12 px padding, the border and
     "ÅÅÅÅ-MM-DD", 103 px in 16 px Open Sans. */
  .ids-datepicker__input-wrapper {
    width: calc(var(--ids-120) + 4.25rem);
  }

  /* Under the checkbox, each label is as wide as "Fr.o.m", the wider, so t.o.m's field lines up under
     Fr.o.m's when the two stack: a hidden copy of "Fr.o.m" on a line of no height below the label's text.
     Hidden, it is not part of the label's accessible name. */
  ${DATES_UNDER_CHECKBOX} {
    label::after {
      content: '${FROM_LABEL}';
      display: block;
      height: 0;
      overflow: hidden;
      visibility: hidden;
    }
  }
`
/* The space before the next period falls after the period's validation message and working hours,
   not between its row and its message. */
const FieldWrapper = styled.div`
  :not(:last-child) {
    padding-bottom: 0.9375rem;
  }
`
const DateRangeWrapper = styled.div`
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  /* A long period's label ("Helt nedsatt förmåga att delta i aktivitet") wraps 24 px before "Fr.o.m"
     rather than push the dates out of the card: the date fields keep their width, the label takes the rest. */
  column-gap: 1.5rem;

  ${DATES_UNDER_CHECKBOX} {
    flex-direction: column;
    align-items: flex-start;
    row-gap: 0.5rem;
  }
`
const DateGrid = styled.div`
  display: grid;
  align-items: baseline;
  grid-template-columns: auto auto;
  column-gap: 2rem;
  /* Under the checkbox, Fr.o.m and t.o.m stand beside each other where the two fit the card's width and
     wrap, Fr.o.m above t.o.m, where they do not: on their own width, with no breakpoint of their own. */
  ${DATES_UNDER_CHECKBOX} {
    display: flex;
    flex-wrap: wrap;
    row-gap: 0.5rem;
  }
`

export function UeCheckboxDateRangeListField({
  label,
  field,
  value,
  onChange,
  periodStartingDate,
  disabled,
  baseWorkHours,
  validationErrors,
  hasValidationError,
  min,
  max,
}: {
  label: string
  field: string
  value: ValueDateRange
  onChange: (value: ValueDateRange) => void
  periodStartingDate: string
  disabled: boolean
  baseWorkHours: string
  validationErrors: ValidationError[]
  hasValidationError: boolean
  min?: string
  max?: string
}) {
  const fromTextInputRef = useRef<null | HTMLInputElement>(null)
  const tomTextInputRef = useRef<null | HTMLInputElement>(null)
  const [workHoursPerWeek, setWorkHoursPerWeek] = useState<null | number | string>(null)
  const [workDaysPerWeek, setWorkDaysPerWeek] = useState<null | number>(null)

  useEffect(() => {
    const fromDateString = value.from ?? ''
    const toDateString = value.to ?? ''

    if (!baseWorkHours || baseWorkHours === '0' || baseWorkHours === '') {
      setWorkHoursPerWeek(null)
      setWorkDaysPerWeek(null)
    } else {
      if (!fromDateString || !toDateString || !parseInt(baseWorkHours)) return

      const fromDate = getValidDate(fromDateString)
      const toDate = getValidDate(toDateString)

      if (fromDate && toDate) {
        const workingHoursPerWeek = getPeriodWorkHours(parseInt(baseWorkHours), field)
        const periodWorkDays = getPeriodWorkDays(fromDate, toDate)

        setWorkHoursPerWeek(workingHoursPerWeek)
        setWorkDaysPerWeek(periodWorkDays)
      }
    }
  }, [baseWorkHours, field, value.from, value.to])

  const handleFromChanged = (from: string) => {
    onChange({ ...value, from })
  }
  const handleToChanged = (to: string) => {
    onChange({ ...value, to })
  }

  const handleToTextInputOnBlur = () => {
    if (!value.to || !value.from || !getValidDate(value.from)) {
      return
    }

    const fromDate = getValidDate(value.from)

    const inputMatchesRegex = regexArray.some((reg) => reg.test(value.to ?? ''))

    if (inputMatchesRegex && fromDate) {
      const numberOfDaysToAdd = parseDayCodes(value.to)

      if (numberOfDaysToAdd) {
        //Befintliga webcert drar bort en dag i beräkningen
        const newDate = addDays(fromDate, numberOfDaysToAdd - 1)
        handleToChanged(formatDateToString(newDate))
      }
    } else if (_dateReg.test(value.to) || _dateRegDashesOptional.test(value.to)) {
      const newDate = getValidDate(value.to)

      if (newDate && isValid(newDate)) {
        handleToChanged(formatDateToString(newDate))
      }
    }
  }

  const shouldDisplayValidationErrorOutline = useCallback(
    (id: string, field: string) =>
      Boolean(
        hasValidationError ||
          validationErrors.find((v: ValidationError) =>
            [`${field}.${id}`, `${id}.${field}`, `row.${id}`, `period.${id}.${field}`, `sjukskrivningar.period.${id}.${field}`].includes(
              v.field
            )
          )
      ),
    [hasValidationError, validationErrors]
  )

  return (
    <FieldWrapper>
      <DateRangeWrapper data-testid={`${field}-period`}>
        <Checkbox
          id={`${field}-checkbox`}
          hasValidationError={hasValidationError || validationErrors.length > 0}
          checked={!!value.from || !!value.to}
          onChange={(event) => {
            if (event.target.checked) {
              tomTextInputRef.current?.focus()
              handleFromChanged(periodStartingDate)
            } else {
              onChange({ ...value, from: undefined, to: undefined })
              setWorkHoursPerWeek(null)
              setWorkDaysPerWeek(null)
            }
          }}
          label={label}
          disabled={disabled}
        />
        <DateGrid data-testid={`${field}-dates`}>
          <DatesWrapper id="fromWrapper">
            <DatePickerCustom
              disabled={disabled}
              label={FROM_LABEL}
              id={`from${field}`}
              textInputRef={fromTextInputRef}
              min={min}
              max={max}
              textInputOnKeyDown={(event) => {
                if (event.key.toLowerCase() === 'enter') {
                  fromTextInputRef.current?.blur()
                  tomTextInputRef.current?.focus()
                }
              }}
              textInputName={`from${field}`}
              inputString={value.from ?? ''}
              setDate={handleFromChanged}
              textInputOnChange={handleFromChanged}
              textInputDataTestId={`from${field}`}
              displayValidationErrorOutline={shouldDisplayValidationErrorOutline(field, 'from')}
            />
          </DatesWrapper>
          <DatesWrapper>
            <DatePickerCustom
              disabled={disabled}
              label={'t.o.m'}
              id={`tom${field}`}
              textInputName={`tom${field}`}
              textInputRef={tomTextInputRef}
              min={min}
              max={max}
              inputString={value.to ?? ''}
              openTo={value.from}
              setDate={handleToChanged}
              textInputOnChange={handleToChanged}
              textInputOnBlur={handleToTextInputOnBlur}
              textInputOnKeyDown={(event) => {
                if (event.key.toLowerCase() === 'enter') {
                  tomTextInputRef.current?.blur()
                }
              }}
              textInputDataTestId={`tom${field}`}
              displayValidationErrorOutline={
                shouldDisplayValidationErrorOutline(field, 'tom') || shouldDisplayValidationErrorOutline(field, 'to')
              }
            />
          </DatesWrapper>
        </DateGrid>
      </DateRangeWrapper>
      <QuestionValidationTexts validationErrors={validationErrors} />
      {workHoursPerWeek !== null && workDaysPerWeek && (
        <p className="ids-mb-4">
          Arbetstid: {workHoursPerWeek} timmar/vecka{' '}
          {workDaysPerWeek !== null && workDaysPerWeek > 0 && <span>i {workDaysPerWeek} dagar.</span>}
        </p>
      )}
    </FieldWrapper>
  )
}
