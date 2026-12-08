import { render, screen } from '@testing-library/react'
import { vi } from 'vitest'
import ArrowToggle from './ArrowToggle'

const getBySelector = (selector: string) => screen.getByText(() => true, { selector })

describe('ArrowToggle', () => {
  it('renders its label as IDS screen-reader-only text', () => {
    render(<ArrowToggle onClick={vi.fn()} isUp={false} label="Visa enheter" />)
    const label = screen.getByText('Visa enheter')
    expect(label).toHaveClass('ids-sr-only')
    expect(label).not.toHaveClass('iu-sr-only')
  })

  it("points IDS's small chevron down, in the first preset colour and hidden from screen readers, when closed", () => {
    render(<ArrowToggle onClick={vi.fn()} isUp={false} label="Visa enheter" />)
    const chevron = getBySelector('.ids-icon-chevron-down-small')
    expect(chevron).toHaveClass('ids-icon--color-preset-1')
    expect(chevron).not.toHaveClass('ids-icon--rotate-180')
    expect(chevron).toHaveAttribute('aria-hidden', 'true')
    expect(screen.getByRole('button', { name: 'Visa enheter' })).toContainElement(chevron)
  })

  it('turns the chevron up when open', () => {
    render(<ArrowToggle onClick={vi.fn()} isUp label="Visa enheter" />)
    expect(getBySelector('.ids-icon-chevron-down-small')).toHaveClass('ids-icon--rotate-180', 'ids-icon--color-preset-1')
  })
})
