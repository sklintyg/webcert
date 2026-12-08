import type { ChangeEvent } from 'react'
import styled from 'styled-components'
import { classNames } from '../../commonComponents'

interface Props {
  label?: string | React.JSX.Element | React.JSX.Element[]
  name?: string
  id?: string
  value?: string
  checked?: boolean
  onChange: (event: ChangeEvent<HTMLInputElement>) => void
  onFocus?: React.FocusEventHandler<HTMLInputElement>
  hasValidationError?: boolean
  checkboxAdditionalStyles?: string
  vertical?: boolean
  disabled?: boolean
  wrapperAdditionalStyles?: string
  /** IDS's light variant, a white box, for a checkbox on a beige surface, set on the IDS checkbox, not the input, as `IDSCheckbox`'s `light` sets it. */
  light?: boolean
}

const Label = styled.label`
  white-space: pre-wrap;
`

/**
 * The IDS 9.6.1 checkbox, CSS only: `ids-checkbox` > input + `ids-label` from
 * `@inera/ids-design/styles.css`, the markup `IDSCheckbox` in `@inera/ids-react` renders.
 */
const Checkbox = (props: Props) => {
  const {
    label,
    id,
    name,
    onChange,
    onFocus,
    value,
    checked,
    checkboxAdditionalStyles,
    vertical,
    hasValidationError,
    disabled,
    wrapperAdditionalStyles,
    light,
  } = props

  // flex: IDS's .ids-checkbox is inline-flex, and the checkboxes have always stacked as blocks.
  return (
    <div className={classNames('ids-checkbox flex', light && 'ids-checkbox--light', wrapperAdditionalStyles)}>
      <input
        data-testid={id}
        type="checkbox"
        id={'checkbox_' + id}
        className={checkboxAdditionalStyles}
        aria-invalid={hasValidationError || undefined}
        name={name}
        value={value}
        onChange={onChange}
        checked={checked}
        disabled={disabled}
        onFocus={onFocus}
      />
      <Label className="ids-label ids-label--clickable" htmlFor={'checkbox_' + id} style={{ display: `${vertical} ? block : 'unset'` }}>
        {label}
      </Label>
    </div>
  )
}

export default Checkbox
