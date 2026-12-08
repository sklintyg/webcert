import '@inera/ids-design/components/dialog/dialog.css'
import type { ReactNode } from 'react'
import { useEffect, useState } from 'react'
import styled, { keyframes } from 'styled-components'
import { classNames } from '../../../commonComponents/utils/classNames'
import { HTML_LIST_CLASSES } from '../htmlListClasses'

const move = keyframes`
   0%   {top: -100px; opacity: 0%;}
  12.5%  {top: 170px; opacity: 100%;}
  87.5%  {top: 170px; opacity: 100%;}
  100% {top: -100px; opacity: 0%;}
`

// `&&` doubles the class, so these outrank dialog.css's `.ids-dialog` rule: its vertical centring
// (`top: 50%` and `translateY(-50%)`) would fight the slide, which moves `top`. The horizontal
// centring stays. The width is the legacy modal's, as `ModalBase` keeps it.
const AnimatedDiv = styled.div`
  && {
    position: absolute;
    opacity: 0%;
    top: -100px;
    transform: translateX(-50%);
    width: 90%;
    max-width: 38.75rem;
    animation: ${move} 2s cubic-bezier(0.39, 0.58, 0.57, 1);
  }
`

interface Props {
  onClose?: () => void
  children: ReactNode
}

/**
 * A toast that slides down and back up over two seconds, on `@inera/ids-design` 9.6.1's `dialog`
 * surface (`ids-dialog-overlay`, `ids-dialog`, `ids-dialog__body`): IDS has no toast of its own. A
 * click closes it after the first second; it closes itself at the second.
 */
const ToastModal = ({ children, onClose }: Props) => {
  const [open, setOpen] = useState(true)
  const [allowClosingOfModal, setAllowClosingOfModal] = useState(false)

  useEffect(() => {
    const allowClosingOfModalTimeout = setTimeout(() => setAllowClosingOfModal(true), 1000)
    const openTimeout = setTimeout(() => {
      setOpen(false)
      onClose?.()
    }, 2000)
    return () => {
      clearTimeout(allowClosingOfModalTimeout)
      clearTimeout(openTimeout)
    }
  }, [onClose])

  if (!open) return null

  const handleClose = () => {
    if (!allowClosingOfModal) return

    setOpen(false)
    onClose?.()
  }

  // The toast sits inside the overlay, not beside it as in `ModalBase`, so a click on it bubbles to
  // the overlay's handler and closes it too.
  return (
    <div role="none" className="ids-dialog-overlay" onClick={handleClose}>
      <AnimatedDiv role="dialog" className="ids-dialog" aria-labelledby="demo-modal-content">
        {/* The children may be backend HTML: its lists get IDS's bullets and indent, at the body's text size. */}
        <div data-testid="toast-body" className={classNames('ids-dialog__body', HTML_LIST_CLASSES)}>
          {children}
        </div>
      </AnimatedDiv>
    </div>
  )
}

export default ToastModal
