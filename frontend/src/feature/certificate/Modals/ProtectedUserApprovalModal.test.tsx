import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import type { EnhancedStore } from '@reduxjs/toolkit'
import { Provider } from 'react-redux'
import { configureApplicationStore } from '../../../store/configureApplicationStore'
import { throwError } from '../../../store/error/errorActions'
import dispatchHelperMiddleware, { clearDispatchedActions, dispatchedActions } from '../../../store/test/dispatchHelperMiddleware'
import ProtectedUserApprovalModal from './ProtectedUserApprovalModal'

let testStore: EnhancedStore

const renderDefaultComponent = (showModal: boolean) => {
  render(
    <Provider store={testStore}>
      <ProtectedUserApprovalModal showModal={showModal} preferenceKey="KEY" />
    </Provider>
  )
}

beforeEach(() => {
  testStore = configureApplicationStore([dispatchHelperMiddleware])
  clearDispatchedActions()
})

describe('Create certificate from candidate modal', () => {
  it('shall render without crashing', () => {
    expect(() => renderDefaultComponent(true)).not.toThrow()
  })

  it('shall show modal if enabled', () => {
    renderDefaultComponent(true)
    expect(screen.getByRole('dialog')).toBeInTheDocument()
  })

  it('shall not show modal if disabled', () => {
    renderDefaultComponent(false)
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
  })

  it('shall set title for modal', () => {
    renderDefaultComponent(true)
    expect(screen.getByText('Användning av Webcert med skyddade personuppgifter')).toBeInTheDocument()
  })

  it('shall set body for modal', () => {
    renderDefaultComponent(true)
    expect(screen.getByText('Du har skyddade personuppgifter.')).toBeInTheDocument()
  })

  it('shall show checkbox in modal', () => {
    renderDefaultComponent(true)
    expect(screen.getByRole('checkbox')).toBeInTheDocument()
  })

  it('shall disable confirm button if checkbox is unchecked', async () => {
    renderDefaultComponent(true)
    await expect(screen.getByText('Till Webcert')).toBeDisabled()
  })

  it('shall enable confirm button if checkbox is checked', async () => {
    renderDefaultComponent(true)
    await userEvent.click(screen.getByRole('checkbox'))
    await expect(screen.getByText('Till Webcert')).toBeEnabled()
  })

  it('shall dispatch error if cancel button is pressed', async () => {
    renderDefaultComponent(true)
    await userEvent.click(screen.getByText('Avbryt'))
    expect(dispatchedActions.find((action) => throwError.match(action))).toBeDefined()
  })

  it('shall neither close nor dispatch error when clicking outside the modal', async () => {
    renderDefaultComponent(true)
    await userEvent.click(screen.getByTestId('modal-backdrop'))
    expect(screen.getByRole('dialog')).toBeInTheDocument()
    expect(dispatchedActions.find((action) => throwError.match(action))).toBeUndefined()
  })
})
