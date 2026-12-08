import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Provider } from 'react-redux'
import { MemoryRouter } from 'react-router-dom'
import { fakeResourceLink, fakeUnit, fakeUser } from '../../faker'
import { apiMiddleware } from '../../store/api/apiMiddleware'
import { configureApplicationStore } from '../../store/configureApplicationStore'
import dispatchHelperMiddleware from '../../store/test/dispatchHelperMiddleware'
import { updateUser, updateUserResourceLinks } from '../../store/user/userActions'
import { userMiddleware } from '../../store/user/userMiddleware'
import { updateConfig } from '../../store/utils/utilsActions'
import { ResourceLinkType } from '../../types'
import WebcertHeaderUser, { useAvatar } from './WebcertHeaderUser'

let testStore: EnhancedStore

// The avatar as the header gives it: the lines of `useAvatar`, with a menu when it has a menu entry
const HeaderAvatar = () => {
  const avatar = useAvatar()
  return avatar ? <WebcertHeaderUser avatar={avatar} hasMenu={avatar.hasMenuEntry} /> : null
}

const getUserPreferences = (approvedTerms: string) => ({ 'wc.vardperson.sekretess.approved': approvedTerms })

const renderComponent = () => {
  render(
    <Provider store={testStore}>
      <MemoryRouter>
        <HeaderAvatar />
      </MemoryRouter>
    </Provider>
  )
}

const avatarButton = () => screen.getByRole('button', { name: /name - role/ })

