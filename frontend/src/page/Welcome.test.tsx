import type { EnhancedStore } from '@reduxjs/toolkit'
import { act, fireEvent, render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Provider } from 'react-redux'
import { MemoryRouter, Route, Routes, useParams } from 'react-router-dom'
import { fakePatient } from '../faker'
import { configureApplicationStore } from '../store/configureApplicationStore'
import dispatchHelperMiddleware, { clearDispatchedActions, dispatchedActions } from '../store/test/dispatchHelperMiddleware'
import { updateConfig } from '../store/utils/utilsActions'
import { utilsMiddleware } from '../store/utils/utilsMiddleware'
import {
  createNewCertificate,
  loginUser,
  updateCertificateId,
  updateCertificateTypes,
  updateNavigateToCertificate,
  updatePatients,
} from '../store/welcome/welcomeActions'
import Welcome from './Welcome'

let testStore: EnhancedStore

const CertificatePage = () => {
  const { certificateId } = useParams()
  return <>{`you are on certificate ${certificateId}`}</>
}

const renderComponent = () => {
  render(
    <Provider store={testStore}>
      <MemoryRouter initialEntries={['/welcome']}>
        <Routes>
          <Route path="/" element="you are on the start page" />
          <Route path="/welcome" element={<Welcome />} />
          <Route path="/certificate/:certificateId" element={<CertificatePage />} />
        </Routes>
      </MemoryRouter>
    </Provider>
  )
}

const profile = () => JSON.parse(screen.getByRole<HTMLTextAreaElement>('textbox', { name: 'Inloggningsprofil' }).value)

const userList = () => screen.getByRole('group', { name: 'Välj användare' })

const searchField = () => screen.getByRole('searchbox', { name: 'Sök användare' })

const loginButton = () => screen.getByRole<HTMLButtonElement>('button', { name: 'Logga in' })

const lisjp = {
  type: 'FK 7804',
  internalType: 'lisjp',
  name: 'Läkarintyg för sjukpenning',
  versions: ['1.0'],
  statuses: ['UNSIGNED'],
  fillType: ['EMPTY'],
}

const welcomeState = () => testStore.getState().ui.uiWelcome

// "Fristående" starts ticked, and "Integrationsparametrar" is disabled while it is.
const untickFreestanding = async (user: ReturnType<typeof userEvent.setup>) => {
  await user.click(screen.getByLabelText('Fristående'))
}

const showIntegrationParameters = async (user: ReturnType<typeof userEvent.setup>) => {
  await untickFreestanding(user)
  await user.click(screen.getByLabelText('Integrationsparametrar'))
}

// The integration parameters' fields with no "Skicka med", by label, and the parameter each sets.
const parametersWithoutInclude = [
  ['Nytt personnummer', 'alternatePatientSSN'],
  ['Ref', 'ref'],
  ['Enhetsid', 'unitId'],
  ['Ansvarig läkare', 'responsibleHospName'],
] as const

// The fields with a "Skicka med" beside them, by label, and the parameter each sets.
const parametersWithInclude = [
  ['Förnamn', 'firstName'],
  ['Mellannamn', 'middleName'],
  ['Efternamn', 'lastName'],
  ['Postadress', 'address'],
  ['Postnummer', 'zipcode'],
  ['Postort', 'city'],
  ['LaunchId', 'launchId'],
] as const

const sendAlong = (label: string) => screen.getByRole('checkbox', { name: `Skicka med ${label}` })

// The flags under "Flaggor", and the value each sets when clicked from the store's default.
const parameterCheckboxes = [
  ['Sammanhållen journalföring', 'coherentJournaling', false],
  ['Kopiering OK', 'allowCopy', false],
  ['Inaktiv enhet', 'inactiveUnit', true],
] as const

// Every Include starts unticked: the store disables each of the seven parameters.
const allExcluded = {
  firstName: true,
  middleName: true,
  lastName: true,
  address: true,
  zipcode: true,
  city: true,
  launchId: true,
}

beforeEach(() => {
  testStore = configureApplicationStore([dispatchHelperMiddleware, utilsMiddleware])
})

afterEach(() => {
  clearDispatchedActions()
})

