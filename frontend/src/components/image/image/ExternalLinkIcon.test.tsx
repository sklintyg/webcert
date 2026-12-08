import { render, screen } from '@testing-library/react'
import ExternalLinkIcon from './ExternalLinkIcon'

const renderIcon = () => {
  render(
    <p data-testid="host">
      <ExternalLinkIcon />
    </p>
  )
}

describe('ExternalLinkIcon', () => {
  it("renders IDS's external-link end icon, hidden from assistive technology", () => {
    renderIcon()
    expect(screen.getByTestId('host')).toContainHTML(
      '<span class="ids-icon-external-link-small ids-icon--text-end" aria-hidden="true"></span>'
    )
  })

  it('renders no image', () => {
    renderIcon()
    expect(screen.queryByRole('img')).not.toBeInTheDocument()
  })
})
