import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Provider } from 'react-redux'
import { MemoryRouter } from 'react-router-dom'
import { fakeResourceLink, fakeUnit, fakeUnitStatistic, fakeUser } from '../../faker'
import { fakeUserStatistics } from '../../faker/user/fakeUserStatistics'
import { apiMiddleware } from '../../store/api/apiMiddleware'
import { configureApplicationStore } from '../../store/configureApplicationStore'
import dispatchHelperMiddleware, { clearDispatchedActions, dispatchedActions } from '../../store/test/dispatchHelperMiddleware'
import { updateIsCareProviderModalOpen, updateUser, updateUserResourceLinks, updateUserStatistics } from '../../store/user/userActions'
import { userMiddleware } from '../../store/user/userMiddleware'
import { ResourceLinkType } from '../../types'
import WebcertHeaderUser, { useAvatar } from './WebcertHeaderUser'

let testStore: EnhancedStore

// The avatar as the header gives it: the lines of `useAvatar`, with a menu when it has a menu entry
const HeaderAvatar = () => {
  const avatar = useAvatar()
  return avatar ? <WebcertHeaderUser avatar={avatar} hasMenu={avatar.hasMenuEntry} /> : null
}

const otherUnitsCount = '17 ej hanterade ärenden och ej signerade utkast på andra vårdenheter'
const inactiveUnitText = 'Enheten är markerad som inaktiv i journalsystemet, vilket innebär att viss funktionalitet ej är tillgänglig.'

// The unit entries are children of the avatar's menu, which also carries the unit line, so they are rendered through it
const renderComponent = () => {
  render(
    <Provider store={testStore}>
      <MemoryRouter>
        <HeaderAvatar />
      </MemoryRouter>
    </Provider>
  )
}

// The count's number is bold, a text node of its own, so the line is matched by its whole text
const byTextContent = (text: string) => (_: string, element: Element | null) => element?.tagName === 'P' && element.textContent === text

const avatarButton = () => screen.getByRole('button', { expanded: false })
// The avatar's root, which IDS gives no role: the inactive unit's class is on it, as jsdom renders no generated content to query
// eslint-disable-next-line testing-library/no-node-access
const avatarRoot = () => avatarButton().closest('.ids-header-1177-admin-avatar')

