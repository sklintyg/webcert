import type { EnhancedStore } from '@reduxjs/toolkit'
import { act, render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Provider } from 'react-redux'
import { fakePatient } from '../../faker'
import { configureApplicationStore } from '../../store/configureApplicationStore'
import dispatchHelperMiddleware, { clearDispatchedActions, dispatchedActions } from '../../store/test/dispatchHelperMiddleware'
import { updateCertificateTypes, updateCreateCertificate, updatePatients } from '../../store/welcome/welcomeActions'
import type { CertificateType } from '../../store/welcome/welcomeReducer'
import { WelcomeCertificateTypeSelect } from './WelcomeCertificateTypeSelect'
import WelcomeCertificateTypes from './WelcomeCertificateTypes'

let testStore: EnhancedStore

const certificateType = (type: string, internalType: string, name: string): CertificateType => ({
  type,
  internalType,
  name,
  versions: ['1.0', '1.1'],
  statuses: ['UNSIGNED', 'SIGNED', 'LOCKED'],
  fillType: ['EMPTY', 'MINIMAL', 'MAXIMAL'],
})

// The Skatteverket and Socialstyrelsen types have no form code, as `common` sends them.
const certificateTypes = [
  certificateType('FK 7804', 'lisjp', 'Läkarintyg för sjukpenning'),
  certificateType('FK7800', 'luse', 'Läkarutlåtande för sjukersättning'),
  certificateType('AG1-14', 'ag114', 'Läkarintyg om arbetsförmåga – sjuklöneperioden'),
  certificateType('AG7804', 'ag7804', 'Läkarintyg om arbetsförmåga – arbetsgivaren'),
  certificateType('TSTRK1007', 'ts-bas', 'Transportstyrelsens läkarintyg högre körkortsbehörighet'),
  certificateType('TSTRK1031', 'ts-diabetes', 'Transportstyrelsens läkarintyg diabetes'),
  certificateType('', 'db', 'Dödsbevis'),
  certificateType('', 'doi', 'Dödsorsaksintyg'),
  certificateType('AF00213', 'af00213', 'Arbetsförmedlingens medicinska utlåtande'),
  certificateType('fk7426', 'fk7426', 'Läkarutlåtande tillfällig föräldrapenning för ett allvarligt sjukt barn'),
]

const renderComponent = () => {
  render(
    <Provider store={testStore}>
      <WelcomeCertificateTypes />
    </Provider>
  )
}

const renderWithTypes = () => {
  testStore.dispatch(updateCertificateTypes(certificateTypes))
  renderComponent()
}

const typeSelect = () => screen.getByRole('combobox', { name: 'Intygstyp' })

const options = () => within(screen.getByRole('listbox', { name: 'Intygstyp' })).getAllByRole('option')

const optionNames = () => options().map((option) => within(option).getAllByText(/./)[0].textContent)

const createCertificate = () => testStore.getState().ui.uiWelcome.createCertificate

const issuerChips = () => within(screen.getByRole('group', { name: 'Utfärdare' })).getAllByRole('radio')

beforeEach(() => {
  testStore = configureApplicationStore([dispatchHelperMiddleware])
  testStore.dispatch(updatePatients([fakePatient({ fullName: 'Tolvan Tolvansson', personId: { id: '191212121212' } })]))
})

afterEach(() => {
  clearDispatchedActions()
  vi.useRealTimers()
})

