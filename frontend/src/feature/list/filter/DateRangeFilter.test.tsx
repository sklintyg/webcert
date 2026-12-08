import type { EnhancedStore } from '@reduxjs/toolkit'
import { act, render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { addDays } from 'date-fns'
import { Provider } from 'react-redux'
import { StyleSheetManager } from 'styled-components'
import { vi } from 'vitest'
import { fakeDateRangeFilter } from '../../../faker/list/fakeListFilterConfig'
import { configureApplicationStore } from '../../../store/configureApplicationStore'
import { updateActiveListFilterValue } from '../../../store/list/listActions'
import { listMiddleware } from '../../../store/list/listMiddleware'
import type { ListFilterDateRangeConfig } from '../../../types'
import { ListFilterType } from '../../../types'
import DateRangeFilter from './DateRangeFilter'

let onChange = vi.fn()

const config = fakeDateRangeFilter({ id: 'DATE_RANGE_FILTER' })

let testStore: EnhancedStore

const renderComponent = (rangeConfig: ListFilterDateRangeConfig = config) => {
  render(
    <Provider store={testStore}>
      <DateRangeFilter config={rangeConfig} onChange={onChange} />
    </Provider>
  )
}

const getAllBySelector = (selector: string) => screen.getAllByText(() => true, { selector })

/** The text of a shown, full-width IDS error message: it throws unless the text sits in such a box. */
const shownErrorMessage = (text: string) =>
  screen.getByText(text, { selector: '.ids-error-message.ids-error-message--show.w-full > .ids-error-message__text' })

const inDocumentOrder = (elements: HTMLElement[]) =>
  [...elements].sort((a, b) => (a.compareDocumentPosition(b) & Node.DOCUMENT_POSITION_FOLLOWING ? -1 : 1))

describe('DateRangeFilter', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([listMiddleware])
    testStore.dispatch(updateActiveListFilterValue({ id: config.id, filterValue: { type: ListFilterType.DATE_RANGE, to: '', from: '' } }))
  })

  it("should label each date by the range's title, 4px above its own hint, the hint above the date", () => {
    renderComponent()
    const [fromInput, toInput] = screen.getAllByLabelText(config.title)
    const [fromLabel, toLabel] = screen.getAllByText(config.title)
    const fromHint = screen.getByText('from')
    const toHint = screen.getByText('to')
    const [fromLabelRow, toLabelRow] = getAllBySelector('div.ids-label-wrapper')

    expect(screen.getAllByText(config.title)).toHaveLength(2)
    expect(screen.getAllByRole('textbox')).toEqual([fromInput, toInput])
    expect(fromLabel).toHaveAttribute('for', fromInput.id)
    expect(toLabel).toHaveAttribute('for', toInput.id)
    expect(inDocumentOrder([toInput, toHint, toLabel, fromInput, fromHint, fromLabel])).toEqual([
      fromLabel,
      fromHint,
      fromInput,
      toLabel,
      toHint,
      toInput,
    ])
    expect(fromHint).toHaveClass('ids-subtitle')
    expect(toHint).toHaveClass('ids-subtitle')
    expect(fromLabelRow).toContainElement(fromLabel)
    expect(toLabelRow).toContainElement(toLabel)
    expect(fromLabelRow).toHaveStyle({ marginBottom: '4px' })
    expect(toLabelRow).toHaveStyle({ marginBottom: '4px' })
  })

  // The list page's background is IDS's beige alternative surface, where a field takes IDS's light variant.
  it("should give both date fields IDS's light variant", () => {
    renderComponent()

    const [fromInput, toInput] = screen.getAllByRole('textbox')

    expect(fromInput).toHaveClass('ids-datepicker__input', 'ids-input--light')
    expect(toInput).toHaveClass('ids-datepicker__input', 'ids-input--light')
  })

  it('should let each date field fill its cell, its root a block and its input wrapper growing', () => {
    renderComponent()

    const [fromRoot, toRoot] = getAllBySelector('div:has(> .ids-datepicker)')
    const [fromInputWrapper, toInputWrapper] = getAllBySelector('.ids-datepicker__input-wrapper')

    // happy-dom computes the styles but lays nothing out: the field's 280px width is the browser's to show.
    expect(fromRoot).toHaveStyle({ display: 'block' })
    expect(toRoot).toHaveStyle({ display: 'block' })
    expect(fromInputWrapper).toHaveStyle({ flexGrow: '1' })
    expect(toInputWrapper).toHaveStyle({ flexGrow: '1' })
  })

  it("should name each date by the range's title and describe it by its own hint", () => {
    renderComponent()
    const [fromInput, toInput] = screen.getAllByRole('textbox')

    expect(fromInput).toHaveAccessibleName(config.title)
    expect(fromInput).toHaveAccessibleDescription('from')
    expect(toInput).toHaveAccessibleName(config.title)
    expect(toInput).toHaveAccessibleDescription('to')
  })

  it("should show the range's description once, as a named trigger beside the from date's label", () => {
    renderComponent(fakeDateRangeFilter({ id: config.id, description: 'Range description' }))
    const triggers = screen.getAllByRole('img', { name: 'Range description' })
    const [fromLabelRow] = getAllBySelector('div.ids-label-wrapper')

    expect(triggers).toHaveLength(1)
    expect(fromLabelRow).toContainElement(triggers[0])
    expect(triggers[0]).toHaveAttribute('tabindex', '0')
  })

  // happy-dom resolves no IDS token, so the trigger's colour is read from a sheet of this test's own.
  it("should draw the trigger as IDS's question mark in the interactive colour, not the old image", () => {
    const sheetTarget = document.createElement('div')
    render(
      <StyleSheetManager target={sheetTarget}>
        <Provider store={testStore}>
          <DateRangeFilter config={fakeDateRangeFilter({ id: config.id, description: 'Range description' })} onChange={onChange} />
        </Provider>
      </StyleSheetManager>
    )
    const trigger = screen.getByRole('img', { name: 'Range description' })

    expect(trigger).not.toHaveAttribute('src')
    expect(trigger).toContainHTML('fill="currentColor"')
    expect(sheetTarget).toHaveTextContent('color:var(--ids-color-interactive-text-default)')
  })

  it('should show no tooltip trigger when the range has no description', () => {
    renderComponent(fakeDateRangeFilter({ id: config.id, description: undefined }))

    expect(screen.queryAllByRole('img')).toHaveLength(0)
  })

  describe('Validation', () => {
    beforeEach(() => {
      onChange = vi.fn()
    })

    it('should display future dates validation error', () => {
      testStore.dispatch(
        updateActiveListFilterValue({
          id: config.id,
          filterValue: {
            type: ListFilterType.DATE_RANGE,
            to: '',
            from: addDays(new Date(), 2).toISOString().slice(0, 10),
          },
        })
      )

      renderComponent()

      expect(screen.getByText('Ange ett giltigt datum. Framtida datum ger inga resultat.')).toBeInTheDocument()
    })

    it('should display invalid date period validation error', () => {
      testStore.dispatch(
        updateActiveListFilterValue({
          id: config.id,
          filterValue: { type: ListFilterType.DATE_RANGE, to: '2020-01-01', from: '2020-01-05' },
        })
      )

      renderComponent()

      expect(screen.getByText('Ange ett slutdatum som infaller efter startdatumet.')).toBeInTheDocument()
    })

    it.each([
      {
        error: 'an invalid date period',
        from: '2020-01-05',
        to: '2020-01-01',
        text: 'Ange ett slutdatum som infaller efter startdatumet.',
      },
      {
        error: 'a future from date',
        from: addDays(new Date(), 2).toISOString().slice(0, 10),
        to: '',
        text: 'Ange ett giltigt datum. Framtida datum ger inga resultat.',
      },
      {
        error: 'a future to date',
        from: '',
        to: addDays(new Date(), 2).toISOString().slice(0, 10),
        text: 'Ange ett giltigt datum. Framtida datum ger inga resultat.',
      },
    ])("should show the error for $error as IDS's error message, as wide as its wrapper", ({ from, to, text }) => {
      testStore.dispatch(updateActiveListFilterValue({ id: config.id, filterValue: { type: ListFilterType.DATE_RANGE, to, from } }))

      renderComponent()

      expect(shownErrorMessage(text)).not.toHaveClass('text-error')
    })

    it("should show an invalid date format as IDS's error message", () => {
      testStore.dispatch(
        updateActiveListFilterValue({ id: config.id, filterValue: { type: ListFilterType.DATE_RANGE, to: '', from: '8' } })
      )

      renderComponent()

      expect(shownErrorMessage('Ange giltigt datum i formatet åååå-mm-dd.')).toBeInTheDocument()
    })

    it("should give a date's error message the width of its 17.5rem cell, and span the period's across the range", () => {
      testStore.dispatch(
        updateActiveListFilterValue({
          id: config.id,
          filterValue: { type: ListFilterType.DATE_RANGE, to: '', from: addDays(new Date(), 2).toISOString().slice(0, 10) },
        })
      )
      renderComponent()
      // happy-dom computes rem at its 16px font size: 17.5rem is 280px.
      expect(screen.getByTestId(`${config.id}-${config.from.id}-error-wrapper`)).toHaveStyle({ width: '280px' })

      act(() => {
        testStore.dispatch(
          updateActiveListFilterValue({
            id: config.id,
            filterValue: { type: ListFilterType.DATE_RANGE, to: '2020-01-01', from: '2020-01-05' },
          })
        )
      })
      // The period's wrapper is pinned to both edges of the positioned range, with no width of its own,
      // so it is as wide as the range; happy-dom lays nothing out, so the drawn width is the browser's to show.
      const periodWrapper = screen.getByTestId(`${config.id}-period-error-wrapper`)
      expect(periodWrapper).toHaveStyle({ position: 'absolute', left: '0px', right: '0px' })
      expect(getComputedStyle(periodWrapper).width).toBe('')
      expect(screen.getByTestId(`${config.id}-range`)).toHaveStyle({ position: 'relative' })
      expect(screen.getByTestId(`${config.id}-range`)).toContainElement(periodWrapper)
    })

    it("should describe a date by its hint and, while it shows, its error message, and leave the other date's description", async () => {
      testStore.dispatch(
        updateActiveListFilterValue({
          id: config.id,
          filterValue: { type: ListFilterType.DATE_RANGE, to: '', from: addDays(new Date(), 2).toISOString().slice(0, 10) },
        })
      )
      renderComponent()
      const [fromInput, toInput] = screen.getAllByRole('textbox')

      expect(fromInput).toHaveAccessibleDescription('from Ange ett giltigt datum. Framtida datum ger inga resultat.')
      expect(toInput).toHaveAccessibleDescription('to')

      await userEvent.clear(fromInput)

      expect(fromInput).toHaveAccessibleDescription('from')
      // A reference to the gone message would not change the description, so the attribute is read too.
      expect(fromInput).toHaveAttribute('aria-describedby', screen.getByText('from').id)
    })

    it.each([
      {
        shown: 'the period message on both dates',
        from: '2020-01-05',
        to: '2020-01-01',
        fromDescription: 'from Ange ett slutdatum som infaller efter startdatumet.',
        toDescription: 'to Ange ett slutdatum som infaller efter startdatumet.',
      },
      {
        shown: "a future to date's message on the to date alone",
        from: '',
        to: addDays(new Date(), 2).toISOString().slice(0, 10),
        fromDescription: 'from',
        toDescription: 'to Ange ett giltigt datum. Framtida datum ger inga resultat.',
      },
    ])('should describe $shown', ({ from, to, fromDescription, toDescription }) => {
      testStore.dispatch(updateActiveListFilterValue({ id: config.id, filterValue: { type: ListFilterType.DATE_RANGE, to, from } }))
      renderComponent()
      const [fromInput, toInput] = screen.getAllByRole('textbox')

      expect(fromInput).toHaveAccessibleDescription(fromDescription)
      expect(toInput).toHaveAccessibleDescription(toDescription)
    })

    it('should not call onChange if date is not valid', async () => {
      renderComponent()

      const input = screen.getAllByLabelText(config.title)[0]
      await userEvent.type(input, 'abcd')

      expect(onChange).not.toHaveBeenCalled()
    })

    it('should not call onChange if future date', async () => {
      renderComponent()

      const input = screen.getAllByLabelText(config.title)[0]
      await userEvent.type(input, '3000-01-01')

      expect(onChange).not.toHaveBeenCalled()
    })

    it('should not call onChange for to date if to date is before from date', async () => {
      renderComponent()

      const from = screen.getAllByLabelText(config.title)[0]
      const to = screen.getAllByLabelText(config.title)[1]
      await userEvent.type(from, '2020-02-02')
      await userEvent.type(to, '2020-01-01')

      expect(onChange).toHaveBeenCalledTimes(1)
    })

    it('should call onChange if correct date', async () => {
      renderComponent()

      const from = screen.getAllByLabelText(config.title)[0]
      await userEvent.type(from, '2020-02-02')

      expect(onChange).toHaveBeenCalled()
    })

    it('should call onChange if date returns to empty', async () => {
      renderComponent()

      const [from, to] = screen.getAllByRole('textbox')

      expect(onChange).toHaveBeenCalledTimes(0)

      await userEvent.type(from, '2022-08-18')
      expect(onChange).toHaveBeenCalledTimes(1)
      expect(onChange).toHaveBeenLastCalledWith({ from: '2022-08-18', to: '', type: 'DATE_RANGE' }, 'DATE_RANGE_FILTER')

      await userEvent.clear(from)
      expect(onChange).toHaveBeenCalledTimes(2)
      expect(onChange).toHaveBeenLastCalledWith({ from: '', to: '', type: 'DATE_RANGE' }, 'DATE_RANGE_FILTER')

      await userEvent.type(to, '2022-08-18')
      expect(onChange).toHaveBeenCalledTimes(3)
      expect(onChange).toHaveBeenLastCalledWith({ from: '', to: '2022-08-18', type: 'DATE_RANGE' }, 'DATE_RANGE_FILTER')

      await userEvent.clear(to)
      expect(onChange).toHaveBeenCalledTimes(4)
      expect(onChange).toHaveBeenLastCalledWith({ from: '', to: '', type: 'DATE_RANGE' }, 'DATE_RANGE_FILTER')
    })
  })
})
