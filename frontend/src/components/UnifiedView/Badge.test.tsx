import { render, screen } from '@testing-library/react'
import { Badge } from './Badge'

describe('Badge', () => {
  it('renders its children as body text, without the box of the old badge', () => {
    render(<Badge>Patienten har ont i ryggen</Badge>)

    const answer = screen.getByText('Patienten har ont i ryggen')
    expect(answer).toHaveClass('ids-body')
    expect(answer).not.toHaveClass('ic-badge')
  })
})
