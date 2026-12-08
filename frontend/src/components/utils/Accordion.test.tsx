import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { useState } from 'react'
import { Accordion } from './Accordion'

const renderAccordion = (expanded: boolean, onExpandedChange = vi.fn()) =>
  render(
    <Accordion headline="Rubrik" expanded={expanded} onExpandedChange={onExpandedChange}>
      <p>Innehåll</p>
    </Accordion>
  )

// The content region stays in the DOM while closed, hidden from assistive technology, so `hidden: true` finds it;
// a hidden element has no accessible name to query by.
const region = () => screen.getByRole('region', { hidden: true })

// eslint-disable-next-line testing-library/no-node-access -- the accordion's root has no role
const root = (button: HTMLElement) => button.closest('.ids-accordion')

describe('Accordion', () => {
  it('should mark the button collapsed, hide the content and leave the root unexpanded when closed', () => {
    renderAccordion(false)
    const button = screen.getByRole('button', { name: 'Rubrik' })

    expect(button).toHaveAttribute('aria-expanded', 'false')
    expect(region()).toHaveAttribute('aria-hidden', 'true')
    expect(root(button)).not.toBeNull()
    expect(root(button)).not.toHaveClass('ids-accordion--expanded')
  })

  it('should report the opposite state on each click', async () => {
    const onExpandedChange = vi.fn()
    const Controlled = () => {
      const [expanded, setExpanded] = useState(false)
      return (
        <Accordion
          headline="Rubrik"
          expanded={expanded}
          onExpandedChange={(next) => {
            onExpandedChange(next)
            setExpanded(next)
          }}
        >
          <p>Innehåll</p>
        </Accordion>
      )
    }
    render(<Controlled />)
    const button = screen.getByRole('button', { name: 'Rubrik' })

    await userEvent.click(button)
    await userEvent.click(button)

    expect(onExpandedChange.mock.calls).toEqual([[true], [false]])
  })

  it('should mark the button expanded, show the content and give the root and the headline the expanded look when open', () => {
    renderAccordion(true)
    const button = screen.getByRole('button', { name: 'Rubrik' })

    expect(button).toHaveAttribute('aria-expanded', 'true')
    expect(screen.getByRole('region', { name: 'Rubrik' })).toHaveAttribute('aria-hidden', 'false')
    expect(screen.getByRole('region', { name: 'Rubrik' })).toHaveTextContent('Innehåll')
    expect(root(button)).toHaveClass('ids-accordion--expanded')
    // eslint-disable-next-line testing-library/no-node-access -- the headline has no role of its own
    expect(button.firstElementChild).toHaveClass('ids-accordion__headline', 'ids-accordion__headline--expanded')
  })

  it('should name the content in the button and the headline in the content', () => {
    renderAccordion(true)
    const button = screen.getByRole('button', { name: 'Rubrik' })
    const content = screen.getByRole('region', { name: 'Rubrik' })

    expect(button).toHaveAttribute('aria-controls', content.id)
    // eslint-disable-next-line testing-library/no-node-access -- the headline has no role of its own
    expect(content).toHaveAttribute('aria-labelledby', button.firstElementChild?.id)
  })

  it('should be lean inside an IDS card and not outside one', () => {
    render(
      <>
        <div className="ids-card">
          <Accordion headline="I kortet" expanded={false} onExpandedChange={vi.fn()}>
            <p>Ett</p>
          </Accordion>
        </div>
        <Accordion headline="Utanför" expanded={false} onExpandedChange={vi.fn()}>
          <p>Två</p>
        </Accordion>
      </>
    )

    expect(root(screen.getByRole('button', { name: 'I kortet' }))).toHaveClass('ids-accordion--lean')
    expect(root(screen.getByRole('button', { name: 'Utanför' }))).not.toHaveClass('ids-accordion--lean')
  })
})
