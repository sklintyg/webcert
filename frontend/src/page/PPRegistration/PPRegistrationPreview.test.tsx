import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import axios from 'axios'
import MockAdapter from 'axios-mock-adapter'
import { Provider } from 'react-redux'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { ppApi } from '../../store/pp/ppApi'
import { updateField as updateStep01Field } from '../../store/pp/ppStep01ReducerSlice'
import { updateField as updateStep02Field } from '../../store/pp/ppStep02ReducerSlice'
import store from '../../store/store'
import { PPRegistrationPreview } from './PPRegistrationPreview'

let fakeAxios: MockAdapter

const renderComponent = () =>
  render(
    <Provider store={store}>
      <MemoryRouter initialEntries={['/register/preview']}>
        <Routes>
          <Route path="/register/preview" element={<PPRegistrationPreview />} />
          <Route path="/register/done" element={<div data-testid="step-05">Step 5</div>} />
        </Routes>
      </MemoryRouter>
    </Provider>
  )

describe('PPRegistrationStep04', () => {
  beforeEach(async () => {
    fakeAxios = new MockAdapter(axios)
    fakeAxios.onGet('/api/private-practitioner/hospInformation').reply(200, {
      personalPrescriptionCode: 'HOSP-2025-789456',
      licensedHealthcareProfessions: [{ code: 'MD', description: 'Medical Doctor' }],
      specialities: [{ code: 'CAR', description: 'Cardiology' }],
    })
    await store.dispatch(ppApi.endpoints.getHOSPInformation.initiate())

    store.dispatch(updateStep01Field({ field: 'position', value: 'Specialist' }))
    store.dispatch(updateStep01Field({ field: 'careUnitName', value: 'Test Clinic' }))
    store.dispatch(updateStep01Field({ field: 'typeOfCare', value: 'Öppenvard' }))
    store.dispatch(updateStep01Field({ field: 'healthcareServiceType', value: 'Medicinsk Verksamhet' }))
    store.dispatch(updateStep01Field({ field: 'workplaceCode', value: '' }))

    store.dispatch(updateStep02Field({ field: 'phoneNumber', value: '123123' }))
    store.dispatch(updateStep02Field({ field: 'email', value: 'email@test.se' }))
    store.dispatch(updateStep02Field({ field: 'emailRepeat', value: 'email@test.se' }))
    store.dispatch(updateStep02Field({ field: 'address', value: 'Bestvägen 12' }))
    store.dispatch(updateStep02Field({ field: 'zipCode', value: '12345' }))
    store.dispatch(updateStep02Field({ field: 'city', value: 'Köping' }))
    store.dispatch(updateStep02Field({ field: 'municipality', value: 'Test123' }))
    store.dispatch(updateStep02Field({ field: 'county', value: 'Gasdfef' }))
  })

  it('Should display error when registration fails', async () => {
    fakeAxios.onPost('/api/private-practitioner').reply(400)

    const user = userEvent.setup()

    renderComponent()

    await user.click(screen.getByRole('button', { name: 'Skapa konto' }))

    await waitFor(() => {
      expect(screen.getByText(/ett tekniskt fel har uppstått/i)).toBeInTheDocument()
    })
  })

  it('Should create account when ready', async () => {
    const requestSpy = vi.fn(() => [200, {}])
    fakeAxios.onPost('/api/private-practitioner').reply(requestSpy)
    const user = userEvent.setup()

    renderComponent()

    await user.click(screen.getByRole('button', { name: 'Skapa konto' }))

    expect(requestSpy).toHaveBeenCalled()

    await waitFor(() => {
      expect(screen.getByTestId('step-05')).toBeInTheDocument()
    })
  })

  it("shows the heading in IDS's Heading M", () => {
    renderComponent()

    expect(screen.getByRole('heading', { name: 'Granska uppgifter', level: 2 })).toHaveClass('ids-heading-m')
  })

  it("shows the three section headings in IDS's Heading S", () => {
    renderComponent()

    expect(screen.getByRole('heading', { name: 'Dina och verksamhetens uppgifter', level: 3 })).toHaveClass('ids-heading-s')
    expect(screen.getByRole('heading', { name: 'Kontaktuppgifter till verksamheten', level: 3 })).toHaveClass('ids-heading-s')
    expect(screen.getByRole('heading', { name: 'Socialstyrelsens uppgifter', level: 3 })).toHaveClass('ids-heading-s')
  })

  it('shows "Ändra" as IDS links to steps 1 and 2', () => {
    renderComponent()

    const links = screen.getAllByRole('link', { name: 'Ändra' })
    expect(links).toHaveLength(2)
    const [stepOne, stepTwo] = links
    expect(stepOne).toHaveAttribute('href', '/register/step-1')
    expect(stepOne).toHaveClass('ids-link')
    expect(stepTwo).toHaveAttribute('href', '/register/step-2')
    expect(stepTwo).toHaveClass('ids-link')
  })

  it("separates the sections with IDS's divider", () => {
    renderComponent()

    const separators = screen.getAllByRole('separator')
    expect(separators).toHaveLength(2)
    const [first, second] = separators
    expect(first).toHaveClass('ids-divider')
    expect(second).toHaveClass('ids-divider')
  })

  it('shows only the missing values in italics', () => {
    renderComponent()

    for (const fallback of screen.getAllByText('Ej angivet')) {
      expect(fallback).toHaveClass('italic')
    }
    expect(screen.getByText('123123')).not.toHaveClass('italic')
    expect(screen.getByText('HOSP-2025-789456')).not.toHaveClass('italic')
  })

  it('sends one request when "Skapa konto" is clicked twice while it runs, and keeps the button enabled', async () => {
    const heldRequests: (() => void)[] = []
    fakeAxios.onPost('/api/private-practitioner').reply(
      () =>
        new Promise((resolve) => {
          heldRequests.push(() => resolve([200, {}]))
        })
    )
    const user = userEvent.setup()

    renderComponent()

    const button = screen.getByRole('button', { name: 'Skapa konto' })
    await user.click(button)
    await waitFor(() => expect(fakeAxios.history.post).toHaveLength(1))
    await user.click(button)
    expect(button).toBeEnabled()

    heldRequests.forEach((release) => release())
    expect(await screen.findByTestId('step-05')).toBeInTheDocument()
    expect(fakeAxios.history.post).toHaveLength(1)
  })
})
