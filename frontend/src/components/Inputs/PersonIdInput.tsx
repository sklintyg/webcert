import type { ChangeEvent } from 'react'
import { useEffect, useId, useState } from 'react'
import styled from 'styled-components'
import { formatPersonId, isPersonIdValid } from '../../utils/personIdValidatorUtils'
import InvalidPersonIdMessage from '../Validation/InvalidPersonIdMessage'
import TextInput from './TextInput'

interface Props {
  label?: string
  onFormattedChange: (id: string) => void
  onFocus?: () => void
  value: string
  id?: string
  /** Takes its container's width with no right margin, as a list filter's cell; 13em with a 0.5em right margin otherwise. */
  fullWidth?: boolean
  /** A class for the wrapper around the field and its validation message, such as the width a view's frame draws. */
  className?: string
  /** IDS's light variant, a white field, for a field on a beige surface; passed to the TextInput. */
  light?: boolean
}

// Positioned, so the validation message out of the flow under the field takes the field's width, not the page's.
const Wrapper = styled.div<{ $fullWidth: boolean }>`
  position: relative;
  width: ${({ $fullWidth }) => ($fullWidth ? '100%' : '13em')};
  margin-right: ${({ $fullWidth }) => ($fullWidth ? '0' : '0.5em')};
`

const PersonIdInput = ({ label, onFormattedChange, value, id, onFocus, fullWidth = false, className, light }: Props) => {
  const [displayError, setDisplayError] = useState(false)
  const errorMessageId = useId()

  const onChange = (event: ChangeEvent<HTMLInputElement>) => {
    const inputValue = event.currentTarget.value
    const formattedValue = inputValue.replace(/\D/g, '')

    if (formattedValue.length === 12) {
      onFormattedChange(formatPersonId(formattedValue))
    } else {
      onFormattedChange(inputValue)
    }
  }

  useEffect(() => {
    if (value.length === 13) {
      setDisplayError(true)
    } else {
      setDisplayError(false)
    }
  }, [value])

  const handleFocus = () => {
    if (onFocus) {
      onFocus()
    }
    setDisplayError(false)
  }

  const hasValidationError = () => {
    return value !== '' && !isPersonIdValid(value)
  }

  const onKeyPress = (event: React.KeyboardEvent<HTMLInputElement>) => {
    if (!/^-?\d*$/.test(event.key)) {
      event.preventDefault()
    }
  }

  const showError = displayError && hasValidationError()

  return (
    <Wrapper $fullWidth={fullWidth} className={className}>
      <TextInput
        id={id}
        label={label}
        onChange={onChange}
        placeholder="ååååmmdd-nnnn"
        value={value}
        limit={13}
        onBlur={() => {
          setDisplayError(true)
        }}
        onFocus={handleFocus}
        hasValidationError={showError}
        // As IDSInput in @inera/ids-react describes its input by its IDSErrorMessage while the error shows.
        aria-describedby={showError ? errorMessageId : undefined}
        autoComplete="off"
        onKeyPress={onKeyPress}
        light={light}
      />
      <InvalidPersonIdMessage display={showError} id={errorMessageId} />
    </Wrapper>
  )
}

export default PersonIdInput
