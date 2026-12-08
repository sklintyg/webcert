import { render, screen } from '@testing-library/react'
import { ValidationError } from './ValidationError'

// IDS's error message is a div, whose role is generic.
const idsErrorMessage = () => screen.getAllByRole('generic').find((element) => element.classList.contains('ids-error-message'))

describe('ValidationError', () => {
  // Vitest loads no IDS CSS: this guards the class that shows IDS's error message, not its visibility.
  it("announces the first message in IDS's error message", () => {
    render(<ValidationError>{['Ange ett svar.', 'Ange ett annat svar.']}</ValidationError>)

    const alert = screen.getByRole('alert')
    expect(alert).toHaveTextContent('Ange ett svar.')
    expect(idsErrorMessage()).toContainElement(alert)
    expect(idsErrorMessage()).toHaveClass('ids-error-message--show')
    expect(screen.queryByText('Ange ett annat svar.')).not.toBeInTheDocument()
  })

  it('renders nothing without a message', () => {
    render(<ValidationError>{undefined}</ValidationError>)

    expect(screen.queryByRole('alert')).not.toBeInTheDocument()
  })
})
