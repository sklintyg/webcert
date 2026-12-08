import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Provider } from 'react-redux'
import { MemoryRouter } from 'react-router-dom'
import { fakeResourceLink, fakeUser } from '../../faker'
import { fakeUserStatistics } from '../../faker/user/fakeUserStatistics'
import { apiMiddleware } from '../../store/api/apiMiddleware'
import { configureApplicationStore } from '../../store/configureApplicationStore'
import { resetListState } from '../../store/list/listActions'
import { resetPatientState } from '../../store/patient/patientActions'
import dispatchHelperMiddleware, { clearDispatchedActions, dispatchedActions } from '../../store/test/dispatchHelperMiddleware'
import { updateUser, updateUserResourceLinks, updateUserStatistics } from '../../store/user/userActions'
import { userMiddleware } from '../../store/user/userMiddleware'
import { ResourceLinkType } from '../../types'
import { WebcertHeaderMobileMenu } from './WebcertHeaderMobileMenu'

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
        <WebcertHeaderMobileMenu />
      </MemoryRouter>
    </Provider>
  )
}

const linkNames = () => screen.getAllByRole('link').map((link) => link.textContent)

// IDS marks the current item by a class on the item that holds its link, which has no role of its own
const activeItem = () => screen.getByText((_, element) => !!element?.classList.contains('ids-mobile-menu-item--active'))

describe('WebcertHeaderMobileMenu', () => {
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

  it('has the links in IDS’s mobile menu, behind its "Meny" button', () => {
    testStore.dispatch(updateUser(fakeUser({ role: 'Läkare' })))
    renderComponent()

    expect(screen.getByRole('button', { name: 'Meny' })).toHaveAttribute('aria-expanded', 'false')
    expect(screen.getByText((_, element) => !!element?.classList.contains('ids-mobile-menu'))).toContainElement(
      screen.getByRole('link', { name: 'Sök / skriv intyg' })
    )
  })

  it('marks the search link current on a certificate, and no other', () => {
    testStore.dispatch(updateUser(fakeUser({ role: 'Läkare' })))
    renderComponent('/certificate/x')

    const searchLink = screen.getByRole('link', { name: 'Sök / skriv intyg' })
    expect(searchLink).toHaveAttribute('aria-current', 'page')
    expect(screen.getAllByRole('link').filter((link) => link.hasAttribute('aria-current'))).toHaveLength(1)
    expect(activeItem()).toContainElement(searchLink)
  })

  it('marks the drafts link current on the drafts list, and no other', () => {
    testStore.dispatch(updateUser(fakeUser({ role: 'Läkare' })))
    renderComponent('/list/draft')

    const draftsLink = screen.getByRole('link', { name: /Ej signerade utkast/ })
    expect(draftsLink).toHaveAttribute('aria-current', 'page')
    expect(screen.getAllByRole('link').filter((link) => link.hasAttribute('aria-current'))).toHaveLength(1)
    expect(activeItem()).toContainElement(draftsLink)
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

    const draftsLink = screen.getByRole('link', { name: /Ej signerade utkast/ })
    expect(draftsLink).toHaveTextContent(/^Ej signerade utkast$/)
    expect(within(draftsLink).queryByText('0')).not.toBeInTheDocument()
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

  it('renders no menu without any link to a page', () => {
    testStore.dispatch(updateUser(fakeUser({ role: 'Läkare' })))
    testStore.dispatch(updateUserResourceLinks([]))
    renderComponent()

    expect(screen.queryByRole('button', { name: 'Meny' })).not.toBeInTheDocument()
  })
})
