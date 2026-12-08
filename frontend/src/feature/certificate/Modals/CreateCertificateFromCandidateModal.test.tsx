import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen } from '@testing-library/react'
import { Provider } from 'react-redux'
import { configureApplicationStore } from '../../../store/configureApplicationStore'
import CreateCertificateFromCandidateModal from './CreateCertificateFromCandidateModal'
import type { ResourceLink } from '../../../types'
import { ResourceLinkType } from '../../../types'

const NAME = 'Name'
const BODY = 'Body'

const resourceLinkEnabled: ResourceLink = {
  type: ResourceLinkType.CREATE_CERTIFICATE_FROM_CANDIDATE,
  name: NAME,
  body: BODY,
  description: '',
  enabled: true,
}

const resourceLinkDisabled: ResourceLink = {
  type: ResourceLinkType.CREATE_CERTIFICATE_FROM_CANDIDATE,
  name: NAME,
  body: BODY,
  description: '',
  enabled: false,
}

let testStore: EnhancedStore

const renderComponent = (resourceLink: ResourceLink | undefined) => {
  render(
    <Provider store={testStore}>
      <CreateCertificateFromCandidateModal resourceLink={resourceLink} />
    </Provider>
  )
}

const renderDefaultComponent = () => {
  renderComponent(resourceLinkEnabled)
}

beforeEach(() => {
  testStore = configureApplicationStore([])
})

describe('Create certificate from candidate modal', () => {
  it('shall render without crashing', () => {
    expect(() => renderDefaultComponent()).not.toThrow()
  })

  it('shall show modal if enabled', () => {
    renderDefaultComponent()
    expect(screen.getByRole('dialog')).toBeInTheDocument()
  })

  it('shall not show modal if disabled', () => {
    renderComponent(resourceLinkDisabled)
    expect(screen.queryByRole('button')).not.toBeInTheDocument()
  })

  it('shall not show modal if resourcelink is undefined', () => {
    renderComponent(undefined)
    expect(screen.queryByRole('button')).not.toBeInTheDocument()
  })

  it('shall set title for modal', () => {
    renderDefaultComponent()
    expect(screen.getByText(NAME)).toBeInTheDocument()
  })

  it('shall set body for modal', () => {
    renderDefaultComponent()
    expect(screen.getByText(BODY)).toBeInTheDocument()
  })
})
