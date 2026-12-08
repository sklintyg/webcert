import '@inera/ids-design/components/dialog/dialog.css'
import FocusTrap from 'focus-trap-react'
import { useEffect, useLayoutEffect, useRef } from 'react'
import { createPortal } from 'react-dom'
import styled from 'styled-components'
import { classNames } from '../../../commonComponents/utils/classNames'
import { HTML_LIST_CLASSES } from '../htmlListClasses'

// Figma 1363:17844: the content's parts, an alert, a paragraph, an input, 16 px apart. A margin, not a gap,
// so that it collapses with a part's own margin instead of adding to it. Paragraphs nested in a part, such
// as an alert's or backend HTML's, keep their tighter spacing.
const ModalContentWrapper = styled.div`
  > * + * {
    margin-top: 1rem;
  }

  * p + p {
    margin-top: 0.25em !important;
  }
`

const WrapText = styled.div`
  white-space: normal;
`

/** IDS's scroll lock, the class `IDSDialog` puts on `<body>` while it is open. */
const PAGE_SCROLL_LOCK = 'ids-hide-overflow'

let openDialogs = 0

const lockPageScroll = () => {
  openDialogs += 1
  document.body.classList.add(PAGE_SCROLL_LOCK)
}

/** Unlocks only when the last open dialog closes: two can be open at once. */
const unlockPageScroll = () => {
  openDialogs -= 1
  if (openDialogs === 0) {
    document.body.classList.remove(PAGE_SCROLL_LOCK)
  }
}

interface Props {
  open: boolean
  handleClose: (event: React.SyntheticEvent) => void
  title: string
  buttons: React.ReactNode
  content: React.ReactNode
  enableCross?: boolean
  className?: string
  focusTrap?: boolean
  closeOnBackdropClick?: boolean
  maxWidth?: string
}

/**
 * The dialog in CSS only, written from `@inera/ids-design` 9.6.1's `dialog` (its CSS and the
 * markup `@inera/ids-react`'s `IDSDialog` renders): the overlay beside the dialog, not around it,
 * and the width and max width inline, as `IDSDialog` sets its `width` and `maxWidth` props. Its
 * props stay the legacy ones (`open`, `title`, `content`, `buttons`), not `IDSDialog`'s.
 *
 * Unlike `IDSDialog`, the footer is the dialog's last child, after `ids-dialog__body`, not inside
 * it. The body is the scroll area (`overflow-y: auto`), and a focused footer button inside it
 * would scroll long content to its end. No custom CSS: the dialog is a flex column with a max
 * height, so the body shrinks and scrolls and the footer stays in view; `dialog.css` styles
 * `.ids-dialog .ids-dialog__footer` in either place.
 *
 * The keyboard and focus, as `IDSDialog` and WAI-ARIA's dialog pattern have them: the headline
 * takes focus when the dialog opens, Escape with focus inside it closes it when a click on the
 * overlay does (`closeOnBackdropClick`), and focus goes back to the element that had it before
 * the dialog opened when it closes. The page does not scroll while any dialog is open.
 */
const ModalBase = ({
  open,
  handleClose,
  title,
  buttons,
  content,
  enableCross,
  className,
  focusTrap = true,
  closeOnBackdropClick = true,
  maxWidth = '38.75rem',
}: Props) => {
  const overlayRef = useRef<HTMLDivElement | null>(null)
  const headlineRef = useRef<HTMLHeadingElement | null>(null)
  const focusBeforeOpenRef = useRef<Element | null>(null)
  const rootElement = document.getElementById('modalRoot')
  const shown = open && rootElement !== null

  // A layout effect, so that it reads the focus before the trap's initial focus moves it.
  useLayoutEffect(() => {
    if (!shown) {
      return undefined
    }
    focusBeforeOpenRef.current = document.activeElement
    lockPageScroll()
    return unlockPageScroll
  }, [shown])

  // A passive effect, so that its cleanup runs after the trap has deactivated: an active trap
  // would take the focus back into the dialog.
  useEffect(() => {
    if (!shown) {
      return undefined
    }
    const focusBeforeOpen = focusBeforeOpenRef.current
    return () => {
      if (focusBeforeOpen instanceof HTMLElement) {
        focusBeforeOpen.focus()
      }
    }
  }, [shown])

  // The trap focuses the headline itself; without the trap, nothing else does.
  useEffect(() => {
    if (shown && !focusTrap) {
      headlineRef.current?.focus()
    }
  }, [shown, focusTrap])

  if (!shown) {
    return null
  }

  return createPortal(
    <FocusTrap
      active={focusTrap}
      focusTrapOptions={{
        initialFocus: () => headlineRef.current ?? false,
        escapeDeactivates: false,
        returnFocusOnDeactivate: false,
        tabbableOptions: {
          displayCheck: 'none',
        },
      }}
    >
      <div>
        <div
          role="none"
          className="ids-dialog-overlay"
          ref={overlayRef}
          data-testid="modal-backdrop"
          onClick={(event) => {
            if (closeOnBackdropClick && overlayRef.current === event.target) {
              handleClose(event)
            }
          }}
        />
        <WrapText
          role="dialog"
          className={classNames('ids-dialog', enableCross && 'ids-dialog--dismissible', className)}
          style={{ width: '90%', maxWidth }}
          aria-labelledby="dialog-title"
          aria-modal="true"
          // Focusable, so that a click on its text keeps focus in it, and Escape still closes it.
          tabIndex={-1}
          onKeyDown={(event: React.KeyboardEvent<HTMLDivElement>) => {
            // A dialog opened from this one's content is portalled outside it, but its keys still
            // reach this handler through React: only the dialog that has focus closes.
            const focusInside = event.target instanceof Node && event.currentTarget.contains(event.target)
            if (event.key === 'Escape' && closeOnBackdropClick && focusInside) {
              handleClose(event)
            }
          }}
        >
          {enableCross && (
            <div className="ids-dialog__dismissible">
              <button type="button" aria-label="Close modal" onClick={handleClose} className="ids-dialog__close-button" />
            </div>
          )}
          <div className="ids-dialog__body" id="demo-modal-content">
            <h2 id="dialog-title" ref={headlineRef} tabIndex={-1} className="ids-dialog__body-headline ids-heading-m">
              {title}
            </h2>
            {/* The content may be backend HTML: its lists get IDS's bullets and indent, at the body's text size. */}
            <ModalContentWrapper data-testid="modal-content" className={classNames('ids-dialog__body-content', HTML_LIST_CLASSES)}>
              {content}
            </ModalContentWrapper>
          </div>
          <div data-testid="modal-buttons" className="ids-dialog__footer">
            {buttons}
          </div>
        </WrapText>
      </div>
    </FocusTrap>,
    rootElement
  )
}

export default ModalBase
