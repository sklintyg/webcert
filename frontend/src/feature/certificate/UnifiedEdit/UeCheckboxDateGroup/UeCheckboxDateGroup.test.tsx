import { queryAllByAttribute, render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { format } from 'date-fns'
import { DetachedWindowAPI } from 'happy-dom'
import { Provider } from 'react-redux'
import { vi } from 'vitest'
import { fakeCertificate, fakeCertificateConfig, fakeCertificateValue, fakeCheckboxMultipleDate } from '../../../../faker'
import { hideValidationErrors, showValidationErrors, updateCertificate } from '../../../../store/certificate/certificateActions'
import { getQuestion } from '../../../../store/certificate/certificateSelectors'
import store, { useAppSelector } from '../../../../store/store'
import { CertificateDataValidationType } from '../../../../types'
import UeCheckboxDateGroup from './UeCheckboxDateGroup'

const DATE_CHECKBOXES = [
  {
    id: 'undersokningAvPatienten',
    label: 'min undersökning av patienten',
  },
  {
    id: 'telefonkontaktMedPatienten',
    label: 'min telefonkontakt med patienten',
  },
  {
    id: 'journaluppgifter',
    label: 'journaluppgifter från den',
  },
  {
    id: 'annatGrundForMU',
    label: 'annat',
  },
]

const VALIDATION_ERROR = 'Ange ett svar'
const QUESTION_ID = 'checkbox'

function ComponentTestWrapper({ disabled }: { disabled: boolean }) {
  const state = useAppSelector(getQuestion(QUESTION_ID))
  return state ? <UeCheckboxDateGroup question={state} disabled={disabled} /> : null
}

const renderComponent = (disabled: boolean) => {
  render(
    <Provider store={store}>
      <ComponentTestWrapper disabled={disabled} />
    </Provider>
  )
}

describe('CheckboxDateGroup component', () => {
  beforeEach(() => {
    store.dispatch(
      updateCertificate(
        fakeCertificate({
          data: {
            ...fakeCheckboxMultipleDate({
              id: QUESTION_ID,
              value: { list: [] },
              config: {
                text: '',
                list: DATE_CHECKBOXES,
              },
              validation: [
                {
                  type: CertificateDataValidationType.MANDATORY_VALIDATION,
                  questionId: QUESTION_ID,
                  expression: `!$undersokningAvPatienten && ($telefonkontaktMedPatienten || $journaluppgifter || $annatGrundForMU)`,
                },
              ],
              validationErrors: [{ category: 'category', field: QUESTION_ID, text: VALIDATION_ERROR, id: QUESTION_ID, type: 'type' }],
            }),
          },
        })
      )
    )
  })

  it('renders without crashing', () => {
    expect(() => renderComponent(false)).not.toThrow()
  })

  it('renders all components', () => {
    renderComponent(false)
    expect(screen.getAllByRole('checkbox')).toHaveLength(DATE_CHECKBOXES.length)
    expect(screen.getAllByRole('textbox')).toHaveLength(DATE_CHECKBOXES.length)
    expect(screen.getAllByRole('button')).toHaveLength(DATE_CHECKBOXES.length)
  })

  it('renders all components with correct labels', () => {
    renderComponent(false)
    DATE_CHECKBOXES.forEach((checkboxDate) => {
      expect(screen.getByText(checkboxDate.label)).toBeInTheDocument()
    })
  })

  it('Should disable options past max date', async () => {
    store.dispatch(
      updateCertificate(
        fakeCertificate({
          data: {
            ...fakeCheckboxMultipleDate({
              id: QUESTION_ID,
              config: fakeCertificateConfig.checkboxMultipleDate({
                list: [{ id: 'item', maxDate: '2023-02-17' }],
              }),
              value: fakeCertificateValue.dateList({
                list: [{ id: 'item', date: '2023-02-17' }],
              }),
            }),
          },
        })
      )
    )
    renderComponent(false)

    await userEvent.click(screen.getByLabelText('Öppna kalendern'))

    expect(screen.getAllByLabelText(/Not available .* februari 2023/)).toHaveLength(11)
  })

  describe('disables component correctly', () => {
    it('disables all checkboxes when disabled is set', async () => {
      renderComponent(true)
      const checkboxes = screen.getAllByRole('checkbox')
      checkboxes.forEach(async (checkbox) => {
        expect(checkbox).toBeDisabled()
      })
    })

    it('disables all textboxes when disabled is set', () => {
      renderComponent(true)
      const textboxes = screen.getAllByRole('textbox')
      textboxes.forEach(async (textbox) => {
        expect(textbox).toBeDisabled()
      })
    })

    it('disables all buttons when disabled is set', () => {
      renderComponent(true)
      const buttons = screen.getAllByRole('button')
      buttons.forEach(async (button) => {
        expect(button).toBeDisabled()
      })
    })

    it('does not disable all checkboxes when disabled is not set', () => {
      renderComponent(false)
      const checkboxes = screen.getAllByRole('checkbox')
      checkboxes.forEach(async (checkbox) => {
        expect(checkbox).toBeEnabled()
      })
    })

    it('does not disable all textboxes when disabled is not set', () => {
      renderComponent(false)
      const textboxes = screen.getAllByRole('textbox')
      textboxes.forEach(async (textbox) => {
        expect(textbox).toBeEnabled()
      })
    })

    it('does not disable all buttons when disabled is not set', () => {
      renderComponent(false)
      const buttons = screen.getAllByRole('button')
      buttons.forEach(async (button) => {
        expect(button).toBeEnabled()
      })
    })
  })

  describe('default values', () => {
    it('sets correct default values for all checkboxes', () => {
      renderComponent(true)
      const checkboxes = screen.getAllByRole('checkbox')
      checkboxes.forEach(async (checkbox) => {
        expect(checkbox).not.toBeChecked()
      })
    })

    it('sets correct default values for all textboxes', () => {
      renderComponent(true)
      const textboxes = screen.getAllByRole('textbox')
      textboxes.forEach(async (textbox) => {
        expect(textbox).toHaveValue('')
      })
    })
  })

  describe('input values', () => {
    it('checks checkbox and sets date when user clicks on checkbox', async () => {
      renderComponent(false)
      const checkboxes = screen.getAllByRole('checkbox')
      const textboxes = screen.getAllByRole('textbox')
      await Promise.all(
        checkboxes.map(async (checkbox, index) => {
          await userEvent.click(checkbox)
          expect(checkbox).toBeChecked()
          expect(textboxes[index]).toHaveValue(format(new Date(), 'yyyy-MM-dd'))
        })
      )
    })

    it('checks checkbox and sets date when user clicks on label', async () => {
      renderComponent(false)
      const checkboxes = screen.getAllByRole('checkbox')
      const textboxes = screen.getAllByRole('textbox')
      await Promise.all(
        checkboxes.map(async (checkbox, index) => {
          const label = screen.getByText(DATE_CHECKBOXES[index].label)
          await userEvent.click(label)
          expect(checkbox).toBeChecked()
          expect(textboxes[index]).toHaveValue(format(new Date(), 'yyyy-MM-dd'))
        })
      )
    })

    // TODO: fix broken test
    // eslint-disable-next-line jest/no-disabled-tests
    it.skip('checks checkbox and sets date if user writes date', async () => {
      const inputString = '2020-02-02'
      renderComponent(false)
      const checkboxes = screen.getAllByRole('checkbox')
      const textboxes = screen.getAllByRole('textbox')
      await Promise.all(
        textboxes.map(async (textbox, index) => {
          await userEvent.type(textbox, inputString)
          await waitFor(() => expect(checkboxes[index]).toBeChecked())
          expect(textbox).toHaveValue(inputString)
        })
      )
    })

    it('only checks one checkbox and sets one value when clicking on label', async () => {
      renderComponent(false)
      const checkboxes = screen.getAllByRole('checkbox')
      const textboxes = screen.getAllByRole('textbox')
      const label = screen.getByText(DATE_CHECKBOXES[0].label)
      await userEvent.click(label)
      expect(checkboxes[1]).not.toBeChecked()
      expect(textboxes[1]).toHaveValue('')
      expect(checkboxes[2]).not.toBeChecked()
      expect(textboxes[2]).toHaveValue('')
    })

    it('only checks one checkbox and sets one value when clicking on checkbox', async () => {
      renderComponent(false)
      const checkboxes = screen.getAllByRole('checkbox')
      const textboxes = screen.getAllByRole('textbox')
      await userEvent.click(checkboxes[1])
      expect(checkboxes[0]).not.toBeChecked()
      expect(textboxes[0]).toHaveValue('')
      expect(checkboxes[2]).not.toBeChecked()
      expect(textboxes[2]).toHaveValue('')
    })

    it('only checks one checkbox and sets one value when typing in textbox', async () => {
      renderComponent(false)
      const checkboxes = screen.getAllByRole('checkbox')
      const textboxes = screen.getAllByRole('textbox')
      await userEvent.type(textboxes[2], 'test')
      expect(checkboxes[0]).not.toBeChecked()
      expect(textboxes[0]).toHaveValue('')
      expect(checkboxes[1]).not.toBeChecked()
      expect(textboxes[1]).toHaveValue('')
    })
  })

  it('renders validation message when there is a validation error', () => {
    store.dispatch(showValidationErrors())
    renderComponent(false)
    expect(screen.getByText(VALIDATION_ERROR)).toBeInTheDocument()
  })

  it('does not render validation message if validation messages are hidden', () => {
    store.dispatch(hideValidationErrors())
    renderComponent(false)
    expect(screen.queryByText(VALIDATION_ERROR)).not.toBeInTheDocument()
  })

  describe('layout of the date fields', () => {
    let appStyles: HTMLStyleElement | undefined

    // The window width the CSS media queries see: happy-dom's viewport, which a stubbed innerWidth does not reach.
    const setViewportWidth = (width: number) => {
      if (!('happyDOM' in window) || !(window.happyDOM instanceof DetachedWindowAPI)) throw new Error('Not run in happy-dom')
      window.happyDOM.setViewport({ width })
    }

    const checkboxWrappers = () => queryAllByAttribute('class', document.body, (classes) => classes.split(' ').includes('ids-checkbox'))

    beforeEach(() => {
      // Tailwind's flex-1, which happy-dom does not load, important as all of Tailwind's utilities are in this app.
      appStyles = document.createElement('style')
      appStyles.textContent = '.flex-1 { flex: 1 1 0% !important; }'
      document.head.append(appStyles)
    })

    afterEach(() => {
      appStyles?.remove()
      setViewportWidth(1024) // happy-dom's default
    })

    it('makes every checkbox fill its row at 1279 px', () => {
      setViewportWidth(1279)
      renderComponent(false)

      expect(checkboxWrappers()).toHaveLength(DATE_CHECKBOXES.length)
      for (const checkbox of checkboxWrappers()) {
        expect(checkbox).toHaveStyle({ flexBasis: '100%' })
      }
    })

    it('lets every checkbox share its row with the date field at 1280 px', () => {
      setViewportWidth(1280)
      renderComponent(false)

      expect(checkboxWrappers()).toHaveLength(DATE_CHECKBOXES.length)
      for (const checkbox of checkboxWrappers()) {
        expect(checkbox).toHaveStyle({ flexBasis: '0%' })
      }
    })
  })

  describe('dispatching updated values', () => {
    it('should update question values as expected', async () => {
      vi.useFakeTimers({ shouldAdvanceTime: true }).setSystemTime(new Date('2022-09-15'))

      renderComponent(false)

      await userEvent.click(screen.getByText(DATE_CHECKBOXES[0].label))

      expect(getQuestion(QUESTION_ID)(store.getState())?.value).toMatchObject({
        list: [{ date: '2022-09-15', id: 'undersokningAvPatienten', type: 'DATE' }],
      })

      await userEvent.click(screen.getByText(DATE_CHECKBOXES[1].label))

      expect(getQuestion(QUESTION_ID)(store.getState())?.value).toMatchObject({
        list: [
          { date: '2022-09-15', id: 'undersokningAvPatienten', type: 'DATE' },
          { date: '2022-09-15', id: 'telefonkontaktMedPatienten', type: 'DATE' },
        ],
      })

      await userEvent.click(screen.getByText(DATE_CHECKBOXES[1].label))

      expect(getQuestion(QUESTION_ID)(store.getState())?.value).toMatchObject({
        list: [{ date: '2022-09-15', id: 'undersokningAvPatienten', type: 'DATE' }],
      })
    })
  })
})
