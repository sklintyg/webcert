import { classNames, Tooltip, TooltipContent, TooltipTrigger } from '../../commonComponents'
import type { ChangeEventHandler, ReactNode } from 'react'

interface Props {
  label: string
  id?: string
  name?: string
  value?: string | number | readonly string[]
  checked?: boolean
  onChange?: ChangeEventHandler<HTMLInputElement>
  hasValidationError?: boolean
  additionalStyles?: string
  disabled?: boolean
  wrapperAdditionalStyles?: string
  tooltip?: string
  tooltipPlacement?: 'top' | 'right' | 'bottom' | 'left'
  children?: ReactNode
  /** Added to the IDS label's classes. */
  labelClassName?: string
  'aria-describedby'?: string
  /** IDS's light variant, a white circle, for a radio on a beige surface, set on the input as `IDSRadio`'s `light` sets it. */
  light?: boolean
}

/**
 * The IDS 9.6.1 radio, CSS only: `ids-radio` > input + `ids-label` from
 * `@inera/ids-design/styles.css`, the markup `IDSRadio` in `@inera/ids-react` renders.
 */
const RadioButton = ({
  label,
  name,
  id,
  onChange,
  value,
  checked,
  additionalStyles,
  hasValidationError,
  wrapperAdditionalStyles,
  children,
  tooltip,
  tooltipPlacement,
  disabled,
  labelClassName,
  'aria-describedby': ariaDescribedBy,
  light,
}: Props) => {
  // flex: IDS's .ids-radio is inline-flex, and the radios have always stacked as blocks.
  // tabIndex: a disabled input takes no focus, so the wrapper does, for the tooltip that says why.
  // className: `|| undefined`, since classNames gives '' when nothing applies, which renders class="".
  const radio = (
    <div className={classNames('ids-radio flex', wrapperAdditionalStyles)} tabIndex={disabled && tooltip ? 0 : undefined}>
      {/* aria-invalid: the invalid radio is drawn only from the input's aria-invalid. */}
      {/* eslint-disable-next-line jsx-a11y/role-supports-aria-props */}
      <input
        disabled={disabled}
        type="radio"
        id={id}
        name={name}
        className={classNames(light && 'ids-input--light', additionalStyles) || undefined}
        aria-invalid={hasValidationError || undefined}
        aria-describedby={ariaDescribedBy}
        value={value}
        onChange={onChange}
        checked={checked}
      />
      <label className={classNames('ids-label ids-label--clickable', labelClassName)} htmlFor={id}>
        {label} {children}
      </label>
    </div>
  )

  // undefined, not '': a caller whose tooltip goes from '' to a text keeps the same tree.
  if (tooltip === undefined) {
    return radio
  }

  return (
    <Tooltip placement={tooltipPlacement}>
      <TooltipTrigger asChild>{radio}</TooltipTrigger>
      <TooltipContent small>{tooltip}</TooltipContent>
    </Tooltip>
  )
}

export default RadioButton
