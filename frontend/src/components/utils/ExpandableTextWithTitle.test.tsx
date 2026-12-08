import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { ExpandableTextWithTitle } from './ExpandableTextWithTitle'

const aLegacyClass = /class="([^"]*\s)?(ic|iu)-/

const aChevronSpacedByIdsMl2 = /<svg[^>]*class="([^"]*\s)?ids-ml-2(\s[^"]*)?"/

describe('ExpandableTextWithTitle', () => {
  it('renders "Visa mer" as an IDS link, with no legacy class', () => {
    render(<ExpandableTextWithTitle title="Rekommendation" text="Hela texten" />)
    const toggle = screen.getByRole('button', { name: 'Visa mer' })
    expect(toggle).toHaveClass('ids-link')
    expect(toggle.innerHTML).toMatch(aChevronSpacedByIdsMl2)
    expect(toggle).not.toHaveClass('ic-link')
    expect(document.body.innerHTML).not.toMatch(aLegacyClass)
  })

  it('shows the text and "Visa mindre" on a click on "Visa mer"', async () => {
    render(<ExpandableTextWithTitle title="Rekommendation" text="Hela texten" />)
    expect(screen.queryByText('Hela texten')).not.toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Visa mer' }))
    expect(screen.getByText('Hela texten')).toBeInTheDocument()
    const collapse = screen.getByRole('button', { name: 'Visa mindre' })
    expect(collapse).toHaveClass('ids-link')
    expect(collapse.innerHTML).toMatch(aChevronSpacedByIdsMl2)
  })

  it('keeps "Visa mindre" and its chevron on one line', async () => {
    render(<ExpandableTextWithTitle title="Rekommendation" text="Hela texten" />)
    await userEvent.click(screen.getByRole('button', { name: 'Visa mer' }))
    expect(screen.getByRole('button', { name: 'Visa mindre' })).toHaveClass('inline-flex', 'items-center', 'whitespace-nowrap')
  })
})
