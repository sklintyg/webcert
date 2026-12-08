import type { ReactNode } from 'react'
import { useEffect } from 'react'
import styled from 'styled-components'
import DatePickerCustom from '../../../../components/Inputs/DatePickerCustom/DatePickerCustom'
import Dropdown from '../../../../components/Inputs/Dropdown'
import TextInput from '../../../../components/Inputs/TextInput'
import QuestionValidationTexts from '../../../../components/Validation/QuestionValidationTexts'
import type {
  CertificateDataValidation,
  ConfigUeCauseOfDeathControl,
  ConfigUeCodeItem,
  TextValidation,
  ValidationError,
  ValueCauseOfDeath,
} from '../../../../types'
import { CertificateDataValidationType } from '../../../../types'
import InvalidCharactersInfoBox from '../InvalidCharactersInfoBox'
import useIso8859Sanitization from '../hooks/useIso8859Sanitization'

interface Props {
  config: ConfigUeCauseOfDeathControl
  disabled?: boolean
  onChange: (value: ValueCauseOfDeath) => void
  validation: CertificateDataValidation[]
  validationErrors: ValidationError[]
  value: ValueCauseOfDeath
  children?: ReactNode
}

const Wrapper = styled.div`
  display: grid;
  grid-template-columns: minmax(0, 1fr);
`

const ValidationWrapper = styled.div`
  flex: 0 !important;
  flex-basis: 100% !important;
  margin-top: 0;
`
const EmptyValidationWrapper = styled.div`
  grid-row: 2;
`
const Description = styled.div`
  grid-row: 1;
`

// Wraps rather than overflows a narrow card. The gap is the app's 15px (0.9375rem), which index.css gives every
// iu-grid-cols grid, between the fields and between the lines they wrap to.
const DateAndSpec = styled.div`
  display: flex;
  flex-wrap: wrap;
  gap: 0.9375rem;
  grid-row: 3;
`

const DateAndSpecInner = styled.div`
  min-width: 22ch;
`

const UeCauseOfDeathControl = ({ value, config, disabled = false, children, onChange, validation, validationErrors }: Props) => {
  const textValidation = validation
    ? (validation.find((v) => v.type === CertificateDataValidationType.TEXT_VALIDATION) as TextValidation)
    : undefined
  const rawInitialDesc = value.description.text ?? ''
  const { sanitize, showWarning, sanitizedInitialValue: sanitizedInitialDesc } = useIso8859Sanitization(rawInitialDesc)

  useEffect(() => {
    if (!disabled && sanitizedInitialDesc !== rawInitialDesc) {
      onChange({ ...value, description: { ...value.description, text: sanitizedInitialDesc } })
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  const emptyValidationError = validationErrors.filter((e) => e.type === 'EMPTY')
  const nonEmptyValidationErrors = validationErrors.filter((e) => e.type !== 'EMPTY')

  const specifications: ConfigUeCodeItem[] = [{ id: '', code: '', label: 'Välj...' }, ...config.specifications]

  const handleDescriptionChange = (text: string) => {
    const sanitized = sanitize(text)
    onChange({ ...value, description: { ...value.description, text: sanitized } })
  }

  const handleDateChange = (date: string) => {
    onChange({ ...value, debut: { ...value.debut, date } })
  }

  const handleSpecificationChange = (code: string) => {
    const specificationId = config.specifications.find((s) => s.code === code)?.id ?? ''
    onChange({ ...value, specification: { ...value.specification, id: specificationId, code: code } })
  }

  return (
    <>
      <Wrapper>
        <Description>
          <TextInput
            label="Beskrivning"
            id={config.descriptionId}
            value={value.description.text ?? ''}
            onChange={(event) => {
              handleDescriptionChange(event.currentTarget.value)
            }}
            disabled={disabled}
            hasValidationError={emptyValidationError.length > 0}
            limit={textValidation ? textValidation.limit : 100}
          />
        </Description>
        {emptyValidationError.length > 0 && (
          <EmptyValidationWrapper>
            <ValidationWrapper>
              <QuestionValidationTexts validationErrors={emptyValidationError} />
            </ValidationWrapper>
          </EmptyValidationWrapper>
        )}
        <DateAndSpec className="ids-mt-4">
          <DateAndSpecInner>
            <DatePickerCustom
              label="Ungefärlig debut"
              max={config.maxDate}
              min={config.minDate}
              vertical={true}
              inputString={value.debut.date ?? ''}
              disabled={disabled}
              textInputOnChange={handleDateChange}
              setDate={handleDateChange}
              id={config.debutId}
              displayValidationErrorOutline={validationErrors.some((v) => v.field.endsWith('.datum'))}
            />
          </DateAndSpecInner>
          <DateAndSpecInner>
            <Dropdown
              label="Specificera tillståndet"
              id={`specification_${config.id}`}
              onChange={(event) => {
                handleSpecificationChange(event.currentTarget.value)
              }}
              disabled={disabled}
              value={value.specification.code}
              error={false}
            >
              {specifications.map((item) => (
                <option value={item.id} key={item.id}>
                  {item.label}
                </option>
              ))}
            </Dropdown>
          </DateAndSpecInner>
          {children}
        </DateAndSpec>
      </Wrapper>
      {nonEmptyValidationErrors.length > 0 && (
        <ValidationWrapper>
          <QuestionValidationTexts validationErrors={nonEmptyValidationErrors} />
        </ValidationWrapper>
      )}
      <InvalidCharactersInfoBox visible={showWarning} />
    </>
  )
}

export default UeCauseOfDeathControl
