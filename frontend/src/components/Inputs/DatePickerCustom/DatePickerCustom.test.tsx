import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import type { ComponentProps } from 'react'
import { vi } from 'vitest'
import DatePickerCustom from './DatePickerCustom'

const renderDatePicker = (props: Partial<ComponentProps<typeof DatePickerCustom>> = {}) =>
  render(
    <DatePickerCustom
      id="startdatum"
      label="Startdatum"
      setDate={vi.fn()}
      inputString="1974-04-01"
      textInputOnChange={vi.fn()}
      displayValidationErrorOutline={false}
      {...props}
    />
  )

const theInput = () => screen.getByRole('textbox', { name: 'Startdatum' })
const theTrigger = () => screen.getByRole('button', { name: 'Öppna kalendern' })

// The IDS wrappers and the trigger's glyph have no role of their own but generic; the glyph is hidden.
const wrapperWithClass = (className: string) => {
  const wrapper = screen.getAllByRole('generic', { hidden: true }).find((element) => element.classList.contains(className))
  if (!wrapper) throw new Error(`no element with the class ${className}`)
  return wrapper
}

const classesOfTheField = (root: HTMLElement) =>
  [
    root,
    ...within(root).getAllByRole('generic', { hidden: true }),
    ...within(root).getAllByRole('textbox'),
    ...within(root).getAllByRole('button'),
    within(root).getByText('Startdatum'),
  ].flatMap((element) => Array.from(element.classList))

