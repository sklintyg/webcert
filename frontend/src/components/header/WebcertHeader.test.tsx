import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import type { ComponentProps } from 'react'
import { Provider } from 'react-redux'
import { BrowserRouter } from 'react-router-dom'
import { fakeCareProvider, fakeCareUnit, fakeResourceLink, fakeUnit, fakeUser } from '../../faker'
import { configureApplicationStore } from '../../store/configureApplicationStore'
import store from '../../store/store'
import dispatchHelperMiddleware, { clearDispatchedActions, dispatchedActions } from '../../store/test/dispatchHelperMiddleware'
import { triggerFakeLogout, updateUser, updateUserResourceLinks } from '../../store/user/userActions'
import { updateConfig } from '../../store/utils/utilsActions'
import type { Configuration } from '../../store/utils/utilsReducer'
import type { Unit, User } from '../../types'
import { ResourceLinkType } from '../../types'
import CommonLayout from '../commonLayout/CommonLayout'
import WebcertHeader from './WebcertHeader'

type Variant = ComponentProps<typeof WebcertHeader>['variant']

const warningNormalOriginText =
  'Du har loggat in i fristående Webcert. Intyg som skapas här synkroniseras inte med journalsystemet. Om ditt journalsystem är integrerat med Webcert ska du skapa intyg via journalsystemet. Om ditt journalsystem saknar integration med Webcert kan du fortsätta här.'

const getUserWithMissingSubscription = (): User => {
  const unit: Unit = fakeUnit({
    unitName: 'Care Provider',
    isInactive: true,
  })

  return fakeUser({
    loggedInUnit: unit,
    loggedInCareUnit: unit,
    loggedInCareProvider: unit,
    careProviders: [
      fakeCareProvider({
        id: unit.unitId,
        name: unit.unitName,
        missingSubscription: true,
      }),
    ],
  })
}

const config: Configuration = {
  version: '',
  banners: [],
  cgiFunktionstjansterIdpUrl: '',
  sakerhetstjanstIdpUrl: '',
  ppHost: '#ppHostUrl',
  forwardDraftOrQuestionUrl: '',
  idpConnectUrls: [],
  webcertFrontendApiTimeout: 30000,
}

const renderComponent = () => {
  render(
    <Provider store={store}>
      <BrowserRouter>
        <WebcertHeader />
      </BrowserRouter>
    </Provider>
  )
}

