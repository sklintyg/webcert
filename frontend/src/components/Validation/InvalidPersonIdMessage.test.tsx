import { render, screen } from '@testing-library/react'
import InvalidPersonIdMessage from './InvalidPersonIdMessage'

const EXPECTED_TEXT = 'Ange ett giltigt person- eller samordningsnummer.'

const renderComponent = (display: boolean, id?: string) => {
  render(<InvalidPersonIdMessage display={display} id={id} />)
}

// IDS's error message is a div, whose role is generic.
const idsErrorMessage = () => screen.getAllByRole('generic').find((element) => element.classList.contains('ids-error-message'))

describe('InvalidPersonIdMessage', () => {
  it('should render component', () => {
    expect(() => renderComponent(false)).not.toThrow()
  })

  it('should show error message if display is true', () => {
    renderComponent(true)
    expect(screen.getByText(EXPECTED_TEXT)).toBeInTheDocument()
  })

  it('should not show error message if display is false', () => {
    renderComponent(false)
    expect(screen.queryByText(EXPECTED_TEXT)).not.toBeInTheDocument()
  })

  // Vitest loads no IDS CSS, so this guards the class that shows the message, not its visibility.
  it("shows the message in IDS's error message, shown", () => {
    renderComponent(true)
    const message = idsErrorMessage()
    expect(message).toContainElement(screen.getByText(EXPECTED_TEXT))
    expect(message).toHaveClass('ids-error-message--show')
  })

  it("puts the passed id on IDS's error message", () => {
    renderComponent(true, 'person-id-error')
    expect(idsErrorMessage()).toHaveAttribute('id', 'person-id-error')
  })
})
