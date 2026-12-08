import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Provider } from 'react-redux'
import { fakeCategoryElement, fakeCertificate, fakeCheckboxBooleanElement, fakeCheckboxCodeElement } from '../../../../faker'
import { hideValidationErrors, showValidationErrors, updateCertificate } from '../../../../store/certificate/certificateActions'
import store from '../../../../store/store'
import type { CertificateDataElement } from '../../../../types'
import UeCheckbox from './UeCheckbox'

const CHECKBOX_LABEL_CODE = 'Example Label 0123!'
const CHECKBOX_LABEL_BOOLEAN = 'Another Example Label 0123!'
const questionBoolean: CertificateDataElement = fakeCheckboxBooleanElement({
  id: 'checkbox',
  config: {
    text: '',
    label: CHECKBOX_LABEL_BOOLEAN,
    description: '',
  },
}).checkbox

const questionCode: CertificateDataElement = fakeCheckboxCodeElement({
  id: 'checkbox',
  config: {
    text: '',
    label: CHECKBOX_LABEL_CODE,
    description: '',
  },
}).checkbox

const renderBooleanComponent = () => {
  render(
    <Provider store={store}>
      <UeCheckbox question={questionBoolean} disabled={false} id="checkbox" />
    </Provider>
  )
}

const renderCodeComponent = () => {
  render(
    <Provider store={store}>
      <UeCheckbox question={questionCode} disabled={false} id="checkbox" />
    </Provider>
  )
}

describe('Checkbox component', () => {
  it('renders without crashing', () => {
    expect(() => renderBooleanComponent()).not.toThrow()
    expect(() => renderCodeComponent()).not.toThrow()
  })

  it('sets the label given in question object', () => {
    renderBooleanComponent()
    renderCodeComponent()
    expect(screen.getByText(CHECKBOX_LABEL_BOOLEAN)).toBeInTheDocument()
    expect(screen.getByText(CHECKBOX_LABEL_CODE)).toBeInTheDocument()
  })

  it('allows user to check and uncheck by clicking on boolean checkbox', async () => {
    renderBooleanComponent()
    const checkbox = screen.queryByRole('checkbox')
    expect(checkbox).toBeInTheDocument()
    await expect(checkbox).toBeEnabled()
    await expect(checkbox).not.toBeChecked()
    await userEvent.click(screen.getByRole('checkbox'))
    await expect(checkbox).toBeChecked()
    await userEvent.click(screen.getByRole('checkbox'))
    await expect(checkbox).not.toBeChecked()
    await userEvent.click(screen.getByRole('checkbox'))
    await expect(checkbox).toBeChecked()
  })

  it('allows user to check and uncheck by clicking boolean checkbox label', async () => {
    renderBooleanComponent()
    const checkbox = screen.queryByRole('checkbox')
    expect(checkbox).toBeInTheDocument()
    await expect(checkbox).toBeEnabled()
    await expect(checkbox).not.toBeChecked()
    await userEvent.click(screen.getByText(CHECKBOX_LABEL_BOOLEAN))
    await expect(checkbox).toBeChecked()
    await userEvent.click(screen.getByText(CHECKBOX_LABEL_BOOLEAN))
    await expect(checkbox).not.toBeChecked()
    await userEvent.click(screen.getByText(CHECKBOX_LABEL_BOOLEAN))
    await expect(checkbox).toBeChecked()
  })

  it('allows user to check and uncheck by clicking on code checkbox', async () => {
    renderCodeComponent()
    const checkbox = screen.queryByRole('checkbox')
    expect(checkbox).toBeInTheDocument()
    await expect(checkbox).toBeEnabled()
    await expect(checkbox).not.toBeChecked()
    await userEvent.click(screen.getByRole('checkbox'))
    await expect(checkbox).toBeChecked()
    await userEvent.click(screen.getByRole('checkbox'))
    await expect(checkbox).not.toBeChecked()
    await userEvent.click(screen.getByRole('checkbox'))
    await expect(checkbox).toBeChecked()
  })

  it('allows user to check and uncheck by clicking on code label', async () => {
    renderCodeComponent()
    const checkbox = screen.queryByRole('checkbox')
    expect(checkbox).toBeInTheDocument()
    await expect(checkbox).toBeEnabled()
    await expect(checkbox).not.toBeChecked()
    await userEvent.click(screen.getByText(CHECKBOX_LABEL_CODE))
    await expect(checkbox).toBeChecked()
    await userEvent.click(screen.getByText(CHECKBOX_LABEL_CODE))
    await expect(checkbox).not.toBeChecked()
    await userEvent.click(screen.getByText(CHECKBOX_LABEL_CODE))
    await expect(checkbox).toBeChecked()
  })

  it('gets disabled when value is given', async () => {
    render(
      <Provider store={store}>
        <UeCheckbox question={questionCode} disabled id="checkbox" />
        <UeCheckbox question={questionBoolean} disabled id="checkbox" />
        <UeCheckbox question={questionCode} disabled={false} id="checkbox" />
        <UeCheckbox question={questionBoolean} disabled={false} id="checkbox" />
      </Provider>
    )
    const checkboxes = screen.queryAllByRole('checkbox')
    expect(checkboxes).toHaveLength(4)
    await expect(checkboxes[0]).toBeDisabled()
    await expect(checkboxes[1]).toBeDisabled()
    await expect(checkboxes[2]).toBeEnabled()
    await expect(checkboxes[3]).toBeEnabled()
  })

  describe('when its category has a validation error', () => {
    const { category } = fakeCategoryElement({
      id: 'category',
      validationErrors: [{ id: 'category', category: 'category', field: 'category', type: 'EMPTY', text: 'Besvara minst en av frågorna.' }],
    })
    const question = fakeCheckboxBooleanElement({ id: 'checkbox', parent: 'category', config: { label: CHECKBOX_LABEL_BOOLEAN } }).checkbox

    beforeEach(() => {
      store.dispatch(updateCertificate(fakeCertificate({ data: { category, checkbox: question } })))
    })

    afterEach(() => {
      store.dispatch(hideValidationErrors())
    })

    it('marks a single checkbox as invalid once validation errors are shown', () => {
      store.dispatch(showValidationErrors())
      render(
        <Provider store={store}>
          <UeCheckbox question={question} disabled={false} />
        </Provider>
      )

      expect(screen.getByRole('checkbox', { name: CHECKBOX_LABEL_BOOLEAN })).toBeInvalid()
    })

    it('does not mark a single checkbox as invalid before validation errors are shown', () => {
      render(
        <Provider store={store}>
          <UeCheckbox question={question} disabled={false} />
        </Provider>
      )

      expect(screen.getByRole('checkbox', { name: CHECKBOX_LABEL_BOOLEAN })).toBeValid()
    })

    it('leaves a checkbox in a group to the group', () => {
      store.dispatch(showValidationErrors())
      render(
        <Provider store={store}>
          <UeCheckbox question={question} disabled={false} hasValidationError={false} />
        </Provider>
      )

      expect(screen.getByRole('checkbox', { name: CHECKBOX_LABEL_BOOLEAN })).toBeValid()
    })
  })
})
