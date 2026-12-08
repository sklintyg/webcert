import { Tooltip, TooltipContent, TooltipTrigger } from '../../../commonComponents'
import { useCallback, useEffect, useState } from 'react'
import { useDispatch } from 'react-redux'
import styled from 'styled-components'
import DatePickerCustom from '../../../components/Inputs/DatePickerCustom/DatePickerCustom'
import ValidationText from '../../../components/Validation/ValidationText'
import { useDeepCompareEffect } from '../../../hooks/useDeepCompareEffect'
import { QuestionCircleIcon } from '../../../images/QuestionCircleIcon'
import { updateValidationError } from '../../../store/list/listActions'
import { getActiveListFilterValue } from '../../../store/list/listSelectors'
import { useAppSelector } from '../../../store/store'
import type {
  ListFilterDateConfig,
  ListFilterDateRangeConfig,
  ListFilterValue,
  ListFilterValueDateRange,
  ValidationError,
} from '../../../types'
import { isDateBehindLimit, isDateRangeValidOrIncomplete, isFutureDate } from '../../../utils'
import { getDateValidationError } from '../../../utils/certificate/getClientValidationErrors'
import { FILTER_CELL_WIDTH, FilterWrapper } from './filterStyles'

const INVALID_DATE_PERIOD_ERROR = 'Ange ett slutdatum som infaller efter startdatumet.'
const FUTURE_DATES_ERROR = 'Ange ett giltigt datum. Framtida datum ger inga resultat.'
const DATE_BEFORE_MIN = 'Ange ett giltigt datum. Datumet är för långt bak i tiden.'

interface Props {
  config: ListFilterDateRangeConfig
  onChange: (value: ListFilterValue, id: string) => void
}

const DateRangeWrapper = styled.div`
  display: flex;
  flex-direction: row;
  gap: 20px;
  z-index: 10000;
`

/**
 * The messages are IDS's error message, out of the flow as the person-id filter's is, so the
 * bottom-aligned filter grid does not move. A date's is as wide as the cell it sits in.
 */
const ValidationErrorContainer = styled.div`
  position: absolute;
  width: ${FILTER_CELL_WIDTH};
`

/** The range's root, positioned so the period's message can span it. */
const DateRange = styled.div`
  position: relative;
`

/** The period's message spans the range, edge to edge, whatever its cells' widths. */
const GlobalValidationErrorContainer = styled.div`
  position: absolute;
  left: 0;
  right: 0;
`

/** The tooltip's trigger: the "?" `QuestionCircle` draws, in IDS's interactive text colour, so it follows the theme. */
const HelpIcon = styled.span`
  display: inline-block;
  vertical-align: middle;
  height: 20px;
  width: 20px;
  flex-shrink: 0;
  color: var(--ids-color-interactive-text-default);
`

/**
 * Lets a date field fill its cell, as the cell's selects do. `DatePickerCustom`'s root is inline-block
 * and its input wrapper a flex item as wide as the input's own default, so the field would end short
 * of the cell's edge.
 */
const DateField = styled.div`
  > div {
    display: block;
  }
  .ids-datepicker__input-wrapper {
    flex-grow: 1;
  }
`

interface DateFieldLabelProps {
  id: string
  label: string
  tooltip?: string
  hint: string
  hintId: string
}

/**
 * A date's label, the range's title, over its IDS 9.6.1 hint (`ids-subtitle`), which describes the
 * date's input. The label row is `FieldLabel`'s markup, with its prop names, written out, because
 * `FieldLabel`'s tooltip trigger has no name while the tooltip is closed, and the range's trigger
 * keeps the name it has: `tooltip`'s text.
 */
