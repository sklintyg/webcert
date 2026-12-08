import { render, screen } from '@testing-library/react'
import ValidationText from './ValidationText'

describe('ValidationText', () => {
  it("shows the message as IDS's error message, under the validation error's id, in a live region", () => {
    render(<ValidationText id="1.1" message="Ange ett svar." />)

    // eslint-disable-next-line testing-library/no-node-access -- the message's box has no role; the text is in its child
    const message = screen.getByText('Ange ett svar.').parentElement
    expect(message).toHaveClass('ids-error-message', 'ids-error-message--show', 'w-full')
    expect(message).toHaveAttribute('id', '1.1')
    expect(message).toHaveAttribute('aria-live', 'polite')
  })
})
