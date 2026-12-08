import { render, screen } from '@testing-library/react'
import FocusTrap from 'focus-trap-react'
import SpinnerBackdrop from './SpinnerBackdrop'

const elementWithClass = (className: string) => screen.getAllByRole('generic').find((element) => element.classList.contains(className))

describe('SpinnerBackdrop', () => {
  // The application's root, as index.html has it, for the backdrop to make inert
  let root: HTMLDivElement

  beforeEach(() => {
    root = document.createElement('div')
    root.id = 'root'
    document.body.appendChild(root)
  })

  afterEach(() => root.remove())

  it("renders the spinner and its text on Webcert's own backdrop, without inera-core-css's classes, when open", () => {
    render(<SpinnerBackdrop open spinnerText="Hämtar intyg" />, { container: root })
    const backdrop = elementWithClass('wc-backdrop')
    expect(backdrop).not.toHaveClass('ic-backdrop')
    expect(backdrop).not.toHaveClass('iu-flex-center')
    expect(backdrop).toContainElement(screen.getByTestId('spinner'))
    expect(backdrop).toContainElement(screen.getByText('Hämtar intyg'))
  })

  it('renders its children and no backdrop when closed', () => {
    render(
      <SpinnerBackdrop open={false} spinnerText="Hämtar intyg">
        <p>Innehållet</p>
      </SpinnerBackdrop>,
      { container: root }
    )
    expect(screen.getByText('Innehållet')).toBeInTheDocument()
    expect(screen.queryByTestId('spinner')).not.toBeInTheDocument()
  })

  it('makes the application root inert and renders the backdrop outside it when open', () => {
    render(<SpinnerBackdrop open spinnerText="Hämtar intyg" />, { container: root })
    expect(root).toHaveAttribute('inert')
    expect(root).not.toContainElement(screen.getByTestId('spinner'))
  })

  it('leaves the application root reachable when closed', () => {
    render(<SpinnerBackdrop open={false} />, { container: root })
    expect(root).not.toHaveAttribute('inert')
  })

  it('makes the application root reachable again when it closes', () => {
    const { rerender } = render(<SpinnerBackdrop open spinnerText="Hämtar intyg" />, { container: root })
    rerender(<SpinnerBackdrop open={false} />)
    expect(root).not.toHaveAttribute('inert')
  })

  it('makes the application root reachable again when it unmounts while open', () => {
    const { unmount } = render(<SpinnerBackdrop open spinnerText="Hämtar intyg" />, { container: root })
    unmount()
    expect(root).not.toHaveAttribute('inert')
  })

  it('lets a dialog that opens as it closes trap focus, as the error dialog does when an action fails', () => {
    const page = (loading: boolean) =>
      loading ? (
        <SpinnerBackdrop open spinnerText="Förnyar..." />
      ) : (
        <FocusTrap focusTrapOptions={{ tabbableOptions: { displayCheck: 'none' } }}>
          <div role="alertdialog" aria-label="Fel">
            <button type="button">Stäng</button>
          </div>
        </FocusTrap>
      )
    const { rerender } = render(page(true), { container: root })

    rerender(page(false))

    expect(screen.getByRole('alertdialog', { name: 'Fel' })).toContainElement(screen.getByRole('button', { name: 'Stäng' }))
  })
})
