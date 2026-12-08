import { classNames, Tooltip, TooltipContent, TooltipTrigger } from '../../commonComponents'
import type { HTMLProps, MouseEventHandler } from 'react'
import { forwardRef } from 'react'
import styled from 'styled-components'
import { NumberCircle } from '../utils/NumberCircle'

const Wrapper = styled.div`
  width: fit-content;
`

/** The IDS button sizes, as `IDSButton`'s `size`. */
export type ButtonSize = 's' | 'm' | 'l'

interface Props {
  buttonStyle?: 'primary' | 'secondary' | 'success' | 'default'
  disabled?: boolean
  color?: 'inherit' | 'default' | 'primary' | 'secondary'
  onSubmit?: (event: React.FormEvent) => void
  /**
   * An IDS 9.6.1 icon's name, the `ids-icon-` class without its prefix, as `IDSButton`'s `icon`:
   * IDS's glyph first in the button, its `-small` variant at size s, sized by IDS and coloured as
   * the button's text.
   */
  icon?: string
  text?: string
  tooltip?: string
  /** Kept for its callers; the IDS button is already pill-shaped, so it adds no class. */
  rounded?: boolean
  type?: 'button' | 'submit' | 'reset'
  number?: string | number
  buttonClasses?: string
  'data-testid'?: string
  /** Size l, the height of the field beside it, unless `size` is passed. */
  inline?: boolean
  /** The IDS button size, as `IDSButton`'s `size`: s, m (the default) or l. */
  size?: ButtonSize
}

const Button = styled.button`
  white-space: nowrap;
`

/**
 * The IDS 9.6.1 button, CSS only: `ids-button` from `@inera/ids-design/styles.css`, its variant
 * and size classes, and a `size` prop shaped like `IDSButton`'s in `@inera/ids-react`.
 */
export const CustomButton = forwardRef<HTMLButtonElement, Omit<HTMLProps<HTMLButtonElement>, 'size'> & Props>((props, ref) => {
  const isPrimary = props.buttonStyle === 'primary' || props.buttonStyle === 'success'
  const size = props.size ?? (props.inline ? 'l' : 'm')

  const onClick: MouseEventHandler<HTMLButtonElement> = (e) => {
    props.onClick && props.onClick(e)
  }

  return (
    <Wrapper className={`custom-button ${props.className}`}>
      <Tooltip>
        <TooltipTrigger asChild ref={ref}>
          <Button
            aria-label={props.text}
            type={props.type ?? 'button'}
            form={props.form}
            onSubmit={props.onSubmit}
            className={classNames(
              'ids-button',
              !isPrimary && 'ids-button--secondary',
              size === 's' && 'ids-button--s',
              size === 'l' && 'ids-button--l',
              props.buttonClasses
            )}
            disabled={props.disabled}
            onClick={onClick}
            data-testid={props['data-testid']}
          >
            {/* IDS's own button markup for an IDS icon, as `IDSButton` renders it, in the button's text colour. */}
            {props.icon && <span className={`ids-icon-${props.icon}${size === 's' ? '-small' : ''}`} aria-hidden="true" />}
            {props.children} {props.text}{' '}
            {props.number && <NumberCircle type={props.buttonStyle === 'secondary' ? 'secondary' : 'primary'} number={props.number} />}
          </Button>
        </TooltipTrigger>
        <TooltipContent small>{props.tooltip}</TooltipContent>
      </Tooltip>
    </Wrapper>
  )
})
