import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import type { ConfigAccordion } from '../../../types'
import QuestionAccordion from './QuestionAccordion'

const accordion: ConfigAccordion = { openText: 'Visa fritextfältet', closeText: 'Dölj fritextfältet', header: 'Beskriv funktionsnedsättningen' }

const renderComponent = (open: boolean) =>
  render(
    <QuestionAccordion accordion={accordion} open={open}>
      <p>Fritextfältet</p>
    </QuestionAccordion>
  )

describe('QuestionAccordion', () => {
  it('should be collapsed and named by the open text until it is clicked, then expanded and named by the close text', async () => {
    renderComponent(false)

    expect(screen.getByRole('button', { name: 'Visa fritextfältet' })).toHaveAttribute('aria-expanded', 'false')

    await userEvent.click(screen.getByRole('button', { name: 'Visa fritextfältet' }))

    expect(screen.getByRole('button', { name: 'Dölj fritextfältet' })).toHaveAttribute('aria-expanded', 'true')
    expect(screen.queryByRole('button', { name: 'Visa fritextfältet' })).not.toBeInTheDocument()
  })

  it('should start expanded when open, and stay expanded when open later turns false', () => {
    const { rerender } = renderComponent(true)

    expect(screen.getByRole('button', { name: 'Dölj fritextfältet' })).toHaveAttribute('aria-expanded', 'true')

    rerender(
      <QuestionAccordion accordion={accordion} open={false}>
        <p>Fritextfältet</p>
      </QuestionAccordion>
    )

    expect(screen.getByRole('button', { name: 'Dölj fritextfältet' })).toHaveAttribute('aria-expanded', 'true')
  })

  it('should show the header before the children in the content', () => {
    renderComponent(true)
    const content = screen.getByRole('region', { name: 'Dölj fritextfältet' })
    const header = within(content).getByRole('heading', { name: 'Beskriv funktionsnedsättningen' })

    expect(header.compareDocumentPosition(within(content).getByText('Fritextfältet'))).toBe(Node.DOCUMENT_POSITION_FOLLOWING)
  })

  it('should render a set icon outside the toggle', () => {
    const { container } = render(
      <QuestionAccordion accordion={accordion} icon="lightbulb_outline" open={false}>
        <p>Fritextfältet</p>
      </QuestionAccordion>
    )
    // eslint-disable-next-line testing-library/no-node-access, testing-library/no-container -- the icon has no role; its tooltip trigger makes it focusable
    const icon = container.querySelector<SVGElement>('svg[tabindex="0"]')

    expect(icon).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Visa fritextfältet' })).not.toContainElement(icon)
  })

  it("should colour the label with IDS's accordion headline colour, and its hover colour while the toggle is hovered", () => {
    renderComponent(false)
    const button = screen.getByRole('button', { name: 'Visa fritextfältet' })

    expect(button).toHaveClass('group')
    expect(within(button).getByText('Visa fritextfältet')).toHaveClass(
      String.raw`text-[color:var(--IDS-ACCORDION\_\_HEADLINE-COLOR)]`,
      String.raw`group-hover:text-[color:var(--IDS-ACCORDION\_\_HEADLINE-HOVER-COLOR)]`
    )
  })
})