describe('WebcertHeader', () => {
  it('should render component', () => {
    renderComponent()
    expect(screen.getByRole('banner')).toBeInTheDocument()
  })

  it('should display about Webcert', () => {
    renderComponent()
    expect(screen.getByText('Om Webcert')).toBeInTheDocument()
  })

  it('should display logout link if resource link exists', () => {
    store.dispatch(updateUser(fakeUser()))
    store.dispatch(
      updateUserResourceLinks([
        {
          type: ResourceLinkType.LOG_OUT,
          name: 'Logga ut',
          body: '',
          description: '',
          enabled: true,
        },
      ])
    )
    renderComponent()

    // In the avatar and in the mobile avatar
    expect(screen.getAllByText('Logga ut')).toHaveLength(2)
  })

  it('should display subscription warning banner when care provider has no subscription', () => {
    store.dispatch(updateUser(getUserWithMissingSubscription()))
    renderComponent()

    expect(
      screen.getByText(
        'Abonnemang för Webcert saknas. Du har endast tillgång till Webcert för att läsa, skriva ut och makulera eventuella tidigare utfärdade intyg.'
      )
    ).toBeInTheDocument()
  })

  it('should display warning normal origin banner when user has resource link', () => {
    store.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.WARNING_NORMAL_ORIGIN })]))
    store.dispatch(updateUser(getUserWithMissingSubscription()))
    renderComponent()

    expect(screen.getByText(warningNormalOriginText)).toBeInTheDocument()
  })

  it('should not display warning normal origin banner when user has no resource link', () => {
    store.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.ANSWER_QUESTION })]))
    store.dispatch(updateUser(getUserWithMissingSubscription()))
    renderComponent()

    expect(screen.queryByText(warningNormalOriginText)).not.toBeInTheDocument()
  })

  it('should display both warning normal origin banner & subscription warning banner', () => {
    store.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.WARNING_NORMAL_ORIGIN })]))
    store.dispatch(updateUser(getUserWithMissingSubscription()))
    renderComponent()
    const expectedSubscriptionBanner =
      'Abonnemang för Webcert saknas. Du har endast tillgång till Webcert för att läsa, skriva ut och makulera eventuella tidigare utfärdade intyg.'

    expect(screen.getByText(warningNormalOriginText)).toBeInTheDocument()
    expect(screen.getByText(expectedSubscriptionBanner)).toBeInTheDocument()
  })

  it('renders the IDS 1177-admin header with the brand text and not the old logo', () => {
    renderComponent()

    const header = screen.getByRole('banner')
    expect(header).toHaveClass('ids-header-1177-admin')
    expect(within(header).getByText('Webcert')).toBeInTheDocument()
    expect(within(header).getByText('1177')).toHaveClass('ids-sr-only')
    expect(screen.queryByRole('img', { name: 'Logo Webcert' })).not.toBeInTheDocument()
    expect(screen.getAllByRole('banner')).toHaveLength(1)
  })

  it('is responsive: the header is not marked unresponsive', () => {
    renderComponent()

    expect(screen.getByRole('banner')).not.toHaveClass('ids-header-1177-admin--unresponsive')
  })

  it('keeps Om Webcert in a header item IDS shows on mobile, and its button opens the dialog', async () => {
    renderComponent()
    // The item has no role of its own, so it is found by IDS's class for an item kept on mobile
    const mobileItem = screen.getByText((_, element) => !!element?.classList.contains('ids-header-1177-admin-item--mobile'))

    expect(mobileItem).toContainElement(screen.getByRole('button', { name: 'Om Webcert' }))
    await userEvent.click(screen.getByRole('button', { name: 'Om Webcert' }))

    expect(screen.getByRole('dialog', { name: 'Om Webcert' })).toBeInTheDocument()
  })

  it('opens the dialog Om Webcert from a button in the header item', async () => {
    renderComponent()

    const button = screen.getByRole('button', { name: 'Om Webcert' })
    expect(screen.getByRole('banner')).toContainElement(button)
    await userEvent.click(button)

    expect(screen.getByRole('dialog', { name: 'Om Webcert' })).toBeInTheDocument()
  })

  it('closes Om Webcert by its cross', async () => {
    renderComponent()
    await userEvent.click(screen.getByRole('button', { name: 'Om Webcert' }))

    await userEvent.click(within(screen.getByRole('dialog', { name: 'Om Webcert' })).getByRole('button', { name: 'Close modal' }))

    expect(screen.queryByRole('dialog', { name: 'Om Webcert' })).not.toBeInTheDocument()
  })

  it('closes Om Webcert by Stäng', async () => {
    renderComponent()
    await userEvent.click(screen.getByRole('button', { name: 'Om Webcert' }))

    await userEvent.click(within(screen.getByRole('dialog', { name: 'Om Webcert' })).getByRole('button', { name: 'Stäng' }))

    expect(screen.queryByRole('dialog', { name: 'Om Webcert' })).not.toBeInTheDocument()
  })

  it('gives Om Webcert a primary Stäng', async () => {
    renderComponent()
    await userEvent.click(screen.getByRole('button', { name: 'Om Webcert' }))

    expect(within(screen.getByRole('dialog', { name: 'Om Webcert' })).getByRole('button', { name: 'Stäng' })).not.toHaveClass(
      'ids-button--secondary'
    )
  })

  it('has a skip link to the content as its first link, and the layout has the content', () => {
    render(
      <Provider store={store}>
        <BrowserRouter>
          <CommonLayout header={<WebcertHeader />} hasSidePanel>
            page content
          </CommonLayout>
        </BrowserRouter>
      </Provider>
    )

    const firstLink = within(screen.getByRole('banner')).getAllByRole('link')[0]
    expect(firstLink).toHaveAccessibleName('Till sidans huvudinnehåll')
    expect(firstLink).toHaveAttribute('href', '#content')
    expect(screen.getByText('page content')).toHaveAttribute('id', 'content')
  })
})

