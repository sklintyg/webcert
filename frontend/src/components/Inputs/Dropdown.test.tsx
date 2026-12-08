import { render, screen } from '@testing-library/react'
import type { ComponentProps } from 'react'
import Dropdown, { idsSelectClasses } from './Dropdown'

const renderDropdown = (props: Partial<ComponentProps<typeof Dropdown>> = {}) => {
  render(
    <Dropdown id="period" label="Period" onChange={() => undefined} {...props}>
      <option value="1">Ett år</option>
      <option value="2">Två år</option>
    </Dropdown>
  )
}

const theSelect = () => screen.getByRole('combobox', { name: 'Period' })

// The IDS wrappers have no role of their own but generic.
const wrapperWithClass = (className: string) => screen.getAllByRole('generic').find((element) => element.classList.contains(className))

describe('Dropdown', () => {
  it('renders the IDS select inside its wrapper inside the IDS select, with no inera-core-css class', () => {
    renderDropdown()
    const select = theSelect()
    const wrapper = wrapperWithClass('ids-select__wrapper')
    if (!wrapper) throw new Error('no element with the class ids-select__wrapper')
    expect(select).toHaveClass('ids-select__select')
    expect(wrapper).toContainElement(select)
    expect(wrapperWithClass('ids-select')).toContainElement(wrapper)
    expect(select.className).not.toMatch(/(^|\s)(ic|iu)-/)
    expect(wrapper.className).not.toMatch(/(^|\s)(ic|iu)-/)
  })

  it('renders the IDS select classes it shares with other controls drawn as a select', () => {
    renderDropdown()
    const select = theSelect()
    expect(idsSelectClasses).toEqual({ root: 'ids-select', wrapper: 'ids-select__wrapper', control: 'ids-select__select' })
    expect(select).toHaveClass(idsSelectClasses.control)
    expect(wrapperWithClass(idsSelectClasses.wrapper)).toContainElement(select)
    expect(wrapperWithClass(idsSelectClasses.root)).toContainElement(select)
  })

  it('keeps the select at most 30 characters wide unless it is full width', () => {
    renderDropdown()
    expect(wrapperWithClass('ids-select__wrapper')).toHaveStyle({ maxWidth: '30ch' })
  })

  it('lets a full-width select take its container', () => {
    renderDropdown({ fullWidth: true })
    expect(wrapperWithClass('ids-select__wrapper')).toHaveStyle({ maxWidth: 'none' })
  })

  // IDS's rule is `.ids-select__select.ids-input--light`: on the root it would not match.
  it("puts IDS's light variant on the select, not on the IDS select around it, when light", () => {
    renderDropdown({ light: true })
    expect(theSelect()).toHaveClass('ids-select__select', 'ids-input--light')
    expect(wrapperWithClass('ids-select')).not.toHaveClass('ids-input--light')
  })

  it("leaves IDS's light variant out by default", () => {
    renderDropdown()
    expect(theSelect()).not.toHaveClass('ids-input--light')
  })

  it('marks the select invalid when it has an error', () => {
    renderDropdown({ error: true })
    expect(theSelect()).toHaveAttribute('aria-invalid', 'true')
  })

  it('leaves the invalid mark out when it has no error', () => {
    renderDropdown({ error: false })
    expect(theSelect()).not.toHaveAttribute('aria-invalid')
  })

  it('disables the select by its attribute, without the inera-core-css disabled class', () => {
    renderDropdown({ disabled: true })
    expect(theSelect()).toBeDisabled()
    expect(wrapperWithClass('ids-select__wrapper')).not.toHaveClass('ic-forms__select--disabled')
  })
})
