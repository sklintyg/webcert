import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import type { ComponentProps } from 'react'
import { Provider } from 'react-redux'
import { MemoryRouter } from 'react-router-dom'
import { vi } from 'vitest'
import { configureApplicationStore } from '../../../store/configureApplicationStore'
import { clearError } from '../../../store/error/errorActions'
import { errorMiddleware } from '../../../store/error/errorMiddleware'
import type { ErrorData } from '../../../store/error/errorReducer'
import { ErrorCode, ErrorType } from '../../../store/error/errorReducer'
import dispatchHelperMiddleware, { clearDispatchedActions, dispatchedActions } from '../../../store/test/dispatchHelperMiddleware'
import ErrorModalBase from './ErrorModalBase'

let testStore: EnhancedStore

const CONFIRM_BUTTON_TEXT = 'CONFIRM_BUTTON_TEXT'
const CLOSE_BUTTON_TEXT = 'CLOSE_BUTTON_TEXT'
const CONTENT_TEXT = 'CONTENT_TEXT'
const TITLE = 'TITLE'

const createError = (errorId = '123'): ErrorData => ({
  errorCode: ErrorCode.CONCURRENT_MODIFICATION,
  errorId,
  type: ErrorType.ROUTE,
})

const renderComponent = ({
  children,
  title = TITLE,
  ...props
}: Omit<ComponentProps<typeof ErrorModalBase>, 'title'> & { title?: string }) => {
  render(
    <Provider store={testStore}>
      <MemoryRouter>
        <ErrorModalBase title={title} {...props}>
          {children}
        </ErrorModalBase>
      </MemoryRouter>
    </Provider>
  )
}

describe('ErrorModalBase', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([dispatchHelperMiddleware, errorMiddleware])
  })

  afterEach(() => {
    clearDispatchedActions()
  })

  it('renders without crashing', () => {
    expect(() => renderComponent({ errorData: createError() })).not.toThrow()
  })

  it('shall render its overlay and dialog with IDS dialog classes, which layer above the IDS headers', () => {
    renderComponent({ errorData: createError() })

    expect(screen.getByTestId('error-modal-overlay')).toHaveClass('ids-dialog-overlay')
    expect(screen.getByRole('alertdialog')).toHaveClass('ids-dialog')
  })

  it('shall clear error on overlay click', async () => {
    const expectedErrorId = 'errorid'
    clearDispatchedActions()
    renderComponent({ errorData: createError(expectedErrorId) })

    await userEvent.click(screen.getByTestId('error-modal-overlay'))

    const clearedError = dispatchedActions.find((action) => clearError.match(action))
    expect(clearedError?.payload.errorId).toEqual(expectedErrorId)
  })

  it('shall clear error on Escape', async () => {
    const expectedErrorId = 'errorid'
    clearDispatchedActions()
    renderComponent({ errorData: createError(expectedErrorId), closeButtonText: CLOSE_BUTTON_TEXT })

    screen.getByRole('button', { name: CLOSE_BUTTON_TEXT }).focus()
    await userEvent.keyboard('{Escape}')

    const clearedError = dispatchedActions.find((action) => clearError.match(action))
    expect(clearedError?.payload.errorId).toEqual(expectedErrorId)
  })

  it('shall display confirm button text', () => {
    renderComponent({ errorData: createError(), confirmButtonText: CONFIRM_BUTTON_TEXT })

    expect(screen.getByText(CONFIRM_BUTTON_TEXT)).toBeInTheDocument()
  })

  it('shall display close button text', () => {
    renderComponent({ errorData: createError(), closeButtonText: CLOSE_BUTTON_TEXT })

    expect(screen.getByText(CLOSE_BUTTON_TEXT)).toBeInTheDocument()
  })

  it('shall display errorId', () => {
    const expectedText = 'errorid'
    renderComponent({ errorData: createError(expectedText) })

    expect(screen.getByText(expectedText, { exact: false })).toBeInTheDocument()
  })

  it('shall call onConfirm function when clicking confirm button', async () => {
    const onConfirm = vi.fn()
    const expectedId = 'test'
    renderComponent({ errorData: createError(expectedId), onConfirm, confirmButtonText: CONFIRM_BUTTON_TEXT })

    await userEvent.click(screen.getByText(CONFIRM_BUTTON_TEXT))

    expect(onConfirm).toHaveBeenCalledTimes(1)
  })

  it('shall clear error on close', async () => {
    const expectedErrorId = 'errorid'
    clearDispatchedActions()
    renderComponent({ errorData: createError(expectedErrorId), closeButtonText: CLOSE_BUTTON_TEXT })

    await userEvent.click(screen.getByText(CLOSE_BUTTON_TEXT))

    const clearedError = dispatchedActions.find((action) => clearError.match(action))
    expect(expectedErrorId).toEqual(clearedError?.payload.errorId)
  })

  it('shall place the buttons after the error id', () => {
    renderComponent({ errorData: createError('errorid'), closeButtonText: CLOSE_BUTTON_TEXT, confirmButtonText: CONFIRM_BUTTON_TEXT })

    const errorId = screen.getByText('errorid', { exact: false })

    expect(errorId.compareDocumentPosition(screen.getByRole('button', { name: CLOSE_BUTTON_TEXT }))).toBe(Node.DOCUMENT_POSITION_FOLLOWING)
    expect(errorId.compareDocumentPosition(screen.getByRole('button', { name: CONFIRM_BUTTON_TEXT }))).toBe(
      Node.DOCUMENT_POSITION_FOLLOWING
    )
  })

  it('shall left-align the content and the error id', () => {
    renderComponent({ errorData: createError(), children: CONTENT_TEXT })

    expect(screen.getByText(CONTENT_TEXT)).toHaveClass('ids-dialog__body-content')
    expect(screen.getByText(CONTENT_TEXT)).not.toHaveClass('text-center')
    expect(screen.getByTestId('error-copy-text')).not.toHaveClass('text-center')
  })

  it('shall indent the error id as the dialog body is', () => {
    renderComponent({ errorData: createError() })

    expect(screen.getByTestId('error-modal-error-id')).toHaveClass('ids-pl-1')
  })

  it('shall render the title as the IDS dialog headline, a level 2 heading', () => {
    renderComponent({ errorData: createError() })

    expect(screen.getByRole('heading', { level: 2, name: TITLE })).toHaveClass('ids-dialog__body-headline', 'ids-heading-m')
  })

  it('shall name the dialog by its title and describe it by its content, without the error id', () => {
    renderComponent({ errorData: createError('errorid'), children: <p>{CONTENT_TEXT}</p> })

    expect(screen.getByRole('alertdialog')).toHaveAccessibleName(TITLE)
    expect(screen.getByRole('alertdialog')).toHaveAccessibleDescription(CONTENT_TEXT)
  })
})
