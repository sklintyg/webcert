import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Provider } from 'react-redux'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { fakeResourceLink, fakeUnit, fakeUser } from '../../faker'
import { apiMiddleware } from '../../store/api/apiMiddleware'
import { configureApplicationStore } from '../../store/configureApplicationStore'
import dispatchHelperMiddleware from '../../store/test/dispatchHelperMiddleware'
import { updateUser, updateUserResourceLinks } from '../../store/user/userActions'
import { userMiddleware } from '../../store/user/userMiddleware'
import { ResourceLinkType } from '../../types'
import WebcertHeaderUser, { useAvatar } from './WebcertHeaderUser'

let testStore: EnhancedStore

// The avatar as the header gives it: the lines of `useAvatar`, with a menu when it has a menu entry
const HeaderAvatar = () => {
  const avatar = useAvatar()
  return avatar ? <WebcertHeaderUser avatar={avatar} hasMenu={avatar.hasMenuEntry} /> : null
}

// The details are entries in the avatar's menu, and the name and role are on the avatar's button, so they are rendered through it
const renderComponent = () => {
  render(
    <Provider store={testStore}>
      <MemoryRouter>
        <HeaderAvatar />
        <Routes>
          <Route path="/edit" element={<p>Edit page</p>} />
          <Route path="*" element={null} />
        </Routes>
      </MemoryRouter>
    </Provider>
  )
}

