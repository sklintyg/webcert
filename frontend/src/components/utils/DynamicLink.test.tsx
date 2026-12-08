import { render, screen, within } from '@testing-library/react'
import type { DynamicLinkData } from '../../types/utils'
import DynamicLink from './DynamicLink'

const link: DynamicLinkData = {
  key: 'fmb',
  url: 'https://example.org/fmb',
  text: 'Försäkringsmedicinskt beslutsstöd',
  target: '_blank',
  tooltip: 'Öppnas i ett nytt fönster',
}

const renderLink = () => {
  render(<DynamicLink link={link} />)
}

const theLink = () => screen.getByRole('link', { name: /Försäkringsmedicinskt beslutsstöd/ })

describe('DynamicLink', () => {
  it('renders the IDS link class in place of the legacy link classes', () => {
    renderLink()
    const anchor = theLink()
    expect(anchor).toHaveClass('ids-link')
    expect(anchor).not.toHaveClass('ic-link')
    expect(anchor).not.toHaveClass('ic-link-external')
    expect(anchor).not.toHaveClass('iu-color-white')
  })

  it('keeps the link href and target', () => {
    renderLink()
    const anchor = theLink()
    expect(anchor).toHaveAttribute('href', 'https://example.org/fmb')
    expect(anchor).toHaveAttribute('target', '_blank')
  })

  it("holds IDS's external-link icon inside the link, and no image", () => {
    renderLink()
    const anchor = theLink()
    expect(anchor).toContainHTML('<span class="ids-icon-external-link-small ids-icon--text-end" aria-hidden="true"></span>')
    expect(within(anchor).queryByRole('img')).not.toBeInTheDocument()
  })
})
