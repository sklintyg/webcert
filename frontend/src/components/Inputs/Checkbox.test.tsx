import { render, screen } from '@testing-library/react'
import type { ComponentProps } from 'react'
import Checkbox from './Checkbox'

const renderCheckbox = (props: Partial<ComponentProps<typeof Checkbox>> = {}) => {
  render(<Checkbox id="smitta" label="Avstängning enligt smittskyddslagen" onChange={() => undefined} {...props} />)
}

const theCheckbox = () => screen.getByRole('checkbox', { name: 'Avstängning enligt smittskyddslagen' })

// The IDS wrapper has no role of its own but generic.
const wrapperWithClass = (className: string) => screen.getAllByRole('generic').find((element) => element.classList.contains(className))

describe('Checkbox', () => {
  it('renders the input inside the IDS checkbox, keeping the classes the caller passes', () => {
    renderCheckbox({ wrapperAdditionalStyles: 'wrapper-class', checkboxAdditionalStyles: 'checkbox-class' })
    const checkbox = theCheckbox()
    const wrapper = wrapperWithClass('ids-checkbox')
    expect(checkbox).toHaveClass('checkbox-class')
    expect(checkbox).not.toHaveClass('ic-forms__checkbox')
    expect(wrapper).toContainElement(checkbox)
    expect(wrapper).toHaveClass('wrapper-class')
  })

  // IDS's .ids-checkbox is inline-flex; the checkboxes have always stacked as blocks.
  it('lays the IDS checkbox out as a block-level flex, so checkboxes stack', () => {
    renderCheckbox()
    expect(wrapperWithClass('ids-checkbox')).toHaveClass('flex')
  })

  // IDS's rule is `.ids-checkbox.ids-checkbox--light input[type=checkbox]`: the class goes on the IDS checkbox, not the input.
  it("puts IDS's light variant on the IDS checkbox, not on the input, when light", () => {
    renderCheckbox({ light: true })
    expect(wrapperWithClass('ids-checkbox')).toHaveClass('ids-checkbox--light')
    expect(theCheckbox()).not.toHaveClass('ids-checkbox--light')
  })

  it("leaves IDS's light variant out of the IDS checkbox and the input by default", () => {
    renderCheckbox()
    expect(wrapperWithClass('ids-checkbox')).not.toHaveClass('ids-checkbox--light')
    expect(theCheckbox()).not.toHaveClass('ids-checkbox--light')
  })

  it('renders the label as the clickable IDS label for the input', () => {
    renderCheckbox()
    const label = screen.getByText('Avstängning enligt smittskyddslagen')
    expect(label).toHaveClass('ids-label', 'ids-label--clickable')
    expect(label).toHaveAttribute('for', theCheckbox().id)
  })

  it('marks the input invalid when it has a validation error', () => {
    renderCheckbox({ hasValidationError: true })
    expect(theCheckbox()).toHaveAttribute('aria-invalid', 'true')
  })

  it('leaves the invalid mark out when it has no validation error', () => {
    renderCheckbox({ hasValidationError: false })
    expect(theCheckbox()).not.toHaveAttribute('aria-invalid')
  })
})
