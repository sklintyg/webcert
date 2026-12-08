import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Provider } from 'react-redux'
import { fakeCertificate, fakeCertificateValidationError, fakeDoubleElement } from '../../../../faker'
import { showValidationErrors, updateCertificate, updateCertificateDataElement } from '../../../../store/certificate/certificateActions'
import { configureApplicationStore } from '../../../../store/configureApplicationStore'
import dispatchHelperMiddleware, { clearDispatchedActions, dispatchedActions } from '../../../../store/test/dispatchHelperMiddleware'
import type { CertificateDataElement, ConfigUeDouble } from '../../../../types'
import { CertificateDataValueType } from '../../../../types'
import { QuestionUeResolve } from '../../Question/QuestionUeResolve'
import { UeDouble } from './UeDouble'

const QUESTION_ID = 'double'

let testStore: EnhancedStore

const fakeQuestion = (value: number | null = null, config: Partial<ConfigUeDouble> = {}): CertificateDataElement =>
  fakeDoubleElement({ id: QUESTION_ID, value: { value }, config: { unitOfMeasurement: 'timmar', maxDecimals: 1, ...config } })[QUESTION_ID]

const renderComponent = (question: CertificateDataElement = fakeQuestion()) => {
  render(
    <Provider store={testStore}>
      <UeDouble question={question} disabled={false} />
    </Provider>
  )
}

const theField = () => screen.getByRole('textbox')

// Each value sent to the store, in order: the number, or null.
const storedValues = () =>
  dispatchedActions
    .filter(updateCertificateDataElement.match)
    .map(({ payload }) => (payload.value?.type === CertificateDataValueType.DOUBLE ? payload.value.value : undefined))

// The IDS wrappers have no role of their own but generic; the unit is hidden from assistive technology.
const elementWithClass = (className: string) =>
  screen.queryAllByRole('generic', { hidden: true }).find((element) => element.classList.contains(className))

