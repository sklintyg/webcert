import { Fragment, useId } from 'react'
import styled from 'styled-components'

// Drawn from the interactive colours, in the button's pill shape, so it follows the theme and dark mode. Where the two do not fit on one line, as at 320 px, the options wrap, each a full row, so neither is cut off.
const Segment = styled.div`
  display: inline-flex;
  flex-wrap: wrap;
  max-width: 100%;
  overflow: hidden;
  border: 0.125rem solid var(--ids-color-interactive-border-default);
  border-radius: var(--ids-border-radius-button);

  label {
    flex: 1 1 auto;
    padding: 0.5rem 1.25rem;
    text-align: center;
    font-weight: 600;
    line-height: 1.25;
    color: var(--ids-color-interactive-text-default);
    background-color: var(--ids-color-surface-background-default);
    cursor: pointer;
  }

  label:hover {
    background-color: var(--ids-color-form-background-hover);
  }

  input:checked + label {
    color: var(--ids-color-interactive-text-on-default);
    background-color: var(--ids-color-interactive-background-default);
  }

  input:focus-visible + label {
    outline: var(--IDS-FOCUS__OUTLINE);
    outline-offset: -0.25rem;
  }
`

export type WelcomeSegmentOption<T extends string> = { value: T; label: string }

export type WelcomeSegmentProps<T extends string> = {
  /** Names the group for assistive technology; it is not shown. */
  legend: string
  options: readonly WelcomeSegmentOption<T>[]
  value: T
  onChange: (value: T) => void
}

/**
 * A segmented choice of one of a few options: native radios in a fieldset, hidden behind their labels, so the choice is single and arrow keys move it without script.
 */
export function WelcomeSegment<T extends string>({ legend, options, value, onChange }: Readonly<WelcomeSegmentProps<T>>) {
  const name = useId()

  return (
    <fieldset className="m-0 min-w-0 border-0 p-0">
      <legend className="sr-only">{legend}</legend>
      <Segment>
        {options.map((option) => {
          const id = `${name}-${option.value}`
          return (
            <Fragment key={option.value}>
              <input
                id={id}
                className="sr-only"
                type="radio"
                name={name}
                value={option.value}
                checked={option.value === value}
                onChange={() => onChange(option.value)}
              />
              <label htmlFor={id}>{option.label}</label>
            </Fragment>
          )
        })}
      </Segment>
    </fieldset>
  )
}
