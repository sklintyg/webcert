import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen } from '@testing-library/react'
import faker from 'faker/locale/en'
import { Provider } from 'react-redux'
import { MemoryRouter } from 'react-router-dom'

import { fakeCertificate } from '../../../faker'
import { updateCertificate } from '../../../store/certificate/certificateActions'
import { configureApplicationStore } from '../../../store/configureApplicationStore'
import AboutCertificatePanel from './AboutCertificatePanel'

const text1 = faker.lorem.sentence(10)
const text2 = faker.lorem.sentence(10)
const text3 = faker.lorem.sentence(10)
const link1 = faker.lorem.word()
const link2 = faker.lorem.word()

const descriptionWithLinks = `${text1} <LINK:${link1}> ${text2} <LINK:${link2}> ${text3}`

let testStore: EnhancedStore

const renderComponent = () => {
  render(
    <Provider store={testStore}>
      <MemoryRouter>
        <AboutCertificatePanel />
      </MemoryRouter>
    </Provider>
  )
}

describe('CertificateSidePanel', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([])
    testStore.dispatch(updateCertificate(fakeCertificate({ metadata: { description: descriptionWithLinks } })))
  })

  it('renders without crashing', () => {
    expect(() => renderComponent()).not.toThrow()
  })

  it('renders with description', () => {
    renderComponent()
    expect(screen.getByText(text1)).toBeInTheDocument()
    expect(screen.getByText(text2)).toBeInTheDocument()
    expect(screen.getByText(text3)).toBeInTheDocument()
  })

  it('renders the name with the type and its version', () => {
    testStore.dispatch(
      updateCertificate(
        fakeCertificate({
          metadata: { name: 'Läkarintyg för sjukpenning', typeName: 'FK7804', typeVersion: '2.0', description: descriptionWithLinks },
        })
      )
    )
    renderComponent()
    expect(screen.getByText('Läkarintyg för sjukpenning')).toBeInTheDocument()
    expect(screen.getByText('FK7804 2.0')).toBeInTheDocument()
  })

  it('renders the tab heading as a level 2 heading and the name as a level 3 heading', () => {
    testStore.dispatch(updateCertificate(fakeCertificate({ metadata: { name: 'Läkarintyg för sjukpenning', typeName: 'FK7804' } })))
    renderComponent()
    expect(screen.getByRole('heading', { level: 2, name: 'Om intyget' })).toHaveClass('ids-heading-s')
    expect(screen.getByRole('heading', { level: 3, name: /^Läkarintyg för sjukpenning/ })).toHaveClass('ids-heading-xs')
  })
})
