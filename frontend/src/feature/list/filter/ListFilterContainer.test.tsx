import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen, within } from '@testing-library/react'
import { Provider } from 'react-redux'
import { fakeListConfig } from '../../../faker/list/fakeListConfig'
import {
  fakeDateRangeFilter,
  fakePersonIdFilter,
  fakeRadioFilter,
  fakeSelectFilter,
  fakeTextFilter,
} from '../../../faker/list/fakeListFilterConfig'
import { configureApplicationStore } from '../../../store/configureApplicationStore'
import { listMiddleware } from '../../../store/list/listMiddleware'
import type { ListConfig } from '../../../types'
import ListFilterContainer from './ListFilterContainer'

let testStore: EnhancedStore

const renderComponent = (config: ListConfig) => {
  render(
    <Provider store={testStore}>
      <ListFilterContainer config={config} filter={undefined} />
    </Provider>
  )
}

// The grid and the filters' cells have no role or text of their own, so they are found by a selector:
// a text matcher that accepts any element (`testing-library/no-node-access`).
const getBySelector = (selector: string) => screen.getByText(() => true, { selector })
const getAllBySelector = (selector: string) => screen.getAllByText(() => true, { selector })

// A field filter's cell is a styled rule, Figma 50:6113's 280 px, so it is told by its computed width:
// happy-dom computes the rule's 17.5rem at its 16px font size.
const CELL_WIDTH = '280px'
const cells = () => getAllBySelector('div').filter((element) => getComputedStyle(element).width === CELL_WIDTH)

describe('ListFilterContainer', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([listMiddleware])
  })

  it('should show the search and reset buttons', () => {
    renderComponent(fakeListConfig({ filters: [fakeTextFilter()] }))
    expect(screen.getByRole('button', { name: 'Sök' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Återställ sökfilter' })).toBeInTheDocument()
  })

  it('should show no search or reset button when the list excludes the filter buttons', () => {
    renderComponent(fakeListConfig({ filters: [fakeRadioFilter()], excludeFilterButtons: true }))
    expect(screen.queryByRole('button', { name: 'Sök' })).not.toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Återställ sökfilter' })).not.toBeInTheDocument()
  })

  it('should lay the filters and the buttons out in one wrapping row', () => {
    renderComponent(fakeListConfig({ filters: [fakeSelectFilter(), fakeTextFilter()] }))
    const grid = getBySelector('div.flex-wrap.items-end')
    expect(grid).toHaveClass('flex', 'gap-5', 'ids-pt-3', 'ids-pb-5')
    expect(getAllBySelector('div.flex-wrap.items-end > div.ids-contents')).toHaveLength(2)
    expect(within(grid).getByRole('combobox')).toBeInTheDocument()
    expect(within(grid).getByRole('textbox')).toBeInTheDocument()
    expect(within(grid).getByRole('button', { name: 'Sök' })).toBeInTheDocument()
  })

  it('should put each field filter, and each date of a range, in a 17.5rem cell', () => {
    renderComponent(fakeListConfig({ filters: [fakeSelectFilter(), fakeTextFilter(), fakePersonIdFilter(), fakeDateRangeFilter()] }))
    expect(cells()).toHaveLength(5)
  })

  it('should let the person-number field fill its cell', () => {
    renderComponent(fakeListConfig({ filters: [fakePersonIdFilter()] }))
    // PersonIdInput's own wrapper, the only div in the filter's cell, the first in the grid's group.
    expect(getBySelector('div.flex-wrap > div > div:first-child > div')).toHaveStyle({ width: '100%', marginRight: '0px' })
  })

  it('should let a select fill its cell', () => {
    renderComponent(fakeListConfig({ filters: [fakeSelectFilter()] }))
    expect(getBySelector('div.ids-select__wrapper')).toHaveStyle({ maxWidth: 'none' })
  })

  it("should leave 4px between each field filter's label and its field", () => {
    // IDS's own rule, `margin-bottom: 0`, is not loaded in tests; the style element puts it in for this
    // render only, so the filters' rule is shown to win over it.
    render(
      <Provider store={testStore}>
        <style>{'.ids-label-wrapper { display: inline; position: relative; margin-bottom: 0; }'}</style>
        <ListFilterContainer
          config={fakeListConfig({ filters: [fakeSelectFilter(), fakeTextFilter(), fakePersonIdFilter()] })}
          filter={undefined}
        />
      </Provider>
    )
    const labelWrappers = getAllBySelector('div.ids-label-wrapper')
    expect(labelWrappers).toHaveLength(3)
    labelWrappers.forEach((labelWrapper) => expect(labelWrapper).toHaveStyle({ marginBottom: '4px' }))
  })

  it('should give a filter set away from its default the same background as one at it', () => {
    // The IDS token is not loaded in tests; the style element defines it for this render only.
    render(
      <Provider store={testStore}>
        <style>{':root { --ids-color-form-background-hover: rgb(224, 231, 239); }'}</style>
        <ListFilterContainer config={fakeListConfig({ filters: [fakeSelectFilter({ alwaysHighlighted: true })] })} filter={undefined} />
      </Provider>
    )
    expect(screen.getByRole('combobox')).not.toHaveStyle({ backgroundColor: 'rgb(224, 231, 239)' })
  })
})
