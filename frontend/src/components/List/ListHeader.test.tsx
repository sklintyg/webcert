import { render, screen, within } from '@testing-library/react'
import ListHeader from './ListHeader'

const renderComponent = () => {
  render(<ListHeader title="TITLE" description="DESCRIPTION" />)
}

// The head's containers have no role or text of their own, so they are found by a selector:
// a text matcher that accepts any element, which throws on none or several (`testing-library/no-node-access`).
const getBySelector = (selector: string) => screen.getByText(() => true, { selector })

describe('ListHeader', () => {
  it('should render title', () => {
    renderComponent()
    expect(screen.getByText('TITLE')).toBeInTheDocument()
  })

  it('should render description', () => {
    renderComponent()
    expect(screen.getByText('DESCRIPTION')).toBeInTheDocument()
  })

  it('should render the title as a level 1 heading in IDS heading M', () => {
    renderComponent()
    expect(screen.getByRole('heading', { level: 1, name: 'TITLE' })).toHaveClass('ids-heading-m')
  })

  it('should render the description as IDS body text', () => {
    renderComponent()
    expect(screen.getByText('DESCRIPTION')).toHaveClass('ids-body')
  })

  it('should render no icon', () => {
    renderComponent()
    expect(screen.queryByRole('img')).not.toBeInTheDocument()
  })

  it('should put the description directly under the heading', () => {
    renderComponent()
    expect(getBySelector('h1.ids-heading-m + p.ids-body')).toHaveTextContent('DESCRIPTION')
  })

  it('should draw the IDS divider under the head, last in the content container', () => {
    renderComponent()
    expect(getBySelector('div.wc-container > div.ids-pb-5:first-child + div.ids-divider:last-child')).toBeEmptyDOMElement()
    expect(within(getBySelector('div.wc-container > div.ids-pb-5')).getByText('DESCRIPTION')).toBeInTheDocument()
  })

  it('should pad the head 20 above only, inside an outer div with no box shadow', () => {
    renderComponent()
    const container = getBySelector('body > div > div:not([class]) > div.wc-container')
    expect(container).toHaveClass('ids-pt-5')
    expect(container).not.toHaveClass('ids-py-5')
  })
})
