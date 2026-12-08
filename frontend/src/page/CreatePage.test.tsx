import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen } from '@testing-library/react'
import { Provider } from 'react-redux'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { fakeListConfig, fakePatient, fakeUser } from '../faker'
import { resetCertificateState, updateShouldRouteAfterDelete } from '../store/certificate/certificateActions'
import { configureApplicationStore } from '../store/configureApplicationStore'
import { updateActiveListConfig, updateActiveListType } from '../store/list/listActions'
import { setPatient } from '../store/patient/patientActions'
import dispatchHelperMiddleware, { clearDispatchedActions, dispatchedActions } from '../store/test/dispatchHelperMiddleware'
import { updateIsLoadingUser, updateUser, updateUserResourceLinks } from '../store/user/userActions'
import { ListType, ResourceLinkType } from '../types'
import { CreatePageWithRedirect } from './CreatePage'

let testStore: EnhancedStore

const renderComponent = (path = '/create') => {
  render(
    <Provider store={testStore}>
      <MemoryRouter initialEntries={[path]}>
        <Routes>
          <Route path="/create/:patientId?" element={<CreatePageWithRedirect />} />
        </Routes>
      </MemoryRouter>
    </Provider>
  )
}

describe('SearchAndCreatePage', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([dispatchHelperMiddleware])

    testStore.dispatch(updateIsLoadingUser(false))
    testStore.dispatch(updateUser(fakeUser()))
    testStore.dispatch(
      updateUserResourceLinks([{ type: ResourceLinkType.ACCESS_SEARCH_CREATE_PAGE, description: '', name: '', body: '', enabled: true }])
    )
  })

  afterEach(() => {
    clearDispatchedActions()
  })

  it('should dispatch resetCertificateState and updateShouldRouteAfterDelete actions on mount', () => {
    renderComponent()
    expect(dispatchedActions.find((action) => resetCertificateState.match(action))).toBeDefined()
    expect(dispatchedActions.find((action) => updateShouldRouteAfterDelete.match(action))).toBeDefined()
  })

  it('should reset state when page is loaded', () => {
    renderComponent()
    expect(dispatchedActions.find((action) => resetCertificateState.match(action))).toBeDefined()
  })

  it('should dispatch resetCertificateState before updateShouldRouteAfterDelete', () => {
    renderComponent()

    const resetCertificateStateIndex = dispatchedActions.findIndex((action) => resetCertificateState.match(action))

    const updateShouldRouteAfterDeleteIndex = dispatchedActions.findIndex((action) => updateShouldRouteAfterDelete.match(action))

    expect(resetCertificateStateIndex).toBeLessThan(updateShouldRouteAfterDeleteIndex)
  })

  it('should show the Skapa intyg list and the previous certificates below it when the patient is loaded', () => {
    const patient = fakePatient()
    testStore.dispatch(setPatient(patient))
    testStore.dispatch(updateActiveListType(ListType.PREVIOUS_CERTIFICATES))
    testStore.dispatch(updateActiveListConfig(fakeListConfig({ secondaryTitle: 'Tidigare intyg' })))

    renderComponent(`/create/${encodeURIComponent(btoa(patient.personId.id))}`)

    const createHeading = screen.getByRole('heading', { level: 2, name: 'Skapa intyg' })
    const previousHeading = screen.getByRole('heading', { level: 2, name: 'Tidigare intyg' })
    expect(createHeading.compareDocumentPosition(previousHeading) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy()
  })
})
