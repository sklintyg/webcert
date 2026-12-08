import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Provider } from 'react-redux'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { fakePatient } from '../../faker'
import { setPatient } from '../../store/patient/patientActions'
import { getActivePatient } from '../../store/patient/patientSelectors'
import store from '../../store/store'
import type { Patient } from '../../types'
import PatientInfoHeader from './PatientInfoHeader'

const EXPECTED_PATIENT = fakePatient()

const renderComponent = () => {
  render(
    <Provider store={store}>
      <MemoryRouter>
        <PatientInfoHeader patient={EXPECTED_PATIENT} />
      </MemoryRouter>
    </Provider>
  )
}

const SEARCH_PAGE = 'Sökvyn'

const renderHeaderOnCreatePage = (patient: Patient) => {
  render(
    <Provider store={store}>
      <MemoryRouter initialEntries={['/create']}>
        <Routes>
          <Route
            path="/create"
            element={
              <div data-testid="create-page">
                <PatientInfoHeader patient={patient} />
              </div>
            }
          />
          <Route path="/search" element={<p>{SEARCH_PAGE}</p>} />
        </Routes>
      </MemoryRouter>
    </Provider>
  )
}

const DECEASED = 'Patienten är avliden'
const PROTECTED = 'Patienten har skyddade personuppgifter'
const TEST_PERSON = 'Patienten är en valideringsperson'

// The page's markup around the header, read from a wrapper of the test's own.
const thePage = () => screen.getByTestId('create-page')

describe('PatientInfoHeader', () => {
  it('should show patient name', () => {
    renderComponent()
    expect(screen.getByText(EXPECTED_PATIENT.fullName, { exact: false })).toBeInTheDocument()
  })

  it('should show patient id', () => {
    renderComponent()
    expect(screen.getByText(EXPECTED_PATIENT.personId.id, { exact: false })).toBeInTheDocument()
  })

  it('should show switch patient button', () => {
    renderComponent()
    expect(screen.getByText('Byt patient')).toBeInTheDocument()
  })

  it('makes the patient name the page heading and shows no "Patientuppgifter"', () => {
    renderHeaderOnCreatePage(EXPECTED_PATIENT)

    expect(screen.getByRole('heading', { level: 1, name: EXPECTED_PATIENT.fullName })).toHaveClass('ids-sr-only')
    expect(screen.queryByText('Patientuppgifter')).not.toBeInTheDocument()
  })

  it('shows "Namn okänt" when the patient has no name', () => {
    renderHeaderOnCreatePage(fakePatient({ fullName: '' }))

    expect(screen.getByRole('heading', { level: 1, name: 'Namn okänt' })).toBeInTheDocument()
    expect(within(thePage()).getAllByText('Namn okänt')).toHaveLength(1)
  })

  it('shows the name and not "Namn okänt" when the patient has one', () => {
    renderHeaderOnCreatePage(EXPECTED_PATIENT)

    expect(screen.getByRole('heading', { level: 1, name: EXPECTED_PATIENT.fullName })).toBeInTheDocument()
    expect(screen.queryByText('Namn okänt')).not.toBeInTheDocument()
  })

  it('switches patient from a small outline "Byt patient" with the IDS swap icon: clears the patient and goes to /search', async () => {
    store.dispatch(setPatient(EXPECTED_PATIENT))
    renderHeaderOnCreatePage(EXPECTED_PATIENT)

    const button = screen.getByRole('button', { name: 'Byt patient' })
    expect(button).toHaveClass('ids-button', 'ids-button--secondary', 'ids-button--s')
    expect(button.innerHTML).toMatch(/^<span class="ids-icon-swap-horizontal-small" aria-hidden="true"><\/span>/)
    expect(within(button).queryByRole('img')).not.toBeInTheDocument()

    await userEvent.click(button)

    expect(await screen.findByText(SEARCH_PAGE)).toBeInTheDocument()
    expect(getActivePatient(store.getState())).toBeUndefined()
  })

  it("shows a protected and deceased patient's flags inside the patient header", () => {
    renderHeaderOnCreatePage(fakePatient({ protectedPerson: true, deceased: true }))

    // In the IDS header's children, which it renders in __info, before its buttons.
    expect(thePage().innerHTML).toMatch(
      new RegExp(`^<section class="ids-header-patient".*class="ids-header-patient__info">.*${DECEASED}.*${PROTECTED}.*class="ids-header-patient__buttons">`)
    )
  })

  it('shows no flag for a patient without one', () => {
    renderHeaderOnCreatePage(fakePatient({ protectedPerson: false, deceased: false, testIndicated: false }))

    expect(screen.queryByText(DECEASED)).not.toBeInTheDocument()
    expect(screen.queryByText(PROTECTED)).not.toBeInTheDocument()
    expect(screen.queryByText(TEST_PERSON)).not.toBeInTheDocument()
  })
})
