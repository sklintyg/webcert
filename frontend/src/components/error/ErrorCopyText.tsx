import classNames from 'classnames'
import { useState, type KeyboardEvent } from 'react'

type ErrorCopyTextProps = {
  errorId: string
  /** Centred unless a caller, such as the error dialog, sets it left. */
  align?: 'center' | 'left'
}

/**
 * The error id, "Fel-id: <id>", with a button that copies it, per Figma 197:8621's "Error id". IDS 9.6.1 has no
 * inline icon button in the interactive colour (`ids-control-button` takes the control grey), so the button is a
 * bare `<button>` holding IDS's copy-file glyph, and IDS's own `button:focus-visible` gives it the focus outline.
 * The status is in the DOM from the start, empty, so the confirmation is announced when it is written into it.
 */
const ErrorCopyText = ({ errorId, align = 'center' }: ErrorCopyTextProps) => {
  const [copied, setCopied] = useState(false)
  const rootClassName = classNames('ids-pt-4', { 'text-center': align === 'center' })

  if (!errorId) {
    return (
      <div className={rootClassName} data-testid="error-copy-text">
        <p>Kunde inte hämta något fel-id.</p>
      </div>
    )
  }

  const handleCopyClick = () => {
    setCopied(true)
    navigator.clipboard.writeText(errorId)
  }

  const handleCopyKeyDown = (event: KeyboardEvent<HTMLButtonElement>) => {
    // A window-level Enter listener, such as the patient search's, would otherwise resubmit and replace the id.
    if (event.key === 'Enter') {
      event.stopPropagation()
    }
  }

  return (
    <div className={rootClassName} data-testid="error-copy-text">
      <p>
        <strong>Fel-id:</strong> {errorId}{' '}
        <button
          type="button"
          aria-label="Kopiera fel-id"
          onClick={handleCopyClick}
          onKeyDown={handleCopyKeyDown}
          className="ids-ms-1 inline-flex h-6 w-6 cursor-pointer items-center justify-center border-0 bg-[transparent] p-0 align-middle"
        >
          <span className="ids-icon-copy-file-small ids-icon--s ids-icon--color-preset-1" aria-hidden="true" />
        </button>
      </p>
      <p role="status" className="ids-small">
        {copied && 'Fel-id kopierat.'}
      </p>
    </div>
  )
}

export default ErrorCopyText
