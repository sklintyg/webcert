import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen, within } from '@testing-library/react'
import type { ReactNode } from 'react'
import { Provider } from 'react-redux'
import { fakeCertificate } from '../../../faker'
import { updateCertificate } from '../../../store/certificate/certificateActions'
import { configureApplicationStore } from '../../../store/configureApplicationStore'
import store from '../../../store/store'
import CertificateInfo from './CertificateInfo'
import type { PersonId, Patient, CertificateMetadata } from '../../../types'

const mockData = {
  name: 'Test cert name',
  patient: {
    fullName: 'Tolvan',
    personId: { id: '123' } as PersonId,
    previousPersonId: { id: '345', type: 'TEST' },
  } as Patient,
} as CertificateMetadata

const mockDataWithoutPreviousPersonId: CertificateMetadata = {
  ...mockData,
  patient: { ...mockData.patient, previousPersonId: undefined },
}

const PROTECTED_PERSON_FLAG = 'Patienten har skyddade personuppgifter'

function renderDefaultComponent() {
  render(
    <Provider store={store}>
      <CertificateInfo certificateMetadata={mockData} buttons={undefined} />
    </Provider>
  )
}

function renderComponent({
  certificateMetadata = mockData,
  buttons,
  appStore = store,
}: {
  certificateMetadata?: CertificateMetadata
  buttons?: ReactNode
  appStore?: EnhancedStore
}) {
  return render(
    <Provider store={appStore}>
      <CertificateInfo certificateMetadata={certificateMetadata} buttons={buttons} />
    </Provider>
  )
}

function storeWithPatient(protectedPerson: boolean) {
  const appStore = configureApplicationStore([])
  appStore.dispatch(updateCertificate(fakeCertificate({ metadata: { patient: { protectedPerson } } })))
  return appStore
}

// IDS's patient header is a <section> with an empty aria-label, so it has no role to query it by.
const getHeaderSection = () => screen.getByTestId('certificate-patient-header')

// IDS's internal elements in the header have no role or text of their own, so they are found by an IDS class selector:
// a text matcher that accepts any element, which throws on none or several (`testing-library/no-node-access`).
const getByIdsClass = (selector: string) => within(getHeaderSection()).getByText(() => true, { selector })

describe('CertificateInfo', () => {
  it('displays certificate name, patients name and date', () => {
    renderDefaultComponent()
    expect(screen.getByRole('heading', { name: /Test cert name/i })).toBeInTheDocument()
    expect(screen.getByText(/Tolvan, 123/)).toBeInTheDocument()
  })

  it('displays previous patient id when set', () => {
    renderDefaultComponent()
    expect(screen.getByText(/fd\. 345/)).toBeInTheDocument()
  })

  it('renders the certificate name as the one level-1 heading', () => {
    renderDefaultComponent()
    const headings = screen.getAllByRole('heading', { level: 1 })
    expect(headings).toHaveLength(1)
    expect(headings[0]).toHaveAccessibleName('Test cert name')
  })

  it("shows the certificate name as the patient header's visible title", () => {
    renderDefaultComponent()
    expect(within(getHeaderSection()).getByText('Test cert name', { ignore: 'h1' })).toBeInTheDocument()
  })

  it('shows no previous personnummer when the patient has none', () => {
    renderComponent({ certificateMetadata: mockDataWithoutPreviousPersonId })
    expect(screen.queryByText(/fd\./)).not.toBeInTheDocument()
  })

  it('puts the buttons it is given in the patient header, and no button there without them', () => {
    const { unmount } = renderComponent({ buttons: <button>Skriv ut</button> })
    expect(getHeaderSection()).toContainElement(screen.getByRole('button', { name: 'Skriv ut' }))
    unmount()

    renderComponent({})
    expect(within(getHeaderSection()).queryByRole('button')).not.toBeInTheDocument()
  })

  it("shows the patient's flags in the patient header, and none for a patient without a flag", () => {
    const { unmount } = renderComponent({ appStore: storeWithPatient(true) })
    expect(getHeaderSection()).toContainElement(screen.getByText(PROTECTED_PERSON_FLAG))
    unmount()

    renderComponent({ appStore: storeWithPatient(false) })
    expect(screen.queryByText(PROTECTED_PERSON_FLAG)).not.toBeInTheDocument()
  })

  // The classes hold `\_\_` (Tailwind reads `__` as spaces), so the expected strings write `\\_\\_`.
  it("hides IDS's person icon and the space it takes before the certificate name", () => {
    renderDefaultComponent()
    expect(getHeaderSection()).toHaveClass('[&_.ids-header-patient\\_\\_id]:before:hidden', '[&_.ids-header-patient\\_\\_id]:pl-0')
  })

  it('carries the classes that stack the flags under the patient line, in line with the name, and set their margins', () => {
    renderDefaultComponent()
    expect(getHeaderSection()).toHaveClass(
      '[&_.ids-header-patient\\_\\_content]:flex-col',
      '[&_.ids-header-patient\\_\\_info]:ml-0',
      '[&_.ids-header-patient\\_\\_info>div:not(:empty)]:mt-2.5',
      '[&_.ids-header-patient\\_\\_info>div>*]:mb-0'
    )
  })

  it("leaves the flags row empty for a patient without a flag, and puts a flag's badge in it", () => {
    // The flags row, by the selector the gap's rule uses, whatever it holds.
    const getFlagsRow = () => getByIdsClass('.ids-header-patient__info > div')
    const { unmount } = renderComponent({ appStore: storeWithPatient(false) })
    expect(getFlagsRow()).toBeEmptyDOMElement()
    unmount()

    renderComponent({ appStore: storeWithPatient(true) })
    expect(getFlagsRow()).toContainElement(screen.getByText(PROTECTED_PERSON_FLAG))
  })

  // The header's classes target IDS's internal elements by name; an IDS upgrade that renames one leaves them dead.
  it.each(['ids-header-patient__id', 'ids-header-patient__content', 'ids-header-patient__info'])(
    'renders the IDS element %s, which the header classes target, exactly once',
    (elementClass) => {
      renderDefaultComponent()
      expect(getByIdsClass(`.${elementClass}`)).toBeInTheDocument()
    }
  )
})