describe('WebcertHeader avatar menu', () => {
  let testStore: EnhancedStore

  const renderWithTestStore = (variant?: Variant) => {
    render(
      <Provider store={testStore}>
        <BrowserRouter>
          <WebcertHeader variant={variant} />
        </BrowserRouter>
      </Provider>
    )
  }

  beforeEach(() => {
    testStore = configureApplicationStore([dispatchHelperMiddleware])
    testStore.dispatch(updateUser(fakeUser({ name: 'Test Testsson', role: 'Läkare' })))
    testStore.dispatch(updateConfig(config))
  })

  afterEach(() => {
    clearDispatchedActions()
  })

  it('has Logga ut in the header with the link', () => {
    testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.LOG_OUT })]))
    renderWithTestStore()

    // In the avatar and in the mobile avatar
    expect(within(screen.getByRole('banner')).getAllByRole('button', { name: 'Logga ut' })).toHaveLength(2)
  })

  it('has no Logga ut without the link', () => {
    // A standalone user's change-unit link, so the avatar's menu is rendered and the absence is the entry's own
    testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.CHANGE_UNIT })]))
    renderWithTestStore()

    expect(screen.queryByRole('button', { name: 'Logga ut' })).not.toBeInTheDocument()
  })

  it('logs a fake-login user out to the welcome page', async () => {
    const open = vi.spyOn(window, 'open').mockReturnValue(null)
    testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.LOG_OUT })]))
    renderWithTestStore()

    // The avatar's copy is the first; the mobile avatar's is in the nav, after it
    const avatars = screen.getAllByRole('button', { name: /Test Testsson - Läkare/ })
    expect(avatars).toHaveLength(2)
    await userEvent.click(avatars[0])
    const logoutButtons = screen.getAllByRole('button', { name: 'Logga ut' })
    expect(logoutButtons).toHaveLength(2)
    await userEvent.click(logoutButtons[0])

    expect(dispatchedActions).toContainEqual(triggerFakeLogout())
    expect(open).toHaveBeenCalledWith('/welcome', '_self')
  })

  it('has the mobile menu with the nav’s links', () => {
    testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.ACCESS_SEARCH_CREATE_PAGE })]))
    renderWithTestStore()

    const banner = screen.getByRole('banner')
    expect(within(banner).getByRole('button', { name: 'Meny' })).toBeInTheDocument()
    // In the nav and in the mobile menu
    expect(within(banner).getAllByRole('link', { name: 'Sök / skriv intyg' })).toHaveLength(2)
  })

  // IDS renders the avatar's menu twice, in the avatar and in the mobile avatar inside the nav, and shows one by the width
  it('has Byt vårdenhet and Logga ut in both the avatar and the mobile avatar with their links', () => {
    testStore.dispatch(
      updateUserResourceLinks([
        fakeResourceLink({ type: ResourceLinkType.CHANGE_UNIT }),
        fakeResourceLink({ type: ResourceLinkType.LOG_OUT }),
      ])
    )
    renderWithTestStore()

    expect(screen.getAllByRole('button', { name: 'Byt vårdenhet' })).toHaveLength(2)
    expect(screen.getAllByRole('button', { name: 'Logga ut' })).toHaveLength(2)
    expect(within(screen.getByRole('navigation')).getByRole('button', { name: 'Byt vårdenhet' })).toBeInTheDocument()
    expect(within(screen.getByRole('navigation')).getByRole('button', { name: 'Logga ut' })).toBeInTheDocument()
  })

  it('has neither Byt vårdenhet nor Logga ut in either avatar without their links', () => {
    // A standalone user's portal link, so both avatars' menus are rendered and the absence is the entries' own
    testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.PRIVATE_PRACTITIONER_PORTAL })]))
    renderWithTestStore()

    expect(screen.getAllByRole('button', { name: 'Min sida' })).toHaveLength(2)
    expect(screen.queryAllByRole('button', { name: 'Byt vårdenhet' })).toHaveLength(0)
    expect(screen.queryAllByRole('button', { name: 'Logga ut' })).toHaveLength(0)
  })

  it('has the mobile avatar with Logga ut in the nav for a user with no page to link to', () => {
    testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.LOG_OUT })]))
    renderWithTestStore()

    const nav = screen.getByRole('navigation')
    expect(nav).toHaveClass('ids-header-1177-admin-nav--mobile-only')
    expect(within(nav).queryAllByRole('link')).toHaveLength(0)
    expect(within(nav).getByRole('button', { name: /Test Testsson - Läkare/ })).toBeInTheDocument()
    expect(within(nav).getByRole('button', { name: 'Logga ut' })).toBeInTheDocument()
  })

  it('closes the mobile avatar when Byt vårdenhet opens its dialog, and the dialog gives the focus back to its button', async () => {
    testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.CHANGE_UNIT })]))
    renderWithTestStore()
    const nav = screen.getByRole('navigation')
    const mobileAvatar = within(nav).getByRole('button', { name: /Test Testsson - Läkare/ })

    await userEvent.click(mobileAvatar)
    expect(mobileAvatar).toHaveAttribute('aria-expanded', 'true')
    await userEvent.click(within(nav).getByRole('button', { name: 'Byt vårdenhet' }))

    expect(mobileAvatar).toHaveAttribute('aria-expanded', 'false')
    await userEvent.click(within(screen.getByRole('dialog')).getByRole('button', { name: 'Avbryt' }))
    expect(mobileAvatar).toHaveFocus()
  })

  it('gives an integrated user the avatar without a menu, and no mobile menu or mobile avatar', () => {
    const user = fakeUser({ origin: 'DJUPINTEGRATION', name: 'Test Testsson', role: 'Läkare' })
    testStore.dispatch(updateUser(user))
    testStore.dispatch(updateUserResourceLinks([]))
    renderWithTestStore()

    expect(screen.getByText('Test Testsson - Läkare')).toBeInTheDocument()
    expect(screen.getByText(`${user.loggedInCareProvider.unitName} - ${user.loggedInUnit.unitName}`)).toBeInTheDocument()
    expect(screen.queryAllByRole('button', { name: /Test Testsson/ })).toHaveLength(0)
    expect(screen.queryByRole('button', { name: 'Meny' })).not.toBeInTheDocument()
    expect(screen.queryByRole('navigation')).not.toBeInTheDocument()
  })

  // The menu holds the inactive unit's line alone: an avatar with an entry has a menu, an integrated user's too
  it('gives an integrated user at an inactive unit the avatar menu with Inaktiv enhet, and the mobile avatar', () => {
    const unit = fakeUnit({ unitName: 'Inaktiv vårdenhet', isInactive: true })
    testStore.dispatch(
      updateUser(fakeUser({ origin: 'DJUPINTEGRATION', name: 'Test Testsson', role: 'Läkare', loggedInUnit: unit, loggedInCareUnit: unit }))
    )
    testStore.dispatch(updateUserResourceLinks([]))
    renderWithTestStore()

    // The avatar's button and the mobile avatar's in the nav
    expect(screen.getAllByRole('button', { name: /Test Testsson - Läkare/ })).toHaveLength(2)
    expect(within(screen.getByRole('navigation')).getByRole('button', { name: /Test Testsson - Läkare/ })).toBeInTheDocument()
    expect(screen.getAllByText('Inaktiv enhet')).toHaveLength(2)
    expect(screen.queryByRole('button', { name: 'Meny' })).not.toBeInTheDocument()
  })

  it('shows neither the avatar nor Om Webcert nor the account link with no user', () => {
    testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.LOG_OUT })]))
    renderWithTestStore('noUser')

    expect(screen.queryByRole('button', { name: /Test Testsson/ })).not.toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Om Webcert' })).not.toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Logga ut' })).not.toBeInTheDocument()
    expect(screen.queryByRole('link', { name: 'Skapa konto som privatläkare' })).not.toBeInTheDocument()
  })

  it('has the account link to the private practitioner portal and nothing of a logged-in user when logged out', () => {
    // A user with a menu entry, so the avatar, the mobile avatar and the nav would show in the user header
    testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.LOG_OUT })]))
    renderWithTestStore('loggedOut')

    const banner = screen.getByRole('banner')
    const accountLink = within(banner).getByRole('link', { name: 'Skapa konto som privatläkare' })
    expect(accountLink).toHaveAttribute('href', '#ppHostUrl')
    // Kept on mobile: the item has no role of its own, so it is found by IDS's class for an item kept on mobile, as for Om Webcert
    const mobileItem = within(banner).getByText((_, element) => !!element?.classList.contains('ids-header-1177-admin-item--mobile'))
    expect(mobileItem).toContainElement(accountLink)
    expect(within(banner).queryByRole('button', { name: 'Om Webcert' })).not.toBeInTheDocument()
    expect(within(banner).queryByRole('button', { name: /Test Testsson/ })).not.toBeInTheDocument()
    expect(within(banner).queryByText('Test Testsson - Läkare')).not.toBeInTheDocument()
    expect(within(banner).queryByRole('button', { name: 'Meny' })).not.toBeInTheDocument()
    expect(within(banner).queryByRole('navigation')).not.toBeInTheDocument()
  })

  // A standalone user's session has the pages' links on every route, the unit selection's too
  it.each<Variant>(['noUser', 'loggedOut'])('has neither the nav nor the mobile menu in the %s header, whatever the links', (variant) => {
    testStore.dispatch(
      updateUserResourceLinks([
        fakeResourceLink({ type: ResourceLinkType.ACCESS_SEARCH_CREATE_PAGE }),
        fakeResourceLink({ type: ResourceLinkType.ACCESS_QUESTION_LIST }),
      ])
    )
    renderWithTestStore(variant)

    expect(screen.queryByRole('navigation')).not.toBeInTheDocument()
    expect(screen.queryByRole('link', { name: 'Sök / skriv intyg' })).not.toBeInTheDocument()
    expect(screen.queryByRole('link', { name: 'Ej hanterade ärenden' })).not.toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Meny' })).not.toBeInTheDocument()
  })

  it('has neither the missing-subscription nor the fristående warning with no user', () => {
    testStore.dispatch(updateUser(getUserWithMissingSubscription()))
    testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.WARNING_NORMAL_ORIGIN })]))
    renderWithTestStore('noUser')

    expect(screen.queryByText(/^Abonnemang för Webcert saknas/)).not.toBeInTheDocument()
    expect(screen.queryByText(/^Du har loggat in i fristående Webcert/)).not.toBeInTheDocument()
  })

  it('has no account link in the user header', () => {
    renderWithTestStore()

    expect(screen.getByText('Test Testsson - Läkare')).toBeInTheDocument()
    expect(screen.queryByRole('link', { name: 'Skapa konto som privatläkare' })).not.toBeInTheDocument()
  })

  describe('a standalone user who must choose a unit', () => {
    // The backend gives the link to a standalone user who has not chosen a unit; the dialog then opens with no close
    beforeEach(() => {
      const unit = fakeUnit()
      testStore.dispatch(
        updateUser(
          fakeUser({
            origin: 'NORMAL',
            loggedInUnit: unit,
            loggedInCareUnit: unit,
            loggedInCareProvider: unit,
            careProviders: [fakeCareProvider({ id: unit.unitId, careUnits: [fakeCareUnit({ unitName: 'Vårdenheten' })] })],
          })
        )
      )
      testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.CHOOSE_UNIT })]))
    })

    it('gets the unit dialog in the user header', () => {
      renderWithTestStore()

      expect(screen.getByRole('dialog', { name: 'Välj vårdenhet' })).toBeInTheDocument()
    })

    it.each<Variant>(['noUser', 'loggedOut'])('gets no unit dialog in the %s header', (variant) => {
      renderWithTestStore(variant)

      expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
    })
  })
})