describe('WebcertHeaderUser', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([dispatchHelperMiddleware, apiMiddleware, userMiddleware])
  })

  it('displays user role', () => {
    testStore.dispatch(updateUser(fakeUser({ role: 'Läkare' })))
    renderComponent()
    expect(screen.getByText(/Läkare/i)).toBeInTheDocument()
  })

  it('displays users name and role', () => {
    testStore.dispatch(updateUser(fakeUser({ role: 'Läkare', name: 'Test Testsson' })))
    renderComponent()
    expect(screen.getByText(/Test Testsson/i)).toBeInTheDocument()
    expect(screen.getByText(/Läkare/i)).toBeInTheDocument()
  })

  it('shows name - role and care giver - unit on the avatar button', () => {
    testStore.dispatch(
      updateUser(
        fakeUser({
          name: 'Test Testsson',
          role: 'Läkare',
          loggedInCareProvider: fakeUnit({ unitName: 'Care provider' }),
          loggedInUnit: fakeUnit({ unitName: 'Care unit' }),
        })
      )
    )
    // A standalone user's logout link: the avatar is a button only when its menu has an entry
    testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.LOG_OUT })]))
    renderComponent()

    const button = screen.getByRole('button', { name: /Test Testsson - Läkare/ })
    expect(button).toHaveTextContent('Care provider - Care unit')
  })

  it('shows a privatläkare as läkare, and the unit without the care giver', () => {
    testStore.dispatch(
      updateUser(
        fakeUser({
          name: 'Test Testsson',
          role: 'Privatläkare',
          loggedInCareProvider: fakeUnit({ unitName: 'Care provider' }),
          loggedInUnit: fakeUnit({ unitName: 'Care unit' }),
        })
      )
    )
    // A standalone user's logout link: the avatar is a button only when its menu has an entry
    testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.LOG_OUT })]))
    renderComponent()

    const button = screen.getByRole('button', { name: /Test Testsson - Läkare/ })
    expect(button).toHaveTextContent('Care unit')
    expect(button).not.toHaveTextContent('Care provider')
  })

  it('shows no unit line when no unit is chosen', () => {
    testStore.dispatch(
      updateUser(
        fakeUser({
          name: 'Test Testsson',
          role: 'Läkare',
          loggedInCareProvider: fakeUnit({ unitId: '', unitName: 'Care provider' }),
          loggedInUnit: fakeUnit({ unitId: '', unitName: 'Care unit' }),
        })
      )
    )
    // A standalone user's logout link: the avatar is a button only when its menu has an entry
    testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.LOG_OUT })]))
    renderComponent()

    const button = screen.getByRole('button', { name: /Test Testsson - Läkare/ })
    expect(button).toHaveTextContent(/^Test Testsson - Läkare$/)
  })

  describe('a user with no entry for the avatar menu', () => {
    const integratedUser = () =>
      fakeUser({
        origin: 'DJUPINTEGRATION',
        name: 'Test Testsson',
        role: 'Läkare',
        loggedInCareProvider: fakeUnit({ unitName: 'Care provider' }),
        loggedInUnit: fakeUnit({ unitName: 'Care unit' }),
      })

    it('shows an integrated user name - role and the unit line, with no menu to open', () => {
      testStore.dispatch(updateUser(integratedUser()))
      renderComponent()

      expect(screen.getByText('Test Testsson - Läkare')).toBeInTheDocument()
      expect(screen.getByText('Care provider - Care unit')).toBeInTheDocument()
      expect(screen.queryByRole('button')).not.toBeInTheDocument()
    })

    it('offers the menu, with "Logga ut", once the user has the logout link', async () => {
      testStore.dispatch(updateUser(integratedUser()))
      testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.LOG_OUT })]))
      renderComponent()

      await userEvent.click(screen.getByRole('button', { name: /Test Testsson - Läkare/ }))

      expect(screen.getByRole('button', { name: /Test Testsson - Läkare/ })).toHaveAttribute('aria-expanded', 'true')
      expect(screen.getByRole('button', { name: 'Logga ut' })).toBeInTheDocument()
    })
  })

  it('should not show protected person link', () => {
    testStore.dispatch(updateUser(fakeUser({ protectedPerson: false })))
    renderComponent()
    expect(screen.queryByText(/Skyddade personuppgifter/i)).not.toBeInTheDocument()
  })

  it('should show protected person modal if approval is not saved in preferences', () => {
    testStore.dispatch(updateUser(fakeUser({ protectedPerson: true })))
    renderComponent()
    expect(screen.getByRole('dialog')).toBeInTheDocument()
    expect(screen.getByText(/Du har skyddade personuppgifter/i)).toBeInTheDocument()
  })

  it('should not show protected person modal if approval is saved in preferences', () => {
    testStore.dispatch(
      updateUser(
        fakeUser({
          protectedPerson: true,
          preferences: getUserPreferences('true'),
        })
      )
    )
    renderComponent()
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
    expect(screen.queryByText(/Du har skyddade personuppgifter/i)).not.toBeInTheDocument()
  })

  it('should show private practitioner portal link', () => {
    testStore.dispatch(updateUser(fakeUser()))
    testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.PRIVATE_PRACTITIONER_PORTAL })]))
    renderComponent()
    expect(screen.getByRole('button', { name: 'Min sida' })).toBeInTheDocument()
  })

  it('opens and closes the avatar menu', async () => {
    testStore.dispatch(updateUser(fakeUser()))
    testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.PRIVATE_PRACTITIONER_PORTAL })]))
    renderComponent()
    await userEvent.click(avatarButton())
    expect(avatarButton()).toHaveAttribute('aria-expanded', 'true')
    await userEvent.click(avatarButton())
    expect(avatarButton()).toHaveAttribute('aria-expanded', 'false')
  })

  it('opens the private practitioner portal in a new window from the menu', async () => {
    const open = vi.spyOn(window, 'open').mockReturnValue(null)
    testStore.dispatch(
      updateConfig({
        version: '',
        banners: [],
        cgiFunktionstjansterIdpUrl: '',
        sakerhetstjanstIdpUrl: '',
        ppHost: 'https://pp.example',
        forwardDraftOrQuestionUrl: '',
        idpConnectUrls: [],
        webcertFrontendApiTimeout: 30000,
      })
    )
    testStore.dispatch(updateUser(fakeUser()))
    testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.PRIVATE_PRACTITIONER_PORTAL })]))
    renderComponent()

    await userEvent.click(avatarButton())
    await userEvent.click(screen.getByRole('button', { name: 'Min sida' }))

    expect(open).toHaveBeenCalledWith(`https://pp.example?from=${window.location.pathname}`, '_blank')
  })

  it('closes the avatar menu and leaves the focus on the avatar when the portal entry acts', async () => {
    vi.spyOn(window, 'open').mockReturnValue(null)
    testStore.dispatch(updateUser(fakeUser()))
    testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.PRIVATE_PRACTITIONER_PORTAL })]))
    renderComponent()
    const avatar = avatarButton()

    await userEvent.click(avatar)
    await userEvent.click(screen.getByRole('button', { name: 'Min sida' }))

    expect(avatar).toHaveAttribute('aria-expanded', 'false')
    expect(avatar).toHaveFocus()
  })

  it('has no portal entry without the link', () => {
    testStore.dispatch(updateUser(fakeUser()))
    // A standalone user's logout link, so the avatar's menu is rendered and the absence is the entry's own
    testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.LOG_OUT })]))
    renderComponent()
    expect(screen.queryByRole('button', { name: 'Min sida' })).not.toBeInTheDocument()
  })
})
