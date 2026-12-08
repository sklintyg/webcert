import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Provider } from 'react-redux'
import { vi } from 'vitest'
import { fakeRadioFilter } from '../../../faker/list/fakeListFilterConfig'
import { configureApplicationStore } from '../../../store/configureApplicationStore'
import { listMiddleware } from '../../../store/list/listMiddleware'
import { ListFilterType } from '../../../types'
import RadioFilter from './RadioFilter'

const config = fakeRadioFilter({ id: 'RADIO_FILTER' })

let testStore: EnhancedStore
let onChange = vi.fn()

const renderComponent = () => {
  render(
    <Provider store={testStore}>
      <RadioFilter config={config} onChange={onChange} />
    </Provider>
  )
}

describe('RadioFilter', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([listMiddleware])
    onChange = vi.fn()
  })

  it('should render the radios as a radio group', () => {
    renderComponent()
    expect(screen.getByRole('radiogroup')).toBeInTheDocument()
  })

  it('should lay the radios out in a wrapping row and not in a filter cell', () => {
    renderComponent()
    const group = screen.getByRole('radiogroup')
    expect(group).toHaveClass('flex', 'flex-wrap', 'gap-5')
    // A field filter's 17.5rem cell, as happy-dom computes it at its 16px font size.
    expect(group).not.toHaveStyle({ width: '280px' })
    expect(group.className).not.toMatch(/(^|\s)(ic|iu)-/)
  })

  // The list page's background is IDS's beige alternative surface, where a radio takes IDS's light variant.
  it("should give each radio IDS's light variant", () => {
    renderComponent()
    expect(screen.getByRole('radio', { name: 'radio1' })).toHaveClass('ids-input--light')
    expect(screen.getByRole('radio', { name: 'radio2' })).toHaveClass('ids-input--light')
  })

  it('should call onChange with the id of the radio clicked', async () => {
    renderComponent()
    await userEvent.click(screen.getByRole('radio', { name: 'radio1' }))
    expect(onChange).toHaveBeenCalledWith({ type: ListFilterType.RADIO, value: 'radio1' }, 'RADIO_FILTER')
  })
})
