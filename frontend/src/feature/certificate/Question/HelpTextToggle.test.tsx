import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { HelpTextToggle } from './HelpTextToggle'

const renderComponent = () => {
  render(<HelpTextToggle id="help-text" heading={<h4>Frågans rubrik</h4>} description="En hjälptext" />)
}

// IDS's tokens, as its theme declares them: happy-dom leaves an undeclared var() empty.
const tokens = { '--ids-20': '1.25rem', '--ids-font-line-height-heading-xs': '1.25rem', '--ids-font-line-height-heading-s': '1.5rem' }

describe('HelpTextToggle', () => {
  beforeEach(() => Object.entries(tokens).forEach(([name, value]) => document.documentElement.style.setProperty(name, value)))
  afterEach(() => Object.keys(tokens).forEach((name) => document.documentElement.style.removeProperty(name)))

  it('should hide the help text and mark the button collapsed until it is clicked', () => {
    renderComponent()

    expect(screen.getByRole('button', { name: 'Visa hjälptext' })).toHaveAttribute('aria-expanded', 'false')
    expect(screen.getByText('En hjälptext')).not.toBeVisible()
  })

  it('should show the help text on a click and hide it on a second click', async () => {
    renderComponent()
    const button = screen.getByRole('button', { name: 'Visa hjälptext' })

    await userEvent.click(button)
    expect(button).toHaveAttribute('aria-expanded', 'true')
    expect(screen.getByText('En hjälptext')).toBeVisible()

    await userEvent.click(button)
    expect(button).toHaveAttribute('aria-expanded', 'false')
    expect(screen.getByText('En hjälptext')).not.toBeVisible()
  })

  it('should name the help text region in the button aria-controls', () => {
    renderComponent()

    expect(screen.getByRole('button', { name: 'Visa hjälptext' })).toHaveAttribute('aria-controls', 'help-text')
    expect(screen.getByText('En hjälptext')).toHaveAttribute('id', 'help-text')
  })

  it('should draw a divider under the help text while it is open', async () => {
    renderComponent()
    expect(screen.queryByRole('separator')).not.toBeInTheDocument()

    await userEvent.click(screen.getByRole('button', { name: 'Visa hjälptext' }))

    expect(screen.getByRole('separator')).toHaveClass('ids-divider')
  })

  it('should leave its divider out for a caller that draws its own', async () => {
    render(<HelpTextToggle id="help-text" heading={<h4>Frågans rubrik</h4>} description="En hjälptext" divider={false} />)

    await userEvent.click(screen.getByRole('button', { name: 'Visa hjälptext' }))

    expect(screen.getByText('En hjälptext')).toBeVisible()
    expect(screen.queryByRole('separator')).not.toBeInTheDocument()
  })

  it("should centre the button on a question heading's first line, Heading XS's, not on the heading's box", () => {
    renderComponent()
    const button = screen.getByRole('button', { name: 'Visa hjälptext' })

    expect(button).toHaveStyle({
      // happy-dom resolves the tokens and leaves the sum unevaluated: (1.25rem - 1.25rem) / 2 = 0
      marginTop: 'calc((20px - 20px) / 2)',
      marginBottom: 'calc((20px - 20px) / 2)',
    })
    // centred in the row, the button would follow the heading's box, its margin and its other lines
    // eslint-disable-next-line testing-library/no-node-access -- the row that aligns the button with the heading has no role
    expect(button.parentElement).toHaveStyle({ alignItems: 'flex-start' })
  })

  it("should centre the button on a category heading's first line, Heading S's", () => {
    render(<HelpTextToggle id="help-text" heading={<h3>Kategorins rubrik</h3>} description="En hjälptext" />)

    expect(screen.getByRole('button', { name: 'Visa hjälptext' })).toHaveStyle({
      // (1.5rem - 1.25rem) / 2 = 2px
      marginTop: 'calc((24px - 20px) / 2)',
      marginBottom: 'calc((24px - 20px) / 2)',
    })
  })
})
