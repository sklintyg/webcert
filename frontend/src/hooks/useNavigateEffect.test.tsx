import { act, render } from '@testing-library/react'
import { Provider } from 'react-redux'
import { createMemoryRouter, RouterProvider } from 'react-router-dom'
import store from '../store/store'
import * as frontendBuild from '../utils/frontendBuild'
import { useNavigateEffect } from './useNavigateEffect'

function Page() {
  useNavigateEffect()
  return null
}

function routerAt(path: string) {
  const router = createMemoryRouter([{ path: '*', element: <Page /> }], { initialEntries: [path] })
  render(
    <Provider store={store}>
      <RouterProvider router={router} />
    </Provider>
  )
  return router
}

describe('useNavigateEffect', () => {
  beforeEach(() => {
    vi.spyOn(frontendBuild, 'reloadIfStale').mockResolvedValue(undefined)
  })

  afterEach(() => {
    vi.restoreAllMocks()
  })

  it('checks the build on a route change', async () => {
    const router = routerAt('/search')

    await act(() => router.navigate('/certificate/1'))

    expect(frontendBuild.reloadIfStale).toHaveBeenCalledTimes(1)
  })

  it('does not check the build on the first render', () => {
    routerAt('/search')

    expect(frontendBuild.reloadIfStale).not.toHaveBeenCalled()
  })
})
