import classNames from 'classnames'
// eslint-disable-next-line import/no-duplicates
import { endOfToday, isAfter, isValid, parse } from 'date-fns'
// eslint-disable-next-line import/no-duplicates
import sv from 'date-fns/locale/sv'
import { useCallback, useContext, useEffect, useState } from 'react'
import DatePicker, { registerLocale, setDefaultLocale } from 'react-datepicker'
import type { CSSProp } from 'styled-components'
import styled from 'styled-components'
import { _format, _maxAllowedDate, _minAllowedDate, _yearFormat, formatDateToString, getValidDate } from '../../../utils'
import { DatePickerBoundryContext } from './DatePickerBoundryContext'
import './datepicker.css'

const DatePickerWrapper = styled.div<{
  vertical?: boolean
}>`
  display: ${(props) => (props.vertical === true ? 'block' : 'flex')};
  align-items: center;
`

// react-datepicker wraps the trigger in two divs of its own, the outer one the calendar's anchor.
// They cover the right end of the field, where IDS places its trigger (right 0.75rem, top 0.25rem,
// a circle of the field's height less 0.5rem), so the trigger sits inside the field and the calendar
// opens below the field's right edge.
const PickerWrapper = styled.div`
  position: absolute;
  top: 0;
  right: 0;
  height: 100%;
  width: calc(var(--IDS-INPUT__HEIGHT) + 0.25rem);

  .react-datepicker-wrapper,
  .react-datepicker__input-container {
    display: block;
    height: 100%;
  }
`

export const ValidationWrapper = styled.div`
  flex-basis: 100%;
`

const Wrapper = styled.div`
  display: inline-block;
`
registerLocale('sv', sv)
setDefaultLocale('sv')

// The close of the field whose calendar is open, if one is: each field keeps its own open state, so a
// field that opens its calendar closes the one that is open through this, and at most one is open.
let closeOpenCalendar: (() => void) | undefined

interface Props {
  disabled?: boolean
  label?: string
  setDate: (date: string) => void
  inputString: string | null
  textInputOnChange: (value: string, isValueValid?: boolean) => void
  textInputOnBlur?: React.FocusEventHandler<HTMLInputElement>
  textInputOnKeyDown?: (event: React.KeyboardEvent) => void
  id?: string
  textInputName?: string
  textInputRef?: ((instance: HTMLInputElement | null) => void) | React.RefObject<HTMLInputElement> | null
  textInputDataTestId?: string
  displayValidationErrorOutline: boolean
  additionalStyles?: string
  max?: string
  min?: string
  vertical?: boolean
  inputCss?: CSSProp
  yearOnly?: boolean
  /** The id of the element that describes the input, such as a hint under its label; none by default. */
  textInputAriaDescribedBy?: string
  /** The day the calendar opens on, in place of today, while the field holds no valid date, when it is after today and not after max. */
  openTo?: string
  /** IDS's light variant, a white field, for a field on a beige surface, set on the input, not the root, as `IDSDatePicker`'s `light` sets it. */
  light?: boolean
}

/**
 * The IDS 9.6.1 date field, CSS only: `ids-datepicker` and its input and trigger from
 * `@inera/ids-design/styles.css`, as `IDSDatepicker` in `@inera/ids-react` marks them up, invalid
 * by `ids-datepicker--invalid` and `aria-invalid`. The calendar stays react-datepicker's, which IDS
 * does not style, restyled on IDS tokens in `datepicker.css` under `wc-datepicker`.
 */
