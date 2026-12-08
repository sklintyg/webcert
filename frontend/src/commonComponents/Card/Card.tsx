import '@inera/ids-design/components/card/card.css'
import type { HTMLAttributes } from 'react'
import { classNames } from '../utils/classNames'

export interface IDSCardProps extends HTMLAttributes<HTMLDivElement> {
  borderTop?: boolean
  fill?: boolean
  focusCard?: boolean
  hideOnM?: boolean
  hideOnS?: boolean
  lean?: boolean
  interactive?: boolean
}

/**
 * The card in CSS only, written from `@inera/ids-design` 9.6.1's `card` and shaped like
 * `@inera/ids-react`'s `IDSCard`: the same props, the same modifier precedence and the same
 * border-top element, so moving to `IDSCard` is a change of import.
 */
export function IDSCard({
  borderTop = false,
  fill = false,
  focusCard = false,
  hideOnM = false,
  hideOnS = false,
  lean = false,
  interactive = false,
  children,
  className,
  ...props
}: Readonly<IDSCardProps>) {
  const hasBorderTop = borderTop && !focusCard

  return (
    <div
      {...props}
      className={classNames(
        'ids-card',
        fill && 'ids-card--fill',
        hasBorderTop && 'ids-card--border-top',
        focusCard && !borderTop && 'ids-card--focus',
        hideOnM && 'ids-card--hide-on-m',
        hideOnS && 'ids-card--hide-on-s',
        lean && 'ids-card--lean',
        interactive && !hideOnM && !hideOnS && !borderTop && 'ids-card--interactive',
        className
      )}
    >
      {hasBorderTop && !interactive && <div className="ids-card__border-top" />}
      <div className="ids-card__content">{children}</div>
    </div>
  )
}
