import { act, fireEvent, render, screen } from '@testing-library/react'
import { vi } from 'vitest'
import ToastModal from './ToastModal'

const aLegacyClass = /class="([^"]*\s)?(ic|iu)-/

const renderToast = (onClose = vi.fn()) => {
  render(<ToastModal onClose={onClose}>Utkastet är borttaget</ToastModal>)
}

const theOverlay = () => screen.getByRole('none')

const theToast = () => screen.getByRole('dialog')

const advance = (ms: number) => act(() => vi.advanceTimersByTime(ms))

// fireEvent, not user-event: Testing Library's async wrapper waits on a setTimeout that Vitest's fake
// clock never fires, and a clock that follows real time would blur the 1000 and 2000 ms the tests pin.
const click = (element: HTMLElement) => fireEvent.click(element)

describe('ToastModal', () => {
  beforeEach(() => {
    vi.useFakeTimers()
  })

  afterEach(() => {
    vi.useRealTimers()
  })

  it('renders the toast as the IDS dialog surface inside the IDS dialog overlay, with no legacy class', () => {
    renderToast()
    expect(theOverlay()).toHaveClass('ids-dialog-overlay')
    expect(theToast()).toHaveClass('ids-dialog')
    expect(theOverlay()).toContainElement(theToast())
    expect(screen.getByText('Utkastet är borttaget')).toHaveClass('ids-dialog__body')
    expect(document.body.innerHTML).not.toMatch(aLegacyClass)
  })

  it("gives HTML lists in the toast bullets and numbers at the body's own text size", () => {
    render(
      <ToastModal>
        <div dangerouslySetInnerHTML={{ __html: '<ol><li>Utkastet är borttaget</li></ol>' }} />
      </ToastModal>
    )
    const body = screen.getByTestId('toast-body')
    expect(body).toHaveClass('[&_ul]:list-disc', '[&_ul]:ml-6', '[&_ol]:list-decimal', '[&_ol]:ml-6')
    expect(body.className).not.toMatch(/\btext-/)
  })

  it('ignores a click on the overlay before 1000 ms and closes on one after it', () => {
    const onClose = vi.fn()
    renderToast(onClose)
    advance(999)
    click(theOverlay())
    expect(onClose).not.toHaveBeenCalled()
    advance(1)
    click(theOverlay())
    expect(onClose).toHaveBeenCalledTimes(1)
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
  })

  it('closes on a click on the toast itself after 1000 ms', () => {
    const onClose = vi.fn()
    renderToast(onClose)
    advance(1000)
    click(theToast())
    expect(onClose).toHaveBeenCalledTimes(1)
  })

  it('closes itself once at 2000 ms', () => {
    const onClose = vi.fn()
    renderToast(onClose)
    advance(1999)
    expect(onClose).not.toHaveBeenCalled()
    advance(1)
    expect(onClose).toHaveBeenCalledTimes(1)
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
  })
})