const DatePickerCustom = ({
  label,
  setDate,
  inputString,
  textInputOnChange,
  id,
  textInputOnBlur,
  textInputRef,
  textInputOnKeyDown,
  textInputName,
  textInputDataTestId,
  displayValidationErrorOutline,
  disabled,
  additionalStyles,
  max,
  min,
  vertical,
  inputCss,
  yearOnly,
  textInputAriaDescribedBy,
  openTo,
  light,
}: Props) => {
  const [open, setOpen] = useState(false)
  // Stable, so that the slot above tells this field's close from another's by identity.
  const closeThisCalendar = useCallback(() => setOpen(false), [])

  const openCalendar = () => {
    if (closeOpenCalendar !== closeThisCalendar) {
      closeOpenCalendar?.()
    }
    closeOpenCalendar = closeThisCalendar
    setOpen(true)
  }

  const releaseSlot = useCallback(() => {
    if (closeOpenCalendar === closeThisCalendar) {
      closeOpenCalendar = undefined
    }
  }, [closeThisCalendar])

  const closeCalendar = () => {
    releaseSlot()
    setOpen(false)
  }

  // A field that leaves the page while its calendar is open is never called to close it.
  useEffect(() => releaseSlot, [releaseSlot])

  const boundryRef = useContext(DatePickerBoundryContext)
  const popperBoundary = boundryRef?.current ?? 'clippingParents'

  const parseDate = (dateString: string | null | undefined) => {
    if (dateString) {
      const date = parse(dateString, _format, new Date())

      if (isValid(date)) {
        return date
      }
    }

    return undefined
  }

  const getValidDateForPicker = (dateString: string | null) => parseDate(dateString) ?? new Date()

  const getFullDate = useCallback(
    (value: string | null) => {
      return value && `${value}${yearOnly ? '-01-02' : ''}`
    },
    [yearOnly]
  )

  const maxDate = max ? new Date(getFullDate(max) as string) : _maxAllowedDate
  const minDate = min ? new Date(getFullDate(min) as string) : _minAllowedDate

  const getOpenToDate = () => {
    const openToDate = parseDate(getFullDate(openTo ?? null))
    const holdsDate = parseDate(getFullDate(inputString)) !== undefined
    const isFuture = openToDate !== undefined && isAfter(openToDate, endOfToday())
    const withinMax = openToDate !== undefined && !isAfter(openToDate, maxDate)

    return !holdsDate && isFuture && withinMax ? openToDate : undefined
  }

  return (
    <Wrapper>
      <DatePickerWrapper
        className={classNames('ids-datepicker', { 'ids-datepicker--invalid': displayValidationErrorOutline }, additionalStyles)}
        vertical={vertical}
      >
        {label && (
          <label className="ids-label mr-2.5" htmlFor={id}>
            {label}
          </label>
        )}
        <div className="ids-datepicker__input-wrapper">
          <input
            disabled={disabled}
            id={id}
            name={textInputName}
            type="text"
            maxLength={yearOnly ? 4 : 10}
            className={classNames('ids-datepicker__input', { 'ids-input--light': light, error: displayValidationErrorOutline })}
            aria-invalid={displayValidationErrorOutline || undefined}
            aria-describedby={textInputAriaDescribedBy}
            onChange={(event) => {
              const value = event.target.value
              const parsedDate = getValidDate(value)
              const isValueValid = isValid(parsedDate)

              if (parsedDate && isValueValid) {
                textInputOnChange(formatDateToString(parsedDate), isValueValid)
              } else {
                textInputOnChange(value, isValueValid)
              }
            }}
            onBlur={textInputOnBlur}
            onKeyDown={textInputOnKeyDown}
            placeholder={yearOnly ? 'åååå' : 'ÅÅÅÅ-MM-DD'}
            value={inputString ?? ''}
            ref={textInputRef}
            data-testid={textInputDataTestId}
            autoComplete="off"
            css={inputCss}
          />
          <PickerWrapper>
            <DatePicker
              calendarStartDay={1}
              // Six weeks in every month: a calendar opened above its field is anchored at its bottom,
              // so a month of fewer weeks would move the chevrons under the pointer.
              fixedHeight
              disabled={disabled}
              shouldCloseOnSelect={true}
              onChange={() => {
                /*Empty*/
              }}
              dateFormat={yearOnly ? _yearFormat : _format}
              customInput={
                <button
                  type="button"
                  aria-label="Öppna kalendern"
                  className={classNames('ids-datepicker__trigger', { error: displayValidationErrorOutline })}
                  // react-datepicker sets the trigger's onClick to its own, so the toggle is on the capture.
                  onClickCapture={() => (open ? closeCalendar() : openCalendar())}
                >
                  <span className="ids-datepicker__trigger-icon" aria-hidden="true" />
                </button>
              }
              calendarClassName="wc-datepicker"
              onClickOutside={closeCalendar}
              open={open}
              // The date to open to stands in for today as the selected day, so the keyboard starts on a day of the month shown.
              selected={getOpenToDate() ?? getValidDateForPicker(getFullDate(inputString))}
              onSelect={(date: Date) => {
                closeCalendar()
                setDate(formatDateToString(date))
              }}
              showWeekNumbers
              weekLabel="v."
              showYearPicker={yearOnly}
              portalId="root"
              popperPlacement="bottom-end"
              // The calendar opens above its field only where it fits there inside the same boundary,
              // and is never pushed up or down onto the field: one that fits neither way opens below.
              popperModifiers={[
                {
                  name: 'flip',
                  options: {
                    rootBoundary: 'viewport',
                    boundary: popperBoundary,
                  },
                },
                {
                  name: 'preventOverflow',
                  options: {
                    rootBoundary: 'viewport',
                    boundary: popperBoundary,
                    tether: false,
                    altAxis: false,
                  },
                },
                {
                  name: 'updateReferenceHiddenAttribute',
                  enabled: true,
                  phase: 'main',
                  requiresIfExists: ['offset'],
                  fn({ state }) {
                    const isReferenceHidden = state.attributes.popper['data-popper-reference-hidden']
                    if (typeof isReferenceHidden !== 'string' && isReferenceHidden) {
                      // eslint-disable-next-line no-param-reassign
                      state.elements.popper.dataset.popperReferenceHidden = ''
                    } else {
                      // eslint-disable-next-line no-param-reassign
                      delete state.elements.popper.dataset.popperReferenceHidden
                    }
                    return state
                  },
                },
              ]}
              maxDate={maxDate}
              minDate={minDate}
            />
          </PickerWrapper>
        </div>
      </DatePickerWrapper>
    </Wrapper>
  )
}

export default DatePickerCustom
