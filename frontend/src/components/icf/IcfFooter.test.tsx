import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import IcfFooter from './IcfFooter'

const ARROW = '<span class="ids-icon-arrow-right-small ids-icon--text-start" aria-hidden="true"></span>'
const ICON = '<span class="ids-icon-external-link-small ids-icon--text-end" aria-hidden="true"></span>'

describe('IcfFooter', () => {
  it("links to Socialstyrelsen's ICF page in a new tab", () => {
    render(<IcfFooter handleToggleDropdownButtonClick={vi.fn()} />)
    const link = screen.getByRole('link', { name: 'Läs mer om ICF hos Socialstyrelsen' })
    expect(link).toHaveAttribute('href', 'https://www.socialstyrelsen.se/statistik-och-data/klassifikationer-och-koder/icf')
    expect(link).toHaveAttribute('target', '_blank')
  })

  it('starts the link with an arrow and keeps the last word and the icon together in a nowrap span', () => {
    render(<IcfFooter handleToggleDropdownButtonClick={vi.fn()} />)
    expect(screen.getByRole('link', { name: 'Läs mer om ICF hos Socialstyrelsen' })).toContainHTML(
      `${ARROW}Läs mer om ICF hos <span class="whitespace-nowrap">Socialstyrelsen${ICON}</span>`
    )
  })

  it('calls the handler when Stäng is clicked', async () => {
    const handleClick = vi.fn()
    render(<IcfFooter handleToggleDropdownButtonClick={handleClick} />)
    await userEvent.click(screen.getByRole('button', { name: 'Stäng' }))
    expect(handleClick).toHaveBeenCalledTimes(1)
  })
})