describe('the certificate type select', () => {
  it('lists every type, each with its name and its code apart', async () => {
    const user = userEvent.setup()
    renderWithTypes()

    await user.click(typeSelect())

    expect(options()).toHaveLength(10)
    expect(within(options()[0]).getByText('Läkarintyg för sjukpenning')).toBeInTheDocument()
    expect(within(options()[0]).getByText('FK 7804')).toBeInTheDocument()
  })

  // Rendered alone, so the patient's text fields beside it are not on the page.
  it('has no text field to type in when it is open', async () => {
    const user = userEvent.setup()
    render(
      <>
        <span id="type-label">Intygstyp</span>
        <WelcomeCertificateTypeSelect id="type" labelId="type-label" types={certificateTypes} value="lisjp" onChoose={() => undefined} />
      </>
    )

    await user.click(typeSelect())

    expect(screen.getByRole('listbox', { name: 'Intygstyp' })).toBeInTheDocument()
    expect(screen.queryByRole('textbox')).not.toBeInTheDocument()
  })

  it('chooses the type clicked, shows its name and closes', async () => {
    const user = userEvent.setup()
    renderWithTypes()
    await user.click(typeSelect())

    await user.click(within(options()[1]).getByText('Läkarutlåtande för sjukersättning'))

    expect(createCertificate().certificateType).toBe('luse')
    expect(createCertificate().certificateTypeVersion).toBe('1.1')
    expect(typeSelect()).toHaveTextContent('Läkarutlåtande för sjukersättning')
    expect(screen.queryByRole('listbox')).not.toBeInTheDocument()
  })

  it('opens on ArrowDown, moves to the next option on ArrowDown and chooses it on Enter', async () => {
    const user = userEvent.setup()
    renderWithTypes()
    typeSelect().focus()

    await user.keyboard('{ArrowDown}')
    expect(typeSelect()).toHaveAttribute('aria-expanded', 'true')
    expect(typeSelect()).toHaveAttribute('aria-activedescendant', options()[0].id)
    await user.keyboard('{ArrowDown}')
    expect(typeSelect()).toHaveAttribute('aria-activedescendant', options()[1].id)
    await user.keyboard('{Enter}')

    expect(createCertificate().certificateType).toBe('luse')
    expect(typeSelect()).toHaveAttribute('aria-expanded', 'false')
  })

  it('closes on a click on the select while it is open', async () => {
    const user = userEvent.setup()
    renderWithTypes()
    await user.click(typeSelect())

    await user.click(typeSelect())

    expect(screen.queryByRole('listbox')).not.toBeInTheDocument()
  })

  it('names the list it controls only while the list is open', async () => {
    const user = userEvent.setup()
    renderWithTypes()
    expect(typeSelect()).not.toHaveAttribute('aria-controls')

    await user.click(typeSelect())

    expect(typeSelect()).toHaveAttribute('aria-controls', screen.getByRole('listbox').id)
  })

  it('opens no list when there is no type to list', async () => {
    const user = userEvent.setup()
    testStore.dispatch(updateCertificateTypes([]))
    renderComponent()

    await user.click(typeSelect())

    expect(screen.queryByRole('listbox')).not.toBeInTheDocument()
    expect(typeSelect()).toHaveAttribute('aria-expanded', 'false')
  })

  it('opens at the type chosen', async () => {
    const user = userEvent.setup()
    renderWithTypes()
    await user.click(typeSelect())
    await user.click(within(options()[6]).getByText('Dödsbevis'))

    await user.keyboard('{ArrowDown}')

    expect(typeSelect()).toHaveAttribute('aria-activedescendant', options()[6].id)
  })

  it('moves to the last option on End, back one on ArrowUp and to the first on Home', async () => {
    const user = userEvent.setup()
    renderWithTypes()
    typeSelect().focus()

    await user.keyboard('{End}')
    expect(typeSelect()).toHaveAttribute('aria-activedescendant', options()[9].id)
    await user.keyboard('{ArrowUp}')
    expect(typeSelect()).toHaveAttribute('aria-activedescendant', options()[8].id)
    await user.keyboard('{Home}')
    expect(typeSelect()).toHaveAttribute('aria-activedescendant', options()[0].id)
  })

  it('closes on Tab without choosing', async () => {
    const user = userEvent.setup()
    renderWithTypes()
    typeSelect().focus()

    await user.keyboard('{ArrowDown}{ArrowDown}')
    await user.tab()

    expect(screen.queryByRole('listbox')).not.toBeInTheDocument()
    expect(createCertificate().certificateType).toBe('lisjp')
  })

  it('closes on a click outside without choosing', async () => {
    const user = userEvent.setup()
    renderWithTypes()
    await user.click(typeSelect())
    await user.keyboard('{ArrowDown}')

    await user.click(document.body)

    expect(screen.queryByRole('listbox')).not.toBeInTheDocument()
    expect(createCertificate().certificateType).toBe('lisjp')
  })

  it('finds a type by the start of its name typed', async () => {
    const user = userEvent.setup()
    renderWithTypes()
    typeSelect().focus()

    await user.keyboard('Läkarutl')

    expect(typeSelect()).toHaveAttribute('aria-activedescendant', options()[1].id)
  })

  it('starts a new search after a pause of half a second', async () => {
    // shouldAdvanceTime: Testing Library waits on a real setTimeout after each event.
    vi.useFakeTimers({ shouldAdvanceTime: true, toFake: ['setTimeout', 'clearTimeout'] })
    const user = userEvent.setup({ delay: null })
    renderWithTypes()
    typeSelect().focus()

    await user.keyboard('ag')
    expect(typeSelect()).toHaveAttribute('aria-activedescendant', options()[2].id)
    vi.advanceTimersByTime(600)
    await user.keyboard('7804')

    expect(typeSelect()).toHaveAttribute('aria-activedescendant', options()[0].id)
  })

  it('closes on Escape without choosing', async () => {
    const user = userEvent.setup()
    renderWithTypes()
    typeSelect().focus()

    await user.keyboard('{ArrowDown}{ArrowDown}{Escape}')

    expect(screen.queryByRole('listbox')).not.toBeInTheDocument()
    expect(createCertificate().certificateType).toBe('lisjp')
  })

  it.each(['FK7804', 'fk 7804', '7804'])(
    'finds a type by its code typed as %s, anywhere in it, ignoring spaces and case, and chooses it on Enter',
    async (typed) => {
      const user = userEvent.setup()
      renderWithTypes()
      await user.click(typeSelect())
      await user.click(within(options()[6]).getByText('Dödsbevis'))
      expect(createCertificate().certificateType).toBe('db')

      await user.keyboard(typed)
      expect(typeSelect()).toHaveAttribute('aria-activedescendant', options()[0].id)
      await user.keyboard('{Enter}')

      expect(createCertificate().certificateType).toBe('lisjp')
    }
  )

  it('chooses the first type of the issuer chosen when it leaves the chosen type out, and lists only its types', async () => {
    const user = userEvent.setup()
    renderWithTypes()
    expect(createCertificate().certificateType).toBe('lisjp')

    await user.click(screen.getByRole('radio', { name: 'TS' }))

    expect(createCertificate()).toMatchObject({
      certificateType: 'ts-bas',
      certificateTypeVersion: '1.1',
      status: 'UNSIGNED',
      fillType: 'EMPTY',
    })
    expect(typeSelect()).toHaveTextContent('Transportstyrelsens läkarintyg högre körkortsbehörighet')
    await user.click(typeSelect())
    expect(optionNames()).toEqual(['Transportstyrelsens läkarintyg högre körkortsbehörighet', 'Transportstyrelsens läkarintyg diabetes'])
  })

  it('keeps the type chosen when the chip chosen holds it', async () => {
    const user = userEvent.setup()
    renderWithTypes()
    await user.click(typeSelect())
    await user.click(within(options()[1]).getByText('Läkarutlåtande för sjukersättning'))

    await user.click(screen.getByRole('radio', { name: 'FK' }))

    expect(createCertificate().certificateType).toBe('luse')
  })

  it('chooses the first type of the issuer chosen when the type held is not in the list loaded', async () => {
    const user = userEvent.setup()
    testStore.dispatch(updateCertificateTypes([certificateTypes[4], certificateTypes[5]]))
    renderComponent()
    expect(createCertificate().certificateType).toBe('lisjp')

    await user.click(screen.getByRole('radio', { name: 'TS' }))

    expect(createCertificate().certificateType).toBe('ts-bas')
  })

  it('keeps the type chosen on the chip "Alla", and lists every type again', async () => {
    const user = userEvent.setup()
    renderWithTypes()
    await user.click(screen.getByRole('radio', { name: 'TS' }))
    await user.click(typeSelect())
    await user.click(within(options()[1]).getByText('Transportstyrelsens läkarintyg diabetes'))

    await user.click(screen.getByRole('radio', { name: 'Alla' }))

    expect(createCertificate().certificateType).toBe('ts-diabetes')
    await user.click(typeSelect())
    expect(options()).toHaveLength(10)
  })

  it('shows "Alla" alone while the types load, then a chip for each issuer with a type loaded', () => {
    renderComponent()
    expect(issuerChips()).toEqual([screen.getByRole('radio', { name: 'Alla' })])

    act(() => {
      testStore.dispatch(updateCertificateTypes([certificateTypes[4], certificateTypes[0]]))
    })

    expect(issuerChips()).toEqual(['Alla', 'FK', 'TS'].map((name) => screen.getByRole('radio', { name })))
  })

  it.each([
    ['SKV', 'db', 'Dödsbevis', /^Dödsbevis$/],
    ['SOS', 'doi', 'Dödsorsaksintyg', /^Dödsorsaksintyg$/],
  ])(
    'lists under %s its type alone, which has no code, by its name alone, and chooses it',
    async (issuer, internalType, name, nameAlone) => {
      const user = userEvent.setup()
      renderWithTypes()

      await user.click(screen.getByRole('radio', { name: issuer }))
      await user.click(typeSelect())

      expect(createCertificate().certificateType).toBe(internalType)
      expect(optionNames()).toEqual([name])
      expect(options()[0]).toHaveTextContent(nameAlone)
    }
  )

  it('lists under SOS every Socialstyrelsen type, the one with a code among them', async () => {
    const user = userEvent.setup()
    testStore.dispatch(updateCertificateTypes([...certificateTypes, certificateType('lts', 'lts', 'Läkarintyg till socialnämnden')]))
    renderComponent()

    await user.click(screen.getByRole('radio', { name: 'SOS' }))
    await user.click(typeSelect())

    expect(optionNames()).toEqual(['Dödsorsaksintyg', 'Läkarintyg till socialnämnden'])
  })

  it('finds by a code typed the type whose code holds it, not a type with no code', async () => {
    const user = userEvent.setup()
    renderWithTypes()
    typeSelect().focus()

    await user.keyboard('00213')

    expect(typeSelect()).toHaveAttribute('aria-activedescendant', options()[8].id)
  })
})

