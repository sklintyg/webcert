import { act, render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { vi } from 'vitest'
import { ResourceLinkType } from '../../types'
import { Tabs } from './Tabs'

const threeTabs = [
  { name: 'Ett', description: 'Den första fliken' },
  { name: 'Två', description: 'Den andra fliken' },
  { name: 'Tre', description: 'Den tredje fliken' },
]

const threeContents = [<p key="ett">Innehåll ett</p>, <p key="tva">Innehåll två</p>, <p key="tre">Innehåll tre</p>]

const panelOf = (tabName: string) => {
  const tab = screen.getByRole('tab', { name: tabName })
  return screen.getAllByRole('tabpanel', { hidden: true }).find((panel) => panel.getAttribute('aria-labelledby') === tab.id)
}

// Each tab 200 px wide in a 500 px row: three tabs do not fit, two do. happy-dom lays nothing out.
const layOutTabs = () => {
  vi.spyOn(HTMLElement.prototype, 'offsetWidth', 'get').mockReturnValue(200)
  vi.spyOn(HTMLElement.prototype, 'clientWidth', 'get').mockReturnValue(500)
}

const renderTabs = ({ selectedTabIndex = 0, tabs = threeTabs, tabsContent = threeContents, setSelectedTabIndex = vi.fn() } = {}) => {
  render(<Tabs tabs={tabs} tabsContent={tabsContent} selectedTabIndex={selectedTabIndex} setSelectedTabIndex={setSelectedTabIndex} />)
}

describe('Tabs', () => {
  it('marks only the selected tab', () => {
    renderTabs({ selectedTabIndex: 1 })

    const [first, second, third] = screen.getAllByRole('tab')
    expect(second).toHaveAttribute('aria-selected', 'true')
    expect(second).toHaveClass('ids-tab', 'ids-tab--selected')
    for (const tab of [first, third]) {
      expect(tab).toHaveAttribute('aria-selected', 'false')
      expect(tab).toHaveClass('ids-tab')
      expect(tab).not.toHaveClass('ids-tab--selected')
    }
  })

  it('shows only the selected panel', () => {
    renderTabs({ selectedTabIndex: 1 })

    const selected = panelOf('Två')
    expect(selected).not.toHaveAttribute('hidden')
    expect(selected).toHaveClass('ids-tab-panel', 'ids-tab-panel--selected')
    for (const name of ['Ett', 'Tre']) {
      const panel = panelOf(name)
      expect(panel).toHaveAttribute('hidden')
      expect(panel).toHaveClass('ids-tab-panel')
      expect(panel).not.toHaveClass('ids-tab-panel--selected')
    }
  })

  it('renders one tabpanel per tab, each labelled by its tab', () => {
    renderTabs()

    const panels = screen.getAllByRole('tabpanel', { hidden: true })
    const tabs = screen.getAllByRole('tab')
    expect(panels.map((panel) => panel.getAttribute('aria-labelledby'))).toEqual(tabs.map((tab) => tab.id))
    expect(tabs.map((tab) => tab.getAttribute('aria-controls'))).toEqual(panels.map((panel) => panel.id))
  })

  it('moves focus to the next tab with the right arrow key', async () => {
    renderTabs()
    const [first, second] = screen.getAllByRole('tab')

    act(() => first.focus())
    await userEvent.keyboard('{ArrowRight}')

    expect(second).toHaveFocus()
    expect(second).toHaveAttribute('tabindex', '0')
    expect(first).toHaveAttribute('tabindex', '-1')
  })

  it('moves focus to the previous tab with the left arrow key', async () => {
    renderTabs()
    const [first, second] = screen.getAllByRole('tab')

    act(() => second.focus())
    await userEvent.keyboard('{ArrowLeft}')

    expect(first).toHaveFocus()
    expect(first).toHaveAttribute('tabindex', '0')
    expect(second).toHaveAttribute('tabindex', '-1')
  })

  it('moves focus with the arrow keys and wraps at both ends', async () => {
    renderTabs()
    const [first, , third] = screen.getAllByRole('tab')

    act(() => third.focus())
    await userEvent.keyboard('{ArrowRight}')
    expect(first).toHaveFocus()
    expect(first).toHaveAttribute('tabindex', '0')
    expect(third).toHaveAttribute('tabindex', '-1')

    await userEvent.keyboard('{ArrowLeft}')
    expect(third).toHaveFocus()
    expect(third).toHaveAttribute('tabindex', '0')
    expect(first).toHaveAttribute('tabindex', '-1')
  })

  it('selects a tab when it is clicked', async () => {
    const setSelectedTabIndex = vi.fn()
    renderTabs({ setSelectedTabIndex })

    await userEvent.click(screen.getByRole('tab', { name: 'Tre' }))

    expect(setSelectedTabIndex).toHaveBeenCalledWith(2)
  })

  it('draws no icon on any tab', () => {
    // A tab object that still carries an icon, as the tabs once could, must not get the light bulb, an svg.
    const tabsWithIcon = [
      { name: 'FMB', description: 'Läs FMB', icon: ResourceLinkType.FMB },
      { name: 'Om intyget', description: 'Läs om intyget' },
    ]
    renderTabs({ tabs: tabsWithIcon, tabsContent: threeContents.slice(0, 2) })

    for (const tab of screen.getAllByRole('tab')) {
      expect(tab.innerHTML).not.toContain('<svg')
    }
  })

  it('shows the tab description as a tooltip on hover', async () => {
    renderTabs()

    await userEvent.hover(screen.getByRole('tab', { name: 'Två' }))

    expect(await screen.findByText('Den andra fliken')).toBeInTheDocument()
  })

  it('shows the tab row and no select when the tabs fit', () => {
    layOutTabs()
    renderTabs({ tabs: threeTabs.slice(0, 2), tabsContent: threeContents.slice(0, 2) })

    expect(screen.getByRole('tablist')).not.toHaveClass('invisible')
    expect(screen.queryByRole('combobox')).not.toBeInTheDocument()
  })

  it('replaces the tab row with a select of the tabs when they do not fit', () => {
    layOutTabs()
    renderTabs({ selectedTabIndex: 1 })

    expect(screen.getByRole('tablist', { hidden: true })).toHaveClass('invisible')
    const select = screen.getByRole('combobox', { name: 'Välj flik' })
    expect(select).toHaveDisplayValue('Två')
    expect(screen.getAllByRole('option').map((option) => option.textContent)).toEqual(['Ett', 'Två', 'Tre'])
  })

  it('selects a tab when it is chosen in the select', async () => {
    layOutTabs()
    const setSelectedTabIndex = vi.fn()
    renderTabs({ setSelectedTabIndex })

    await userEvent.selectOptions(screen.getByRole('combobox', { name: 'Välj flik' }), 'Tre')

    expect(setSelectedTabIndex).toHaveBeenCalledWith(2)
  })
})
