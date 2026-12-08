import { render, screen } from '@testing-library/react'
import { PPFieldset } from './PPFieldset'

// IDS's card is a div, whose role is generic.
const idsCard = () => screen.getAllByRole('generic').find((element) => element.classList.contains('ids-card'))

describe('PPFieldset', () => {
  // Vitest loads no IDS CSS: this guards the class that draws the card, and that no shadow is added to it.
  it("puts its fields in IDS's card, without a shadow of its own", () => {
    render(
      <PPFieldset>
        <p>Verksamhetens namn</p>
      </PPFieldset>
    )

    const card = idsCard()
    expect(card).toContainElement(screen.getByText('Verksamhetens namn'))
    expect(card?.className).not.toMatch(/shadow/)
  })
})