describe('Welcome', () => {
  it('should leave the user on the welcome page before the login', () => {
    renderComponent()

    expect(screen.getByRole('heading', { name: 'Testinloggningar för Webcert', level: 1 })).toBeInTheDocument()
  })

  it('should send a standalone login, the default, to the start page, which picks the first page', async () => {
    renderComponent()
    testStore.dispatch(updateNavigateToCertificate(true))

    expect(await screen.findByText('you are on the start page')).toBeInTheDocument()
  })

  it('shows "Populera FMB" while "Övriga parametrar" is open, and hides it when it is closed again', async () => {
    const user = userEvent.setup()
    renderComponent()

    await user.click(screen.getByRole('button', { name: 'Övriga parametrar' }))
    expect(screen.getByRole('button', { name: 'Populera FMB' })).toBeInTheDocument()

    await user.click(screen.getByRole('button', { name: 'Övriga parametrar' }))
    expect(screen.queryByRole('button', { name: 'Populera FMB' })).not.toBeInTheDocument()
  })

  it('opens "Hjälplänkar" on its own, leaving "Övriga parametrar" closed', async () => {
    const user = userEvent.setup()
    renderComponent()

    await user.click(screen.getByRole('button', { name: 'Hjälplänkar' }))

    expect(screen.getByRole('link', { name: 'Ärendeverktyget' })).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Populera FMB' })).not.toBeInTheDocument()
  })

  it('unticks the standalone login when its label is clicked, and ticks it again on the next click', async () => {
    const user = userEvent.setup()
    renderComponent()
    const freestanding = screen.getByLabelText('Fristående')
    expect(freestanding).toBeChecked()

    await user.click(screen.getByText('Fristående'))

    expect(freestanding).not.toBeChecked()

    await user.click(screen.getByText('Fristående'))

    expect(freestanding).toBeChecked()
  })

  it("shows the patient's name and personnummer fields in place of the certificate id when a new certificate is to be created", async () => {
    const user = userEvent.setup()
    testStore.dispatch(
      updateCertificateTypes([
        {
          type: 'FK7804',
          internalType: 'lisjp',
          name: 'Läkarintyg för sjukpenning',
          versions: ['1.0'],
          statuses: ['UNSIGNED'],
          fillType: ['EMPTY'],
        },
      ])
    )
    testStore.dispatch(updatePatients([fakePatient({ fullName: 'Tolvan Tolvansson', personId: { id: '191212121212' } })]))
    renderComponent()

    expect(screen.getByRole('radio', { name: 'Befintligt intyg' })).toBeChecked()
    expect(screen.getByRole('textbox', { name: 'Intygs-id' })).toBeInTheDocument()

    await user.click(screen.getByRole('radio', { name: 'Skapa nytt utkast/intyg' }))

    expect(screen.getByRole('combobox', { name: 'Namn' })).toHaveDisplayValue('Tolvan Tolvansson')
    expect(screen.getByRole('textbox', { name: 'Personnummer' })).toHaveValue('19121212-1212')
    expect(screen.queryByRole('textbox', { name: 'Intygs-id' })).not.toBeInTheDocument()

    await user.click(screen.getByRole('radio', { name: 'Befintligt intyg' }))

    expect(screen.getByRole('textbox', { name: 'Intygs-id' })).toBeInTheDocument()
    expect(screen.queryByRole('combobox', { name: 'Namn' })).not.toBeInTheDocument()
  })

  describe('Användare', () => {
    it('lists the users that match the search, with the count of the matches, and the count of all again when it is cleared', async () => {
      const user = userEvent.setup()
      renderComponent()

      await user.type(searchField(), 'dok')

      expect(within(userList()).getAllByRole('radio')).toHaveLength(3)
      expect(within(userList()).getByRole('radio', { name: /^Ajla Doktor/ })).toBeInTheDocument()
      expect(within(userList()).getByRole('radio', { name: /^Alf Doktor/ })).toBeInTheDocument()
      expect(within(userList()).getByRole('radio', { name: /^Beata Doktor/ })).toBeInTheDocument()
      expect(screen.getByText('Visar 3 av 17 användare')).toBeInTheDocument()

      await user.clear(searchField())

      expect(within(userList()).getAllByRole('radio')).toHaveLength(5)
      expect(screen.getByText('Visar 5 av 17 användare')).toBeInTheDocument()
    })

    it('lists the first 5 users with a button for all of them, and the first 5 again on "Visa färre"', async () => {
      const user = userEvent.setup()
      renderComponent()
      expect(within(userList()).getAllByRole('radio')).toHaveLength(5)

      await user.click(screen.getByRole('button', { name: 'Visa alla 17 användare' }))

      expect(within(userList()).getAllByRole('radio')).toHaveLength(17)
      expect(screen.getByText('Visar 17 av 17 användare')).toBeInTheDocument()

      await user.click(screen.getByRole('button', { name: 'Visa färre' }))

      expect(within(userList()).getAllByRole('radio')).toHaveLength(5)
      expect(screen.getByRole('button', { name: 'Visa alla 17 användare' })).toBeInTheDocument()
    })

    it('lists the first 5 users again when the search changes, and no button for 5 or fewer', async () => {
      const user = userEvent.setup()
      renderComponent()
      await user.click(screen.getByRole('button', { name: 'Visa alla 17 användare' }))

      await user.type(searchField(), 'a')

      expect(within(userList()).getAllByRole('radio')).toHaveLength(5)
      expect(screen.getByRole('button', { name: /^Visa alla \d+ användare$/ })).toBeInTheDocument()

      await user.clear(searchField())
      await user.type(searchField(), 'dok')

      expect(within(userList()).getAllByRole('radio')).toHaveLength(3)
      expect(screen.queryByRole('button', { name: /^Visa (alla|färre)/ })).not.toBeInTheDocument()
    })

    it('lists the first 5 users again when the role chip changes', async () => {
      const user = userEvent.setup()
      renderComponent()
      await user.click(screen.getByRole('button', { name: 'Visa alla 17 användare' }))

      await user.click(screen.getByRole('radio', { name: 'Läkare' }))
      await user.click(screen.getByRole('radio', { name: 'Alla' }))

      expect(within(userList()).getAllByRole('radio')).toHaveLength(5)
    })

    it('keeps a chosen user beyond the fifth in the list after "Visa färre"', async () => {
      const user = userEvent.setup()
      renderComponent()
      await user.click(screen.getByRole('button', { name: 'Visa alla 17 användare' }))
      await user.click(within(userList()).getByRole('radio', { name: 'Maj Pärsson' }))

      await user.click(screen.getByRole('button', { name: 'Visa färre' }))

      expect(within(userList()).getAllByRole('radio')).toHaveLength(6)
      expect(within(userList()).getByRole('radio', { name: 'Maj Pärsson' })).toBeChecked()
      expect(screen.getByText('Visar 6 av 17 användare')).toBeInTheDocument()
    })

    it('lists only the users of the chosen role', async () => {
      const user = userEvent.setup()
      renderComponent()

      await user.click(screen.getByRole('radio', { name: 'Privatläkare' }))

      const rows = within(userList()).getAllByRole('radio')
      expect(rows).toHaveLength(4)
      expect(rows[0]).toHaveAccessibleName('Maj Pärsson')
      expect(rows[1]).toHaveAccessibleName('Petra Privat')
      expect(rows[2]).toHaveAccessibleName('Frida Kranstege')
      expect(rows[3]).toHaveAccessibleName('Amanda Tigersson')
      expect(screen.getByText('Visar 4 av 17 användare')).toBeInTheDocument()
    })

    it('lists only the users of the chosen role that also match the search', async () => {
      const user = userEvent.setup()
      renderComponent()

      await user.click(screen.getByRole('radio', { name: 'Privatläkare' }))
      await user.type(searchField(), 'maj')

      expect(within(userList()).getAllByRole('radio')).toHaveLength(1)
      expect(within(userList()).getByRole('radio', { name: /^Maj Pärsson/ })).toBeInTheDocument()
      expect(screen.getByText('Visar 1 av 17 användare')).toBeInTheDocument()
    })

    it('keeps the standalone login ticked when another user is chosen', async () => {
      const user = userEvent.setup()
      renderComponent()

      await user.click(within(userList()).getByRole('radio', { name: /^Beata Doktor/ }))

      expect(profile().hsaId).toBe('TSTNMT2321000156-DRBE')
      expect(profile().origin).toBe('NORMAL')
      expect(screen.getByLabelText('Fristående')).toBeChecked()
      expect(within(userList()).getByRole('radio', { name: /^Beata Doktor/ })).toBeChecked()
    })

    it('keeps the standalone login unticked when another user is chosen after it was unticked', async () => {
      const user = userEvent.setup()
      renderComponent()
      await untickFreestanding(user)

      await user.click(within(userList()).getByRole('radio', { name: /^Beata Doktor/ }))

      expect(profile().hsaId).toBe('TSTNMT2321000156-DRBE')
      expect(profile().origin).toBe('DJUPINTEGRATION')
      expect(screen.getByLabelText('Fristående')).not.toBeChecked()
    })

    it('keeps the chosen user in the profile when a search hides it', async () => {
      const user = userEvent.setup()
      renderComponent()

      await user.type(searchField(), 'anna')

      expect(within(userList()).queryByRole('radio', { name: /^Ajla Doktor/ })).not.toBeInTheDocument()
      expect(profile().hsaId).toBe('TSTNMT2321000156-DRAA')
    })

    it('lets each unit of a repeated HSA-id on sit1 be chosen on its own', async () => {
      const user = userEvent.setup()
      testStore.dispatch(updateConfig({ ...testStore.getState().ui.uiUtils.config, ppHost: 'https://pp.sit1.example' }))
      renderComponent()
      await user.click(screen.getByRole('button', { name: 'Visa alla 24 användare' }))
      expect(within(userList()).getAllByRole('radio')).toHaveLength(24)

      const secondAsa = within(userList()).getAllByRole('radio', { name: 'Åsa Gustafsson' })[1]
      expect(secondAsa).toHaveAccessibleDescription('Läkare TSTNMT2321000156-10M6 TSTNMT2321000156-10LT')

      await user.click(secondAsa)

      expect(profile().hsaId).toBe('TSTNMT2321000156-10M6')
      expect(profile().enhetId).toBe('TSTNMT2321000156-10LT')
      expect(within(userList()).getAllByRole('radio', { checked: true })).toEqual([secondAsa])
    })

    it('says so when no user matches the search', async () => {
      const user = userEvent.setup()
      renderComponent()

      await user.type(searchField(), 'xyz')

      expect(screen.getByText('Inga användare matchar')).toBeInTheDocument()
      expect(screen.getByText('Visar 0 av 17 användare')).toBeInTheDocument()
    })
  })

  describe('Logga in', () => {
    it('is the last of the "Inloggning" options, before "Inloggningsprofil"', () => {
      renderComponent()

      expect(screen.getByLabelText('Integrationsparametrar').compareDocumentPosition(loginButton())).toBe(Node.DOCUMENT_POSITION_FOLLOWING)
      expect(loginButton().compareDocumentPosition(screen.getByRole('textbox', { name: 'Inloggningsprofil' }))).toBe(
        Node.DOCUMENT_POSITION_FOLLOWING
      )
    })

    it('is enabled on the first render, with "Fristående" ticked and "Integrationsparametrar" disabled, and makes the standalone login', async () => {
      const user = userEvent.setup()
      renderComponent()

      expect(screen.getByLabelText('Fristående')).toBeChecked()
      expect(screen.getByLabelText('Integrationsparametrar')).toBeDisabled()
      expect(loginButton()).toBeEnabled()

      await user.click(loginButton())

      expect(dispatchedActions).toContainEqual({
        type: loginUser.type,
        payload: expect.objectContaining({ hsaId: 'TSTNMT2321000156-DRAA', origin: 'NORMAL' }),
      })
    })

    it('is disabled once "Fristående" is unticked with no certificate id', async () => {
      const user = userEvent.setup()
      renderComponent()

      await untickFreestanding(user)

      expect(loginButton()).toBeDisabled()
    })

    it('is enabled by a certificate id of one character, and logs in to it', async () => {
      const user = userEvent.setup()
      renderComponent()
      await untickFreestanding(user)
      expect(loginButton()).toBeDisabled()

      await user.type(screen.getByRole('textbox', { name: 'Intygs-id' }), 'a')

      expect(loginButton()).toBeEnabled()

      await user.click(loginButton())

      expect(dispatchedActions).toContainEqual(updateCertificateId('a'))
    })

    it('stays disabled for a certificate id of spaces only', async () => {
      const user = userEvent.setup()
      renderComponent()
      await untickFreestanding(user)

      await user.type(screen.getByRole('textbox', { name: 'Intygs-id' }), '   ')

      expect(loginButton()).toBeDisabled()
    })

    // user-event submits a form only through its enabled submit button; the submit event stands for one that reaches the
    // form all the same, so what keeps the login out is the handler's own use of the button's rule.
    it('logs in on no submit of the form with "Fristående" unticked and no certificate id', async () => {
      const user = userEvent.setup()
      renderComponent()
      await untickFreestanding(user)
      const certificateIdForm = screen.getByRole<HTMLInputElement>('textbox', { name: 'Intygs-id' }).form
      expect(certificateIdForm).toBeInstanceOf(HTMLFormElement)

      fireEvent.submit(certificateIdForm ?? document)

      expect(dispatchedActions).not.toContainEqual(expect.objectContaining({ type: loginUser.type }))
      expect(dispatchedActions).not.toContainEqual(expect.objectContaining({ type: updateCertificateId.type }))
    })

    // A browser's Enter in a field clicks its form's first submit button, one tied to it by `form` included; user-event
    // looks for one inside the form only, so the test asserts the tie, and the rows around it what a click on it does.
    it('is the submit button of the form that holds the certificate id, so Enter there logs in as the button does', () => {
      renderComponent()
      const certificateIdForm = screen.getByRole<HTMLInputElement>('textbox', { name: 'Intygs-id' }).form

      expect(certificateIdForm).toBeInstanceOf(HTMLFormElement)
      expect(loginButton()).toHaveAttribute('type', 'submit')
      expect(loginButton().form).toBe(certificateIdForm)
    })

    it('is disabled for a new certificate while the types load, and enabled once they have', async () => {
      const user = userEvent.setup()
      renderComponent()

      await user.click(screen.getByRole('radio', { name: 'Skapa nytt utkast/intyg' }))

      expect(loginButton()).toBeDisabled()

      act(() => {
        testStore.dispatch(updateCertificateTypes([lisjp]))
      })

      expect(loginButton()).toBeEnabled()
    })

    it('logs in integrated on the certificate id typed once "Fristående" is unticked', async () => {
      const user = userEvent.setup()
      renderComponent()
      await untickFreestanding(user)

      await user.type(screen.getByRole('textbox', { name: 'Intygs-id' }), '9f02dd2f')
      await user.click(loginButton())

      expect(dispatchedActions).toContainEqual(updateCertificateId('9f02dd2f'))
      expect(dispatchedActions).toContainEqual({
        type: loginUser.type,
        payload: expect.objectContaining({ origin: 'DJUPINTEGRATION' }),
      })
    })

    it('logs in standalone on the certificate id typed while "Fristående" is ticked, and opens the certificate', async () => {
      const user = userEvent.setup()
      renderComponent()

      await user.type(screen.getByRole('textbox', { name: 'Intygs-id' }), '9f02dd2f')
      await user.click(loginButton())

      expect(dispatchedActions).toContainEqual(updateCertificateId('9f02dd2f'))
      expect(dispatchedActions).toContainEqual({
        type: loginUser.type,
        payload: expect.objectContaining({ origin: 'NORMAL' }),
      })

      act(() => {
        testStore.dispatch(updateNavigateToCertificate(true))
      })

      expect(await screen.findByText('you are on certificate 9f02dd2f')).toBeInTheDocument()
    })

    it.each(['Fake-inloggning', 'SITHS-inloggning'])('creates the new certificate on "Logga in" by %s', async (method) => {
      const user = userEvent.setup()
      testStore.dispatch(updateCertificateTypes([lisjp]))
      renderComponent()

      await user.click(screen.getByRole('radio', { name: method }))
      await user.click(screen.getByRole('radio', { name: 'Skapa nytt utkast/intyg' }))
      await user.click(loginButton())

      expect(dispatchedActions).toContainEqual({
        type: createNewCertificate.type,
        payload: expect.objectContaining({ personId: 'TSTNMT2321000156-DRAA' }),
      })
    })

    it('logs in as the user the profile is edited to', async () => {
      const user = userEvent.setup()
      renderComponent()
      const edited = { ...profile(), hsaId: 'TSTNMT2321000156-EDIT', enhetId: 'TSTNMT2321000156-EDEN', origin: 'NORMAL' }
      const textarea = screen.getByRole<HTMLTextAreaElement>('textbox', { name: 'Inloggningsprofil' })

      await user.click(textarea)
      textarea.setSelectionRange(0, textarea.value.length)
      await user.paste(JSON.stringify(edited))

      expect(profile()).toEqual(edited)
      expect(welcomeState().createCertificate).toMatchObject({ personId: 'TSTNMT2321000156-EDIT', unitId: 'TSTNMT2321000156-EDEN' })

      await user.click(loginButton())

      expect(dispatchedActions).toContainEqual(loginUser(edited))
    })
  })

  describe('the standalone login and the integration parameters', () => {
    it('disables the integration parameters while the standalone login is ticked, and enables them once it is unticked', async () => {
      const user = userEvent.setup()
      renderComponent()
      expect(screen.getByLabelText('Integrationsparametrar')).toBeDisabled()

      await untickFreestanding(user)

      expect(screen.getByLabelText('Integrationsparametrar')).toBeEnabled()
    })

    it('shows the integration parameters in a card of their own once ticked', async () => {
      const user = userEvent.setup()
      renderComponent()
      expect(screen.queryByRole('heading', { level: 2, name: 'Integrationsparametrar' })).not.toBeInTheDocument()

      await showIntegrationParameters(user)

      expect(screen.getByRole('heading', { level: 2, name: 'Integrationsparametrar' })).toBeInTheDocument()
      expect(screen.getByRole('textbox', { name: 'Förnamn' })).toBeInTheDocument()
    })

    it.each(['Patient', 'Anrop', 'Flaggor'])(
      'groups the integration parameters under the section "%s", named by its heading',
      async (heading) => {
        const user = userEvent.setup()
        renderComponent()

        await showIntegrationParameters(user)

        expect(within(screen.getByRole('group', { name: heading })).getByRole('heading', { level: 3, name: heading })).toBeInTheDocument()
      }
    )

    it('disables the standalone login while the integration parameters are on', async () => {
      const user = userEvent.setup()
      renderComponent()

      await showIntegrationParameters(user)

      expect(screen.getByLabelText('Fristående')).toBeDisabled()
    })

    it.each(parametersWithoutInclude)(
      'sets the integration parameter "%s", which has no "Skicka med", as it is typed',
      async (label, parameter) => {
        const user = userEvent.setup()
        renderComponent()
        await showIntegrationParameters(user)

        await user.type(screen.getByRole('textbox', { name: label }), 'Tolvan')

        expect(welcomeState().integrationParameters[parameter]).toBe('Tolvan')
        expect(screen.queryByRole('checkbox', { name: `Skicka med ${label}` })).not.toBeInTheDocument()
      }
    )

    it.each(parametersWithInclude)('includes "%s" by its "Skicka med", and that parameter only', async (label, parameter) => {
      const user = userEvent.setup()
      renderComponent()
      await showIntegrationParameters(user)
      expect(screen.getByRole('textbox', { name: label })).toBeDisabled()

      await user.click(sendAlong(label))

      expect(welcomeState().integrationParametersDisablers).toEqual({ ...allExcluded, [parameter]: false })
      expect(screen.getByRole('textbox', { name: label })).toBeEnabled()
    })

    it('names each of the seven "Skicka med" by its own field', async () => {
      const user = userEvent.setup()
      renderComponent()
      await showIntegrationParameters(user)

      // getByRole throws on a name two checkboxes share, so each label finds its own; compared as sets, in any order.
      const byName = new Set(parametersWithInclude.map(([label]) => sendAlong(label)))

      expect(byName.size).toBe(7)
      expect(new Set(screen.getAllByRole('checkbox', { name: /^Skicka med / }))).toEqual(byName)
    })

    it.each(parametersWithInclude)('sets the included integration parameter "%s" as it is typed', async (label, parameter) => {
      const user = userEvent.setup()
      renderComponent()
      await showIntegrationParameters(user)
      await user.click(sendAlong(label))

      await user.clear(screen.getByRole('textbox', { name: label }))
      await user.type(screen.getByRole('textbox', { name: label }), 'Tolvan')

      expect(welcomeState().integrationParameters[parameter]).toBe('Tolvan')
    })

    it.each(parameterCheckboxes)('sets the integration parameter of "%s" when it is clicked', async (label, parameter, value) => {
      const user = userEvent.setup()
      renderComponent()
      await showIntegrationParameters(user)

      await user.click(screen.getByRole('checkbox', { name: label }))

      expect(welcomeState().integrationParameters[parameter]).toBe(value)
    })
  })
})
