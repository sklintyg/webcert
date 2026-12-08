import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import ErrorCopyText from './ErrorCopyText'

const ERROR_ID = '95d3cf84-6fcd-43f0-83d0-b6c77a2dcd7a'

describe('ErrorCopyText', () => {
  it('shows "Fel-id:" and the id', () => {
    render(<ErrorCopyText errorId={ERROR_ID} />)

    expect(screen.getByText('Fel-id:')).toBeInTheDocument()
    expect(screen.getByText(ERROR_ID, { exact: false })).toBeInTheDocument()
  })

  it('copies the id with the button named "Kopiera fel-id", by click', async () => {
    const user = userEvent.setup()
    const writeText = vi.spyOn(navigator.clipboard, 'writeText')
    render(<ErrorCopyText errorId={ERROR_ID} />)

    await user.click(screen.getByRole('button', { name: 'Kopiera fel-id' }))

    expect(writeText).toHaveBeenCalledWith(ERROR_ID)
  })

  it('copies the id by keyboard: Tab to the button, Enter', async () => {
    const user = userEvent.setup()
    const writeText = vi.spyOn(navigator.clipboard, 'writeText')
    render(<ErrorCopyText errorId={ERROR_ID} />)

    await user.tab()
    await user.keyboard('{Enter}')

    expect(writeText).toHaveBeenCalledWith(ERROR_ID)
  })

  it('copies by Enter without the Enter reaching a keydown listener on window', async () => {
    const user = userEvent.setup()
    const writeText = vi.spyOn(navigator.clipboard, 'writeText')
    const keysOnWindow: string[] = []
    const onWindowKeyDown = (event: KeyboardEvent) => keysOnWindow.push(event.key)
    window.addEventListener('keydown', onWindowKeyDown)
    try {
      render(<ErrorCopyText errorId={ERROR_ID} />)

      await user.tab()
      await user.keyboard('{Enter}')

      expect(writeText).toHaveBeenCalledWith(ERROR_ID)
      expect(keysOnWindow).not.toContain('Enter')
    } finally {
      window.removeEventListener('keydown', onWindowKeyDown)
    }
  })

  it('announces "Fel-id kopierat." in a status only after the copy', async () => {
    const user = userEvent.setup()
    render(<ErrorCopyText errorId={ERROR_ID} />)
    const status = screen.getByRole('status')

    expect(status).toBeEmptyDOMElement()

    await user.click(screen.getByRole('button', { name: 'Kopiera fel-id' }))

    expect(status).toHaveTextContent('Fel-id kopierat.')
  })

  it('centres the error id by default', () => {
    render(<ErrorCopyText errorId={ERROR_ID} />)

    expect(screen.getByTestId('error-copy-text')).toHaveClass('text-center')
  })

  it('left-aligns the error id when asked', () => {
    render(<ErrorCopyText errorId={ERROR_ID} align="left" />)

    expect(screen.getByTestId('error-copy-text')).not.toHaveClass('text-center')
  })

  it('shows "Kunde inte hämta något fel-id." and no button without an id', () => {
    render(<ErrorCopyText errorId="" />)

    expect(screen.getByText('Kunde inte hämta något fel-id.')).toBeInTheDocument()
    expect(screen.queryByRole('button')).not.toBeInTheDocument()
  })
})
