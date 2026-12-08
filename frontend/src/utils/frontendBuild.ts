import type { AxiosResponse, InternalAxiosRequestConfig } from 'axios'
import axios, { AxiosHeaders, isAxiosError } from 'axios'
import { flushAutoSave } from '../store/certificate/certificateMiddleware'

/**
 * A tab left open across a deploy keeps running the build it loaded. Every backend answer names the
 * deployed build in its `webcert-build` header (FrontendBuildCacheFilter), and the tab's own is in
 * index.html's `webcert-build` meta: when the latest answer names another, the tab reloads at its
 * next route change, once the draft's pending autosave is flushed and no request is in flight. A
 * lazy chunk that fails to load, as one a deploy removed, reloads the tab the same way, once per
 * tab per build. Without the meta, under the dev server and the tests, it never reloads.
 */

const BUILD_HEADER = 'webcert-build'
const PRELOAD_RELOADED = 'webcert-build-preload-reloaded'

let stale = false
let chunkFailed = false
let reloading = false
let inFlight = 0
let whenIdle: (() => void)[] = []

function ownBuild(): string | null {
  return document.querySelector('meta[name="webcert-build"]')?.getAttribute('content') || null
}

function counted(config: InternalAxiosRequestConfig) {
  inFlight++
  return config
}

/** The latest answer that names a build decides, so that a rolling deploy's old pod cannot strand a tab */
function answered(headers: AxiosResponse['headers'] | undefined) {
  inFlight = Math.max(0, inFlight - 1)
  const build = headers instanceof AxiosHeaders ? headers.get(BUILD_HEADER) : headers?.[BUILD_HEADER]
  const own = ownBuild()
  if (own && typeof build === 'string') {
    stale = build !== own
  }
  if (inFlight === 0) {
    whenIdle.forEach((resolve) => resolve())
    whenIdle = []
  }
}

function idle(): Promise<void> {
  return inFlight === 0 ? Promise.resolve() : new Promise((resolve) => whenIdle.push(resolve))
}

async function reloadWhenSettled() {
  if (reloading) {
    return
  }
  reloading = true
  // A save already in flight would make the flushed one be rejected as a duplicate, and its edit lost
  await idle()
  try {
    await flushAutoSave()
  } catch {
    // The save's own error handling tells the user; the reload goes ahead
  }
  await idle()
  if (stale || chunkFailed) {
    window.location.reload()
  } else {
    reloading = false
  }
}

/** Reloads the tab once it is settled, if the latest backend answer named another build than its own */
export function reloadIfStale(): Promise<void> {
  return stale ? reloadWhenSettled() : Promise.resolve()
}

/** Vite's event for a lazy chunk that failed to load: prevented, it does not throw to the route's error boundary */
function onPreloadError(event: Event) {
  const own = ownBuild()
  if (!own) {
    return
  }
  try {
    if (sessionStorage.getItem(PRELOAD_RELOADED) === own) {
      return
    }
    sessionStorage.setItem(PRELOAD_RELOADED, own)
  } catch {
    // Without storage a chunk that keeps failing would reload the tab in a loop
    return
  }
  event.preventDefault()
  chunkFailed = true
  void reloadWhenSettled()
}

/** Installs the check on the default axios instance and the window; returns what uninstalls it */
export function installFrontendBuildCheck(): () => void {
  const request = axios.interceptors.request.use(counted, undefined, { synchronous: true })
  const response = axios.interceptors.response.use(
    (answer: AxiosResponse) => {
      answered(answer.headers)
      return answer
    },
    (error: unknown) => {
      answered(isAxiosError(error) ? error.response?.headers : undefined)
      return Promise.reject(error)
    }
  )
  window.addEventListener('vite:preloadError', onPreloadError)

  return () => {
    axios.interceptors.request.eject(request)
    axios.interceptors.response.eject(response)
    window.removeEventListener('vite:preloadError', onPreloadError)
    stale = false
    chunkFailed = false
    reloading = false
    inFlight = 0
    whenIdle = []
  }
}
