import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { vi } from 'vitest'
import ListFilterButtons from './ListFilterButtons'

const TOOLTIP_SEARCH = 'Tooltip for search button'
const TOOLTIP_RESET = 'Återställ sökfilter.'
let onSearch = vi.fn()
let onReset = vi.fn()

const renderComponent = (isSearchEnabled: boolean) => {
  render(
    <ListFilterButtons
      searchTooltip={TOOLTIP_SEARCH}
      resetTooltip={TOOLTIP_RESET}
      isSearchEnabled={isSearchEnabled}
      onSearch={onSearch}
      onReset={onReset}
    />
  )
}

describe('ListFilterButtons', () => {
  beforeEach(() => {
    onSearch = vi.fn()
    onReset = vi.fn()
  })

  it('should show search button', () => {
    renderComponent(true)
    expect(screen.getByText('Sök')).toBeInTheDocument()
  })

  it('should show reset button', () => {
    renderComponent(true)
    expect(screen.getByText('Återställ sökfilter', { exact: false })).toBeInTheDocument()
  })

  it('should show search tooltip', async () => {
    renderComponent(true)
    await userEvent.hover(screen.getByText('Sök'))
    expect(await screen.findByText(TOOLTIP_SEARCH)).toBeInTheDocument()
  })

  it('should show reset tooltip', async () => {
    renderComponent(true)
    await userEvent.hover(screen.getByText('Återställ sökfilter'))
    expect(await screen.findByText(TOOLTIP_RESET)).toBeInTheDocument()
  })

  it('should have search enabled if filter validates', async () => {
    renderComponent(true)
    await expect(screen.getByText('Sök')).toBeEnabled()
  })

  it('should have search disabled if filter does not validate', async () => {
    renderComponent(false)
    await expect(screen.getByText('Sök')).toBeDisabled()
  })

  it('should perform search when clicking on button', async () => {
    renderComponent(true)
    await userEvent.click(screen.getByText('Sök'))
    expect(onSearch).toHaveBeenCalled()
    expect(onReset).not.toHaveBeenCalled()
  })

  it('should perform reset when clicking on button', async () => {
    renderComponent(true)
    await userEvent.click(screen.getByText('Återställ sökfilter'))
    expect(onReset).toHaveBeenCalled()
    expect(onSearch).not.toHaveBeenCalled()
  })

  it('should render both buttons as IDS buttons of size m', () => {
    renderComponent(true)
    const search = screen.getByRole('button', { name: 'Sök' })
    const reset = screen.getByRole('button', { name: 'Återställ sökfilter' })
    expect(search).toHaveClass('ids-button')
    expect(search).not.toHaveClass('ids-button--l')
    expect(search).not.toHaveClass('ids-button--s')
    expect(reset).toHaveClass('ids-button')
    expect(reset).not.toHaveClass('ids-button--l')
    expect(reset).not.toHaveClass('ids-button--s')
  })

  it('should put the reset button before the search button', () => {
    renderComponent(true)
    expect(screen.getAllByRole('button')).toEqual([
      screen.getByRole('button', { name: 'Återställ sökfilter' }),
      screen.getByRole('button', { name: 'Sök' }),
    ])
  })
})
