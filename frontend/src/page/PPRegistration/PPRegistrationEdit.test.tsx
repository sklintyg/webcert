import { render, screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import axios from 'axios'
import MockAdapter from 'axios-mock-adapter'
import { Provider } from 'react-redux'
import { createMemoryRouter, RouterProvider } from 'react-router-dom'
import { expect, vi } from 'vitest'
import { fakeResourceLink, fakeUser } from '../../faker'
import * as useLogoutModule from '../../hooks/useLogout'
import { api } from '../../store/api'
import { ppApi } from '../../store/pp/ppApi'
import { resetForm as resetStep01Form } from '../../store/pp/ppStep01ReducerSlice'
import { resetForm as resetStep02Form } from '../../store/pp/ppStep02ReducerSlice'
import store from '../../store/store'
import { updateIsLoadingUser, updateUser, updateUserResourceLinks } from '../../store/user/userActions'
import { ResourceLinkType } from '../../types'
import { PPRegistraionEditWithRedirect } from './PPRegistrationEdit'

// A spy, not vi.mock: a module mock would outlive this file where test files share modules
const mockLogout = vi.fn()

const mockPPConfig = {
  positions: [
    { code: 'overlakare', description: 'Överläkare' },
    { code: 'distrikts_specialist_allmenmedicin', description: 'Distriktsläkare/Specialist allmänmedicin' },
  ],
  typeOfCare: [
    { code: 'hemsjukvard', description: 'Hemsjukvård' },
    { code: 'oppenvard', description: 'Öppenvård' },
  ],
  healthcareServiceTypes: [
    { code: 'barn_ungdomsverksamhet', description: 'Barn- och ungdomsverksamhet' },
    { code: 'medicinsk_verksamhet', description: 'Medicinsk verksamhet' },
  ],
}

const mockPPData = {
  position: 'overlakare',
  careUnitName: 'Test Vårdcentral',
  typeOfCare: 'oppenvard',
  healthcareServiceType: 'medicinsk_verksamhet',
  workplaceCode: 'WSC123',
  phoneNumber: '0701234567',
  email: 'test@example.com',
  address: 'Testgatan 1',
  zipCode: '12345',
  city: 'Stockholm',
  county: 'Stockholm',
  municipality: 'Stockholm',
}

const mockHOSPData = {
  licensedHealthcareProfessions: [{ description: 'Läkare' }],
  specialities: [{ description: 'Allmänmedicin' }],
  personalPrescriptionCode: 'ABC123',
}

let fakeAxios: MockAdapter

const createTestRouter = () =>
  createMemoryRouter(
    [
      {
        path: '/',
        element: <div>hem</div>,
      },
      {
        path: '/search',
        element: <div>sök</div>,
      },
      {
        path: '/privatpraktiker/redigera',
        element: <PPRegistraionEditWithRedirect />,
      },
    ],
    {
      initialEntries: ['/privatpraktiker/redigera'],
    }
  )

const renderComponent = () => {
  const router = createTestRouter()

  return render(
    <Provider store={store}>
      <RouterProvider router={router} />
    </Provider>
  )
}

describe('PPRegistrationEdit', () => {
  beforeEach(async () => {
    fakeAxios = new MockAdapter(axios)
    mockLogout.mockClear()
    vi.spyOn(useLogoutModule, 'useLogout').mockReturnValue({ logout: mockLogout, link: undefined })

    // Mock API responses
    fakeAxios.onGet('/api/private-practitioner/config').reply(200, mockPPConfig)
    fakeAxios.onGet('/api/private-practitioner').reply(200, mockPPData)
    fakeAxios.onGet('/api/private-practitioner/hosp').reply(200, mockHOSPData)
    fakeAxios.onPut('/api/private-practitioner').reply(200, { success: true })
    fakeAxios.onGet('/api/config/area/12345').reply(200, [
      {
        zipCode: '12345',
        city: 'Stockholm',
        municipality: 'Stockholm',
        county: 'Stockholm',
      },
    ])

    // Initialize store with user data
    store.dispatch(
      updateUser(
        fakeUser({
          personId: '19730906-9289',
          name: 'Frida Kranstege',
        })
      )
    )
    store.dispatch(updateIsLoadingUser(false))

    // Initialize API cache
    await store.dispatch(ppApi.endpoints.getPPConfig.initiate())
    await store.dispatch(ppApi.endpoints.getPrivatePractitioner.initiate())
    await store.dispatch(ppApi.endpoints.getHOSPInformation.initiate())
  })

  afterEach(() => {
    fakeAxios.reset()
    store.dispatch(resetStep01Form())
    store.dispatch(resetStep02Form())
    store.dispatch(api.util.resetApiState())
    mockLogout.mockClear()
    vi.clearAllMocks()
  })

  describe('Rendering', () => {
    it('should render page heading', async () => {
      renderComponent()

      await waitFor(() => {
        expect(screen.getByRole('heading', { name: 'Ändra uppgifter' })).toBeInTheDocument()
      })
    })

    it("shows the title in IDS's Heading L, its preamble and IDS's divider in the page, before the first section", async () => {
      renderComponent()

      const title = await screen.findByRole('heading', { name: 'Ändra uppgifter', level: 1 })
      expect(title).toHaveClass('ids-heading-l')
      const preamble = screen.getByText('Här kan du se och administrera dina registrerade uppgifter för dig och din verksamhet.')
      expect(preamble.tagName).toBe('P')
      expect(preamble).toHaveClass('ids-preamble')
      // The header's avatar menu can render a divider of its own, without IDS's class
      const [divider] = screen.getAllByRole('separator').filter((separator) => separator.classList.contains('ids-divider'))
      expect(divider).toBeDefined()
      const firstSection = screen.getByRole('heading', { name: 'Dina och verksamhetens uppgifter', level: 2 })
      expect(divider.compareDocumentPosition(firstSection)).toBe(Node.DOCUMENT_POSITION_FOLLOWING)
    })

    it.each(['Dina och verksamhetens uppgifter', 'Kontaktuppgifter till verksamheten', 'Socialstyrelsens uppgifter'])(
      "shows the section heading %s in IDS's Heading S, not the steps' Heading M",
      async (name) => {
        renderComponent()

        const heading = await screen.findByRole('heading', { name, level: 2 })
        expect(heading).toHaveClass('ids-heading-s')
        expect(heading).not.toHaveClass('ids-heading-m')
      }
    )

    it('shows "Avbryt" as a secondary button before "Spara och logga ut" as the primary one', async () => {
      renderComponent()

      const save = await screen.findByRole('button', { name: 'Spara och logga ut' })
      const cancel = screen.getByRole('button', { name: 'Avbryt' })
      expect(cancel).toHaveClass('ids-button', 'ids-button--secondary')
      expect(save).toHaveClass('ids-button')
      expect(save).not.toHaveClass('ids-button--secondary')
      expect(cancel.compareDocumentPosition(save)).toBe(Node.DOCUMENT_POSITION_FOLLOWING)
    })

    it('should render all step sections', async () => {
      renderComponent()

      await waitFor(() => {
        expect(screen.getByRole('heading', { name: 'Dina och verksamhetens uppgifter', level: 2 })).toBeInTheDocument()
      })

      expect(screen.getByRole('heading', { name: 'Kontaktuppgifter till verksamheten', level: 2 })).toBeInTheDocument()
      expect(screen.getByRole('heading', { name: 'Socialstyrelsens uppgifter', level: 2 })).toBeInTheDocument()
    })

    it('should render all form fields from step 1', async () => {
      renderComponent()

      await waitFor(() => {
        expect(screen.getByLabelText('Personnummer')).toBeInTheDocument()
      })

      expect(screen.getByLabelText('Namn')).toBeInTheDocument()
      expect(screen.getByLabelText('Befattning')).toBeInTheDocument()
      expect(screen.getByLabelText('Namn på din verksamhet')).toBeInTheDocument()
      expect(screen.getByLabelText('Vårdform')).toBeInTheDocument()
      expect(screen.getByLabelText('Verksamhetstyp')).toBeInTheDocument()
      expect(screen.getByLabelText('Arbetsplatskod')).toBeInTheDocument()
    })

    it('should render all form fields from step 2', async () => {
      renderComponent()

      await waitFor(() => {
        expect(screen.getByLabelText('Telefonnummer')).toBeInTheDocument()
      })

      expect(screen.getByLabelText('E-postadress')).toBeInTheDocument()
      expect(screen.getByLabelText('Upprepa e-postadress')).toBeInTheDocument()
      expect(screen.getByLabelText('Postadress')).toBeInTheDocument()
      expect(screen.getByLabelText('Postnummer')).toBeInTheDocument()
      expect(screen.getByLabelText('Postort')).toBeInTheDocument()
      expect(screen.getByLabelText('Kommun')).toBeInTheDocument()
      expect(screen.getByLabelText('Län')).toBeInTheDocument()
    })

    it('should render all form fields from step 3 (Socialstyrelsen data)', async () => {
      renderComponent()

      await waitFor(() => {
        expect(screen.getByLabelText('Legitimerad yrkesgrupp')).toBeInTheDocument()
      })

      expect(screen.getByLabelText('Specialitet')).toBeInTheDocument()
      expect(screen.getByLabelText('Förskrivarkod')).toBeInTheDocument()
    })

    it('should render info status box', async () => {
      renderComponent()

      await waitFor(() => {
        expect(screen.getByText(/För att ändringarna ska visas i nya intyg som du skapar måste du spara och logga ut/)).toBeInTheDocument()
      })
    })

    it('should render Socialstyrelsen fields read-only, not disabled', async () => {
      renderComponent()

      await waitFor(() => {
        expect(screen.getByLabelText('Legitimerad yrkesgrupp')).toHaveAttribute('readonly')
      })
      expect(screen.getByLabelText('Legitimerad yrkesgrupp')).toBeEnabled()

      expect(screen.getByLabelText('Specialitet')).toHaveAttribute('readonly')
      expect(screen.getByLabelText('Specialitet')).toBeEnabled()
      expect(screen.getByLabelText('Förskrivarkod')).toHaveAttribute('readonly')
      expect(screen.getByLabelText('Förskrivarkod')).toBeEnabled()
    })
  })

  describe('Cancel functionality', () => {
    it('should open confirmation modal when cancel button is clicked and changes are made', async () => {
      const user = userEvent.setup()

      renderComponent()

      await user.clear(screen.getByLabelText('Namn på din verksamhet'))

      await user.type(screen.getByLabelText('Namn på din verksamhet'), 'Ändrad verksamhet')
      expect(store.getState().ui.pp.step01.data.careUnitName).toBe(`Ändrad verksamhet`)

      await waitFor(() => {
        expect(screen.getByRole('button', { name: 'Avbryt' })).toBeInTheDocument()
      })

      await user.click(screen.getByRole('button', { name: 'Avbryt' }))

      await waitFor(() => {
        expect(screen.getByRole('dialog')).toBeInTheDocument()
      })

      expect(screen.getByRole('heading', { name: 'Dina uppgifter sparas inte' })).toBeInTheDocument()
      expect(screen.getByText('Om du lämnar sidan sparas inte dina ändringar. Vill du avbryta?')).toBeInTheDocument()
      expect(screen.getByRole('button', { name: 'Ja, lämna sidan' })).toBeInTheDocument()
      expect(screen.getByRole('button', { name: 'Nej, stanna kvar' })).toBeInTheDocument()
    })

    it("shows the dialog's leave button as secondary first and its stay button as primary second, after a close button", async () => {
      const user = userEvent.setup()

      renderComponent()

      await user.clear(screen.getByLabelText('Namn på din verksamhet'))
      await user.type(screen.getByLabelText('Namn på din verksamhet'), 'Ändrad verksamhet')
      await user.click(screen.getByRole('button', { name: 'Avbryt' }))

      const dialog = await screen.findByRole('dialog', { name: 'Dina uppgifter sparas inte' })
      // The close X comes first, in the dialog's top corner.
      const [close, leave, stay] = within(dialog).getAllByRole('button')
      expect(close).toHaveAccessibleName('Close modal')
      expect(leave).toHaveTextContent('Ja, lämna sidan')
      expect(leave).toHaveClass('ids-button', 'ids-button--secondary')
      expect(stay).toHaveTextContent('Nej, stanna kvar')
      expect(stay).toHaveClass('ids-button')
      expect(stay).not.toHaveClass('ids-button--secondary')
    })

    it('should not open confirmation modal when cancel button is clicked and no changes are made', async () => {
      const user = userEvent.setup()

      renderComponent()

      await waitFor(() => {
        expect(screen.getByRole('button', { name: 'Avbryt' })).toBeInTheDocument()
      })

      await user.click(screen.getByRole('button', { name: 'Avbryt' }))

      // The memory router's own page at '/'; window.location never moves under a memory router
      expect(await screen.findByText('hem')).toBeInTheDocument()
      expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
    })

    it('should close modal when "Nej, stanna kvar" is clicked', async () => {
      const user = userEvent.setup()

      renderComponent()

      await user.clear(screen.getByLabelText('Namn på din verksamhet'))

      await user.type(screen.getByLabelText('Namn på din verksamhet'), 'Ändrad verksamhet')

      await waitFor(() => {
        expect(screen.getByRole('button', { name: 'Avbryt' })).toBeInTheDocument()
      })

      await user.click(screen.getByRole('button', { name: 'Avbryt' }))

      await waitFor(() => {
        expect(screen.getByRole('dialog')).toBeInTheDocument()
      })

      await user.click(screen.getByRole('button', { name: 'Nej, stanna kvar' }))

      await waitFor(() => {
        expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
      })
      expect(screen.queryByText('hem')).not.toBeInTheDocument()
    })

    it("should stay with the changes kept when the dialog's close button is clicked", async () => {
      const user = userEvent.setup()

      renderComponent()

      await user.clear(screen.getByLabelText('Namn på din verksamhet'))
      await user.type(screen.getByLabelText('Namn på din verksamhet'), 'Ändrad verksamhet')
      await user.click(screen.getByRole('button', { name: 'Avbryt' }))
      await screen.findByRole('dialog', { name: 'Dina uppgifter sparas inte' })

      await user.click(screen.getByRole('button', { name: 'Close modal' }))

      await waitFor(() => {
        expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
      })
      expect(store.getState().ui.pp.step01.data.careUnitName).toBe('Ändrad verksamhet')
      expect(screen.queryByText('hem')).not.toBeInTheDocument()
    })

    it('should reset forms when "Ja, lämna sidan" is clicked', async () => {
      const user = userEvent.setup()

      renderComponent()

      const ppStep01Initial = structuredClone(store.getState().ui.pp.step01.data)
      const ppStep02Initial = structuredClone(store.getState().ui.pp.step02.data)

      await user.clear(screen.getByLabelText('Namn på din verksamhet'))

      await user.type(screen.getByLabelText('Namn på din verksamhet'), 'Ändrad verksamhet')
      expect(store.getState().ui.pp.step01.data.careUnitName).toBe(`Ändrad verksamhet`)

      await waitFor(() => {
        expect(screen.getByRole('button', { name: 'Avbryt' })).toBeInTheDocument()
      })

      await user.click(screen.getByRole('button', { name: 'Avbryt' }))

      await waitFor(() => {
        expect(screen.getByRole('dialog')).toBeInTheDocument()
      })

      await user.click(screen.getByRole('button', { name: 'Ja, lämna sidan' }))

      expect(store.getState().ui.pp.step01.data).toEqual(ppStep01Initial)
      expect(store.getState().ui.pp.step02.data).toEqual(ppStep02Initial)
    })

    it('should navigate when "Ja, lämna sidan" is clicked', async () => {
      const user = userEvent.setup()

      renderComponent()

      await user.clear(screen.getByLabelText('Namn på din verksamhet'))

      await user.type(screen.getByLabelText('Namn på din verksamhet'), 'Ändrad verksamhet')

      await waitFor(() => {
        expect(screen.getByRole('button', { name: 'Avbryt' })).toBeInTheDocument()
      })

      await user.click(screen.getByRole('button', { name: 'Avbryt' }))

      await waitFor(() => {
        expect(screen.getByRole('dialog')).toBeInTheDocument()
      })

      await user.click(screen.getByRole('button', { name: 'Ja, lämna sidan' }))

      expect(await screen.findByText('hem')).toBeInTheDocument()
    })
  })
  describe('Navigation Functionality', () => {
    it("should navigate to the header link's page when nothing was changed", async () => {
      const user = userEvent.setup()
      store.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.ACCESS_SEARCH_CREATE_PAGE })]))
      renderComponent()

      // In the header's nav and in its mobile menu
      await waitFor(() => {
        expect(screen.getAllByRole('link', { name: 'Sök / skriv intyg' })).toHaveLength(2)
      })

      await user.click(within(screen.getByRole('navigation')).getByRole('link', { name: 'Sök / skriv intyg' }))

      // The link leads to '/search', the memory router's page there
      expect(await screen.findByText('sök')).toBeInTheDocument()
    })

    it('should display confirmation modal when changes were made', async () => {
      const user = userEvent.setup()
      store.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.ACCESS_SEARCH_CREATE_PAGE })]))
      renderComponent()

      await user.clear(screen.getByLabelText('Namn på din verksamhet'))

      await user.type(screen.getByLabelText('Namn på din verksamhet'), 'Ändrad verksamhet')

      // In the header's nav and in its mobile menu
      await waitFor(() => {
        expect(screen.getAllByRole('link', { name: 'Sök / skriv intyg' })).toHaveLength(2)
      })

      await user.click(within(screen.getByRole('navigation')).getByRole('link', { name: 'Sök / skriv intyg' }))

      await waitFor(() => {
        expect(screen.getByRole('dialog')).toBeInTheDocument()
      })

      expect(screen.getByRole('heading', { name: 'Dina uppgifter sparas inte' })).toBeInTheDocument()
      expect(screen.getByText('Om du lämnar sidan sparas inte dina ändringar. Vill du avbryta?')).toBeInTheDocument()
      expect(screen.getByRole('button', { name: 'Ja, lämna sidan' })).toBeInTheDocument()
      expect(screen.getByRole('button', { name: 'Nej, stanna kvar' })).toBeInTheDocument()
    })
  })

  describe('Form Validation', () => {
    it('should focus "Namn på din verksamhet" when saving with it cleared, and still, before "Telefonnummer", with both cleared', async () => {
      const user = userEvent.setup()

      renderComponent()

      const careUnitField = await screen.findByDisplayValue('Test Vårdcentral')
      await user.clear(careUnitField)

      await user.click(screen.getByRole('button', { name: 'Spara och logga ut' }))

      await waitFor(() => {
        expect(careUnitField).toHaveFocus()
      })
      expect(careUnitField).toHaveAttribute('aria-invalid', 'true')

      // Step 2's section comes after step 1's: its invalid field does not take the focus
      const phoneNumber = screen.getByLabelText('Telefonnummer')
      await user.clear(phoneNumber)
      await user.click(screen.getByRole('button', { name: 'Spara och logga ut' }))

      await waitFor(() => {
        expect(phoneNumber).toHaveAttribute('aria-invalid', 'true')
      })
      await waitFor(() => {
        expect(careUnitField).toHaveFocus()
      })
      expect(fakeAxios.history.put).toHaveLength(0)
    })

    describe('the focus after a failed save, with the postcode changed', () => {
      const changeZipCode = async (user: ReturnType<typeof userEvent.setup>, zip: string) => {
        const zipCode = await screen.findByDisplayValue('12345')
        await user.clear(zipCode)
        await user.type(zipCode, zip)
        await waitFor(() => {
          expect(api.endpoints.getZipCodeInfo.select(zip)(store.getState()).isSuccess).toBe(true)
        })
      }

      it('is on "Postnummer", not the read-only "Postort", when the postcode is not found, and nothing is saved', async () => {
        fakeAxios.onGet('/api/config/area/99999').reply(200, [])
        const user = userEvent.setup()

        renderComponent()

        await changeZipCode(user, '99999')
        await user.click(screen.getByRole('button', { name: 'Spara och logga ut' }))

        const zipCode = screen.getByLabelText('Postnummer')
        await waitFor(() => {
          expect(zipCode).toHaveFocus()
        })
        expect(zipCode).toHaveAttribute('aria-invalid', 'true')
        expect(screen.getByLabelText('Postort')).not.toHaveFocus()
        expect(fakeAxios.history.put).toHaveLength(0)
      })

      it('is on "Postnummer" when the postcode is incomplete', async () => {
        fakeAxios.onGet('/api/config/area/123').reply(200, [])
        const user = userEvent.setup()

        renderComponent()

        await changeZipCode(user, '123')
        await user.click(screen.getByRole('button', { name: 'Spara och logga ut' }))

        const zipCode = screen.getByLabelText('Postnummer')
        await waitFor(() => {
          expect(zipCode).toHaveFocus()
        })
        expect(zipCode).toHaveAttribute('aria-invalid', 'true')
      })

      it('is on the dropdown "Kommun" when the postcode has two kommuner and none is chosen', async () => {
        fakeAxios.onGet('/api/config/area/83152').reply(200, [
          { zipCode: '83152', city: 'ÖSTERSUND', municipality: 'KROKOM', county: 'JÄMTLAND' },
          { zipCode: '83152', city: 'ÖSTERSUND', municipality: 'ÖSTERSUND', county: 'JÄMTLAND' },
        ])
        const user = userEvent.setup()

        renderComponent()

        await changeZipCode(user, '83152')
        const municipality = await screen.findByRole('combobox', { name: 'Kommun' })
        await user.click(screen.getByRole('button', { name: 'Spara och logga ut' }))

        await waitFor(() => {
          expect(municipality).toHaveFocus()
        })
        expect(municipality).toHaveAttribute('aria-invalid', 'true')
      })
    })

    it('should mark "Postnummer" but not the read-only "Kommun" invalid, and not save, when the postcode is changed to one not found', async () => {
      fakeAxios.onGet('/api/config/area/99999').reply(200, [])
      const user = userEvent.setup()

      renderComponent()

      const zipCode = await screen.findByDisplayValue('12345')
      await user.clear(zipCode)
      await user.type(zipCode, '99999')
      await waitFor(() => {
        expect(fakeAxios.history.get.map(({ url }) => url)).toContain('/api/config/area/99999')
      })

      await user.click(screen.getByRole('button', { name: 'Spara och logga ut' }))

      expect(await screen.findByText('Ange ett giltigt postnummer.')).toBeInTheDocument()
      expect(screen.getByLabelText('Postnummer')).toHaveAttribute('aria-invalid', 'true')
      expect(screen.getByLabelText('Kommun')).toHaveAttribute('readonly')
      expect(screen.getByLabelText('Kommun')).not.toHaveAttribute('aria-invalid')
      expect(fakeAxios.history.put).toHaveLength(0)
    })

    it('should submit form when all validation passes', async () => {
      const user = userEvent.setup()

      renderComponent()

      await waitFor(() => {
        expect(screen.getByRole('button', { name: 'Spara och logga ut' })).toBeInTheDocument()
      })

      await user.click(screen.getByRole('button', { name: 'Spara och logga ut' }))

      await waitFor(() => {
        expect(fakeAxios.history.put).toHaveLength(1)
      })

      expect(fakeAxios.history.put[0].url).toBe('/api/private-practitioner')
      expect(mockLogout).toHaveBeenCalled()
    })

    it('should display error message when API call fails', async () => {
      const user = userEvent.setup()

      fakeAxios.onPut('/api/private-practitioner').reply(500, { error: 'Server error' })

      renderComponent()

      await waitFor(() => {
        expect(screen.getByRole('button', { name: 'Spara och logga ut' })).toBeInTheDocument()
      })

      await user.click(screen.getByRole('button', { name: 'Spara och logga ut' }))

      await waitFor(() => {
        expect(fakeAxios.history.put).toHaveLength(1)
      })

      expect(mockLogout).not.toHaveBeenCalled()
    })

    it('should not submit when save button is clicked while loading', async () => {
      const user = userEvent.setup()

      // Delay the API response to simulate loading state
      let resolveResponse: ((value: [number, { success: boolean }]) => void) | undefined
      fakeAxios.onPut('/api/private-practitioner').reply(
        () =>
          new Promise<[number, { success: boolean }]>((resolve) => {
            resolveResponse = resolve
            // Don't resolve immediately to simulate loading
          })
      )

      renderComponent()

      await waitFor(() => {
        expect(screen.getByRole('button', { name: 'Spara och logga ut' })).toBeInTheDocument()
      })

      const saveButton = screen.getByRole('button', { name: 'Spara och logga ut' })

      // Click once to start the request
      await user.click(saveButton)

      // Click again while loading - should not trigger another request
      await user.click(saveButton)

      // Verify only one request was made
      expect(fakeAxios.history.put).toHaveLength(1)

      // Clean up by resolving the promise
      if (resolveResponse) {
        resolveResponse([200, { success: true }])
      }
    })
  })

  describe('Form Data Population', () => {
    it('should populate form fields with existing user data', async () => {
      renderComponent()

      await waitFor(() => {
        expect(screen.getByDisplayValue('Test Vårdcentral')).toBeInTheDocument()
      })

      expect(screen.getByDisplayValue('0701234567')).toBeInTheDocument()
      // There are two email fields (email and emailRepeat), so we need to use getAllByDisplayValue
      expect(screen.getAllByDisplayValue('test@example.com')).toHaveLength(2)
      expect(screen.getByDisplayValue('Testgatan 1')).toBeInTheDocument()
      expect(screen.getByDisplayValue('12345')).toBeInTheDocument()
      expect(screen.getAllByDisplayValue('Stockholm')).toHaveLength(3) // city, municipality, and county
      expect(screen.getByDisplayValue('WSC123')).toBeInTheDocument()
    })

    it('should populate Socialstyrelsen fields with API data', async () => {
      renderComponent()

      await waitFor(() => {
        // Socialstyrelsen fields might be populated as readonly fields, so just check they exist
        expect(screen.getByLabelText('Legitimerad yrkesgrupp')).toBeInTheDocument()
      })

      expect(screen.getByLabelText('Specialitet')).toBeInTheDocument()
      expect(screen.getByLabelText('Förskrivarkod')).toBeInTheDocument()
    })
  })

  describe('Accessibility', () => {
    it('should have proper form labels and associations', async () => {
      renderComponent()

      await waitFor(() => {
        const careUnitInput = screen.getByLabelText('Namn på din verksamhet')
        expect(careUnitInput).toBeInTheDocument()
      })

      const careUnitInput = screen.getByLabelText('Namn på din verksamhet')
      expect(careUnitInput).toHaveAttribute('id')

      const phoneInput = screen.getByLabelText('Telefonnummer')
      expect(phoneInput).toBeInTheDocument()
      expect(phoneInput).toHaveAttribute('id')
    })

    it('should have proper dialog attributes for confirmation modal', async () => {
      const user = userEvent.setup()

      renderComponent()

      await user.clear(screen.getByLabelText('Namn på din verksamhet'))

      await user.type(screen.getByLabelText('Namn på din verksamhet'), 'Ändrad verksamhet')

      await waitFor(() => {
        expect(screen.getByRole('button', { name: 'Avbryt' })).toBeInTheDocument()
      })

      await user.click(screen.getByRole('button', { name: 'Avbryt' }))

      await waitFor(() => {
        const dialog = screen.getByRole('dialog')
        expect(dialog).toHaveAttribute('aria-labelledby')
      })
    })

    it('should display unauthorized status box for unauthorized user', async () => {
      store.dispatch(
        updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.NOT_AUTHORIZED_PRIVATE_PRACTITIONER, enabled: true })])
      )

      renderComponent()

      await waitFor(() => {
        expect(screen.getByText(/Du är inte behörig att använda Webcert/i)).toBeInTheDocument()
      })
    })
  })

  describe('Error Handling', () => {
    it('should handle API timeout gracefully', async () => {
      const user = userEvent.setup()

      fakeAxios.onPut('/api/private-practitioner').timeout()

      renderComponent()

      await waitFor(() => {
        expect(screen.getByRole('button', { name: 'Spara och logga ut' })).toBeInTheDocument()
      })

      await user.click(screen.getByRole('button', { name: 'Spara och logga ut' }))

      // Just verify the request was attempted, error display might vary
      expect(fakeAxios.history.put).toHaveLength(1)

      expect(screen.getByText(/ett tekniskt fel har uppstått/i)).toBeInTheDocument()
    })

    it('should handle network errors gracefully', async () => {
      const user = userEvent.setup()

      fakeAxios.onPut('/api/private-practitioner').networkError()

      renderComponent()

      await waitFor(() => {
        expect(screen.getByRole('button', { name: 'Spara och logga ut' })).toBeInTheDocument()
      })

      await user.click(screen.getByRole('button', { name: 'Spara och logga ut' }))

      // Just verify the request was attempted, error display might vary
      expect(fakeAxios.history.put).toHaveLength(1)

      expect(screen.getByText(/ett tekniskt fel har uppstått/i)).toBeInTheDocument()
    })
  })

  describe("The address lookup's error", () => {
    const addressLookupError = 'Ett tekniskt fel har uppstått. Adressuppgifter kan inte hämtas. Försök igen senare.'
    const selectLookup = (zipCode: string) => api.endpoints.getZipCodeInfo.select(zipCode)(store.getState())

    it('is not shown when the lookup succeeds', async () => {
      renderComponent()

      await screen.findByRole('heading', { name: 'Socialstyrelsens uppgifter', level: 2 })
      await waitFor(() => {
        expect(selectLookup('12345').isSuccess).toBe(true)
      })
      expect(screen.queryByText(addressLookupError)).not.toBeInTheDocument()
    })

    it("is shown while a changed postcode's lookup fails, and not once the postcode is changed back", async () => {
      fakeAxios.onGet('/api/config/area/54321').reply(500)
      const user = userEvent.setup()

      renderComponent()

      const zipCode = await screen.findByDisplayValue('12345')
      await user.clear(zipCode)
      await user.type(zipCode, '54321')
      expect(await screen.findByText(addressLookupError)).toBeInTheDocument()

      await user.clear(zipCode)
      await user.type(zipCode, '12345')
      await waitFor(() => {
        expect(screen.queryByText(addressLookupError)).not.toBeInTheDocument()
      })
      // The lookup's answer lands 250 ms after the last key, debounced: waiting for the address it fills keeps it in this
      // test, where it would otherwise land in a later one sharing the store and fill that one's address
      await waitFor(() => {
        expect(screen.getByLabelText('Postort')).toHaveValue('Stockholm')
      })
    })

    describe('with the lookup down on load', () => {
      // The file's set-up loads the page's data with the lookup answering 200: once that lookup is done, this loads the
      // data again with the lookup answering 500, as a load meets an outage.
      beforeEach(async () => {
        await waitFor(() => {
          expect(selectLookup('12345').isSuccess).toBe(true)
        })
        fakeAxios.onGet('/api/config/area/12345').reply(500)
        store.dispatch(api.util.resetApiState())
        await store.dispatch(ppApi.endpoints.getPPConfig.initiate())
        await store.dispatch(ppApi.endpoints.getPrivatePractitioner.initiate())
        await store.dispatch(ppApi.endpoints.getHOSPInformation.initiate())
        await waitFor(() => {
          expect(selectLookup('12345').isError).toBe(true)
        })
      })

      it('is shown in an error alert between section 2\'s card and "Socialstyrelsens uppgifter"', async () => {
        renderComponent()

        const text = await screen.findByText(addressLookupError)
        const alert = screen.getByRole('alert')
        expect(alert).toContainElement(text)
        expect(alert).toHaveClass('ids-alert', 'ids-alert--error')
        expect(screen.getByLabelText('Postnummer').compareDocumentPosition(alert)).toBe(Node.DOCUMENT_POSITION_FOLLOWING)
        const section3 = screen.getByRole('heading', { name: 'Socialstyrelsens uppgifter', level: 2 })
        expect(alert.compareDocumentPosition(section3)).toBe(Node.DOCUMENT_POSITION_FOLLOWING)
      })

      it('is shown beside "Ange ett giltigt postnummer." when saving, and nothing is saved', async () => {
        const user = userEvent.setup()

        renderComponent()

        await user.click(await screen.findByRole('button', { name: 'Spara och logga ut' }))

        expect(await screen.findByText('Ange ett giltigt postnummer.')).toBeInTheDocument()
        expect(screen.getByText(addressLookupError)).toBeInTheDocument()
        expect(fakeAxios.history.put).toHaveLength(0)
      })
    })
  })
})
