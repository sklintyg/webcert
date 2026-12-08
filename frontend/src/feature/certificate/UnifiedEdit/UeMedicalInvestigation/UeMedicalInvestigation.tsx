import { useEffect } from 'react'
import styled from 'styled-components'
import DatePickerCustom from '../../../../components/Inputs/DatePickerCustom/DatePickerCustom'
import Dropdown from '../../../../components/Inputs/Dropdown'
import TextInput from '../../../../components/Inputs/TextInput'
import QuestionValidationTexts from '../../../../components/Validation/QuestionValidationTexts'
import type {
  CertificateDataValidation,
  ConfigUeCodeItem,
  ConfigUeMedicalInvestigation,
  ConfigUeMedicalInvestigationList,
  TextValidation,
  ValidationError,
  ValueMedicalInvestigation,
} from '../../../../types'
import { CertificateDataValidationType, CertificateDataValueType } from '../../../../types'
import { DividedRow } from '../DividedRow'
import InvalidCharactersInfoBox from '../InvalidCharactersInfoBox'
import useIso8859Sanitization from '../hooks/useIso8859Sanitization'

const Row = styled.div`
  display: flex;
  justify-content: space-between;
  gap: 1rem;
  &:not(:last-child) {
    padding-bottom: 0.9375rem;
  }
`

export function UeMedicalInvestigation({
  disabled,
  config,
  questionConfig,
  value: incomingValue,
  validation,
  validationErrors,
  error,
  onChange,
}: {
  disabled?: boolean
  config: ConfigUeMedicalInvestigation
  questionConfig: ConfigUeMedicalInvestigationList
  value?: ValueMedicalInvestigation
  validation: CertificateDataValidation[]
  validationErrors: ValidationError[]
  error: boolean
  onChange: (value: ValueMedicalInvestigation) => void
}) {
  const value: ValueMedicalInvestigation = incomingValue ?? {
    type: CertificateDataValueType.MEDICAL_INVESTIGATION,
    date: {
      type: CertificateDataValueType.DATE,
      id: config.dateId,
    },
    informationSource: {
      type: CertificateDataValueType.TEXT,
      id: config.informationSourceId,
    },
    investigationType: {
      type: CertificateDataValueType.CODE,
      id: config.investigationTypeId,
    },
  }
  const textValidation = validation
    ? (validation.find((v) => v.type === CertificateDataValidationType.TEXT_VALIDATION) as TextValidation)
    : undefined
  const rawInitialSource = incomingValue?.informationSource.text ?? ''
  const { sanitize, showWarning, sanitizedInitialValue: sanitizedInitialSource } = useIso8859Sanitization(rawInitialSource)

  useEffect(() => {
    if (!disabled && sanitizedInitialSource !== rawInitialSource && incomingValue) {
      onChange({
        ...incomingValue,
        informationSource: { ...incomingValue.informationSource, text: sanitizedInitialSource || null },
      })
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  const typeOptions: ConfigUeCodeItem[] = [{ id: '', label: 'Välj...', code: '' }, ...config.typeOptions]

  const handleDateChange = (date: string) => {
    onChange({
      ...value,
      date: {
        ...value.date,
        id: config.dateId,
        date,
      },
    })
  }

  const typeErrors = validationErrors.filter((v) => v.field === config.investigationTypeId)
  const dateErrors = validationErrors.filter((v) => v.field === config.dateId)
  const informationSourceErrors = validationErrors.filter((v) => v.field === config.informationSourceId)

  return (
    <DividedRow>
      <div>
        <Row>
          <div style={{ width: '100%' }}>
            <Dropdown
              label={questionConfig.typeText}
              id={config.investigationTypeId}
              value={value.investigationType.code ?? ''}
              title={typeOptions.find((item) => item.code === value.investigationType.code)?.label}
              disabled={disabled}
              onChange={(event) => {
                onChange({
                  ...value,
                  investigationType: {
                    ...value.investigationType,
                    id: config.investigationTypeId,
                    code: event.currentTarget.value,
                  },
                })
              }}
              error={error || typeErrors.length > 0}
              fullWidth={true}
            >
              {typeOptions.map((item) => (
                <option key={item.id} value={item.id}>
                  {item.label}
                </option>
              ))}
            </Dropdown>
            <QuestionValidationTexts validationErrors={typeErrors} />
          </div>
          <div style={{ minWidth: '201px' }}>
            <label htmlFor={config.dateId}>{questionConfig.dateText}</label>
            <DatePickerCustom
              id={config.dateId}
              max={config.maxDate}
              min={config.minDate}
              inputString={value.date.date ?? ''}
              textInputOnChange={handleDateChange}
              disabled={disabled}
              setDate={handleDateChange}
              displayValidationErrorOutline={error || dateErrors.length > 0}
            />
            <QuestionValidationTexts validationErrors={dateErrors} />
          </div>
        </Row>
        <div>
          <TextInput
            label={questionConfig.informationSourceText}
            onChange={(event) => {
              const sanitized = sanitize(event.currentTarget.value)
              onChange({
                ...value,
                informationSource: {
                  ...value.informationSource,
                  id: config.informationSourceId,
                  text: sanitized || null,
                },
              })
            }}
            id={config.informationSourceId}
            hasValidationError={error || informationSourceErrors.length > 0}
            value={value.informationSource.text ?? ''}
            limit={textValidation ? textValidation.limit : 100}
            disabled={disabled}
            tooltip={questionConfig.informationSourceDescription}
          />
          <QuestionValidationTexts validationErrors={informationSourceErrors} />
          <InvalidCharactersInfoBox visible={showWarning} />
        </div>
      </div>
    </DividedRow>
  )
}
