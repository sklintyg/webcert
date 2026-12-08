import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen } from '@testing-library/react'
import { Provider } from 'react-redux'
import { MemoryRouter } from 'react-router-dom'
import { fakeCertificate, fakeResourceLink, fakeUser } from '../../../faker'
import { showSpinner, updateCertificate } from '../../../store/certificate/certificateActions'
import { configureApplicationStore } from '../../../store/configureApplicationStore'
import { updateUser, updateUserResourceLinks } from '../../../store/user/userActions'
import type { ResourceLink } from '../../../types'
import { CertificateStatus, ResourceLinkType } from '../../../types'
import { CertificateHeader } from './CertificateHeader'

const CERTIFICATE_NAME = 'Läkarintyg för sjukpenning'

let testStore: EnhancedStore

const renderComponent = () =>
  render(
    <Provider store={testStore}>
      <MemoryRouter>
        <CertificateHeader />
      </MemoryRouter>
    </Provider>
  )

function loadDraft(links: Partial<ResourceLink>[] = []) {
  testStore.dispatch(updateCertificate(fakeCertificate({ metadata: { name: CERTIFICATE_NAME, status: CertificateStatus.UNSIGNED }, links })))
}

// IDS's patient header is a <section> with an empty aria-label, so it has no role to query it by.
const getHeaderSection = () => screen.getByTestId('certificate-patient-header')

describe('CertificateHeader', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([])
    testStore.dispatch(updateUser(fakeUser()))
    testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.NAVIGATE_BACK_BUTTON, name: 'Tillbaka' })]))
  })

  it('renders nothing before the certificate is loaded', () => {
    const { container } = renderComponent()
    expect(container).toBeEmptyDOMElement()
  })

  it('renders nothing while the certificate spinner shows', () => {
    loadDraft()
    testStore.dispatch(showSpinner('Laddar'))
    const { container } = renderComponent()
    expect(container).toBeEmptyDOMElement()
  })

  it('shows the certificate name as the page heading once the certificate is loaded', () => {
    loadDraft()
    renderComponent()
    expect(screen.getByRole('heading', { level: 1, name: CERTIFICATE_NAME })).toBeInTheDocument()
  })

  it('puts the back link and "Visa alla händelser" in the bar before the patient header, not inside it', () => {
    loadDraft()
    renderComponent()
    const section = getHeaderSection()
    // FOLLOWING alone: the section comes after the element and does not contain it (that would add CONTAINED_BY).
    expect(screen.getByRole('button', { name: 'Tillbaka' }).compareDocumentPosition(section)).toBe(Node.DOCUMENT_POSITION_FOLLOWING)
    expect(screen.getByRole('button', { name: 'Visa alla händelser' }).compareDocumentPosition(section)).toBe(
      Node.DOCUMENT_POSITION_FOLLOWING
    )
  })

  it("shows a draft's status in the bar and its header buttons in the patient header", async () => {
    loadDraft([{ type: ResourceLinkType.PRINT_CERTIFICATE, name: 'Skriv ut', enabled: true }])
    renderComponent()
    const section = getHeaderSection()
    expect(screen.getByText('Klart att signera').compareDocumentPosition(section)).toBe(Node.DOCUMENT_POSITION_FOLLOWING)
    expect(section).toContainElement(await screen.findByRole('button', { name: 'Skriv ut' }))
  })
})
