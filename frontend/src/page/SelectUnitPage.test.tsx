import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen, within } from '@testing-library/react'
import { Provider } from 'react-redux'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { fakeCareProvider, fakeCareUnit, fakeResourceLink, fakeUser } from '../faker'
import { configureApplicationStore } from '../store/configureApplicationStore'
import dispatchHelperMiddleware, { clearDispatchedActions } from '../store/test/dispatchHelperMiddleware'
import { updateUser, updateUserResourceLinks } from '../store/user/userActions'
import { ResourceLinkType } from '../types'
import { SelectUnitPage } from './SelectUnitPage'

let testStore: EnhancedStore

const renderComponent = () => {
  render(
    <Provider store={testStore}>
      <MemoryRouter initialEntries={['/certificate/certificate-id/launch-unit-selection']}>
        <Routes>
          <Route path="/certificate/:certificateId/launch-unit-selection" element={<SelectUnitPage />} />
        </Routes>
      </MemoryRouter>
    </Provider>
  )
}

describe('SelectUnitPage', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([dispatchHelperMiddleware])
    // An integrated user launched without a unit: no unit chosen and no link
    testStore.dispatch(
      updateUser(
        fakeUser({
          origin: 'DJUPINTEGRATION',
          name: 'Test Testsson',
          loggedInUnit: {},
          loggedInCareUnit: {},
          loggedInCareProvider: {},
          careProviders: [
            fakeCareProvider({ name: 'Vårdgivaren', careUnits: [fakeCareUnit({ unitId: 'unit-id', unitName: 'Vårdenheten' })] }),
          ],
        })
      )
    )
    testStore.dispatch(updateUserResourceLinks([]))
  })

  afterEach(() => {
    clearDispatchedActions()
  })

  it('has the IDS header without a user, and not the old logo, above the unit dialog', () => {
    renderComponent()

    const banner = screen.getByRole('banner')
    expect(within(banner).getByText('Webcert')).toBeInTheDocument()
    expect(within(banner).getByRole('link', { name: 'Till sidans huvudinnehåll' })).toHaveAttribute('href', '#content')
    expect(within(banner).queryByText(/Test Testsson/)).not.toBeInTheDocument()
    expect(screen.queryByRole('img', { name: 'Logo Webcert' })).not.toBeInTheDocument()
    expect(screen.getByText('Välj vårdenhet')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Vårdenheten' })).toHaveAttribute('href', '/visa/intyg/certificate-id/resume?enhet=unit-id')
  })

  // A user whose session holds the pages' links, as a standalone user's does
  it('has no tabs in the header for a user with the pages’ links', () => {
    testStore.dispatch(
      updateUserResourceLinks([
        fakeResourceLink({ type: ResourceLinkType.ACCESS_SEARCH_CREATE_PAGE }),
        fakeResourceLink({ type: ResourceLinkType.ACCESS_QUESTION_LIST }),
      ])
    )
    renderComponent()

    expect(screen.queryByRole('navigation')).not.toBeInTheDocument()
    expect(screen.queryByRole('link', { name: 'Sök / skriv intyg' })).not.toBeInTheDocument()
    expect(screen.queryByRole('link', { name: 'Ej hanterade ärenden' })).not.toBeInTheDocument()
  })
})
