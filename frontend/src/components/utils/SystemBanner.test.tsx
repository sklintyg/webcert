import { render, screen, within } from '@testing-library/react'
import SystemBanner from './SystemBanner'

const renderBanner = (priority: string, message = 'Driftstörning i Webcert.') => {
  render(<SystemBanner banner={{ priority, message }} />)
}

// The banner has no role of its own (it is no live region), so the alert is found as a generic element by its class.
const theAlert = () => screen.getAllByRole('generic').find((element) => element.classList.contains('ids-alert'))

describe('SystemBanner', () => {
  it.each([
    ['HOG', 'ids-alert--error'],
    ['MEDEL', 'ids-alert--attention'],
    ['LAG', 'ids-alert--info'],
  ])('renders a %s banner as the IDS ribbon alert %s', (priority, variant) => {
    renderBanner(priority)
    expect(theAlert()).toHaveClass('ids-alert', variant, 'ids-alert--ribbon', 'rounded-none')
  })

  it("opens a link in the message in a new tab, with IDS's external-link glyph inside it that says so", () => {
    renderBanner('MEDEL', 'Läs mer på <a href="https://www.inera.se">inera.se</a>.')
    const link = screen.getByRole('link', { name: /inera\.se/ })
    expect(link).toHaveAttribute('target', '_blank')
    const icon = within(link).getByRole('img', { name: 'Länken öppnas i ny flik' })
    expect(icon).toHaveClass('ids-icon-external-link-small', 'ids-icon--text-end')
    expect(icon).not.toHaveAttribute('src')
  })
})
