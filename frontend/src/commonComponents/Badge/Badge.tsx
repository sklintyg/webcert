import '@inera/ids-design/components/badge/badge.css'
import type { HTMLAttributes } from 'react'
import { classNames } from '../utils/classNames'

export interface IDSBadgeProps extends HTMLAttributes<HTMLDivElement> {
  type?: 'primary' | 'secondary' | 'neutral' | 'info' | 'attention' | 'success' | 'error'
  /** An IDS icon's name, such as `locked`; the badge shows its small glyph before the text. */
  icon?: string
}

/**
 * The badge in CSS only, written from `@inera/ids-design` 9.6.1's `badge` and shaped like
 * `@inera/ids-react`'s `IDSBadge`: the same props, the same markup and the same rest props on the
 * outer element, so moving to `IDSBadge` is a change of import.
 */
export function IDSBadge({ type = 'primary', icon, children, className, ...props }: Readonly<IDSBadgeProps>) {
  return (
    <div {...props} className={classNames('ids-badge', `ids-badge--${type}`, className)}>
      <div className="ids-badge__inner">
        {icon && (
          <span className="ids-badge__icon">
            <span className={`ids-icon-${icon}-small`} aria-hidden="true" />
          </span>
        )}
        {children}
      </div>
    </div>
  )
}
