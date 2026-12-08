import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen } from '@testing-library/react'
import { DetachedWindowAPI } from 'happy-dom'
import { Provider } from 'react-redux'
import { fakeCertificate, fakePatient } from '../../../faker'
import { showValidationErrors, updateCertificate } from '../../../store/certificate/certificateActions'
import { certificateMiddleware } from '../../../store/certificate/certificateMiddleware'
import { configureApplicationStore } from '../../../store/configureApplicationStore'
import dispatchHelperMiddleware, { clearDispatchedActions } from '../../../store/test/dispatchHelperMiddleware'
import type { Certificate } from '../../../types'
import { ResourceLinkType } from '../../../types'
import PatientAddress from './PatientAddress'

const setViewportWidth = (width: number) => {
  if (!('happyDOM' in window) || !(window.happyDOM instanceof DetachedWindowAPI)) throw new Error('Not run in happy-dom')
  window.happyDOM.setViewport({ width })
}

describe('CertificateFooter', () => {
  let testStore: EnhancedStore
  let certificate: Certificate

  const renderComponent = () =>
    render(
      <Provider store={testStore}>
        <PatientAddress />
      </Provider>
    )

  beforeEach(() => {
    clearDispatchedActions()
    testStore = configureApplicationStore([dispatchHelperMiddleware, certificateMiddleware])
  })

  afterEach(() => {
    setViewportWidth(1024) // happy-dom's default
  })

  describe('Patient address component', () => {
    beforeEach(() => {
      certificate = fakeCertificate({
        metadata: {
          patient: fakePatient({
            personId: {
              id: '',
              type: '',
            },
            firstName: '',
            fullName: '',
            lastName: '',
            street: 'Street 1',
            zipCode: '12345',
            city: 'City',
          }),
        },
        links: [
          {
            type: ResourceLinkType.DISPLAY_PATIENT_ADDRESS_IN_CERTIFICATE,
            name: 'Patient adddress',
            description: 'RFS description',
            enabled: false,
          },
        ],
      })
      testStore.dispatch(updateCertificate(certificate))
    })

    it('should show category title', () => {
      renderComponent()
      const heading = screen.getByText('Patientens adressuppgifter')
      expect(heading).toBeInTheDocument()
    })

    it('should show read-only textboxes, not disabled ones, so the address keeps its contrast', () => {
      renderComponent()
      const textboxes = screen.getAllByRole('textbox')
      textboxes.forEach((textbox) => {
        expect(textbox).toHaveAttribute('readonly')
        expect(textbox).toBeEnabled()
      })
    })

    it('should show patients address in the textboxes', async () => {
      renderComponent()
      const textboxes = screen.getAllByRole('textbox')
      await expect(textboxes[0]).toHaveValue('Street 1')
      await expect(textboxes[1]).toHaveValue('12345')
      await expect(textboxes[2]).toHaveValue('City')
    })
  })

  describe('Patient address editable', () => {
    beforeEach(() => {
      certificate = fakeCertificate({
        links: [
          {
            type: ResourceLinkType.DISPLAY_PATIENT_ADDRESS_IN_CERTIFICATE,
            name: 'Patient adddress',
            description: 'RFS description',
            enabled: true,
          },
          { type: ResourceLinkType.EDIT_CERTIFICATE, name: 'Certificate editable', description: 'RFS description', enabled: true },
        ],
      })
      testStore.dispatch(updateCertificate(certificate))
    })

    it('should keep each starred label on one row with its star, so the label never drops under it', () => {
      testStore.dispatch(
        updateCertificate({
          ...certificate,
          metadata: { ...certificate.metadata, patient: fakePatient({ street: '', zipCode: '', city: '' }) },
        })
      )
      renderComponent()

      expect(screen.getAllByTestId('mandatory-icon')).toHaveLength(3)
      for (const label of ['Postadress', 'Postnummer', 'Postort']) {
        // eslint-disable-next-line testing-library/no-node-access -- the grid cell that holds the star and the label has no role
        expect(screen.getByText(label).parentElement).toHaveClass('flex', 'whitespace-nowrap')
      }
    })

    it('should size the label column to its widest label from 940 px and put each label above its input below it', () => {
      // happy-dom computes an element's style once, so each width gets its own render
      setViewportWidth(939)
      const { unmount } = renderComponent()
      // eslint-disable-next-line testing-library/no-node-access -- the grid that places the labels and the inputs has no role
      expect(screen.getByText('Postnummer').parentElement?.parentElement).toHaveStyle({ gridTemplateColumns: 'minmax(0,1fr)' })
      unmount()

      setViewportWidth(940)
      renderComponent()
      // eslint-disable-next-line testing-library/no-node-access -- the grid that places the labels and the inputs has no role
      expect(screen.getByText('Postnummer').parentElement?.parentElement).toHaveStyle({
        gridTemplateColumns: 'max-content minmax(0,1fr)', // styled-components writes minmax without the space
        gap: '0.9375rem', // the app's 15 px grid gap, as index.css gives the legacy grids; happy-dom keeps the shorthand unexpanded
      })
    })

    it('should mark an empty zip code and city invalid once validation errors are shown, and not before', () => {
      testStore.dispatch(
        updateCertificate({
          ...certificate,
          metadata: { ...certificate.metadata, patient: fakePatient({ street: 'Street 1', zipCode: '', city: '' }) },
        })
      )
      const { unmount } = renderComponent()
      for (const textbox of screen.getAllByRole('textbox').slice(1)) {
        expect(textbox).not.toHaveAttribute('aria-invalid')
      }
      unmount()

      testStore.dispatch(showValidationErrors())
      renderComponent()
      const [street, zipCode, city] = screen.getAllByRole('textbox')
      expect(street).not.toHaveAttribute('aria-invalid')
      expect(zipCode).toHaveClass('ids-input__input')
      expect(zipCode).toHaveAttribute('aria-invalid', 'true')
      expect(city).toHaveClass('ids-input__input')
      expect(city).toHaveAttribute('aria-invalid', 'true')
    })

    it('should show enabled textboxes', () => {
      renderComponent()
      const textboxes = screen.getAllByRole('textbox')
      textboxes.forEach((textbox) => {
        expect(textbox).toBeEnabled()
        expect(textbox).not.toHaveAttribute('readonly')
      })
    })
  })
})
