import { render, screen, within } from '@testing-library/react'
import type { ComponentProps } from 'react'
import { vi } from 'vitest'
import PersonIdInput from './PersonIdInput'

const INVALID_PERSON_ID_MESSAGE = 'Ange ett giltigt person- eller samordningsnummer.'

const renderInput = (props: Partial<ComponentProps<typeof PersonIdInput>> = {}) =>
  render(<PersonIdInput id="personId" label="Patient" value="" onFormattedChange={() => undefined} {...props} />)

// The width is on a styled wrapper with no role but generic: the outermost one with a class around the field.
const fieldWrapper = () =>
  screen.getAllByRole('generic').find((element) => element.className !== '' && element.contains(screen.getByRole('textbox')))

// The wrapper is a div, whose role is generic.
const classNamesOfDivsIn = (container: HTMLElement) => within(container).getAllByRole('generic').map((element) => element.className)

describe('PersonIdInput', () => {
  // happy-dom computes em at its 16px font size: 13em is 208px, 0.5em 8px.
  it('keeps the field 13em wide by default', () => {
    renderInput()
    expect(fieldWrapper()).toHaveStyle({ width: '208px', marginRight: '8px' })
  })

  it('lets a full-width field take its container', () => {
    renderInput({ fullWidth: true })
    expect(fieldWrapper()).toHaveStyle({ width: '100%', marginRight: '0px' })
  })

  it('puts the passed class on the wrapper around the input', () => {
    renderInput({ className: 'w-[405px]' })
    const wrapper = screen.getAllByRole('generic').find((element) => element.classList.contains('w-[405px]'))
    expect(wrapper).toContainElement(screen.getByRole('textbox'))
  })

  it('adds no class to the wrapper when none is passed', () => {
    const withClass = classNamesOfDivsIn(renderInput({ className: 'w-[405px]' }).container).map((names) =>
      names
        .split(' ')
        .filter((name) => name !== 'w-[405px]')
        .join(' ')
    )
    const withoutClass = classNamesOfDivsIn(renderInput().container)
    expect(withoutClass).toEqual(withClass)
  })

  it("puts IDS's light variant on the field when light", () => {
    renderInput({ light: true })
    expect(screen.getByRole('textbox', { name: 'Patient' })).toHaveClass('ids-input__input', 'ids-input--light')
  })

  it("leaves IDS's light variant out by default", () => {
    renderInput()
    expect(screen.getByRole('textbox', { name: 'Patient' })).not.toHaveClass('ids-input--light')
  })

  // The field is controlled, so a new value comes by rerender; a 13-character value shows the message without a blur.
  it('describes the field by the validation message while it shows', () => {
    const { rerender } = render(<PersonIdInput onFormattedChange={vi.fn()} value="" />)
    rerender(<PersonIdInput onFormattedChange={vi.fn()} value="19401130-6126" />)
    expect(screen.getByRole('textbox')).toHaveAccessibleDescription(INVALID_PERSON_ID_MESSAGE)

    rerender(<PersonIdInput onFormattedChange={vi.fn()} value="19401130-6125" />)
    expect(screen.getByRole('textbox')).not.toHaveAccessibleDescription()
    expect(screen.getByRole('textbox')).not.toHaveAttribute('aria-describedby')
  })
})
