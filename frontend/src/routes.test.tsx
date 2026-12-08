import { render, screen } from '@testing-library/react'
import { Provider } from 'react-redux'
import { createMemoryRouter, RouterProvider } from 'react-router-dom'
import { routes } from './routes'
import { configureApplicationStore } from './store/configureApplicationStore'
import dispatchHelperMiddleware, { clearDispatchedActions } from './store/test/dispatchHelperMiddleware'
import { utilsMiddleware } from './store/utils/utilsMiddleware'

afterEach(() => {
  clearDispatchedActions()
})

describe.each(['/welcome', '/welcome.html'])('%s', (path) => {
  it('renders the welcome page with its mock users', async () => {
    const store = configureApplicationStore([dispatchHelperMiddleware, utilsMiddleware])

    render(
      <Provider store={store}>
        <RouterProvider router={createMemoryRouter(routes, { initialEntries: [path] })} />
      </Provider>
    )

    expect(await screen.findByRole('radio', { name: /Ajla Doktor/ })).toBeInTheDocument()
  })
})