describe('WebcertUserDetails', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([dispatchHelperMiddleware, apiMiddleware, userMiddleware])
  })

  describe('Normal status', () => {
    it('displays user name and role on same line', () => {
      testStore.dispatch(updateUser(fakeUser({ name: 'Test Testsson', role: 'Läkare' })))
      // A standalone user's logout link: the avatar is a button only when its menu has an entry
      testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.LOG_OUT })]))
      renderComponent()
      expect(screen.getByRole('button', { name: /Test Testsson - Läkare/ })).toBeInTheDocument()
      expect(screen.getByText('Test Testsson - Läkare')).toBeInTheDocument()
    })

    it('displays edit link when enabled', () => {
      testStore.dispatch(updateUser(fakeUser()))
      testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.ACCESS_EDIT_PRIVATE_PRACTITIONER })]))
      renderComponent()
      expect(screen.getByRole('link', { name: /Ändra uppgifter/i })).toHaveAttribute('href', '/edit')
    })

    it('goes to the edit page when the edit link is clicked', async () => {
      testStore.dispatch(updateUser(fakeUser()))
      testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.ACCESS_EDIT_PRIVATE_PRACTITIONER })]))
      renderComponent()
      await userEvent.click(screen.getByRole('link', { name: /Ändra uppgifter/i }))
      expect(screen.getByText('Edit page')).toBeInTheDocument()
    })

    it('does not display edit link when disabled', () => {
      testStore.dispatch(updateUser(fakeUser()))
      // A standalone user's logout link, so the avatar's menu is rendered and the absence is the entry's own
      testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.LOG_OUT })]))
      renderComponent()
      expect(screen.queryByRole('link', { name: /Ändra uppgifter/i })).not.toBeInTheDocument()
    })
  })

  describe('Not authorized status', () => {
    it('shows the name alone on the avatar, and the status in place of the unit', () => {
      testStore.dispatch(updateUser(fakeUser({ name: 'Test Testsson', loggedInUnit: fakeUnit({ unitName: 'Care unit' }) })))
      testStore.dispatch(
        updateUserResourceLinks([
          fakeResourceLink({ type: ResourceLinkType.NOT_AUTHORIZED_PRIVATE_PRACTITIONER }),
          fakeResourceLink({ type: ResourceLinkType.LOG_OUT }),
        ])
      )
      renderComponent()
      const avatar = screen.getByRole('button', { expanded: false })
      expect(within(avatar).getByText('Test Testsson')).toBeInTheDocument()
      expect(within(avatar).getByText('Ej behörig')).toBeInTheDocument()
      expect(avatar).not.toHaveTextContent('Care unit')
      expect(screen.getAllByText('Ej behörig')).toHaveLength(1)
    })

    it('does not display the label without the link', () => {
      testStore.dispatch(updateUser(fakeUser({ name: 'Test Testsson' })))
      // A standalone user's logout link, so the avatar's menu is rendered and the absence is the entry's own
      testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.LOG_OUT })]))
      renderComponent()
      expect(screen.queryByText('Ej behörig')).not.toBeInTheDocument()
    })

    it('displays edit link when enabled', () => {
      testStore.dispatch(updateUser(fakeUser()))
      testStore.dispatch(
        updateUserResourceLinks([
          fakeResourceLink({ type: ResourceLinkType.NOT_AUTHORIZED_PRIVATE_PRACTITIONER }),
          fakeResourceLink({ type: ResourceLinkType.ACCESS_EDIT_PRIVATE_PRACTITIONER }),
        ])
      )
      renderComponent()
      expect(screen.getByText('Ej behörig')).toBeInTheDocument()
      expect(screen.getByRole('link', { name: /Ändra uppgifter/i })).toBeInTheDocument()
    })

    it('does not display edit link when disabled', () => {
      testStore.dispatch(updateUser(fakeUser()))
      testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.NOT_AUTHORIZED_PRIVATE_PRACTITIONER })]))
      renderComponent()
      expect(screen.getByText('Ej behörig')).toBeInTheDocument()
      expect(screen.queryByRole('link', { name: /Ändra uppgifter/i })).not.toBeInTheDocument()
    })
  })

  describe('Not registered status', () => {
    it('shows the name alone on the avatar, and the status in place of the unit', () => {
      testStore.dispatch(updateUser(fakeUser({ name: 'Test Testsson', loggedInUnit: fakeUnit({ unitName: 'Care unit' }) })))
      testStore.dispatch(
        updateUserResourceLinks([
          fakeResourceLink({ type: ResourceLinkType.ACCESS_REGISTER_PRIVATE_PRACTITIONER }),
          fakeResourceLink({ type: ResourceLinkType.LOG_OUT }),
        ])
      )
      renderComponent()
      const avatar = screen.getByRole('button', { expanded: false })
      expect(within(avatar).getByText('Test Testsson')).toBeInTheDocument()
      expect(within(avatar).getByText('Ej registrerad')).toBeInTheDocument()
      expect(avatar).not.toHaveTextContent('Care unit')
      expect(screen.getAllByText('Ej registrerad')).toHaveLength(1)
    })

    it('does not display the label without the link', () => {
      testStore.dispatch(updateUser(fakeUser({ name: 'Test Testsson' })))
      // A standalone user's logout link, so the avatar's menu is rendered and the absence is the entry's own
      testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.LOG_OUT })]))
      renderComponent()
      expect(screen.queryByText('Ej registrerad')).not.toBeInTheDocument()
    })

    it('does not display edit link even when enabled', () => {
      testStore.dispatch(updateUser(fakeUser()))
      testStore.dispatch(
        updateUserResourceLinks([
          fakeResourceLink({ type: ResourceLinkType.ACCESS_REGISTER_PRIVATE_PRACTITIONER }),
          fakeResourceLink({ type: ResourceLinkType.ACCESS_EDIT_PRIVATE_PRACTITIONER }),
        ])
      )
      renderComponent()
      expect(screen.queryByRole('link', { name: /Ändra uppgifter/i })).not.toBeInTheDocument()
    })

    it('does not display edit link when disabled', () => {
      testStore.dispatch(updateUser(fakeUser()))
      testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.ACCESS_REGISTER_PRIVATE_PRACTITIONER })]))
      renderComponent()
      expect(screen.queryByRole('link', { name: /Ändra uppgifter/i })).not.toBeInTheDocument()
    })
  })
})
