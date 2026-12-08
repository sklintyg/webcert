import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { vi } from 'vitest'
import { ExpandableList } from './ExpandableList'

const items = [<p key="1">Första</p>, <p key="2">Andra</p>, <p key="3">Tredje</p>]

const aLegacyClass = /class="([^"]*\s)?(ic|iu)-/

const aChevronSpacedByIdsMl2 = /<svg[^>]*class="([^"]*\s)?ids-ml-2(\s[^"]*)?"/

describe('ExpandableList', () => {
  it('renders "Se fler" as an IDS link padded by ids-pt-2, with no legacy class', () => {
    render(<ExpandableList items={items} nbrOfVisibleItems={1} />)
    const toggle = screen.getByRole('button', { name: 'Se fler' })
    expect(toggle).toHaveClass('ids-link', 'ids-pt-2')
    expect(toggle.innerHTML).toMatch(aChevronSpacedByIdsMl2)
    expect(toggle).not.toHaveClass('ic-link')
    expect(document.body.innerHTML).not.toMatch(aLegacyClass)
  })

  it('shows every item and "Se färre" on a click on "Se fler", and tells onClick it expanded', async () => {
    const onClick = vi.fn()
    render(<ExpandableList items={items} nbrOfVisibleItems={1} onClick={onClick} />)
    expect(screen.queryByText('Tredje')).not.toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Se fler' }))
    expect(screen.getByText('Tredje')).toBeInTheDocument()
    const collapse = screen.getByRole('button', { name: 'Se färre' })
    expect(collapse).toHaveClass('ids-link')
    expect(collapse.innerHTML).toMatch(aChevronSpacedByIdsMl2)
    expect(onClick).toHaveBeenCalledWith(true)
  })
})
