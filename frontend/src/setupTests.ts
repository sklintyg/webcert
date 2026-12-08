import '@testing-library/jest-dom/vitest'
import { cleanup } from '@testing-library/react'
import type { Action } from 'redux'
import { api } from './store/api'
import { ppApi } from './store/pp/ppApi'
import type { RootState } from './store/reducer'
import { reducer } from './store/reducer'
import store from './store/store'
import { clearDispatchedActions } from './store/test/dispatchHelperMiddleware'

// The test files a worker runs share their modules (`isolate: false` in vitest.config.ts), so the
// singleton store and what a file changes through vi would outlive the file. Each file starts from
// the store's initial state: this action resets every slice.
const RESET_STORE = 'test/resetStore'
store.replaceReducer((state: RootState | undefined, action: Action) => reducer(action.type === RESET_STORE ? undefined : state, action))

// Timers the application starts in a file, such as a middleware's polling, would keep firing into
// the next file. Those started through the global setTimeout and setInterval are cleared when the
// file ends. React's scheduler took its timer functions when React was imported, above, so its
// timers are not among them. vitest.environment.config.ts puts the untracked functions back.
const timeouts = new Set<ReturnType<typeof setTimeout>>()
const intervals = new Set<ReturnType<typeof setInterval>>()
const { setTimeout: untrackedSetTimeout, setInterval: untrackedSetInterval } = globalThis
globalThis.setTimeout = Object.assign((...args: Parameters<typeof setTimeout>) => {
  const timeout = untrackedSetTimeout(...args)
  timeouts.add(timeout)
  return timeout
}, untrackedSetTimeout)
globalThis.setInterval = Object.assign((...args: Parameters<typeof setInterval>) => {
  const interval = untrackedSetInterval(...args)
  intervals.add(interval)
  return interval
}, untrackedSetInterval)

// Add modalRool container for ModalBase containers
beforeEach(() => {
  document.body.innerHTML = `
        <div id="modalRoot"></div>
    `
})

// runs a cleanup after each test case (e.g. clearing the DOM)
afterEach(() => {
  store.dispatch(api.util.resetApiState())
  store.dispatch(ppApi.util.resetApiState())
  cleanup()
})

// runs once after each test file
afterAll(() => {
  timeouts.forEach((timeout) => clearTimeout(timeout))
  intervals.forEach((interval) => clearInterval(interval))
  store.dispatch({ type: RESET_STORE })
  clearDispatchedActions()
  vi.useRealTimers()
  vi.unstubAllGlobals()
  vi.restoreAllMocks()
})