describe('UeDouble', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([dispatchHelperMiddleware])
    clearDispatchedActions()
  })

  it.each(['2,5', '2.5'])('takes %s and sends the number 2.5', async (text) => {
    renderComponent()

    await userEvent.type(theField(), text)

    expect(theField()).toHaveValue(text)
    expect(storedValues().at(-1)).toBe(2.5)
  })

  it.each(['a', '-'])('stops %s', async (text) => {
    renderComponent()

    await userEvent.type(theField(), text)

    expect(theField()).toHaveValue('')
    expect(storedValues()).toEqual([])
  })

  it.each(['2,5,', '2,55'])('stops the last character of %s', async (text) => {
    renderComponent()

    await userEvent.type(theField(), text)

    expect(theField()).toHaveValue('2,5')
    expect(storedValues()).toEqual([2, 2, 2.5])
  })

  it('takes 2,55 when maxDecimals is 2', async () => {
    renderComponent(fakeQuestion(null, { maxDecimals: 2 }))

    await userEvent.type(theField(), '2,55')

    expect(theField()).toHaveValue('2,55')
    expect(storedValues().at(-1)).toBe(2.55)
  })

  it('sends 2 for a trailing separator', async () => {
    renderComponent()

    await userEvent.type(theField(), '2,')

    expect(storedValues().at(-1)).toBe(2)
  })

  it('sends null when the field is cleared', async () => {
    renderComponent()
    await userEvent.type(theField(), '2,5')

    await userEvent.clear(theField())

    expect(storedValues().at(-1)).toBeNull()
  })

  it('sends 0 for 0', async () => {
    renderComponent()

    await userEvent.type(theField(), '0')

    expect(storedValues()).toEqual([0])
  })

  it('sends null for a lone separator and empties the field on blur', async () => {
    renderComponent()

    await userEvent.type(theField(), ',')
    expect(storedValues()).toEqual([null])

    await userEvent.tab()

    expect(theField()).toHaveValue('')
    expect(storedValues()).toEqual([null])
  })

  it.each([
    ['2.5', '2,5', 2.5],
    ['2', '2,0', 2],
    ['0', '0,0', 0],
    ['007,50', '7,5', 7.5],
    [',5', '0,5', 0.5],
    ['10000000000000000000000000', '10000000000000000000000000,0', 1e25],
  ])('shows %s as %s on blur and sends nothing more', async (text, shown, value) => {
    renderComponent()
    await userEvent.type(theField(), text)
    const before = storedValues()
    expect(before.at(-1)).toBe(value)

    await userEvent.tab()

    expect(theField()).toHaveValue(shown)
    expect(storedValues()).toEqual(before)
  })

  it.each([
    [2, '2,0'],
    [2.5, '2,5'],
    [0, '0,0'],
    [0.1, '0,1'],
    [1e25, '10000000000000000000000000,0'],
  ])('loads a stored %s as %s', (value, shown) => {
    renderComponent(fakeQuestion(value))

    expect(theField()).toHaveValue(shown)
  })

  it('shows the unit inside the field and names it in the field description', () => {
    renderComponent()

    const unit = elementWithClass('ids-input__unit')
    expect(unit).toHaveTextContent('timmar')
    expect(elementWithClass('ids-input__input-wrapper')).toContainElement(theField())
    expect(elementWithClass('ids-input__input-wrapper')).toContainElement(unit ?? null)
    expect(theField()).toHaveAccessibleDescription('timmar')
  })

  it('shows no unit and describes none when the config has no unit', () => {
    renderComponent(fakeQuestion(null, { unitOfMeasurement: undefined }))

    expect(theField()).not.toHaveAttribute('aria-describedby')
    expect(elementWithClass('ids-input__unit')).toBeUndefined()
    expect(elementWithClass('ids-input--unit')).toBeUndefined()
    expect(elementWithClass('ids-sr-only')).toBeUndefined()
  })

  it('asks for a decimal keyboard', () => {
    renderComponent()

    expect(theField()).toHaveAttribute('inputmode', 'decimal')
  })

  it('shows a validation error from the store', () => {
    const question = {
      ...fakeQuestion(),
      validationErrors: [fakeCertificateValidationError({ id: QUESTION_ID, text: 'Ange ett svar.' })],
    }
    testStore.dispatch(updateCertificate(fakeCertificate({ data: { [QUESTION_ID]: question } })))
    testStore.dispatch(showValidationErrors())

    renderComponent(question)

    expect(screen.getByText('Ange ett svar.')).toBeInTheDocument()
    expect(theField()).toHaveAttribute('aria-invalid', 'true')
  })

  it.each(['213', '12,1', '0'])('shows the interval message when the field is left with %s', async (text) => {
    renderComponent(fakeQuestion(null, { min: 0.1, max: 12 }))
    await userEvent.type(theField(), text)

    await userEvent.tab()

    expect(screen.getByText('Ange ett värde mellan 0,1-12,0.')).toBeInTheDocument()
    expect(theField()).toHaveAttribute('aria-invalid', 'true')
  })

  it('shows no interval message while the value is typed', async () => {
    renderComponent(fakeQuestion(null, { min: 0.1, max: 12 }))

    await userEvent.type(theField(), '213')

    expect(screen.queryByText(/Ange ett värde mellan/)).not.toBeInTheDocument()
    expect(theField()).not.toHaveAttribute('aria-invalid', 'true')
  })

  it.each(['0,1', '12', '5,5'])('shows no interval message when the field is left with %s', async (text) => {
    renderComponent(fakeQuestion(null, { min: 0.1, max: 12 }))
    await userEvent.type(theField(), text)

    await userEvent.tab()

    expect(screen.queryByText(/Ange ett värde mellan/)).not.toBeInTheDocument()
    expect(theField()).not.toHaveAttribute('aria-invalid', 'true')
  })

  it('hides the interval message while the value is corrected and keeps it hidden when the field is left', async () => {
    renderComponent(fakeQuestion(null, { min: 0.1, max: 12 }))
    await userEvent.type(theField(), '213')
    await userEvent.tab()

    await userEvent.clear(theField())
    await userEvent.type(theField(), '300')
    expect(screen.queryByText(/Ange ett värde mellan/)).not.toBeInTheDocument()

    await userEvent.clear(theField())
    await userEvent.type(theField(), '2')
    await userEvent.tab()
    expect(screen.queryByText(/Ange ett värde mellan/)).not.toBeInTheDocument()
  })

  it('shows the interval message for a stored value outside the interval', () => {
    renderComponent(fakeQuestion(213, { min: 0.1, max: 12 }))

    expect(screen.getByText('Ange ett värde mellan 0,1-12,0.')).toBeInTheDocument()
  })

  it('shows the interval message once when the store has it too', async () => {
    const question = {
      ...fakeQuestion(213, { min: 0.1, max: 12 }),
      validationErrors: [fakeCertificateValidationError({ id: QUESTION_ID, text: 'Ange ett värde mellan 0,1-12,0.' })],
    }
    testStore.dispatch(updateCertificate(fakeCertificate({ data: { [QUESTION_ID]: question } })))
    testStore.dispatch(showValidationErrors())

    renderComponent(question)

    expect(screen.getAllByText('Ange ett värde mellan 0,1-12,0.')).toHaveLength(1)
  })

  it('is rendered by QuestionUeResolve for a UE_DOUBLE element', () => {
    const question = fakeQuestion(null, { id: 'double-field' })
    testStore.dispatch(updateCertificate(fakeCertificate({ data: { [QUESTION_ID]: question } })))

    render(
      <Provider store={testStore}>
        <QuestionUeResolve question={question} disabled={false} />
      </Provider>
    )

    expect(theField()).toHaveAttribute('id', 'double-field')
    expect(screen.queryByText(/Cannot find a component/)).not.toBeInTheDocument()
  })
})
