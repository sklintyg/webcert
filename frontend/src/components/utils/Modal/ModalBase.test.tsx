import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import type { ComponentProps } from 'react'
import { useState } from 'react'
import { vi } from 'vitest'
import ModalBase from './ModalBase'

const renderModal = (props: Partial<ComponentProps<typeof ModalBase>> = {}) => {
  render(
    <ModalBase
      open
      handleClose={vi.fn()}
      title="Radera utkast"
      content={<p>Utkastet raderas.</p>}
      buttons={<button type="button">Avbryt</button>}
      {...props}
    />
  )
}

const theDialog = () => screen.getByRole('dialog', { name: 'Radera utkast' })

const aLegacyClass = /class="([^"]*\s)?(ic|iu)-/

describe('ModalBase', () => {
  it('renders the IDS dialog, named by its title, with no legacy class in the portal', () => {
    renderModal({ enableCross: true })
    const dialog = theDialog()
    expect(dialog).toHaveClass('ids-dialog')
    expect(dialog).toHaveAttribute('aria-modal', 'true')
    expect(document.body.innerHTML).not.toMatch(aLegacyClass)
  })

  it("gives HTML lists in the content bullets and numbers at the body's own text size", () => {
    renderModal({ content: <div dangerouslySetInnerHTML={{ __html: '<ul><li>Utkastet raderas.</li></ul>' }} /> })
    const content = screen.getByTestId('modal-content')
    expect(content).toHaveClass('[&_ul]:list-disc', '[&_ul]:ml-6', '[&_ol]:list-decimal', '[&_ol]:ml-6')
    expect(content.className).not.toMatch(/\btext-/)
  })

  it('renders the title as the IDS dialog headline, a level 2 heading at heading size m', () => {
    renderModal()
    expect(screen.getByRole('heading', { level: 2, name: 'Radera utkast' })).toHaveClass('ids-dialog__body-headline', 'ids-heading-m')
  })

  it('renders a dismissible dialog whose IDS close button calls handleClose once', async () => {
    const handleClose = vi.fn()
    renderModal({ handleClose, enableCross: true })
    const closeButton = screen.getByRole('button', { name: 'Close modal' })
    expect(theDialog()).toHaveClass('ids-dialog--dismissible')
    expect(closeButton).toHaveClass('ids-dialog__close-button')
    await userEvent.click(closeButton)
    expect(handleClose).toHaveBeenCalledTimes(1)
  })

  it('renders no close button and no dismissible class without enableCross', () => {
    renderModal()
    expect(screen.queryByRole('button', { name: 'Close modal' })).not.toBeInTheDocument()
    expect(theDialog()).not.toHaveClass('ids-dialog--dismissible')
  })

  it('calls handleClose on a click on the overlay', async () => {
    const handleClose = vi.fn()
    renderModal({ handleClose })
    await userEvent.click(screen.getByTestId('modal-backdrop'))
    expect(handleClose).toHaveBeenCalledTimes(1)
  })

  it('ignores a click on the overlay when closeOnBackdropClick is false', async () => {
    const handleClose = vi.fn()
    renderModal({ handleClose, closeOnBackdropClick: false })
    await userEvent.click(screen.getByTestId('modal-backdrop'))
    expect(handleClose).not.toHaveBeenCalled()
  })

  it('ignores a click inside the dialog', async () => {
    const handleClose = vi.fn()
    renderModal({ handleClose })
    await userEvent.click(screen.getByText('Utkastet raderas.'))
    expect(handleClose).not.toHaveBeenCalled()
  })

  it('puts the buttons in the IDS dialog footer', () => {
    renderModal()
    const footer = screen.getByTestId('modal-buttons')
    expect(footer).toHaveClass('ids-dialog__footer')
    expect(footer).toContainElement(screen.getByRole('button', { name: 'Avbryt' }))
  })

  it('puts the footer after the scrolling body, as the dialog’s last child, so that focus on a button does not scroll the content', () => {
    renderModal()
    const dialogMarkup = theDialog().innerHTML
    const footerMarkup = screen.getByTestId('modal-buttons').outerHTML
    expect(dialogMarkup.endsWith(footerMarkup)).toBe(true)
  })

  it('adds no class named undefined when className is not set', () => {
    renderModal()
    expect(theDialog()).not.toHaveClass('undefined')
  })

  it('appends className when set', () => {
    renderModal({ className: 'extra-class' })
    expect(theDialog()).toHaveClass('ids-dialog', 'extra-class')
  })

  // Figma 1363:17844: the content's parts, an alert, a paragraph, an input, 16 px apart.
  it('spaces each part of the content 16px from the one before', () => {
    renderModal({
      content: (
        <>
          <div role="note">Ett meddelande</div>
          <p>Ett stycke.</p>
          <p>Ett till stycke.</p>
          <input aria-label="Ett fält" />
        </>
      ),
    })
    expect(screen.getByText('Ett stycke.')).toHaveStyle({ marginTop: '16px' })
    expect(screen.getByText('Ett till stycke.')).toHaveStyle({ marginTop: '16px' })
    expect(screen.getByRole('textbox', { name: 'Ett fält' })).toHaveStyle({ marginTop: '16px' })
  })

  // toHaveStyle reads the computed style, and happy-dom computes rem as px at a 16px root: 38.75rem is 620px.
  it('caps the dialog at the IDS dialog width by default', () => {
    renderModal()
    expect(theDialog()).toHaveStyle({ width: '90%', maxWidth: '620px' })
  })

  it('caps the dialog at the max width a caller passes', () => {
    renderModal({ maxWidth: '880px' })
    expect(theDialog()).toHaveStyle({ maxWidth: '880px' })
  })
})

