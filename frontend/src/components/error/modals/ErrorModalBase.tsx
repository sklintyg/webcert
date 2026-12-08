import '@inera/ids-design/components/dialog/dialog.css'
import FocusTrap from 'focus-trap-react'
import type { ReactNode } from 'react'
import { useState } from 'react'
import { useDispatch } from 'react-redux'
import { clearError } from '../../../store/error/errorActions'
import type { ErrorData } from '../../../store/error/errorReducer'
import { CustomButton } from '../../Inputs/CustomButton'
import ErrorCopyText from '../ErrorCopyText'

interface ErrorModalProps {
  onConfirm?: () => void
  confirmButtonText?: string
  closeButtonText?: string
  errorData: ErrorData
  title: string
  children?: ReactNode
}

/**
 * The error dialog on `@inera/ids-design`'s dialog CSS, as `ModalBase`: the overlay and the
 * dialog take IDS's overlay and dialog z-index, so they cover the IDS headers, which sit above
 * anything the page sets lower. The content and the error id are left-aligned, as IDS's dialog
 * is, and the buttons come last, under the error id. The title is IDS's dialog headline, as
 * `ModalBase`'s, and names the dialog; the content describes it. The error id sits outside the
 * body, so it is neither. Escape closes it, as a click on the overlay or "Stäng" does.
 */
const ErrorModalBase = ({ onConfirm, confirmButtonText, closeButtonText = 'Stäng', title, children, errorData }: ErrorModalProps) => {
  const [open, setOpen] = useState(true)
  const dispatch = useDispatch()

  const handleConfirm = () => {
    setOpen(false)
    onConfirm?.()
  }

  const handleClose = () => {
    dispatch(clearError({ errorId: errorData.errorId }))
    setOpen(false)
  }

  return (
    <FocusTrap
      active={open}
      focusTrapOptions={{
        escapeDeactivates: () => {
          handleClose()
          return false
        },
        tabbableOptions: {
          displayCheck: 'none',
        },
      }}
    >
      <div>
        <div role="none" className="ids-dialog-overlay" data-testid="error-modal-overlay" onClick={handleClose} />
        <div
          role="alertdialog"
          className="ids-dialog"
          style={{ width: '90%', maxWidth: '38.75rem' }}
          aria-labelledby="error-modal-title"
          aria-describedby="error-modal-content"
          aria-modal="true"
        >
          <div className="ids-dialog__body">
            <h2 id="error-modal-title" className="ids-dialog__body-headline ids-heading-m">
              {title}
            </h2>
            <div className="ids-dialog__body-content" id="error-modal-content">
              {children}
            </div>
          </div>
          <div className="w-full ids-pl-1" data-testid="error-modal-error-id">
            <ErrorCopyText errorId={errorData.errorId} align="left" />
          </div>
          <div className="ids-dialog__footer">
            <CustomButton onClick={handleClose} text={closeButtonText} />
            {confirmButtonText && <CustomButton onClick={handleConfirm} text={confirmButtonText} buttonStyle={'primary'} />}
          </div>
        </div>
      </div>
    </FocusTrap>
  )
}

export default ErrorModalBase
