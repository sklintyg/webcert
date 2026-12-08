import '@inera/ids-design/components/alert/alert.css'
import type { ReactNode } from 'react'

const alertClass = {
  INFO: 'ids-alert ids-alert--info ids-alert--ribbon ids-mb-3',
  ERROR: 'ids-alert ids-alert--error ids-alert--ribbon ids-mb-3',
}

/**
 * IDS's info and error alerts with the ribbon modifier, in their own markup as `UnauthorizedStatusBox`'s: the ribbon
 * modifier lays the icon out beside the text at 16/24, as the compact one does, at IDS's ribbon padding, 16 px on
 * desktop and 8/12 px below 1024 px. Not `InfoBox`, which adds a smaller legacy padding of its own. The error
 * keeps `role="alert"`, so a screen reader announces it when it appears; the info alert has none. IDS's glyph box is
 * 24 px where the design draws 28 for the info alert.
 */
export function StatusBox({ type, children }: { type: 'INFO' | 'ERROR'; children: ReactNode }) {
  return (
    <div className={alertClass[type]} role={type === 'ERROR' ? 'alert' : undefined}>
      <div className="ids-alert__content">
        <span className="ids-alert__content-icon" aria-hidden="true" />
        <div className="ids-alert__content-text">{children}</div>
      </div>
    </div>
  )
}
