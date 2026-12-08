import type { ChangeEvent } from 'react'
import { useId, useState } from 'react'
import styled from 'styled-components'
import { ValidationWrapper } from '../../../../components/Inputs/DatePickerCustom/DatePickerCustom'
import TextInput from '../../../../components/Inputs/TextInput'
import QuestionValidationTexts from '../../../../components/Validation/QuestionValidationTexts'
import { updateCertificateDataElement } from '../../../../store/certificate/certificateActions'
import { getVisibleValidationErrors } from '../../../../store/certificate/certificateSelectors'
import { useAppDispatch, useAppSelector } from '../../../../store/store'
import type { CertificateDataElement, ConfigUeDouble, ValueDouble } from '../../../../types'
import { formatDouble } from '../../../../utils/format/formatDouble'

// On a wrapper, not the input: IDS places the unit at the right edge of its input wrapper.
const FieldWidth = styled.div`
  min-width: min(280px, 100%);
  max-width: 100%;
`

// 2.5rem covers the input's left padding, the unit's offset from the right edge and the border.
const fieldWidth = (text: string, unit: string | undefined) => `calc(${text.length + (unit ? unit.length + 1 : 0) + 1}ch + 2.5rem)`

type UeDoubleProps = {
  question: CertificateDataElement
  disabled: boolean
}

const toDoubleValue = (text: string): number | null => {
  const value = Number.parseFloat(text.replace(',', '.'))
  return Number.isNaN(value) ? null : value
}

// Formats the typed digits, not the number: String(1e25) is '1e+25', which the field does not accept.
const formatDoubleText = (text: string): string => {
  const [integerPart, decimals = ''] = text.split(/[.,]/)
  return `${integerPart.replace(/^0+(?=\d)/, '') || '0'},${decimals.replace(/0+$/, '') || '0'}`
}

const toFieldText = (value: number): string =>
  formatDoubleText(value.toLocaleString('en-US', { useGrouping: false, maximumFractionDigits: 20 }))

// The same text as certificate-service's ErrorMessageFactory.doubleInterval.
const intervalErrorText = (value: number | null, { min, max }: ConfigUeDouble): string | null =>
  value !== null && typeof min === 'number' && typeof max === 'number' && (value < min || value > max)
    ? `Ange ett värde mellan ${formatDouble(min)}-${formatDouble(max)}.`
    : null

export function UeDouble({ question, disabled }: Readonly<UeDoubleProps>) {
  const dispatch = useAppDispatch()
  const questionValue = question.value as ValueDouble
  const questionConfig = question.config as ConfigUeDouble
  const [text, setText] = useState(typeof questionValue.value === 'number' ? toFieldText(questionValue.value) : '')
  const storedValidationErrors = useAppSelector(getVisibleValidationErrors(question.id))
  const [isTextCommitted, setIsTextCommitted] = useState(true)
  const intervalError = isTextCommitted ? intervalErrorText(toDoubleValue(text), questionConfig) : null
  // Certificate-service returns the same message once the draft is saved, so skip it then.
  const validationErrors =
    intervalError === null || storedValidationErrors.some((error) => error.text === intervalError)
      ? storedValidationErrors
      : [
          ...storedValidationErrors,
          {
            id: question.id,
            category: question.parent,
            field: questionConfig.id,
            type: 'INTERVAL',
            text: intervalError,
            showAlways: true,
          },
        ]
  const unitId = useId()
  const unit = questionConfig.unitOfMeasurement

  const allowedText = new RegExp(String.raw`^\d*([.,]\d{0,${questionConfig.maxDecimals}})?$`)

  const handleChange = (event: ChangeEvent<HTMLInputElement>) => {
    const inputText = event.target.value

    if (!allowedText.test(inputText)) {
      return
    }

    setText(inputText)
    setIsTextCommitted(false)
    dispatch(
      updateCertificateDataElement({
        ...question,
        value: { ...questionValue, value: toDoubleValue(inputText) },
      })
    )
  }

  const handleBlur = () => {
    setText(toDoubleValue(text) === null ? '' : formatDoubleText(text))
    setIsTextCommitted(true)
  }

  return (
    <>
      <FieldWidth style={{ width: fieldWidth(text, unit) }}>
        <TextInput
          disabled={disabled}
          value={text}
          id={questionConfig.id}
          inputMode="decimal"
          onChange={handleChange}
          onBlur={handleBlur}
          hasValidationError={validationErrors.length > 0}
          unit={unit}
          aria-describedby={unit ? unitId : undefined}
        />
      </FieldWidth>
      {unit && (
        // IDS hides the unit from assistive technology.
        <span id={unitId} className="ids-sr-only">
          {unit}
        </span>
      )}
      <ValidationWrapper>
        <QuestionValidationTexts validationErrors={validationErrors} />
      </ValidationWrapper>
    </>
  )
}
