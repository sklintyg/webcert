import { act, render, screen } from '@testing-library/react'
import { Provider } from 'react-redux'
import App from './App'
import { fakeUser } from './faker'
import { configureApplicationStore } from './store/configureApplicationStore'
import dispatchHelperMiddleware, { clearDispatchedActions } from './store/test/dispatchHelperMiddleware'
import { updateUser } from './store/user/userActions'
import { utilsMiddleware } from './store/utils/utilsMiddleware'

// App's router reads the location when App's module is loaded, so the location is set before the imports.
vi.hoisted(() => window.history.pushState({}, '', '/welcome'))

afterEach(() => {
  clearDispatchedActions()
})

it('keeps the welcome page mounted when the user arrives with an origin', async () => {
  const store = configureApplicationStore([dispatchHelperMiddleware, utilsMiddleware])

  render(
    <Provider store={store}>
      <App />
    </Provider>
  )
  const mockUser = await screen.findByRole('radio', { name: /Ajla Doktor/ })

  act(() => {
    store.dispatch(updateUser(fakeUser({ origin: 'NORMAL' })))
  })

  // A remount would run the page's fake logout and login again; it shows as a new element.
  expect(await screen.findByRole('radio', { name: /Ajla Doktor/ })).toBe(mockUser)
})
