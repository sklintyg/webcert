import { render, screen } from '@testing-library/react'
import { IDSBadge } from './Badge'

const theBadge = () => screen.getByTestId('badge')

describe('IDSBadge', () => {
  it('renders its children inside the badge', () => {
    render(
      <IDSBadge type="attention" data-testid="badge">
        Patienten är avliden
      </IDSBadge>
    )

    expect(theBadge()).toHaveClass('ids-badge', 'ids-badge--attention')
    expect(theBadge().innerHTML).toBe('<div class="ids-badge__inner">Patienten är avliden</div>')
  })

  it('renders the icon hidden from screen readers before the text, and no icon element without one', () => {
    const { rerender } = render(
      <IDSBadge icon="locked" data-testid="badge">
        Skyddad
      </IDSBadge>
    )
    expect(theBadge().innerHTML).toBe(
      '<div class="ids-badge__inner"><span class="ids-badge__icon"><span class="ids-icon-locked-small" aria-hidden="true"></span></span>Skyddad</div>'
    )

    rerender(<IDSBadge data-testid="badge">Skyddad</IDSBadge>)
    expect(theBadge().innerHTML).toBe('<div class="ids-badge__inner">Skyddad</div>')
  })

  it('passes rest props and className to the outer element', () => {
    render(
      <IDSBadge aria-label="Status" data-testid="badge" className="extra-class">
        Info
      </IDSBadge>
    )

    expect(theBadge()).toHaveClass('ids-badge', 'ids-badge--primary', 'extra-class')
    expect(theBadge()).toHaveAttribute('aria-label', 'Status')
  })
})
