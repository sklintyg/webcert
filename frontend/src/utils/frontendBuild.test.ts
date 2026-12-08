import axios from 'axios'
import MockAdapter from 'axios-mock-adapter'
import type { Mock } from 'vitest'
import * as certificateMiddleware from '../store/certificate/certificateMiddleware'
import { installFrontendBuildCheck, reloadIfStale } from './frontendBuild'

const OWN = 'aaaaaaaaaaaaaaaa'
const OTHER = 'bbbbbbbbbbbbbbbb'

let fakeAxios: MockAdapter
let reload: Mock
let uninstall: () => void

/** The meta the frontend's build writes into index.html */
function runningBuild(build: string) {
  const meta = document.createElement('meta')
  meta.name = 'webcert-build'
  meta.content = build
  document.head.appendChild(meta)
}

function answeredBy(build: string, status = 200) {
  fakeAxios.onGet('/api/answer').replyOnce(status, {}, { 'webcert-build': build })
  return axios.get('/api/answer').catch(() => undefined)
}

function preloadError() {
  const event = new Event('vite:preloadError', { cancelable: true })
  window.dispatchEvent(event)
  return event
}

/** A promise and the function that settles it */
function held<T>() {
  let settle!: (value: T) => void
  const promise = new Promise<T>((resolve) => {
    settle = resolve
  })
  return { promise, settle }
}

const settled = () => new Promise((resolve) => setTimeout(resolve, 0))

type FlushResult = ReturnType<typeof certificateMiddleware.flushAutoSave>

describe('frontendBuild', () => {
  beforeEach(() => {
    fakeAxios = new MockAdapter(axios)
    reload = vi.fn()
    uninstall = () => undefined
    vi.spyOn(window, 'location', 'get').mockReturnValue({ ...window.location, reload })
    vi.spyOn(certificateMiddleware, 'flushAutoSave').mockReturnValue(undefined)
  })

  afterEach(() => {
    uninstall()
    fakeAxios.restore()
    document.head.querySelectorAll('meta[name="webcert-build"]').forEach((meta) => meta.remove())
    sessionStorage.clear()
    vi.restoreAllMocks()
  })

  it('reloads at the next route change when an answer names another build', async () => {
    runningBuild(OWN)
    uninstall = installFrontendBuildCheck()

    await answeredBy(OTHER)
    await reloadIfStale()

    expect(reload).toHaveBeenCalledTimes(1)
  })

  it('reloads when an error answer names another build', async () => {
    runningBuild(OWN)
    uninstall = installFrontendBuildCheck()

    await answeredBy(OTHER, 500)
    await reloadIfStale()

    expect(reload).toHaveBeenCalledTimes(1)
  })

  it('does not reload when the answer names its own build', async () => {
    runningBuild(OWN)
    uninstall = installFrontendBuildCheck()

    await answeredBy(OWN)
    await reloadIfStale()

    expect(reload).not.toHaveBeenCalled()
  })

  it('does not reload without a webcert-build meta', async () => {
    uninstall = installFrontendBuildCheck()

    await answeredBy(OTHER)
    await reloadIfStale()

    expect(reload).not.toHaveBeenCalled()
  })

  it('lets the latest answer decide', async () => {
    runningBuild(OWN)
    uninstall = installFrontendBuildCheck()

    await answeredBy(OTHER)
    await answeredBy(OWN)
    await reloadIfStale()

    expect(reload).not.toHaveBeenCalled()
  })

  it('does not flush the autosave while a request is in flight', async () => {
    runningBuild(OWN)
    uninstall = installFrontendBuildCheck()
    await answeredBy(OTHER)
    const flush = vi.spyOn(certificateMiddleware, 'flushAutoSave').mockReturnValue(undefined)
    const open = held<[number]>()
    fakeAxios.onPut('/api/certificate/1').replyOnce(() => open.promise)

    const save = axios.put('/api/certificate/1')
    const reloading = reloadIfStale()
    await settled()
    // A save in flight would make the flushed one be rejected as a duplicate, and its edit lost
    expect(flush).not.toHaveBeenCalled()

    open.settle([200])
    await save
    await reloading
    expect(flush).toHaveBeenCalledTimes(1)
    expect(reload).toHaveBeenCalledTimes(1)
  })

  it('flushes the autosave and waits for the requests in flight before it reloads', async () => {
    runningBuild(OWN)
    uninstall = installFrontendBuildCheck()
    await answeredBy(OTHER)
    const save = held<void>()
    vi.spyOn(certificateMiddleware, 'flushAutoSave').mockReturnValue(save.promise as unknown as FlushResult)
    const first = held<[number]>()
    fakeAxios.onGet('/api/first').replyOnce(() => first.promise)
    const second = held<[number]>()
    fakeAxios.onGet('/api/second').replyOnce(() => second.promise)

    const firstRequest = axios.get('/api/first')
    const reloading = reloadIfStale()
    first.settle([200])
    await firstRequest
    await settled()
    // The request has answered; the flushed save is still pending
    expect(reload).not.toHaveBeenCalled()

    const secondRequest = axios.get('/api/second')
    save.settle()
    await settled()
    // The save has answered; a request is still in flight
    expect(reload).not.toHaveBeenCalled()

    second.settle([200])
    await secondRequest
    await reloading
    expect(reload).toHaveBeenCalledTimes(1)
  })

  it('cancels a pending reload when an answer during the wait names its own build', async () => {
    runningBuild(OWN)
    uninstall = installFrontendBuildCheck()
    await answeredBy(OTHER)
    const open = held<[number, object, Record<string, string>]>()
    fakeAxios.onGet('/api/open').replyOnce(() => open.promise)

    const request = axios.get('/api/open')
    const waiting = reloadIfStale()
    open.settle([200, {}, { 'webcert-build': OWN }])
    await request
    await waiting
    expect(reload).not.toHaveBeenCalled()

    // The cancelled reload does not hold back the next stale route change
    await answeredBy(OTHER)
    await reloadIfStale()
    expect(reload).toHaveBeenCalledTimes(1)
  })

  it('reloads on a failed chunk load and records its build in the session storage', async () => {
    runningBuild(OWN)
    uninstall = installFrontendBuildCheck()

    const event = preloadError()

    expect(event.defaultPrevented).toBe(true)
    expect(sessionStorage.getItem('webcert-build-preload-reloaded')).toBe(OWN)
    await vi.waitFor(() => expect(reload).toHaveBeenCalledTimes(1))
  })

  it('does not reload on a failed chunk load when the session storage records its own build', async () => {
    runningBuild(OWN)
    // A tab that reloaded for a failed chunk starts again on the same build, with only its session storage kept
    sessionStorage.setItem('webcert-build-preload-reloaded', OWN)
    uninstall = installFrontendBuildCheck()

    const event = preloadError()
    await settled()

    expect(event.defaultPrevented).toBe(false)
    expect(reload).not.toHaveBeenCalled()
  })

  it('leaves axios and the window as they were when uninstalled', async () => {
    runningBuild(OWN)
    const installed = installFrontendBuildCheck()
    expect(handlers().filter((handler) => handler !== null)).toHaveLength(2)

    installed()
    const event = preloadError()
    await settled()

    expect(handlers().filter((handler) => handler !== null)).toHaveLength(0)
    expect(event.defaultPrevented).toBe(false)
    expect(reload).not.toHaveBeenCalled()
  })
})

/** The default instance's request and response interceptors; axios keeps an ejected one's slot, as null */
function handlers(): unknown[] {
  const { request, response } = axios.interceptors as unknown as Record<'request' | 'response', { handlers: unknown[] }>
  return [...request.handlers, ...response.handlers]
}
