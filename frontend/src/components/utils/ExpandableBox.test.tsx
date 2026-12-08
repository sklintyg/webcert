import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { vi } from 'vitest'
import ExpandableBox from './ExpandableBox'

describe('ExpandableBox', () => {
  it('spaces its arrow toggle by ids-ml-3', () => {
    render(<ExpandableBox linkText="Byt vårdenhet" onClickLink={vi.fn()} isExpanded={false} />)
    const toggle = screen.getByRole('button', { name: 'Fäll ut/in innehåll' })
    expect(toggle).toHaveClass('ids-ml-3')
    expect(toggle).not.toHaveClass('iu-ml-300')
  })

  it('renders the link as an IDS link that calls onClickLink once when expanded', async () => {
    const onClickLink = vi.fn()
    render(<ExpandableBox linkText="Byt vårdenhet" onClickLink={onClickLink} isExpanded />)
    const link = screen.getByRole('button', { name: 'Byt vårdenhet' })
    expect(link).toHaveClass('ids-link')
    expect(link).not.toHaveClass('ic-link')
    await userEvent.click(link)
    expect(onClickLink).toHaveBeenCalledTimes(1)
  })

  it('renders no link when not expanded', () => {
    render(<ExpandableBox linkText="Byt vårdenhet" onClickLink={vi.fn()} isExpanded={false} />)
    expect(screen.queryByRole('button', { name: 'Byt vårdenhet' })).not.toBeInTheDocument()
  })
})
