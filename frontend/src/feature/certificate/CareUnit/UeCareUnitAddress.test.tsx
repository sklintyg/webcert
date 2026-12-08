import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { DetachedWindowAPI } from 'happy-dom'
import { Provider } from 'react-redux'
import { fakeCertificate, fakeCertificateMetaData, fakeResourceLink, fakeUnit } from '../../../faker'
import { resetCertificateState, showValidationErrors, updateCertificate } from '../../../store/certificate/certificateActions'
import store from '../../../store/store'
import { ResourceLinkType, type ValidationError } from '../../../types'
import UeCareUnitAddress, {
  CARE_UNIT_ADDRESS_FIELD,
  CARE_UNIT_CITY_FIELD,
  CARE_UNIT_PHONE_NUMBER_FIELD,
  CARE_UNIT_ZIP_CODE_FIELD,
} from './UeCareUnitAddress'

const getValidationErrors = (): ValidationError[] => {
  const address: ValidationError = { id: '', category: '', field: CARE_UNIT_ADDRESS_FIELD, type: '', text: 'Valideringstext' }
  const zipCode: ValidationError = { id: '', category: '', field: CARE_UNIT_ZIP_CODE_FIELD, type: '', text: 'Valideringstext' }
  const city: ValidationError = { id: '', category: '', field: CARE_UNIT_CITY_FIELD, type: '', text: 'Valideringstext' }
  const phoneNumber: ValidationError = { id: '', category: '', field: CARE_UNIT_PHONE_NUMBER_FIELD, type: '', text: 'Valideringstext' }
  return [address, zipCode, city, phoneNumber]
}

const setViewportWidth = (width: number) => {
  if (!('happyDOM' in window) || !(window.happyDOM instanceof DetachedWindowAPI)) throw new Error('Not run in happy-dom')
  window.happyDOM.setViewport({ width })
}

function renderComponent() {
  return render(
    <Provider store={store}>
      <UeCareUnitAddress />
    </Provider>
  )
}

