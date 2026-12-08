import type { ReactNode } from 'react'
import React, { useId } from 'react'
import type { FlattenSimpleInterpolation } from 'styled-components'
import { FieldLabel } from './FieldLabel'
import { classNames } from '../../commonComponents'

interface Props extends React.InputHTMLAttributes<HTMLInputElement> {
  label?: string
  limit?: number
  hasValidationError?: boolean
  css?: FlattenSimpleInterpolation
  tooltip?: ReactNode
  showAsterix?: boolean
  /** IDS's light variant, a white field, for a field on a beige surface, set on the input as `IDSInput`'s `light` sets it. */
  light?: boolean
  /** A unit inside the field at its right edge, IDS's unit input; hidden from assistive technology, as `IDSInput` hides it. */
  unit?: string
}

/**
 * The room the input keeps at its right for the unit: the unit's offset from the edge and about a character more than
 * the unit. IDS keeps a fixed 3.25rem, which a short unit fits but `timmar` does not, so the text ran under it.
 */
const unitPaddingRight = (unit: string) => `calc(var(--IDS-INPUT__ICON-RIGHT) + ${unit.length + 1}ch)`

/**
 * The IDS 9.6.1 input, CSS only: `ids-input__input` from `@inera/ids-design/styles.css` on the
 * input, invalid by `aria-invalid` as `IDSInput` in `@inera/ids-react` marks it. With
 * `type="search"` it is IDS's search field, the markup `IDSInput` renders for that type: the
 * search icon in the field and the label for screen readers only. With `unit` it is IDS's unit input,
 * the markup `IDSInput` renders for `unit`: the unit in the field, `aria-hidden`, so a caller that
 * wants it read names it in the input's `aria-describedby`.
 */
const TextInput = React.forwardRef<HTMLInputElement, Props>(
  (
    {
      label,
      id: controlledId,
      limit,
      className,
      hasValidationError,
      css,
      autoComplete,
      tooltip,
      showAsterix,
      required,
      light,
      unit,
      ...props
    },
    ref
  ) => {
    const uncontrolledId = useId()
    const id = controlledId ?? uncontrolledId

    const input = (
      <input
        ref={ref}
        className={classNames(
          'ids-input__input',
          light && 'ids-input--light',
          hasValidationError && 'error',
          props.disabled && 'italic',
          className
        )}
        aria-invalid={hasValidationError || undefined}
        maxLength={limit ? limit : 3500}
        autoComplete={autoComplete ?? 'off'}
        required={required}
        id={id}
        css={css}
        {...props}
        style={unit ? { paddingRight: unitPaddingRight(unit), ...props.style } : props.style}
      />
    )

    if (props.type === 'search') {
      // The search field ignores tooltip, showAsterix and the disabled italic style.
      return (
        <div className="ids-input ids-input--search">
          <div className="ids-input__input-button-wrapper">
            <div className="ids-input__wrapper">
              {label && <FieldLabel id={id} label={label} srOnly />}
              <div className="ids-input__input-wrapper">
                <span className="ids-input__search-icon" aria-hidden="true" />
                {input}
              </div>
            </div>
          </div>
        </div>
      )
    }

    const fieldLabel = label && (
      <FieldLabel id={id} label={label} tooltip={tooltip} italic={props.disabled} required={showAsterix && required} />
    )

    if (unit) {
      return (
        <div className="ids-input ids-input--unit">
          <div className="ids-input__input-button-wrapper">
            <div className="ids-input__wrapper">
              {fieldLabel}
              <div className="ids-input__input-wrapper">
                {input}
                <div className="ids-input__unit" aria-hidden="true">
                  {unit}
                </div>
              </div>
            </div>
          </div>
        </div>
      )
    }

    return (
      <div>
        {fieldLabel}
        {input}
      </div>
    )
  }
)

export default TextInput