describe('DatePickerCustom', () => {
  it('Should disable options past max date', async () => {
    renderDatePicker({ max: '1974-04-06' })

    await userEvent.click(theTrigger())

    // 7–30 April, and 1–12 May: the fifth week's 1–5 May and the sixth week the calendar now shows.
    expect(screen.getAllByLabelText(/Not available .* 1974/)).toHaveLength(36)
  })

  it('renders the IDS date field, its input and trigger inside the input wrapper, with no inera-core-css or literal class when the caller adds none', () => {
    renderDatePicker()
    const root = wrapperWithClass('ids-datepicker')
    const inputWrapper = wrapperWithClass('ids-datepicker__input-wrapper')

    expect(theInput()).toHaveClass('ids-datepicker__input')
    expect(inputWrapper).toContainElement(theInput())
    expect(inputWrapper).toContainElement(theTrigger())
    expect(root).toContainElement(inputWrapper)
    expect(classesOfTheField(root).filter((name) => /^(ic|iu)-/.test(name) || name === '+' || name === 'undefined')).toEqual([])
  })

  it('marks the field, its input and its trigger invalid when the validation error outline is shown', () => {
    renderDatePicker({ displayValidationErrorOutline: true })

    expect(wrapperWithClass('ids-datepicker')).toHaveClass('ids-datepicker--invalid')
    expect(theInput()).toHaveAttribute('aria-invalid', 'true')
    expect(theInput()).toHaveClass('error')
    expect(theTrigger()).toHaveClass('error')
  })

  it('leaves the invalid marks out when the validation error outline is not shown', () => {
    renderDatePicker({ displayValidationErrorOutline: false })

    expect(wrapperWithClass('ids-datepicker')).not.toHaveClass('ids-datepicker--invalid')
    expect(theInput()).not.toHaveAttribute('aria-invalid')
    expect(theInput()).not.toHaveClass('error')
    expect(theTrigger()).not.toHaveClass('error')
  })

  it('renders the calendar trigger as the IDS trigger button with a hidden glyph and no image', () => {
    renderDatePicker()
    const trigger = theTrigger()

    const icon = wrapperWithClass('ids-datepicker__trigger-icon')

    expect(trigger).toHaveClass('ids-datepicker__trigger')
    expect(trigger).toHaveAttribute('type', 'button')
    expect(trigger).toContainElement(icon)
    expect(icon).toHaveAttribute('aria-hidden', 'true')
    expect(within(trigger).queryByRole('img', { hidden: true })).not.toBeInTheDocument()
  })

  it('opens the calendar inside the scope class its stylesheet styles', async () => {
    renderDatePicker()

    await userEvent.click(theTrigger())

    expect(wrapperWithClass('wc-datepicker')).toHaveClass('react-datepicker')
  })

  it('closes the calendar and reports the date when a day is clicked', async () => {
    const setDate = vi.fn()
    renderDatePicker({ setDate })

    await userEvent.click(theTrigger())
    await userEvent.click(screen.getByLabelText(/ 15 april 1974$/))

    expect(
      screen.queryAllByRole('generic', { hidden: true }).filter((element) => element.classList.contains('wc-datepicker'))
    ).toHaveLength(0)
    expect(setDate).toHaveBeenCalledExactlyOnceWith('1974-04-15')
  })

  // A calendar opened above its field is anchored at its bottom: a month of fewer weeks would move
  // its chevrons. February 2027 spans four weeks and March 2027 five.
  it('keeps six weeks of days in a month of four weeks and in the next', async () => {
    renderDatePicker({ inputString: '2027-02-10' })

    await userEvent.click(theTrigger())
    expect(screen.getAllByRole('option')).toHaveLength(42)

    await userEvent.click(screen.getByRole('button', { name: 'Next Month' }))
    expect(screen.getByText('mars 2027', { ignore: '[aria-live]' })).toBeInTheDocument()
    expect(screen.getAllByRole('option')).toHaveLength(42)
  })

  it('describes its input by the element the caller names', () => {
    renderDatePicker({ textInputAriaDescribedBy: 'startdatum-hint' })

    expect(theInput()).toHaveAttribute('aria-describedby', 'startdatum-hint')
  })

  it('leaves its input undescribed when the caller names no element', () => {
    renderDatePicker()

    expect(theInput()).not.toHaveAttribute('aria-describedby')
  })

  // IDS's rule is `.ids-datepicker .ids-datepicker__input.ids-input--light`: on the root it would not match.
  it("puts IDS's light variant on the input, not on the root, when light", () => {
    renderDatePicker({ light: true })

    expect(theInput()).toHaveClass('ids-datepicker__input', 'ids-input--light')
    expect(wrapperWithClass('ids-datepicker')).not.toHaveClass('ids-input--light')
  })

  it("leaves IDS's light variant out of the input and the root by default", () => {
    renderDatePicker()

    expect(theInput()).not.toHaveClass('ids-input--light')
    expect(wrapperWithClass('ids-datepicker')).not.toHaveClass('ids-input--light')
  })

  it('adds a caller class to the root', () => {
    renderDatePicker({ additionalStyles: 'x' })

    expect(wrapperWithClass('ids-datepicker')).toHaveClass('x')
  })

  // Two fields side by side, each a month of its own, so each calendar's caption tells whose it is.
  describe('with two fields', () => {
    const renderTwoDatePickers = () =>
      render(
        <>
          <DatePickerCustom
            id="startdatum"
            label="Startdatum"
            setDate={vi.fn()}
            inputString="1974-04-01"
            textInputOnChange={vi.fn()}
            displayValidationErrorOutline={false}
          />
          <DatePickerCustom
            id="slutdatum"
            label="Slutdatum"
            setDate={vi.fn()}
            inputString="2027-02-10"
            textInputOnChange={vi.fn()}
            displayValidationErrorOutline={false}
          />
        </>
      )

    // The triggers share their name; they come in the order of their fields.
    const triggerOfStartdatum = () => screen.getAllByRole('button', { name: 'Öppna kalendern' })[0]
    const triggerOfSlutdatum = () => screen.getAllByRole('button', { name: 'Öppna kalendern' })[1]
    const theCalendars = () =>
      screen.queryAllByRole('generic', { hidden: true }).filter((element) => element.classList.contains('wc-datepicker'))
    const theCaption = (month: string) => screen.queryByText(month, { ignore: '[aria-live]' })

    it("closes the other field's open calendar when a field's trigger is clicked", async () => {
      renderTwoDatePickers()

      await userEvent.click(triggerOfSlutdatum())
      await userEvent.click(triggerOfStartdatum())

      expect(theCalendars()).toHaveLength(1)
      expect(theCaption('april 1974')).toBeInTheDocument()
    })

    it('closes its calendar on a second click on its trigger', async () => {
      renderTwoDatePickers()

      await userEvent.click(triggerOfStartdatum())
      await userEvent.click(triggerOfStartdatum())

      expect(theCalendars()).toHaveLength(0)
    })

    it('opens its calendar again, and only its own, after another field opened in between', async () => {
      renderTwoDatePickers()

      await userEvent.click(triggerOfStartdatum())
      await userEvent.click(triggerOfSlutdatum())
      await userEvent.click(triggerOfStartdatum())

      expect(theCalendars()).toHaveLength(1)
      expect(theCaption('april 1974')).toBeInTheDocument()
    })
  })

  describe('the month the calendar opens on', () => {
    beforeEach(() => {
      vi.useFakeTimers({ shouldAdvanceTime: true })
      vi.setSystemTime(new Date(2026, 10, 3, 12))
    })

    afterEach(() => {
      vi.runOnlyPendingTimers()
      vi.useRealTimers()
    })

    const theCaption = (month: string) => screen.getByText(month, { ignore: '[aria-live]' })

    it.each([
      ['the month to open to while its field is empty', { inputString: '', openTo: '2026-12-03' }, 'december 2026'],
      ['its own date, not the month to open to', { inputString: '2027-01-02', openTo: '2026-12-03' }, 'januari 2027'],
      ["today's month when the date to open to is not in the future", { inputString: '', openTo: '2026-09-15' }, 'november 2026'],
      [
        "today's month when the month to open to is past its max",
        { inputString: '', openTo: '2027-12-03', max: '2026-11-03' },
        'november 2026',
      ],
      [
        'the month to open to while its field holds text that is not a date',
        { inputString: '2027-13-45', openTo: '2026-12-03' },
        'december 2026',
      ],
    ])('opens on %s', async (_, props, month) => {
      renderDatePicker(props)

      await userEvent.click(theTrigger())

      expect(theCaption(month)).toBeInTheDocument()
    })

    it('puts the keyboard on the day to open to while its field is empty', async () => {
      renderDatePicker({ inputString: '', openTo: '2026-12-03' })

      await userEvent.click(theTrigger())
      await userEvent.tab()

      expect(screen.getByLabelText(/ 3 december 2026$/)).toHaveFocus()
    })
  })
})