describe('CareUnitAddress component', () => {
  let modalRoot: HTMLDivElement

  beforeEach(() => {
    store.dispatch(resetCertificateState())
    modalRoot = document.createElement('div')
    modalRoot.setAttribute('id', 'modalRoot')
    document.body.appendChild(modalRoot)
  })

  afterEach(() => {
    document.body.removeChild(modalRoot)
    setViewportWidth(1024) // happy-dom's default
  })

  it('display all input fields with labels, mandatory and no validation errors', (): void => {
    renderComponent()

    expect(screen.getByRole('heading', { name: /vårdenhetens adress/i })).toBeInTheDocument()
    expect(screen.getByText(/postadress/i)).toBeInTheDocument()
    expect(screen.getByRole('textbox', { name: /postadress/i })).toBeInTheDocument()
    expect(screen.getByText(/postnummer/i)).toBeInTheDocument()
    expect(screen.getByRole('textbox', { name: /postnummer/i })).toBeInTheDocument()
    expect(screen.getByText(/postort/i)).toBeInTheDocument()
    expect(screen.getByRole('textbox', { name: /postort/i })).toBeInTheDocument()
    expect(screen.getByText(/telefonnummer/i)).toBeInTheDocument()
    expect(screen.getByRole('textbox', { name: /telefonnummer/i })).toBeInTheDocument()
    expect(screen.queryAllByText('Valideringstext')).toHaveLength(0)
    expect(screen.queryAllByText(/\*/i)).toHaveLength(4)
  })

  it('keeps each starred label on one row with its star, so the label never drops under it', () => {
    renderComponent()

    expect(screen.getAllByTestId('mandatory-icon')).toHaveLength(4)
    for (const label of ['Postadress', 'Postnummer', 'Postort', 'Telefonnummer']) {
      // eslint-disable-next-line testing-library/no-node-access -- the grid cell that holds the star and the label has no role
      expect(screen.getByText(label).parentElement).toHaveClass('flex', 'whitespace-nowrap')
    }
  })

  it('sizes the label column to its widest label from 940 px and puts each label above its input below it', () => {
    // happy-dom computes an element's style once, so each width gets its own render
    setViewportWidth(939)
    const { unmount } = renderComponent()
    // eslint-disable-next-line testing-library/no-node-access -- the grid that places the labels and the inputs has no role
    expect(screen.getByText('Telefonnummer').parentElement?.parentElement).toHaveStyle({ gridTemplateColumns: 'minmax(0,1fr)' })
    unmount()

    setViewportWidth(940)
    renderComponent()
    // eslint-disable-next-line testing-library/no-node-access -- the grid that places the labels and the inputs has no role
    expect(screen.getByText('Telefonnummer').parentElement?.parentElement).toHaveStyle({
      gridTemplateColumns: 'max-content minmax(0,1fr)', // styled-components writes minmax without the space
      gap: '0.9375rem', // the app's 15 px grid gap, as index.css gives the legacy grids; happy-dom keeps the shorthand unexpanded
    })
  })

  it('display all validation errors', async () => {
    store.dispatch(showValidationErrors())
    store.dispatch(
      updateCertificate(
        fakeCertificate({
          metadata: fakeCertificateMetaData({
            careUnitValidationErrors: getValidationErrors(),
          }),
        })
      )
    )

    renderComponent()

    expect(screen.queryAllByText('Valideringstext')).toHaveLength(4)
    await expect(screen.getByRole('textbox', { name: /postadress/i })).toHaveAttribute('aria-invalid', 'true')
    for (const name of [/postnummer/i, /postort/i, /telefonnummer/i]) {
      const textbox = screen.getByRole('textbox', { name })
      expect(textbox).toHaveClass('ids-input__input')
      expect(textbox).toHaveAttribute('aria-invalid', 'true')
    }
  })

  it('display no validation errors', (): void => {
    renderComponent()

    expect(screen.queryAllByText('Valideringstext')).toHaveLength(0)
    for (const name of [/postnummer/i, /postort/i, /telefonnummer/i]) {
      expect(screen.getByRole('textbox', { name })).not.toHaveAttribute('aria-invalid')
    }
  })

  it('do not display mandatory', (): void => {
    store.dispatch(
      updateCertificate(
        fakeCertificate({
          metadata: fakeCertificateMetaData({
            unit: fakeUnit({
              unitId: 'unitId',
              unitName: 'unitName',
              address: 'address',
              zipCode: '12345',
              city: 'city',
              phoneNumber: '123456789',
              email: 'email',
            }),
          }),
        })
      )
    )

    renderComponent()

    expect(screen.queryAllByText(/\*/i)).toHaveLength(0)
  })

  it('numeric inputs should only allow numbers', async () => {
    store.dispatch(
      updateCertificate(
        fakeCertificate({
          metadata: fakeCertificateMetaData({
            unit: fakeUnit({
              phoneNumber: '',
              zipCode: '',
            }),
          }),
          links: [fakeResourceLink({ type: ResourceLinkType.EDIT_CERTIFICATE })],
        })
      )
    )

    renderComponent()

    const zipcodeInput = screen.getByRole('textbox', { name: /postnummer/i })
    const phoneNumberInput = screen.getByRole('textbox', { name: /telefonnummer/i })

    await userEvent.type(zipcodeInput, '1a2b3c4d5e6f')
    await expect(zipcodeInput).toHaveValue('123 45')

    await userEvent.type(phoneNumberInput, 'dfr2 gz6ij 2yw662 28jx6')
    await expect(phoneNumberInput).toHaveValue('262662286')
  })

  it('should remove unsupported characters and show the warning InfoBox for the address field', async () => {
    store.dispatch(
      updateCertificate(
        fakeCertificate({
          metadata: fakeCertificateMetaData({
            unit: fakeUnit({ address: '' }),
          }),
          links: [fakeResourceLink({ type: ResourceLinkType.EDIT_CERTIFICATE })],
        })
      )
    )
    renderComponent()

    const addressInput = screen.getByRole('textbox', { name: /postadress/i })
    await userEvent.type(addressInput, 'Gatan 1 😀')
    expect(screen.getByText(/Tecken som inte stöds/, { exact: false })).toBeInTheDocument()
  })

  it('should hide the warning InfoBox when the address field is cleared', async () => {
    store.dispatch(
      updateCertificate(
        fakeCertificate({
          metadata: fakeCertificateMetaData({
            unit: fakeUnit({ address: '' }),
          }),
          links: [fakeResourceLink({ type: ResourceLinkType.EDIT_CERTIFICATE })],
        })
      )
    )
    renderComponent()

    const addressInput = screen.getByRole('textbox', { name: /postadress/i })
    await userEvent.type(addressInput, 'Gatan 1 😀')
    expect(screen.getByText(/Tecken som inte stöds/, { exact: false })).toBeInTheDocument()

    await userEvent.clear(addressInput)
    expect(screen.queryByText(/Tecken som inte stöds/, { exact: false })).not.toBeInTheDocument()
  })

  it('should show warning and display sanitized address when prefilled with unsupported characters', () => {
    store.dispatch(
      updateCertificate(
        fakeCertificate({
          metadata: fakeCertificateMetaData({
            unit: fakeUnit({ address: 'Gatan 😀 1' }),
          }),
          links: [fakeResourceLink({ type: ResourceLinkType.EDIT_CERTIFICATE })],
        })
      )
    )
    renderComponent()

    expect(screen.getByRole('textbox', { name: /postadress/i })).toHaveValue('Gatan  1')
    expect(screen.getByText(/Tecken som inte stöds/, { exact: false })).toBeInTheDocument()
  })

  it('should show warning and display sanitized city when prefilled with unsupported characters', () => {
    store.dispatch(
      updateCertificate(
        fakeCertificate({
          metadata: fakeCertificateMetaData({
            unit: fakeUnit({ city: 'Stad 😀' }),
          }),
          links: [fakeResourceLink({ type: ResourceLinkType.EDIT_CERTIFICATE })],
        })
      )
    )
    renderComponent()

    expect(screen.getByRole('textbox', { name: /postort/i })).toHaveValue('Stad ')
    expect(screen.getByText(/Tecken som inte stöds/, { exact: false })).toBeInTheDocument()
  })

  it('should not show warning when address and city are prefilled with clean text', () => {
    store.dispatch(
      updateCertificate(
        fakeCertificate({
          metadata: fakeCertificateMetaData({
            unit: fakeUnit({ address: 'Storgatan 1', city: 'Stockholm' }),
          }),
          links: [fakeResourceLink({ type: ResourceLinkType.EDIT_CERTIFICATE })],
        })
      )
    )
    renderComponent()

    expect(screen.queryByText(/Tecken som inte stöds/, { exact: false })).not.toBeInTheDocument()
  })
})