const DateFieldLabel = ({ id, label, tooltip, hint, hintId }: DateFieldLabelProps) => (
  <>
    <div className="ids-label-wrapper flex flex-row gap-1">
      <label htmlFor={id} className="ids-label">
        {label}
      </label>
      {tooltip && (
        <Tooltip>
          <TooltipTrigger asChild>
            <HelpIcon role="img" tabIndex={0} aria-label={tooltip}>
              <QuestionCircleIcon style={{ width: '100%', height: '100%', verticalAlign: 'top' }} />
            </HelpIcon>
          </TooltipTrigger>
          <TooltipContent small>{tooltip}</TooltipContent>
        </Tooltip>
      )}
    </div>
    <div id={hintId} className="ids-subtitle">
      {hint}
    </div>
  </>
)

const DateRangeFilter = ({ config, onChange }: Props) => {
  const dispatch = useDispatch()
  const filterValue = useAppSelector(getActiveListFilterValue(config.id)) as ListFilterValueDateRange
  const [savedValue, setSavedValue] = useState<ListFilterValueDateRange>(filterValue)
  const [toValidationError, setToValidationError] = useState<ValidationError | null>(null)
  const [fromValidationError, setFromValidationError] = useState<ValidationError | null>(null)
  const [globalValidationError, setGlobalValidationError] = useState<ValidationError | null>(null)

  const shouldShowDateTooFarBackError = (value: string, limit: string | undefined) => {
    return limit && isDateBehindLimit(value, limit.split('T')[0])
  }

  const toggleValidationError = useCallback(
    (to: string, from: string): boolean => {
      if (from && to && !isDateRangeValidOrIncomplete(from, to)) {
        setGlobalValidationError({
          category: '',
          field: '',
          id: '',
          text: INVALID_DATE_PERIOD_ERROR,
          type: 'INVALID_DATE_PERIOD',
          showAlways: true,
        })
        dispatch(updateValidationError({ id: config.id, value: true }))
        return true
      } else {
        setGlobalValidationError(null)
        dispatch(updateValidationError({ id: config.id, value: false }))
        return false
      }
    },
    [config.id, dispatch]
  )

  const toggleSpecificValidationError = useCallback(
    (
      value: string,
      config: ListFilterDateConfig,
      saveValidationError: (value: React.SetStateAction<ValidationError | null>) => void
    ): boolean => {
      const dateValidationError = getDateValidationError(config.id, config.id, value)
      if (dateValidationError) {
        saveValidationError(dateValidationError)
        dispatch(updateValidationError({ id: config.id, value: true }))
        return true
      } else if (isFutureDate(value)) {
        saveValidationError({
          category: '',
          field: '',
          id: '',
          text: FUTURE_DATES_ERROR,
          type: 'FUTURE_DATES_ERROR',
          showAlways: true,
        })
        dispatch(updateValidationError({ id: config.id, value: true }))
        return true
      } else if (shouldShowDateTooFarBackError(value, config.min)) {
        saveValidationError({
          category: '',
          field: '',
          id: '',
          text: DATE_BEFORE_MIN,
          type: 'DATE_BEFORE_MIN',
          showAlways: true,
        })
        dispatch(updateValidationError({ id: config.id, value: true }))
        return true
      }
      saveValidationError(null)
      dispatch(updateValidationError({ id: config.id, value: false }))
      return false
    },
    [dispatch]
  )

  useEffect(() => {
    setSavedValue(filterValue)
  }, [filterValue])

  useDeepCompareEffect(() => {
    if (savedValue) {
      toggleValidationError(savedValue.to, savedValue.from)
      toggleSpecificValidationError(savedValue.to, config.to, setToValidationError)
      toggleSpecificValidationError(savedValue.from, config.from, setFromValidationError)
    }
  }, [config.from, config.to, fromValidationError, savedValue, toValidationError, toggleSpecificValidationError, toggleValidationError])

  useEffect(() => {
    dispatch(updateValidationError({ id: config.id, value: !!globalValidationError || !!toValidationError || !!fromValidationError }))
  }, [dispatch, globalValidationError, toValidationError, fromValidationError, config.id])

  const onFromDateFilterChange = (date: string, isValueValid?: boolean) => {
    const hasGlobalValidationError = toggleValidationError(savedValue.to, date)
    const hasSpecificValidationError = toggleSpecificValidationError(date, config.from, setFromValidationError)
    const updatedValue: ListFilterValueDateRange = { ...savedValue, from: date }
    if (isValueValid !== false || date === '') {
      if (!hasGlobalValidationError && !hasSpecificValidationError) {
        onChange(updatedValue, config.id)
      }
    }
    setSavedValue(updatedValue)
  }

  const onToDateFilterChange = (date: string, isValueValid?: boolean) => {
    const hasGlobalValidationError = toggleValidationError(date, savedValue.from)
    const hasSpecificValidationError = toggleSpecificValidationError(date, config.to, setToValidationError)
    const updatedValue: ListFilterValueDateRange = { ...savedValue, to: date }
    if (isValueValid !== false || date === '') {
      if (!hasGlobalValidationError && !hasSpecificValidationError) {
        onChange(updatedValue, config.id)
      }
    }
    setSavedValue(updatedValue)
  }

  const getFromValue = () => {
    return savedValue ? savedValue.from : ''
  }

  const getToValue = () => {
    return savedValue ? savedValue.to : ''
  }

  const fromId = `${config.id}-${config.from.id}`
  const toId = `${config.id}-${config.to.id}`
  const fromHintId = `${fromId}-hint`
  const toHintId = `${toId}-hint`
  const fromErrorId = `${fromId}-error`
  const toErrorId = `${toId}-error`
  const periodErrorId = `${config.id}-period-error`

  /** A date is described by its hint and by the message that shows for it: the period's, or else its own. */
  const describedBy = (hintId: string, dateValidationError: ValidationError | null, dateErrorId: string) => {
    if (globalValidationError) {
      return `${hintId} ${periodErrorId}`
    }
    return dateValidationError ? `${hintId} ${dateErrorId}` : hintId
  }

  return (
    <DateRange data-testid={`${config.id}-range`}>
      <DateRangeWrapper>
        <FilterWrapper cell>
          <DateFieldLabel id={fromId} label={config.title} tooltip={config.description} hint={config.from.title} hintId={fromHintId} />
          <DateField>
            <DatePickerCustom
              textInputAriaDescribedBy={describedBy(fromHintId, fromValidationError, fromErrorId)}
              setDate={onFromDateFilterChange}
              inputString={getFromValue()}
              textInputOnChange={onFromDateFilterChange}
              id={fromId}
              max={config.forbidFutureDates ? new Date().toDateString() : config.from.max}
              displayValidationErrorOutline={!!fromValidationError || !!globalValidationError}
              min={config.from.min}
              light
            />
          </DateField>
          {!globalValidationError && fromValidationError && (
            <ValidationErrorContainer data-testid={`${fromErrorId}-wrapper`}>
              <ValidationText id={fromErrorId} message={fromValidationError.text} />
            </ValidationErrorContainer>
          )}
        </FilterWrapper>
        <FilterWrapper cell>
          <DateFieldLabel id={toId} label={config.title} hint={config.to.title} hintId={toHintId} />
          <DateField>
            <DatePickerCustom
              textInputAriaDescribedBy={describedBy(toHintId, toValidationError, toErrorId)}
              setDate={onToDateFilterChange}
              inputString={getToValue()}
              textInputOnChange={onToDateFilterChange}
              id={toId}
              max={config.forbidFutureDates ? new Date().toDateString() : config.to.max}
              displayValidationErrorOutline={!!toValidationError || !!globalValidationError}
              min={config.to.min}
              light
            />
          </DateField>
          {!globalValidationError && toValidationError && (
            <ValidationErrorContainer data-testid={`${toErrorId}-wrapper`}>
              <ValidationText id={toErrorId} message={toValidationError.text} />
            </ValidationErrorContainer>
          )}
        </FilterWrapper>
      </DateRangeWrapper>
      {globalValidationError && (
        <GlobalValidationErrorContainer data-testid={`${periodErrorId}-wrapper`}>
          <ValidationText id={periodErrorId} message={globalValidationError.text} />
        </GlobalValidationErrorContainer>
      )}
    </DateRange>
  )
}

export default DateRangeFilter
