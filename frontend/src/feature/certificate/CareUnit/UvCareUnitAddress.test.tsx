import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen } from '@testing-library/react'
import { Provider } from 'react-redux'
import { fakeCertificate, fakeCertificateEvent } from '../../../faker'
import { updateCertificate, updateCertificateEvents } from '../../../store/certificate/certificateActions'
import { configureApplicationStore } from '../../../store/configureApplicationStore'
import type { CertificateMetadata } from '../../../types'
import { CertificateEventType } from '../../../types'
import UvCareUnitAddress from './UvCareUnitAddress'

let testStore: EnhancedStore

const mockEventData = [
  fakeCertificateEvent({ timestamp: '2023-02-20', type: CertificateEventType.CREATED }),
  fakeCertificateEvent({ timestamp: '2023-02-21', type: CertificateEventType.SIGNED }),
  fakeCertificateEvent({ timestamp: '2023-02-22', type: CertificateEventType.REVOKED }),
]

const renderComponent = (metadata: Partial<CertificateMetadata>) => {
  testStore.dispatch(updateCertificate(fakeCertificate({ metadata })))
  testStore.dispatch(updateCertificateEvents(mockEventData))

  render(
    <Provider store={testStore}>
      <UvCareUnitAddress />
    </Provider>
  )
}

beforeEach(() => {
  testStore = configureApplicationStore([])
})

it('displays all care unit info', (): void => {
  renderComponent({
    issuedBy: {
      fullName: 'Test Testsson',
    },
    unit: {
      address: 'test street 123',
      city: 'Test city',
      phoneNumber: 'phone',
      zipCode: 'zipcode',
    },
  } as CertificateMetadata)

  expect(screen.getByRole('heading', { name: /ovanstående uppgifter och bedömningar bekräftas/i })).toBeInTheDocument()
  expect(screen.getByRole('heading', { name: /namn och kontaktuppgifter till vårdenheten/i })).toBeInTheDocument()
  expect(screen.getByText(/Test Testsson/i)).toBeInTheDocument()
  expect(screen.getByText(/test street 123/i)).toBeInTheDocument()
  expect(screen.getByText(/Test city/i)).toBeInTheDocument()
  expect(screen.getByText(/phone/i)).toBeInTheDocument()
  expect(screen.getByText(/zipcode/i)).toBeInTheDocument()
  expect(screen.getByText(/2023-02-21/)).toBeInTheDocument()
})

it('displays signed date from metadata if present', (): void => {
  renderComponent({
    issuedBy: {
      fullName: 'Test Testsson',
    },
    unit: {
      address: 'test street 123',
      city: 'Test city',
      phoneNumber: 'phone',
      zipCode: 'zipcode',
    },
    signed: '2023-02-20',
  } as CertificateMetadata)

  expect(screen.getByText(/2023-02-20/)).toBeInTheDocument()
})

const careUnitMetadata = {
  issuedBy: {
    fullName: 'Test Testsson',
  },
  unit: {
    address: 'test street 123',
    city: 'Test city',
    phoneNumber: 'phone',
    zipCode: 'zipcode',
  },
  signed: '2023-02-20',
} as CertificateMetadata

it('renders the element that draws the card top border', (): void => {
  renderComponent(careUnitMetadata)

  // eslint-disable-next-line testing-library/no-node-access -- IDS's border-top element is decorative and has no role
  expect(document.querySelector('.ids-card__border-top')).toBeInTheDocument()
})

it('renders the heading in Heading S and the sub-heading in Heading XS', (): void => {
  renderComponent(careUnitMetadata)

  const heading = screen.getByRole('heading', { level: 2, name: 'Ovanstående uppgifter och bedömningar bekräftas' })
  expect(heading).toHaveClass('ids-heading-s')
  expect(heading).not.toHaveClass('iu-color-white')
  expect(screen.getByRole('heading', { level: 3, name: 'Namn och kontaktuppgifter till vårdenheten' })).toHaveClass('ids-heading-xs')
})

it('shows the signing date beside a calendar glyph hidden from assistive technology', (): void => {
  renderComponent(careUnitMetadata)

  expect(screen.queryByRole('img')).not.toBeInTheDocument()
  expect(screen.getByText('2023-02-20')).toBeInTheDocument()
})
