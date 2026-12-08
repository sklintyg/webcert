import { render, screen } from '@testing-library/react'
import type { ComponentProps } from 'react'
import { IDSCard } from './Card'

const renderCard = (props: Omit<ComponentProps<typeof IDSCard>, 'children'> = {}) => {
  render(
    <IDSCard data-testid="card" {...props}>
      Kortets innehåll
    </IDSCard>
  )
}

const theCard = () => screen.getByTestId('card')

const modifiers = (card: Element) => [...card.classList].filter((name) => name.startsWith('ids-card--'))

const content = '<div class="ids-card__content">Kortets innehåll</div>'

const borderTopElement = '<div class="ids-card__border-top"></div>'

describe('IDSCard', () => {
  it('renders the IDS card around its content, with no modifier by default', () => {
    renderCard()
    const card = theCard()
    expect(card).toHaveClass('ids-card')
    expect(modifiers(card)).toEqual([])
    expect(card.innerHTML).toBe(content)
  })

  it('renders borderTop as the border-top modifier with its border element first', () => {
    renderCard({ borderTop: true })
    const card = theCard()
    expect(modifiers(card)).toEqual(['ids-card--border-top'])
    expect(card.innerHTML).toBe(borderTopElement + content)
  })

  it('renders neither the border-top nor the focus modifier when borderTop and focusCard are both set', () => {
    renderCard({ borderTop: true, focusCard: true })
    const card = theCard()
    expect(modifiers(card)).toEqual([])
    expect(card.innerHTML).toBe(content)
  })

  it('renders focusCard alone as the focus modifier', () => {
    renderCard({ focusCard: true })
    expect(modifiers(theCard())).toEqual(['ids-card--focus'])
  })

  it.each([
    [{ interactive: true }, ['ids-card--interactive']],
    [{ interactive: true, borderTop: true }, ['ids-card--border-top']],
    [{ interactive: true, hideOnM: true }, ['ids-card--hide-on-m']],
    [{ interactive: true, hideOnS: true }, ['ids-card--hide-on-s']],
  ])('renders interactive as the interactive modifier only without borderTop, hideOnM and hideOnS: %o', (props, expected) => {
    renderCard(props)
    const card = theCard()
    expect(modifiers(card)).toEqual(expected)
    expect(card.innerHTML).toBe(content)
  })

  it.each([
    [{ fill: true }, 'ids-card--fill'],
    [{ lean: true }, 'ids-card--lean'],
    [{ hideOnM: true }, 'ids-card--hide-on-m'],
    [{ hideOnS: true }, 'ids-card--hide-on-s'],
  ])('renders %o as its modifier', (props, modifier) => {
    renderCard(props)
    expect(modifiers(theCard())).toEqual([modifier])
  })

  it('passes className and id through to the card', () => {
    renderCard({ className: 'extra-class', id: 'card-id' })
    const card = theCard()
    expect(card).toHaveClass('ids-card', 'extra-class')
    expect(card).toHaveAttribute('id', 'card-id')
  })
})
