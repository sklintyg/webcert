import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import axios from 'axios'
import MockAdapter from 'axios-mock-adapter'
import { Provider } from 'react-redux'
import { describe, expect, it, vi } from 'vitest'
import { fakePatient } from '../../../faker'
import { apiSilentGenericError } from '../../../store/api/apiActions'
import { apiMiddleware } from '../../../store/api/apiMiddleware'
import { configureApplicationStore } from '../../../store/configureApplicationStore'
import { throwError } from '../../../store/error/errorActions'
import { ErrorType } from '../../../store/error/errorReducer'
import dispatchHelperMiddleware, { clearDispatchedActions, dispatchedActions } from '../../../store/test/dispatchHelperMiddleware'
import type { CertificateTypeInfoModalData } from '../../../types'
import { CertificateTypeInfoModal } from './CertificateTypeInfoModal'

let testStore: EnhancedStore
let fakeAxios: MockAdapter

const mockModalData: CertificateTypeInfoModalData = {
  title: 'Test Modal Title',
  description: 'Test modal description with some information',
}

const patient = fakePatient()
const certificateType = 'lisjp'
const patientId = patient.personId.id

const renderComponent = (open: boolean, setOpen = vi.fn()) => {
  render(
    <Provider store={testStore}>
      <CertificateTypeInfoModal certificateType={certificateType} patientId={patientId} open={open} setOpen={setOpen} />
    </Provider>
  )
  return { setOpen }
}

describe('CertificateTypeInfoModal', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([dispatchHelperMiddleware, apiMiddleware])
    fakeAxios = new MockAdapter(axios)
    clearDispatchedActions()
  })

  afterEach(() => {
    fakeAxios.restore()
  })

  it('should not render when open is false', () => {
    renderComponent(false)
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
  })

  it('should show loading state when modal opens', () => {
    fakeAxios.onGet(`/api/certificate/type/modal/${certificateType}/${patientId}`).reply(200, mockModalData)
    renderComponent(true)
    expect(screen.getByRole('heading', { name: 'Laddar...' })).toBeInTheDocument()
    expect(screen.getAllByText('Laddar...').length).toBeGreaterThan(0)
  })

  it('should fetch and display modal data when opened', async () => {
    fakeAxios.onGet(`/api/certificate/type/modal/${certificateType}/${patientId}`).reply(200, mockModalData)
    renderComponent(true)

    await waitFor(() => {
      expect(screen.getByText('Test Modal Title')).toBeInTheDocument()
    })

    expect(screen.getByText('Test modal description with some information')).toBeInTheDocument()
  })

  it('should make API call with correct URL parameters', async () => {
    fakeAxios.onGet(`/api/certificate/type/modal/${certificateType}/${patientId}`).reply(200, mockModalData)
    renderComponent(true)

    await waitFor(() => {
      expect(fakeAxios.history.get[0].url).toEqual(`/api/certificate/type/modal/${certificateType}/${patientId}`)
    })
  })

  it('should close modal when close button is clicked', async () => {
    fakeAxios.onGet(`/api/certificate/type/modal/${certificateType}/${patientId}`).reply(200, mockModalData)
    const { setOpen } = renderComponent(true)

    await waitFor(() => {
      expect(screen.getByText('Test Modal Title')).toBeInTheDocument()
    })

    const closeButton = screen.getByRole('button', { name: 'Stäng' })
    await userEvent.click(closeButton)

    expect(setOpen).toHaveBeenCalledWith(false)
  })

  it('should only fetch data once when modal is already loaded', async () => {
    fakeAxios.onGet(`/api/certificate/type/modal/${certificateType}/${patientId}`).reply(200, mockModalData)

    const { rerender } = render(
      <Provider store={testStore}>
        <CertificateTypeInfoModal certificateType={certificateType} patientId={patientId} open setOpen={vi.fn()} />
      </Provider>
    )

    await waitFor(() => {
      expect(screen.getByText('Test Modal Title')).toBeInTheDocument()
    })

    rerender(
      <Provider store={testStore}>
        <CertificateTypeInfoModal certificateType={certificateType} patientId={patientId} open setOpen={vi.fn()} />
      </Provider>
    )

    expect(fakeAxios.history.get.length).toBe(1)
  })

  it('should reset modal data when closed and reopened', async () => {
    fakeAxios.onGet(`/api/certificate/type/modal/${certificateType}/${patientId}`).reply(200, mockModalData)

    const setOpen = vi.fn()
    const { rerender } = render(
      <Provider store={testStore}>
        <CertificateTypeInfoModal certificateType={certificateType} patientId={patientId} open setOpen={setOpen} />
      </Provider>
    )

    await waitFor(() => {
      expect(screen.getByText('Test Modal Title')).toBeInTheDocument()
    })

    const closeButton = screen.getByRole('button', { name: 'Stäng' })
    await userEvent.click(closeButton)

    expect(setOpen).toHaveBeenCalledWith(false)

    rerender(
      <Provider store={testStore}>
        <CertificateTypeInfoModal certificateType={certificateType} patientId={patientId} open={false} setOpen={setOpen} />
      </Provider>
    )

    rerender(
      <Provider store={testStore}>
        <CertificateTypeInfoModal certificateType={certificateType} patientId={patientId} open setOpen={setOpen} />
      </Provider>
    )

    await waitFor(() => {
      expect(fakeAxios.history.get.length).toBe(2)
    })
  })

  it('should display title from API response', async () => {
    const customData = { title: 'Custom Title', description: 'Custom description' }
    fakeAxios.onGet(`/api/certificate/type/modal/${certificateType}/${patientId}`).reply(200, customData)

    renderComponent(true)

    await waitFor(() => {
      expect(screen.getByText('Custom Title')).toBeInTheDocument()
    })
  })

  it('should display description from API response', async () => {
    const customData = { title: 'Title', description: 'This is a custom description with more details' }
    fakeAxios.onGet(`/api/certificate/type/modal/${certificateType}/${patientId}`).reply(200, customData)

    renderComponent(true)

    await waitFor(() => {
      expect(screen.getByText('This is a custom description with more details')).toBeInTheDocument()
    })
  })

  it('should report a failed fetch as a silent error', async () => {
    fakeAxios.onGet(`/api/certificate/type/modal/${certificateType}/${patientId}`).reply(500)

    renderComponent(true)

    await waitFor(() => {
      expect(dispatchedActions.find((action) => throwError.match(action))?.payload.type).toBe(ErrorType.SILENT)
    })
  })

  it('should report only the failed fetch when the modal is reopened while it is pending', async () => {
    let release: (reply: [number]) => void = () => undefined
    fakeAxios.onGet(`/api/certificate/type/modal/${certificateType}/${patientId}`).reply(
      () =>
        new Promise<[number]>((resolve) => {
          release = resolve
        })
    )
    const setOpen = vi.fn()
    const modal = (open: boolean) => (
      <Provider store={testStore}>
        <CertificateTypeInfoModal certificateType={certificateType} patientId={patientId} open={open} setOpen={setOpen} />
      </Provider>
    )

    const { rerender } = render(modal(true))
    await waitFor(() => {
      expect(fakeAxios.history.get).toHaveLength(1)
    })
    rerender(modal(false))
    rerender(modal(true))
    await waitFor(() => {
      expect(dispatchedActions.some((action) => String(action.payload?.message).endsWith('is pending'))).toBe(true)
    })

    release([500])

    await waitFor(() => {
      expect(dispatchedActions.filter((action) => throwError.match(action))).toHaveLength(1)
    })
    expect(dispatchedActions.filter((action) => apiSilentGenericError.match(action))).toHaveLength(1)
  })
})
