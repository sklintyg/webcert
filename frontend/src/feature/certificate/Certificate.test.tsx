import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen, within } from '@testing-library/react'
import type { CSSProperties } from 'react'
import { Provider } from 'react-redux'
import { fakeCategoryElement, fakeCertificate, fakeCertificateValidationError, fakeTextFieldElement } from '../../faker'
import { showValidationErrors, updateCertificate } from '../../store/certificate/certificateActions'
import { certificateMiddleware } from '../../store/certificate/certificateMiddleware'
import { configureApplicationStore } from '../../store/configureApplicationStore'
import dispatchHelperMiddleware, { clearDispatchedActions } from '../../store/test/dispatchHelperMiddleware'
import { CertificateRelationType, CertificateStatus, ResourceLinkType } from '../../types'
import Certificate from './Certificate'

let testStore: EnhancedStore

const renderComponent = () => {
  render(
    <Provider store={testStore}>
      <Certificate />
    </Provider>
  )
}

// The IDS spacing token the question units' margin uses, as the IDS stylesheet defines it; the test loads no stylesheet.
const idsSpacing: CSSProperties & Record<'--ids-20', string> = { '--ids-20': '1.25rem' }

describe('Certificate', () => {
  beforeEach(() => {
    clearDispatchedActions()
    testStore = configureApplicationStore([dispatchHelperMiddleware, certificateMiddleware])
  })

  it('should render a category and its questions inside one card', () => {
    testStore.dispatch(
      updateCertificate(
        fakeCertificate({
          data: {
            ...fakeCategoryElement({ id: 'category', config: { text: 'Kategorins rubrik', description: '' } }),
            ...fakeTextFieldElement({ id: 'question', parent: 'category', config: { text: 'Frågans rubrik', description: '' } }),
          },
        })
      )
    )
    renderComponent()

    const [categoryCard] = screen.getAllByTestId('certificate-card')
    expect(categoryCard).toHaveClass('ids-card')
    expect(within(categoryCard).getByRole('heading', { name: 'Kategorins rubrik' })).toBeInTheDocument()
    expect(within(categoryCard).getByRole('heading', { name: 'Frågans rubrik' })).toBeInTheDocument()
  })

  it('should render the care unit inside a card', () => {
    testStore.dispatch(updateCertificate(fakeCertificate()))
    renderComponent()

    const careUnitCard = screen.getAllByTestId('certificate-card').at(-1)
    expect(careUnitCard).toHaveClass('ids-card')
    expect(careUnitCard).toContainElement(screen.getByRole('heading', { name: 'Vårdenhetens adress' }))
  })

  it('should draw the top border on the care unit card only', () => {
    testStore.dispatch(
      updateCertificate(
        fakeCertificate({
          data: {
            ...fakeCategoryElement({ id: 'category', config: { text: 'Kategorins rubrik', description: '' } }),
          },
        })
      )
    )
    renderComponent()

    const cards = screen.getAllByTestId('certificate-card')
    expect(cards.at(0)).not.toHaveClass('ids-card--border-top')
    expect(cards.at(-1)).toHaveClass('ids-card--border-top')
  })

  it('should show the validation error of a category inside its card', () => {
    testStore.dispatch(
      updateCertificate(
        fakeCertificate({
          data: {
            ...fakeCategoryElement({
              id: 'category',
              config: { text: 'Kategorins rubrik', description: '' },
              validationErrors: [fakeCertificateValidationError({ id: 'category', category: 'category', text: 'Kategorin saknar svar' })],
            }),
          },
        })
      )
    )
    testStore.dispatch(showValidationErrors())
    renderComponent()

    const [categoryCard] = screen.getAllByTestId('certificate-card')
    expect(within(categoryCard).getByText('Kategorin saknar svar')).toBeInTheDocument()
  })

  it("should keep no gap between a category's last question and the category's validation error", () => {
    testStore.dispatch(
      updateCertificate(
        fakeCertificate({
          data: {
            ...fakeCategoryElement({
              id: 'category',
              config: { text: 'Kategorins rubrik', description: '' },
              validationErrors: [
                fakeCertificateValidationError({ id: 'category', category: 'category', text: 'Besvara minst en av frågorna.' }),
              ],
            }),
            ...fakeTextFieldElement({ id: 'question', parent: 'category', config: { text: 'Frågans rubrik', description: '' } }),
          },
        })
      )
    )
    testStore.dispatch(showValidationErrors())
    render(
      <Provider store={testStore}>
        <div style={idsSpacing}>
          <Certificate />
        </div>
      </Provider>
    )

    const [categoryCard] = screen.getAllByTestId('certificate-card')
    // eslint-disable-next-line testing-library/no-node-access -- the question's unit, the block that spaces it, has no role
    const unit = within(categoryCard).getByRole('heading', { name: 'Frågans rubrik' }).closest('section')?.parentElement
    expect(unit).not.toHaveStyle({ marginBottom: '20px' })
    expect(unit).not.toHaveStyle({ marginTop: '20px' })
    // eslint-disable-next-line testing-library/no-node-access -- the validation error is the unit's next sibling, which has no role
    expect(unit?.nextElementSibling).toHaveTextContent('Besvara minst en av frågorna.')
  })

  it('should show the complement notice on a draft that complements a certificate', () => {
    testStore.dispatch(
      updateCertificate(
        fakeCertificate({
          metadata: { status: CertificateStatus.UNSIGNED, relations: { parent: { type: CertificateRelationType.COMPLEMENTED } } },
        })
      )
    )
    renderComponent()

    expect(screen.getByText('Försäkringskassan har begärt kompletteringar på intyget.')).toBeInTheDocument()
  })

  it('should show the certificate id in the footer with its label in bold', () => {
    testStore.dispatch(updateCertificate(fakeCertificate({ metadata: { id: 'intyg-123' } })))
    renderComponent()

    expect(screen.getByText('Intygs-ID:')).toHaveClass('font-bold')
    expect(screen.getByText((_, element) => element?.tagName === 'P' && element.textContent === 'Intygs-ID: intyg-123')).toBeInTheDocument()
  })

  it('should show a forwarded draft as forwarded in the footer', () => {
    testStore.dispatch(
      updateCertificate(
        fakeCertificate({
          metadata: { forwarded: true },
          links: [
            { type: ResourceLinkType.FORWARD_CERTIFICATE, name: 'Vidarebefordra', description: 'Vidarebefordra utkastet', enabled: true },
          ],
        })
      )
    )
    renderComponent()

    expect(screen.getByText('Vidarebefordrat')).toBeInTheDocument()
  })
})
