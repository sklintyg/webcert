import { GlobalWindow } from 'happy-dom'
import type { Environment } from 'vitest/environments'
import { populateGlobal } from 'vitest/environments'

// The test environment of vitest.config.ts: happy-dom, with one window per worker instead of one
// per test file.
//
// The suite runs with `isolate: false`, so the test files a worker runs share their modules and the
// store's module graph is loaded once per worker instead of once per file. Libraries such as
// @testing-library's `screen` and user-event take `document` when they are first imported, so with
// shared modules every file must see the same document: the window is created once, and what a
// file leaves in it is cleared when the file ends. src/setupTests.ts resets the application's
// own shared state.

let workerWindow: GlobalWindow | undefined
let originalGlobals: Map<string, unknown>

type Global = typeof globalThis & Record<string, unknown>

// The page's address, which a test's navigation changes: it is put back when a file ends
const url = 'http://localhost:3000'

const happyDomShared: Environment = {
  name: 'happy-dom-shared',
  transformMode: 'web',
  setup(global: Global) {
    if (!workerWindow) {
      workerWindow = new GlobalWindow({
        console: global.console,
        url,
        settings: { disableErrorCapturing: true },
      })
      populateGlobal(global, workerWindow, { bindFunctions: true, additionalKeys: ['Request', 'Response', 'MessagePort', 'fetch'] })
      // Values, not property descriptors: populateGlobal defines the window's globals as accessors
      originalGlobals = new Map(Object.keys(Object.getOwnPropertyDescriptors(global)).map((key) => [key, global[key]]))
    }
    const sharedWindow = workerWindow

    return {
      teardown(global: Global) {
        // The window's timers are not cancelled (happyDOM.abort()): that would strand React's
        // scheduler, which the next file needs; src/setupTests.ts clears the application's own.
        // <head> is kept: styled-components remembers the rules it put there.
        sharedWindow.document.body.innerHTML = ''
        sharedWindow.happyDOM.setURL(url)
        sharedWindow.localStorage.clear()
        sharedWindow.sessionStorage.clear()
        // A global a test replaced without vi.spyOn or vi.stubGlobal, which src/setupTests.ts undoes
        for (const [key, value] of originalGlobals) {
          if (global[key] !== value) {
            try {
              global[key] = value
            } catch {
              // read-only: the test made it so
            }
          }
        }
      },
    }
  },
}

export default happyDomShared
