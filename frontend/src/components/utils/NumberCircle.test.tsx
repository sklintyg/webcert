import { render, screen } from '@testing-library/react'
import { NumberCircle } from './NumberCircle'

describe('NumberCircle', () => {
  it.each([
    ['secondary', 'ids-notification-badge--info', 'ids-notification-badge--secondary'],
    ['primary', 'ids-notification-badge--secondary', 'ids-notification-badge--info'],
  ] as const)('renders the %s count as the IDS notification badge %s, spaced by ids-ml-2', (type, modifier, otherModifier) => {
    render(<NumberCircle number={3} type={type} />)
    const badge = screen.getByText('3')
    expect(badge).toHaveClass('ids-notification-badge', modifier, 'ids-ml-2')
    expect(badge).not.toHaveClass(otherModifier)
  })

  it('appends className to the badge', () => {
    render(<NumberCircle number="12" type="primary" className="caller-badge" />)
    expect(screen.getByText('12')).toHaveClass('ids-notification-badge', 'caller-badge')
  })

  it('writes no class undefined without className, and no legacy class', () => {
    render(<NumberCircle number={3} type="secondary" />)
    expect(screen.getByText('3').className).not.toMatch(/\bundefined\b|\b(ic|iu)-/)
  })
})
