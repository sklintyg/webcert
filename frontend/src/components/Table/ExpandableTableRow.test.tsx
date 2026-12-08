import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import ExpandableTableRow from './ExpandableTableRow'

const renderComponent = (disabled?: boolean) => {
  const rowContent = ['Click here', '4', '6']

  const handleClick = () => null

  render(
    <ExpandableTableRow rowContent={rowContent} id="tableRowId" handleClick={handleClick} disabled={disabled}>
      <tr>
        <td>Expanded child 1</td>
        <td>10</td>
        <td>5</td>
      </tr>
    </ExpandableTableRow>
  )
}

describe('Expandable table row', () => {
  // IDS's tokens are not loaded in the unit tests; the label weight is given its IDS 9.6.1 value.
  beforeEach(() => document.documentElement.style.setProperty('--ids-font-weight-label', '600'))
  afterEach(() => document.documentElement.style.removeProperty('--ids-font-weight-label'))

  it('should show row content', () => {
    renderComponent()
    expect(screen.getByText('Click here')).toBeInTheDocument()
  })

  it('should expand rows when click on arrow', async () => {
    renderComponent()
    await userEvent.click(screen.getByTestId('arrowToggle'))
    expect(screen.getByText('Expanded child 1')).toBeInTheDocument()
  })

  it('reaches the expand button by Tab and expands on Enter', async () => {
    renderComponent()
    await userEvent.tab()
    expect(screen.getByTestId('arrowToggle')).toHaveFocus()
    await userEvent.keyboard('{Enter}')
    expect(screen.getByText('Expanded child 1')).toBeInTheDocument()
  })

  it('collapses on Space and reports aria-expanded', async () => {
    renderComponent()
    const toggle = screen.getByRole('button', { name: 'Fäll ut/in innehåll' })
    await userEvent.tab()
    expect(toggle).toHaveFocus()
    expect(toggle).toHaveAttribute('aria-expanded', 'false')
    await userEvent.keyboard('{Enter}')
    expect(toggle).toHaveAttribute('aria-expanded', 'true')
    await userEvent.keyboard(' ')
    expect(toggle).toHaveAttribute('aria-expanded', 'false')
    expect(screen.queryByText('Expanded child 1')).not.toBeInTheDocument()
  })

  it('the expand button is type=button', () => {
    renderComponent()
    expect(screen.getByTestId('arrowToggle')).toHaveAttribute('type', 'button')
  })

  it('should make first cell in table row a button link', () => {
    renderComponent()
    expect(screen.getAllByRole('button')[1]).toBeInTheDocument()
  })

  it('renders the first cell button as the IDS link, with no class named undefined', () => {
    renderComponent()
    const button = screen.getByRole('button', { name: 'Click here' })
    expect(button).toHaveClass('ids-link')
    expect(button).not.toHaveClass('ic-link')
    expect(button).not.toHaveClass('undefined')
  })

  it('renders no class named false when disabled is false', () => {
    renderComponent(false)
    expect(screen.getByRole('button', { name: 'Click here' })).not.toHaveClass('false')
  })

  it('draws a disabled row, the logged-in unit, as a bold IDS link that cannot be chosen', () => {
    renderComponent(true)
    const button = screen.getByRole('button', { name: 'Click here' })
    expect(button).toBeDisabled()
    expect(button).toHaveClass('ids-link')
    expect(button).toHaveStyle({ fontWeight: '600' })
    expect(button).not.toHaveClass('ic-button--disabled')
  })

  it('draws an enabled row without bold', () => {
    renderComponent(false)
    expect(screen.getByRole('button', { name: 'Click here' })).not.toHaveStyle({ fontWeight: '600' })
  })
})
