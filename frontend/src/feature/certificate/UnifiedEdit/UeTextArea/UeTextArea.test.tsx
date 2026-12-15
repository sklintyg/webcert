import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import type { ComponentProps } from 'react'
import { Provider } from 'react-redux'
import { showValidationErrors, updateCertificate } from '../../../../store/certificate/certificateActions'
import { certificateMiddleware } from '../../../../store/certificate/certificateMiddleware'
import { configureApplicationStore } from '../../../../store/configureApplicationStore'
import UeTextArea from './UeTextArea'
import {
  fakeCategoryElement,
  fakeCertificate,
  fakeCertificateValidationError,
  fakeTextAreaElement,
  fakeTextValidation,
} from '../../../../faker'

let testStore: EnhancedStore
let modalRoot: HTMLDivElement

const renderDefaultComponent = (props: ComponentProps<typeof UeTextArea>) => {
  render(
    <Provider store={testStore}>
      <UeTextArea {...props} />
    </Provider>
  )
}

describe('UeTextArea', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([certificateMiddleware])
    modalRoot = document.createElement('div')
    modalRoot.setAttribute('id', 'modalRoot')
    document.body.appendChild(modalRoot)
  })

  afterEach(() => {
    document.body.removeChild(modalRoot)
  })

  it('renders a textarea which has correct value after typing in it', async () => {
    const mockQuestion = fakeTextAreaElement({ id: '1', value: { text: null } })['1']

    renderDefaultComponent({ question: mockQuestion, disabled: false })

    const input = screen.getByRole('textbox')
    await userEvent.type(input, 'Hello, World!')
    await expect(input).toHaveValue('Hello, World!')
    // TODO: Perhaps this will work if we update our testing packages. Can't break to new lines currently
    //   userEvent.type(input, 'Hello,{enter}World!')
    //   expect(input).toHaveValue('Hello,\nWorld!')
  })

  it("names the textarea by the question's label", () => {
    const mockQuestion = fakeTextAreaElement({ id: '1', config: { label: 'Beskriv funktionsnedsättningen' }, value: { text: null } })['1']

    renderDefaultComponent({ question: mockQuestion, disabled: false })

    expect(screen.getByRole('textbox', { name: 'Beskriv funktionsnedsättningen' })).toBeInTheDocument()
  })

  it('renders no label when the question has none', () => {
    const mockQuestion = fakeTextAreaElement({ id: '1', value: { text: null } })['1']

    renderDefaultComponent({ question: mockQuestion, disabled: false })

    expect(screen.getByRole('textbox')).not.toHaveAccessibleName()
  })

  it('should show character counter if text validation is set', () => {
    const mockQuestion = fakeTextAreaElement({
      id: '1',
      value: { text: null },
      validation: [
        fakeTextValidation({
          questionId: 'id',
          limit: 100,
        }),
      ],
    })['1']
    renderDefaultComponent({ question: mockQuestion, disabled: false })
    expect(screen.getByText('0 av 100 tecken', { exact: false })).toBeInTheDocument()
  })

  it('should remove unsupported characters and show the warning InfoBox', async () => {
    const mockQuestion = fakeTextAreaElement({ id: '1', value: { text: null } })['1']
    renderDefaultComponent({ question: mockQuestion, disabled: false })

    const input = screen.getByRole('textbox')
    await userEvent.type(input, 'Hello 😀')

    expect(screen.getByText(/Tecken som inte stöds/, { exact: false })).toBeInTheDocument()
  })

  it('should hide the warning InfoBox when the field is cleared', async () => {
    const mockQuestion = fakeTextAreaElement({ id: '1', value: { text: null } })['1']
    renderDefaultComponent({ question: mockQuestion, disabled: false })

    const input = screen.getByRole('textbox')
    await userEvent.type(input, 'Hello 😀')
    expect(screen.getByText(/Tecken som inte stöds/, { exact: false })).toBeInTheDocument()

    await userEvent.clear(input)
    expect(screen.queryByText(/Tecken som inte stöds/, { exact: false })).not.toBeInTheDocument()
  })

  it('should show warning and display sanitized text when prefilled with unsupported characters', () => {
    const prefillQuestion = fakeTextAreaElement({ id: '1', value: { text: 'Prefill 😀' } })['1']
    renderDefaultComponent({ question: prefillQuestion, disabled: false })

    expect(screen.getByRole('textbox')).toHaveValue('Prefill ')
    expect(screen.getByText(/Tecken som inte stöds/, { exact: false })).toBeInTheDocument()
  })

  // FK7801's "Funktionsnedsättningar": the category's "at least one" error reaches each of its
  // questions with no text, so the textarea is invalid and its message shows under the category only.
  it("marks the textarea invalid, with no message box, when its category's error is shown", () => {
    const category = fakeCategoryElement({
      id: 'category',
      validationErrors: [
        fakeCertificateValidationError({ id: 'category', category: 'category', text: 'Beskriv minst en funktionsnedsättning.' }),
      ],
    })['category']
    const question = fakeTextAreaElement({ id: '1', parent: category.id, value: { text: null } })['1']
    testStore.dispatch(updateCertificate(fakeCertificate({ data: { [category.id]: category, [question.id]: question } })))
    testStore.dispatch(showValidationErrors())

    renderDefaultComponent({ question, disabled: false })

    expect(screen.getByRole('textbox')).toHaveAttribute('aria-invalid', 'true')
    expect(screen.queryAllByRole('generic').filter((element) => element.classList.contains('ids-error-message'))).toHaveLength(0)
  })

  it('should not show warning when prefilled with clean text', () => {
    const cleanQuestion = fakeTextAreaElement({ id: '1', value: { text: 'Clean åäö' } })['1']
    renderDefaultComponent({ question: cleanQuestion, disabled: false })

    expect(screen.getByRole('textbox')).toHaveValue('Clean åäö')
    expect(screen.queryByText(/Tecken som inte stöds/, { exact: false })).not.toBeInTheDocument()
  })
})