describe('the certificate type fields', () => {
  it('disables the type select and the version, status and fill type while the types load', () => {
    renderComponent()

    expect(typeSelect()).toBeDisabled()
    expect(typeSelect()).toHaveTextContent('Hämtar intygstyper…')
    expect(screen.getByRole('combobox', { name: 'Version' })).toBeDisabled()
    expect(screen.getByRole('combobox', { name: 'Status' })).toBeDisabled()
    expect(screen.getByRole('combobox', { name: 'Ifyllnad' })).toBeDisabled()
  })

  it('shows the chosen type and its version, status and fill type by their labels', () => {
    renderWithTypes()

    expect(typeSelect()).toHaveTextContent('Läkarintyg för sjukpenning')
    expect(screen.getByRole('combobox', { name: 'Version' })).toHaveDisplayValue('Senaste (1.1)')
    expect(screen.getByRole('combobox', { name: 'Status' })).toHaveDisplayValue('Utkast')
    expect(screen.getByRole('combobox', { name: 'Ifyllnad' })).toHaveDisplayValue('Tomt')
  })

  it('fills a certificate to be signed with the last fill type when it was to be empty', async () => {
    const user = userEvent.setup()
    renderWithTypes()

    await user.selectOptions(screen.getByRole('combobox', { name: 'Status' }), 'Signerat')

    expect(createCertificate()).toMatchObject({ status: 'SIGNED', fillType: 'MAXIMAL' })
  })

  it('leaves the version empty when the type chosen has no version', async () => {
    const user = userEvent.setup()
    testStore.dispatch(updateCertificateTypes([certificateTypes[0], { ...certificateTypes[1], versions: [] }]))
    renderComponent()
    await user.click(typeSelect())

    await user.click(within(options()[1]).getByText('Läkarutlåtande för sjukersättning'))

    expect(createCertificate()).toMatchObject({ certificateType: 'luse', certificateTypeVersion: '' })
  })

  // The update is checked, not the store: the fill type left empty is then filled from the type's fill types, and it has none.
  it('leaves the fill type empty when a certificate to be signed was to be empty and its type has no fill type', async () => {
    const user = userEvent.setup()
    testStore.dispatch(updateCertificateTypes([{ ...certificateTypes[0], fillType: [] }]))
    testStore.dispatch(updateCreateCertificate({ ...createCertificate(), fillType: 'EMPTY' }))
    renderComponent()

    await user.selectOptions(screen.getByRole('combobox', { name: 'Status' }), 'Signerat')

    expect(dispatchedActions).toContainEqual({
      type: updateCreateCertificate.type,
      payload: expect.objectContaining({ status: 'SIGNED', fillType: '' }),
    })
  })

  it('keeps a fill type that is not empty when the certificate is to be signed', async () => {
    const user = userEvent.setup()
    renderWithTypes()

    await user.selectOptions(screen.getByRole('combobox', { name: 'Ifyllnad' }), 'Minimalt')
    await user.selectOptions(screen.getByRole('combobox', { name: 'Status' }), 'Signerat')

    expect(createCertificate()).toMatchObject({ status: 'SIGNED', fillType: 'MINIMAL' })
  })

  it('makes a certificate to be signed the first status again when it is to be empty', async () => {
    const user = userEvent.setup()
    renderWithTypes()
    await user.selectOptions(screen.getByRole('combobox', { name: 'Ifyllnad' }), 'Minimalt')
    await user.selectOptions(screen.getByRole('combobox', { name: 'Status' }), 'Signerat')

    await user.selectOptions(screen.getByRole('combobox', { name: 'Ifyllnad' }), 'Tomt')

    expect(createCertificate()).toMatchObject({ status: 'UNSIGNED', fillType: 'EMPTY' })
  })

  it('sets the version chosen', async () => {
    const user = userEvent.setup()
    renderWithTypes()

    await user.selectOptions(screen.getByRole('combobox', { name: 'Version' }), '1.0')

    expect(createCertificate().certificateTypeVersion).toBe('1.0')
  })

  it('sets the patient chosen by name', async () => {
    const user = userEvent.setup()
    testStore.dispatch(
      updatePatients([
        fakePatient({ fullName: 'Tolvan Tolvansson', personId: { id: '191212121212' } }),
        fakePatient({ fullName: 'Lilltolvan Tolvansson', personId: { id: '201212121212' } }),
      ])
    )
    renderWithTypes()

    await user.selectOptions(screen.getByRole('combobox', { name: 'Namn' }), 'Lilltolvan Tolvansson')

    expect(createCertificate().patientId).toBe('201212121212')
  })

  it('sets the personnummer typed, without its hyphen', async () => {
    const user = userEvent.setup()
    // With no patient to choose, the field starts empty.
    testStore.dispatch(updatePatients([]))
    renderWithTypes()
    const personnummer = screen.getByRole<HTMLInputElement>('textbox', { name: 'Personnummer' })

    await user.type(personnummer, '20121212-1212')

    expect(createCertificate().patientId).toBe('201212121212')
    expect(personnummer).toHaveValue('20121212-1212')
  })
})
