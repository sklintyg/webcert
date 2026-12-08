import { render, screen } from '@testing-library/react'
import { Provider } from 'react-redux'
import { configureApplicationStore } from '../../store/configureApplicationStore'
import CommonLayout from './CommonLayout'

const renderLayout = ({ noPadding, noFooter }: { noPadding?: boolean; noFooter?: boolean } = {}) => {
  render(
    <Provider store={configureApplicationStore([])}>
      <CommonLayout noPadding={noPadding} noFooter={noFooter}>
        <p>Sidans innehåll</p>
      </CommonLayout>
    </Provider>
  )
}

// eslint-disable-next-line testing-library/no-node-access -- the padded wrapper around the content has no role
const contentWrapper = () => screen.getByText('Sidans innehåll').parentElement

// The skip link's target has no role or text of its own, so it is found by its id, the link's href: a text matcher that accepts any
// element, which throws on none or several (`testing-library/no-node-access`)
const skipLinkTarget = () => screen.getByText(() => true, { selector: '#content' })

describe('CommonLayout', () => {
  it("pads the content above and below with IDS's 20 px step", () => {
    renderLayout()
    expect(contentWrapper()).toHaveClass('wc-container', 'ids-pt-5', 'ids-pb-5')
  })

  it('leaves the content unpadded with noPadding', () => {
    renderLayout({ noPadding: true })
    expect(contentWrapper()).toHaveClass('wc-container')
    expect(contentWrapper()).not.toHaveClass('ids-pt-5')
    expect(contentWrapper()).not.toHaveClass('ids-pb-5')
  })

  // Inside the skip link's target, the page's only scroller, so the footer scrolls with the page rather than taking viewport height
  it('ends the page with the footer, after the content', () => {
    renderLayout()

    const footer = screen.getByRole('contentinfo')
    expect(screen.getByText('Sidans innehåll').compareDocumentPosition(footer)).toBe(Node.DOCUMENT_POSITION_FOLLOWING)
    expect(skipLinkTarget()).toContainElement(footer)
    // The footer at the bottom of a short page is the browser's layout, which happy-dom has not: the classes that give it
    expect(skipLinkTarget()).toHaveClass('flex', 'flex-col')
    expect(contentWrapper()).toHaveClass('shrink-0', 'grow')
  })

  it('has no footer with noFooter', () => {
    renderLayout({ noFooter: true })

    expect(screen.getByText('Sidans innehåll')).toBeInTheDocument()
    expect(screen.queryByRole('contentinfo')).not.toBeInTheDocument()
    // The content stays the block it is
    expect(skipLinkTarget()).not.toHaveClass('flex')
    expect(contentWrapper()).not.toHaveClass('grow')
  })
})
