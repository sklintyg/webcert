import { classNames } from '../../../commonComponents'
import type { ReactNode } from 'react'
import { forwardRef, useId } from 'react'
import { FieldLabel } from '../../../components/Inputs/FieldLabel'

interface PPDropdownProps extends React.SelectHTMLAttributes<HTMLSelectElement> {
  label: string
  error?: string
  hasError?: boolean
  tooltip?: ReactNode
  children: ReactNode
  fullWidth?: boolean
  required?: boolean
  hasValidationError?: boolean
}

/**
 * The IDS select, CSS only: `ids-select` > `ids-select__wrapper` > `ids-select__select` from
 * `@inera/ids-design/styles.css`, as `Dropdown` writes it, invalid by `aria-invalid`. Not `Dropdown` itself,
 * which gives its label no mandatory mark and caps the select at 30 characters; this one takes the field's width.
 */
const PPDropdown = forwardRef<HTMLSelectElement, PPDropdownProps>(
  ({ id: controlledId, label, tooltip, children, hasValidationError = false, disabled, className, required, ...props }, ref) => {
    const uncontrolledId = useId()
    const id = controlledId ?? uncontrolledId

    return (
      <div className="ids-select">
        <FieldLabel id={id} label={label} tooltip={tooltip} required={required} />
        <div className="ids-select__wrapper dropdown">
          <select
            ref={ref}
            id={id}
            className={classNames('ids-select__select', className)}
            aria-invalid={hasValidationError || undefined}
            disabled={disabled}
            required={required}
            {...props}
          >
            {children}
          </select>
        </div>
      </div>
    )
  }
)

PPDropdown.displayName = 'PPDropdown'

export default PPDropdown
