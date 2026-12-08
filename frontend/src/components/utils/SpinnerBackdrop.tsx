import { useLayoutEffect, type ReactNode } from 'react'
import { createPortal } from 'react-dom'
import Spinner from './Spinner'

interface Props {
  open: boolean
  spinnerText?: string
  children?: ReactNode
}

/**
 * While open, the spinner on a backdrop over the whole page, the header included, in place of the children. The backdrop is
 * rendered in `document.body`, outside the application's root in `index.html`, and the root is made `inert`, so neither the
 * mouse nor the keyboard reaches the page under it, while the spinner's text is left for screen readers.
 * The root is made reachable again in a layout effect, whose cleanup React runs before it mounts what replaces the spinner in the
 * same commit: the error dialog an action's failure raises as it hides the spinner traps focus as it mounts, and finds nothing to
 * focus in an inert root.
 */
const SpinnerBackdrop = ({ open, spinnerText, children }: Props) => {
  useLayoutEffect(() => {
    const root = document.getElementById('root')
    if (!open || !root || root.hasAttribute('inert')) return
    root.setAttribute('inert', '')
    return () => root.removeAttribute('inert')
  }, [open])

  if (!open) return <>{children}</>

  return createPortal(
    <div className="wc-backdrop">
      <Spinner text={spinnerText} />
    </div>,
    document.body
  )
}

export default SpinnerBackdrop
