import { useId } from 'react'
import styled from 'styled-components'

// The check button styles its input for a checkbox only: the same rules for a radio. Its checked, hover and active looks
// match any checked input, so they apply as they are; the chosen chip has no checkmark. No chip row is disabled, so the
// disabled look is not copied.
const ChipInput = styled.input`
  &.ids-check-button__input[type='radio'] {
    border-radius: var(--IDS-CHECK-BUTTON__BORDER-RADIUS);
    cursor: pointer;
    margin: 0;
    position: absolute;
    inset: 0;
    appearance: none;
  }

  &.ids-check-button__input[type='radio']:focus-visible {
    outline-offset: var(--IDS-CHECK-BUTTON--FOCUS-OUTLINE-OFFSET);
  }
`

export type WelcomeFilterChipsProps<T extends string> = {
  /** Names the group for assistive technology; it is not shown. */
  legend: string
  options: readonly T[]
  value: T
  onChange: (value: T) => void
}

/**
 * A row of filter chips of which one is chosen: native radios in a fieldset, so the choice is single and arrow keys move
 * it without script, drawn as check buttons.
 */
export function WelcomeFilterChips<T extends string>({ legend, options, value, onChange }: Readonly<WelcomeFilterChipsProps<T>>) {
  const name = useId()

  return (
    <fieldset className="m-0 min-w-0 border-0 p-0">
      <legend className="sr-only">{legend}</legend>
      <div className="flex flex-wrap gap-2">
        {options.map((option, index) => {
          const id = `${name}-${index}`
          return (
            <div key={option} className="ids-check-button">
              <ChipInput
                id={id}
                className="ids-check-button__input"
                type="radio"
                name={name}
                value={option}
                checked={option === value}
                onChange={() => onChange(option)}
              />
              <label htmlFor={id} className="ids-check-button__label">
                {option}
              </label>
            </div>
          )
        })}
      </div>
    </fieldset>
  )
}