const ModalWithTrigger = ({ focusTrap }: { focusTrap?: boolean }) => {
  const [open, setOpen] = useState(false)
  const close = () => setOpen(false)
  return (
    <>
      <button type="button" onClick={() => setOpen(true)}>
        Radera
      </button>
      <ModalBase
        open={open}
        handleClose={close}
        focusTrap={focusTrap}
        title="Radera utkast"
        content={<p>Utkastet raderas.</p>}
        buttons={
          <button type="button" onClick={close}>
            Avbryt
          </button>
        }
      />
    </>
  )
}

const twoButtons = (
  <>
    <button type="button">Avbryt</button>
    <button type="button">Radera</button>
  </>
)

describe('ModalBase keyboard, focus and page scroll', () => {
  it('calls handleClose once on Escape with focus in the dialog', async () => {
    const handleClose = vi.fn()
    renderModal({ handleClose })
    screen.getByRole('button', { name: 'Avbryt' }).focus()
    await userEvent.keyboard('{Escape}')
    expect(handleClose).toHaveBeenCalledTimes(1)
  })

  it('calls handleClose once on Escape after a click on the dialog’s text', async () => {
    const user = userEvent.setup()
    const handleClose = vi.fn()
    renderModal({ handleClose })
    await user.click(screen.getByText('Utkastet raderas.'))
    await user.keyboard('{Escape}')
    expect(handleClose).toHaveBeenCalledTimes(1)
  })

  it('ignores Escape when closeOnBackdropClick is false', async () => {
    const handleClose = vi.fn()
    renderModal({ handleClose, closeOnBackdropClick: false })
    screen.getByRole('button', { name: 'Avbryt' }).focus()
    await userEvent.keyboard('{Escape}')
    expect(handleClose).not.toHaveBeenCalled()
  })

  it('closes only the dialog that has focus when one is opened from another one’s content', async () => {
    const outerClose = vi.fn()
    const innerClose = vi.fn()
    render(
      <ModalBase
        open
        handleClose={outerClose}
        focusTrap={false}
        title="Yttre"
        buttons={null}
        content={
          <ModalBase
            open
            handleClose={innerClose}
            focusTrap={false}
            title="Inre"
            content={<p>Inre dialogen.</p>}
            buttons={<button type="button">Stäng</button>}
          />
        }
      />
    )
    screen.getByRole('button', { name: 'Stäng' }).focus()
    await userEvent.keyboard('{Escape}')
    expect(innerClose).toHaveBeenCalledTimes(1)
    expect(outerClose).not.toHaveBeenCalled()
  })

  it.each([true, false])('puts focus on the headline when it opens, focusTrap %s', async (focusTrap) => {
    renderModal({ focusTrap })
    await waitFor(() => expect(screen.getByRole('heading', { name: 'Radera utkast' })).toHaveFocus())
  })

  it.each([true, false])('gives focus back to the element focused before it opened when it closes, focusTrap %s', async (focusTrap) => {
    const user = userEvent.setup()
    render(<ModalWithTrigger focusTrap={focusTrap} />)
    await user.click(screen.getByRole('button', { name: 'Radera' }))
    await user.click(screen.getByRole('button', { name: 'Avbryt' }))
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
    await waitFor(() => expect(screen.getByRole('button', { name: 'Radera' })).toHaveFocus())
  })

  it('locks the page scroll while open, and not after it closes or unmounts', () => {
    const props = { handleClose: vi.fn(), title: 'Radera utkast', content: null, buttons: twoButtons }
    const { rerender, unmount } = render(<ModalBase open {...props} />)
    expect(document.body).toHaveClass('ids-hide-overflow')
    rerender(<ModalBase open={false} {...props} />)
    expect(document.body).not.toHaveClass('ids-hide-overflow')
    rerender(<ModalBase open {...props} />)
    expect(document.body).toHaveClass('ids-hide-overflow')
    unmount()
    expect(document.body).not.toHaveClass('ids-hide-overflow')
  })

  it('keeps the page scroll locked until the last of two open dialogs closes', () => {
    const twoDialogs = (firstOpen: boolean, secondOpen: boolean) => (
      <>
        <ModalBase open={firstOpen} handleClose={vi.fn()} title="Första" content={null} buttons={twoButtons} />
        <ModalBase open={secondOpen} handleClose={vi.fn()} title="Andra" content={null} buttons={twoButtons} />
      </>
    )
    const { rerender } = render(twoDialogs(true, true))
    rerender(twoDialogs(false, true))
    expect(document.body).toHaveClass('ids-hide-overflow')
    rerender(twoDialogs(false, false))
    expect(document.body).not.toHaveClass('ids-hide-overflow')
  })

  it('keeps focus in the dialog after Escape, and Tab from its last element stays in it', async () => {
    const user = userEvent.setup()
    renderModal({ buttons: twoButtons })
    const headline = screen.getByRole('heading', { name: 'Radera utkast' })
    await waitFor(() => expect(headline).toHaveFocus())
    await user.keyboard('{Escape}')
    expect(headline).toHaveFocus()
    screen.getByRole('button', { name: 'Radera' }).focus()
    await user.tab()
    expect(screen.getByRole('button', { name: 'Avbryt' })).toHaveFocus()
  })
})
