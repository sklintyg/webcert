import { render, screen } from '@testing-library/react'
import axios from 'axios'
import MockAdapter from 'axios-mock-adapter'
import { Provider } from 'react-redux'
import { createMemoryRouter, RouterProvider } from 'react-router-dom'
import { vi } from 'vitest'
import { fakeResourceLink, fakeUser } from '../../../faker'
import * as useLogoutModule from '../../../hooks/useLogout'
import { resetForm as resetStep01Form, updateField as updateStep01Field } from '../../../store/pp/ppStep01ReducerSlice'
import store from '../../../store/store'
import { updateIsLoadingUser, updateUser, updateUserResourceLinks } from '../../../store/user/userActions'
import { ResourceLinkType } from '../../../types'
import { PPLayout } from './PPLayout'

let fakeAxios: MockAdapter

// CommonLayout's content, where the header's skip link lands: a div, whose role is generic.
const content = () => screen.getAllByRole('generic').find((element) => element.id === 'content')

const renderLayout = (initialEntry: string) => {
  const router = createMemoryRouter(
    [
      {
        path: '/register',
        element: <PPLayout />,
        children: [
          { index: true, element: <p>Startsidan</p> },
          { path: 'step-1', element: <p>Steg 1</p> },
          { path: 'step-2', element: <p>Steg 2</p> },
        ],
      },
    ],
    { initialEntries: [initialEntry] }
  )
  render(
    <Provider store={store}>
      <RouterProvider router={router} />
    </Provider>
  )
}

describe('PPLayout', () => {
  beforeEach(() => {
    fakeAxios = new MockAdapter(axios)
    fakeAxios.onGet('/api/private-practitioner/hospInformation').reply(200, {})
    // A spy, not vi.mock: a module mock would outlive this file where test files share modules
    vi.spyOn(useLogoutModule, 'useLogout').mockReturnValue({ logout: vi.fn(), link: undefined })
    store.dispatch(updateUser(fakeUser()))
    store.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.ACCESS_REGISTER_PRIVATE_PRACTITIONER })]))
    store.dispatch(updateIsLoadingUser(false))
    // Step 2 sends the user back to step 1 without step 1's data.
    store.dispatch(updateStep01Field({ field: 'careUnitName', value: 'Vårdcentralen' }))
  })

  afterEach(() => {
    fakeAxios.reset()
    store.dispatch(resetStep01Form())
  })

  it("shows step 1's title as the page's own heading, in the content", async () => {
    renderLayout('/register/step-1')

    const title = await screen.findByRole('heading', { level: 1, name: 'Skapa konto: Steg 1 av 4' })
    expect(title).toHaveClass('ids-heading-l')
    expect(content()).toContainElement(title)
  })

  it("shows step 2's title as the page's own heading, in the content", async () => {
    renderLayout('/register/step-2')

    const title = await screen.findByRole('heading', { level: 1, name: 'Skapa konto: Steg 2 av 4' })
    expect(content()).toContainElement(title)
  })

  it('shows no step title on the start page', async () => {
    renderLayout('/register')

    expect(await screen.findByText('Startsidan')).toBeInTheDocument()
    expect(screen.queryByRole('heading', { name: /Skapa konto: Steg/ })).not.toBeInTheDocument()
  })
})
