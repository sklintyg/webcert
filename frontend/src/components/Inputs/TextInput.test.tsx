import { render, screen } from '@testing-library/react'
import type { ComponentProps } from 'react'
import TextInput from './TextInput'

const renderInput = (props: ComponentProps<typeof TextInput> = {}) => {
  render(<TextInput label="Postort" {...props} />)
}

const theInput = () => screen.getByRole('textbox', { name: 'Postort' })

// The IDS wrappers have no role of their own but generic; the search icon is hidden from assistive technology.
const elementWithClass = (className: string) =>
  screen.queryAllByRole('generic', { hidden: true }).find((element) => element.classList.contains(className))

describe('TextInput', () => {
  it('renders the IDS input and no inera-core-css class', () => {
    renderInput()
    const input = theInput()
    expect(input).toHaveClass('ids-input__input')
    expect(input.className).not.toMatch(/(^|\s)ic-/)
  })

  it('keeps the class a caller passes', () => {
    renderInput({ className: 'extra-class' })
    expect(theInput()).toHaveClass('ids-input__input', 'extra-class')
  })

  it("puts IDS's light variant on the input when light", () => {
    renderInput({ light: true })
    expect(theInput()).toHaveClass('ids-input__input', 'ids-input--light')
  })

  it("leaves IDS's light variant out by default", () => {
    renderInput()
    expect(theInput()).not.toHaveClass('ids-input--light')
  })

  it('renders a disabled input in italics', () => {
    renderInput({ disabled: true })
    expect(theInput()).toHaveClass('ids-input__input', 'italic')
  })

  it('marks the input invalid when it has a validation error', () => {
    renderInput({ hasValidationError: true })
    expect(theInput()).toHaveAttribute('aria-invalid', 'true')
  })

  it('leaves the invalid mark out when it has no validation error', () => {
    renderInput({ hasValidationError: false })
    expect(theInput()).not.toHaveAttribute('aria-invalid')
  })

  it("renders a search field as IDS's search input, with its icon and its label for screen readers only", () => {
    render(<TextInput type="search" label="Sök användare" />)
    const search = screen.getByRole('searchbox', { name: 'Sök användare' })
    expect(search).toHaveClass('ids-input__input')
    expect(elementWithClass('ids-input--search')).toContainElement(search)
    expect(elementWithClass('ids-input__input-wrapper')).toContainElement(search)
    expect(elementWithClass('ids-input__search-icon')).toHaveAttribute('aria-hidden', 'true')
    expect(screen.getByText('Sök användare')).toHaveClass('ids-label', 'ids-label--sr-only')
  })

  it('renders a text field without the search markup', () => {
    renderInput()
    expect(elementWithClass('ids-input--search')).toBeUndefined()
    expect(screen.getByText('Postort')).not.toHaveClass('ids-label--sr-only')
  })

  it("renders a field with a unit as IDS's unit input, the unit in the field and hidden from assistive technology", () => {
    renderInput({ unit: 'timmar' })
    const input = theInput()
    expect(elementWithClass('ids-input--unit')).toContainElement(input)
    const unit = elementWithClass('ids-input__unit')
    expect(unit).toHaveTextContent('timmar')
    expect(unit).toHaveAttribute('aria-hidden', 'true')
    expect(elementWithClass('ids-input__input-wrapper')).toContainElement(input)
    expect(elementWithClass('ids-input__input-wrapper')).toContainElement(unit ?? null)
    expect(screen.getByText('Postort')).not.toHaveClass('ids-label--sr-only')
  })

  it('renders a text field without the unit markup', () => {
    renderInput()
    expect(elementWithClass('ids-input--unit')).toBeUndefined()
    expect(elementWithClass('ids-input__unit')).toBeUndefined()
  })
})
