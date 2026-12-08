import type { ReactNode } from 'react'
import { forwardRef } from 'react'
import styled from 'styled-components'
import { classNames } from '../../commonComponents'
import { FieldLabel } from './FieldLabel'

const DropdownDiv = styled.div<{ fullWidth: boolean }>`
  max-width: ${(props) => (props.fullWidth ? 'none' : '30ch')} !important;
`

const DropdownSelect = styled.select`
  text-overflow: ellipsis;
  cursor: pointer;
`

/**
 * The select's classes, for this wrapper and for a control drawn as a select that a native select cannot be.
 */
export const idsSelectClasses = { root: 'ids-select', wrapper: 'ids-select__wrapper', control: 'ids-select__select' } as const

interface Props extends React.SelectHTMLAttributes<HTMLSelectElement> {
  children: React.ReactNode
  error?: boolean
  label?: string
  fullWidth?: boolean
  tooltip?: ReactNode
  /** IDS's light variant, a white field, for a field on a beige surface, set on the select as `IDSSelect`'s `light` sets it. */
  light?: boolean
}

/**
 * The IDS 9.6.1 select, CSS only: `ids-select` > `ids-select__wrapper` > `ids-select__select` from
 * `@inera/ids-design/styles.css`, the markup `IDSSelect` in `@inera/ids-react` renders.
 */
const Dropdown = forwardRef<HTMLSelectElement, Props>(
  ({ children, id, error, disabled, title, label, tooltip, value, fullWidth, className, light, ...props }, ref) => (
    <div className={idsSelectClasses.root}>
      {label && <FieldLabel id={id} label={label} tooltip={tooltip} />}
      <DropdownDiv title={title} className={classNames(idsSelectClasses.wrapper, 'dropdown')} fullWidth={fullWidth ?? false}>
        <DropdownSelect
          ref={ref}
          id={id}
          className={classNames(idsSelectClasses.control, light && 'ids-input--light', className)}
          disabled={disabled}
          aria-invalid={error || undefined}
          value={value ?? ''}
          {...props}
        >
          {children}
        </DropdownSelect>
      </DropdownDiv>
    </div>
  )
)

export default Dropdown
