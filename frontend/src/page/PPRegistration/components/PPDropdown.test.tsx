import { render, screen } from '@testing-library/react'
import type { ComponentProps } from 'react'
import PPDropdown from './PPDropdown'

const renderDropdown = (props: Partial<ComponentProps<typeof PPDropdown>> = {}) =>
  render(
    <PPDropdown id="position" label="Befattning" onChange={() => undefined} {...props}>
      <option value="">Välj befattning</option>
      <option value="overlakare">Överläkare</option>
    </PPDropdown>
  )

const theSelect = () => screen.getByRole('combobox', { name: 'Befattning' })

// The IDS wrappers have no role or text of their own, so they are found by their class.
const queryBySelector = (selector: string) => screen.queryByText(() => true, { selector })

describe('PPDropdown', () => {
  it("renders IDS's select inside its wrapper inside the IDS select, with no legacy select class", () => {
    renderDropdown()

    expect(theSelect()).toHaveClass('ids-select__select')
    expect(queryBySelector('.ids-select__wrapper')).toContainElement(theSelect())
    expect(queryBySelector('.ids-select')).toContainElement(queryBySelector('.ids-select__wrapper'))
    expect(queryBySelector('.ic-forms__select')).not.toBeInTheDocument()
  })

  it('marks the select invalid when it has a validation error', () => {
    renderDropdown({ hasValidationError: true })

    expect(theSelect()).toHaveAttribute('aria-invalid', 'true')
  })

  it('leaves the invalid mark out when it has no validation error', () => {
    renderDropdown({ hasValidationError: false })

    expect(theSelect()).not.toHaveAttribute('aria-invalid')
  })

  it('shows the mandatory mark and makes the select required when it is required', () => {
    renderDropdown({ required: true })

    expect(screen.getByText('*')).toBeInTheDocument()
    expect(theSelect()).toBeRequired()
  })

  it('shows the tooltip trigger beside the label when it has a tooltip', () => {
    renderDropdown({ tooltip: 'Välj din huvudsakliga befattning.' })

    expect(screen.getByRole('img')).toBeInTheDocument()
  })
})