describe('Webcert header unit', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([dispatchHelperMiddleware, apiMiddleware, userMiddleware])
  })

  afterEach(() => {
    clearDispatchedActions()
  })

  it('should display what care unit the user is logged in to', (): void => {
    testStore.dispatch(updateUser(fakeUser({ loggedInUnit: fakeUnit({ unitName: 'Care unit' }) })))
    renderComponent()

    expect(screen.getByText(/Care unit/i)).toBeInTheDocument()
  })

  it('opens and closes the avatar menu', async () => {
    testStore.dispatch(updateUser(fakeUser()))
    testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.CHANGE_UNIT })]))
    renderComponent()
    const avatar = avatarButton()
    await userEvent.click(avatar)
    expect(avatar).toHaveAttribute('aria-expanded', 'true')
    await userEvent.click(avatar)
    expect(avatar).toHaveAttribute('aria-expanded', 'false')
  })

  it('opens the care provider dialog from the button for changing unit', async () => {
    testStore.dispatch(updateUser(fakeUser()))
    testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.CHANGE_UNIT })]))
    renderComponent()

    await userEvent.click(avatarButton())
    await userEvent.click(screen.getByRole('button', { name: 'Byt vårdenhet' }))

    expect(dispatchedActions).toContainEqual(updateIsCareProviderModalOpen(true))
  })

  it('closes the avatar menu and leaves the focus on the avatar when the button for changing unit acts', async () => {
    testStore.dispatch(updateUser(fakeUser()))
    testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.CHANGE_UNIT })]))
    renderComponent()
    const avatar = avatarButton()

    await userEvent.click(avatar)
    await userEvent.click(screen.getByRole('button', { name: 'Byt vårdenhet' }))

    expect(avatar).toHaveAttribute('aria-expanded', 'false')
    expect(avatar).toHaveFocus()
  })

  it('has no unit entries when no unit is chosen', () => {
    testStore.dispatch(updateUser(fakeUser({ loggedInUnit: fakeUnit({ unitId: '', isInactive: true }) })))
    testStore.dispatch(updateUserStatistics(fakeUserStatistics()))
    // A standalone user's logout link, so the avatar's menu is rendered and the absence is the entry's own
    testStore.dispatch(
      updateUserResourceLinks([
        fakeResourceLink({ type: ResourceLinkType.CHANGE_UNIT }),
        fakeResourceLink({ type: ResourceLinkType.LOG_OUT }),
      ])
    )
    renderComponent()

    expect(screen.queryByRole('button', { name: 'Byt vårdenhet' })).not.toBeInTheDocument()
    expect(screen.queryByText(/ej hanterade ärenden och ej signerade utkast på andra vårdenheter/)).not.toBeInTheDocument()
    expect(screen.queryByText('Inaktiv enhet')).not.toBeInTheDocument()
  })

  it('has no button for changing unit without the link', () => {
    testStore.dispatch(updateUser(fakeUser()))
    // A standalone user's logout link, so the avatar's menu is rendered and the absence is the entry's own
    testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.LOG_OUT })]))
    renderComponent()

    expect(screen.queryByRole('button', { name: 'Byt vårdenhet' })).not.toBeInTheDocument()
  })

  it('should not display care provider name for private practitioner', (): void => {
    const user = fakeUser()
    const careProvider = { ...user.loggedInCareProvider }
    user.role = 'Privatläkare'
    careProvider.unitName = 'Care provider unit'
    user.loggedInCareProvider = careProvider

    testStore.dispatch(updateUser(user))
    renderComponent()

    expect(screen.queryByText(user.loggedInCareProvider.unitName, { exact: false })).not.toBeInTheDocument()
  })

  it('should display care provider name for normal doctor', (): void => {
    const user = fakeUser()
    const careProvider = { ...user.loggedInCareProvider }
    user.role = 'Läkare'
    careProvider.unitName = 'Care provider unit'
    user.loggedInCareProvider = careProvider

    testStore.dispatch(updateUser(user))
    renderComponent()

    expect(screen.getByText(user.loggedInCareProvider.unitName, { exact: false })).toBeInTheDocument()
  })

  describe('Inactive unit', () => {
    it('should not display inactive message for active unit', (): void => {
      testStore.dispatch(updateUser(fakeUser()))
      // A standalone user's logout link, so the avatar's menu is rendered and the absence is the entry's own
      testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.LOG_OUT })]))
      renderComponent()

      expect(screen.queryByText(/Inaktiv enhet/i)).not.toBeInTheDocument()
      expect(screen.queryByText(inactiveUnitText)).not.toBeInTheDocument()
    })

    it('should display inactive message for inactive unit', (): void => {
      testStore.dispatch(updateUser(fakeUser({ loggedInUnit: fakeUnit({ unitName: 'Care unit', isInactive: true }) })))
      renderComponent()

      expect(screen.getByText('Inaktiv enhet')).toBeInTheDocument()
      expect(screen.getByText(inactiveUnitText)).toBeInTheDocument()
    })

    it('marks the unit line on the avatar button as inactive', (): void => {
      testStore.dispatch(updateUser(fakeUser({ loggedInUnit: fakeUnit({ unitName: 'Care unit', isInactive: true }) })))
      renderComponent()

      // The bold "(Inaktiv)" is CSS generated content on this class (index.css)
      expect(avatarRoot()).toHaveClass('wc-avatar--inactive-unit')
      expect(avatarButton()).toHaveTextContent('Care unit')
    })

    it('does not mark the unit line of an active unit', (): void => {
      testStore.dispatch(updateUser(fakeUser({ loggedInUnit: fakeUnit({ unitName: 'Care unit' }) })))
      // A standalone user's logout link, so the avatar is the one with a menu
      testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.LOG_OUT })]))
      renderComponent()

      expect(avatarRoot()).not.toHaveClass('wc-avatar--inactive-unit')
    })
  })

  describe('Statistics', () => {
    it('should show statistics on other units if resource link exists', () => {
      testStore.dispatch(updateUser(fakeUser()))
      testStore.dispatch(
        updateUserStatistics(
          fakeUserStatistics({
            unitStatistics: Object.fromEntries(['1234a', '1234b', '1234c'].map((id) => [id, fakeUnitStatistic()])),
          })
        )
      )
      testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.CHANGE_UNIT })]))

      renderComponent()

      expect(screen.getByText(byTextContent(otherUnitsCount))).toBeInTheDocument()
    })

    it('should not show statistics on other units if there are none', () => {
      testStore.dispatch(updateUser(fakeUser()))
      testStore.dispatch(
        updateUserStatistics(
          fakeUserStatistics({
            totalDraftsAndUnhandledQuestionsOnOtherUnits: 0,
            unitStatistics: {
              '1234a': fakeUnitStatistic(),
              '1234b': fakeUnitStatistic(),
            },
          })
        )
      )
      testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.CHANGE_UNIT })]))

      renderComponent()

      expect(screen.queryByText(/ej hanterade ärenden och ej signerade utkast på andra vårdenheter/)).not.toBeInTheDocument()
    })

    it('should not show statistics on other units without the link for changing unit', () => {
      testStore.dispatch(updateUser(fakeUser()))
      testStore.dispatch(updateUserStatistics(fakeUserStatistics()))
      // A standalone user's logout link, so the avatar's menu is rendered and the absence is the entry's own
      testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.LOG_OUT })]))

      renderComponent()

      expect(screen.queryByText(/ej hanterade ärenden och ej signerade utkast på andra vårdenheter/)).not.toBeInTheDocument()
    })
  })
})
