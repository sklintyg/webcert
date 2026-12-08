import { render, screen } from '@testing-library/react'
import { Provider } from 'react-redux'
import { fakeCertificate } from '../../../faker'
import { updateCertificate } from '../../../store/certificate/certificateActions'
import { configureApplicationStore } from '../../../store/configureApplicationStore'
import UvPatientAddress from './UvPatientAddress'

it('displays patient address info', (): void => {
  const testStore = configureApplicationStore([])
  testStore.dispatch(
    updateCertificate(
      fakeCertificate({
        metadata: {
          patient: {
            street: 'test street 123',
            city: 'Test city',
            zipCode: 'zipcode',
          },
        },
      })
    )
  )

  render(
    <Provider store={testStore}>
      <UvPatientAddress />
    </Provider>
  )

  expect(screen.getByText(/test street 123/i)).toBeInTheDocument()
  expect(screen.getByText(/Test city/i)).toBeInTheDocument()
  expect(screen.getByText(/zipcode/i)).toBeInTheDocument()
})
