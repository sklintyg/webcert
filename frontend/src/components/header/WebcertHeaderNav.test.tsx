import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Provider } from 'react-redux'
import { MemoryRouter } from 'react-router-dom'
import { fakeResourceLink, fakeUser } from '../../faker'
import { fakeUserStatistics } from '../../faker/user/fakeUserStatistics'
import { resetListState } from '../../store/list/listActions'
import { resetPatientState } from '../../store/patient/patientActions'
import { apiMiddleware } from '../../store/api/apiMiddleware'
import { configureApplicationStore } from '../../store/configureApplicationStore'
import dispatchHelperMiddleware, { clearDispatchedActions, dispatchedActions } from '../../store/test/dispatchHelperMiddleware'
import { updateUser, updateUserResourceLinks, updateUserStatistics } from '../../store/user/userActions'
import { userMiddleware } from '../../store/user/userMiddleware'
import { ResourceLinkType } from '../../types'
import { WebcertHeaderNav } from './WebcertHeaderNav'

let testStore: EnhancedStore

const accessLinks = [
  ResourceLinkType.ACCESS_SIGNED_CERTIFICATES_LIST,
  ResourceLinkType.ACCESS_DRAFT_LIST,
  ResourceLinkType.ACCESS_QUESTION_LIST,
  ResourceLinkType.ACCESS_SEARCH_CREATE_PAGE,
].map((type) => fakeResourceLink({ type }))

const renderComponent = (path = '/search') => {
  render(
    <Provider store={testStore}>
      <MemoryRouter initialEntries={[path]}>
        <WebcertHeaderNav />
      </MemoryRouter>
    </Provider>
  )
}

const linkNames = () => screen.getAllByRole('link').map((link) => link.textContent)

describe('WebcertHeaderNav', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([dispatchHelperMiddleware, apiMiddleware, userMiddleware])
    testStore.dispatch(updateUserResourceLinks(accessLinks))
  })

  afterEach(() => {
    clearDispatchedActions()
  })

  it('lists a läkare’s links with the search link first', () => {
    testStore.dispatch(updateUser(fakeUser({ role: 'Läkare' })))
    renderComponent()

    expect(linkNames()).toEqual(['Sök / skriv intyg', 'Ej hanterade ärenden', 'Ej signerade utkast', 'Signerade intyg'])
  })

  it('lists a vårdadministratör’s links with the search link last', () => {
    testStore.dispatch(updateUser(fakeUser({ role: 'Vårdadministratör' })))
    renderComponent()

    expect(linkNames()).toEqual(['Ej hanterade ärenden', 'Ej signerade utkast', 'Signerade intyg', 'Sök / skriv intyg'])
  })

  it('shows the navigation with links at every width, not on mobile only', () => {
    testStore.dispatch(updateUser(fakeUser({ role: 'Läkare' })))
    renderComponent()

    expect(screen.getByRole('navigation')).not.toHaveClass('ids-header-1177-admin-nav--mobile-only')
  })

  it('renders no navigation without any link to a page', () => {
    testStore.dispatch(updateUserResourceLinks([]))
    renderComponent()

    expect(screen.queryByRole('navigation')).not.toBeInTheDocument()
  })

  it('marks the search link current on a certificate, and no other', () => {
    testStore.dispatch(updateUser(fakeUser({ role: 'Läkare' })))
    renderComponent('/certificate/x')

    expect(screen.getByRole('link', { name: 'Sök / skriv intyg' })).toHaveAttribute('aria-current', 'page')
    expect(screen.getAllByRole('link').filter((link) => link.hasAttribute('aria-current'))).toHaveLength(1)
  })

  it('marks the drafts link current on the drafts list, and no other', () => {
    testStore.dispatch(updateUser(fakeUser({ role: 'Läkare' })))
    renderComponent('/list/draft')

    expect(screen.getByRole('link', { name: /Ej signerade utkast/ })).toHaveAttribute('aria-current', 'page')
    expect(screen.getAllByRole('link').filter((link) => link.hasAttribute('aria-current'))).toHaveLength(1)
  })

  it('shows the drafts count as an info notification badge inside the drafts link', () => {
    testStore.dispatch(updateUser(fakeUser({ role: 'Läkare' })))
    testStore.dispatch(updateUserStatistics(fakeUserStatistics({ nbrOfDraftsOnSelectedUnit: 3 })))
    renderComponent()

    const draftsLink = screen.getByRole('link', { name: /Ej signerade utkast/ })
    expect(draftsLink).toHaveTextContent('3')
    expect(within(draftsLink).getByText('3')).toHaveClass('ids-notification-badge', 'ids-notification-badge--info')
  })

  it('shows no badge on a link whose count is 0', () => {
    testStore.dispatch(updateUser(fakeUser({ role: 'Läkare' })))
    testStore.dispatch(updateUserStatistics(fakeUserStatistics({ nbrOfDraftsOnSelectedUnit: 0 })))
    renderComponent()

    expect(within(screen.getByRole('link', { name: /Ej signerade utkast/ })).queryByText('0')).not.toBeInTheDocument()
  })

  it('resets the patient and list state when another link is clicked', async () => {
    testStore.dispatch(updateUser(fakeUser({ role: 'Läkare' })))
    renderComponent('/search')
    clearDispatchedActions()

    await userEvent.click(screen.getByRole('link', { name: /Ej signerade utkast/ }))

    expect(dispatchedActions).toContainEqual(resetPatientState())
    expect(dispatchedActions).toContainEqual(resetListState())
  })

  it('keeps the patient and list state when the current link is clicked', async () => {
    testStore.dispatch(updateUser(fakeUser({ role: 'Läkare' })))
    renderComponent('/search')
    clearDispatchedActions()

    await userEvent.click(screen.getByRole('link', { name: 'Sök / skriv intyg' }))

    expect(dispatchedActions).not.toContainEqual(resetPatientState())
    expect(dispatchedActions).not.toContainEqual(resetListState())
  })
})
