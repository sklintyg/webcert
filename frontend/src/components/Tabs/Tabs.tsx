import '@inera/ids-design/components/tabs/tabs.css'
import { classNames, Tooltip, TooltipContent, TooltipTrigger } from '../../commonComponents'
import type { KeyboardEvent } from 'react'
import { useLayoutEffect, useRef, useState } from 'react'
import Dropdown from '../Inputs/Dropdown'

type Tab = {
  name: string
  description: string
}

/**
 * The IDS 9.6.1 tabs, CSS only: the markup `IDSTabs`, `IDSTab` and `IDSTabPanel` in `@inera/ids-react`
 * render, with the selection controlled by the caller and the arrow keys moving focus with wrap.
 * As in `IDSTab`, each tab takes the arrow keys itself.
 * The tab row sits 0.5rem below the certificate header above it, as a margin: IDS's
 * `.ids-tabs .ids-tabs__tabs` padding outranks a padding class.
 * When the tabs do not fit the panel on one row, IDS's narrow form takes the row's place: a select
 * of the same tabs. IDS switches on the viewport's width, the panel's is what counts here, so the
 * root is `ids-tabs--unresponsive` and the switch is measured: the row stays laid out, invisible
 * and of no height, and its tabs' widths are summed against it whenever the panel resizes.
 * The panels fill the height left under the tab row: the column layout is on the root, the
 * panels' wrapper and a `div` inside each panel, because IDS sets the panel's own `display`.
 * The panels' wrapper is the one scroller, on the panel body's white (Figma 7:9226), and holds
 * the focusable tab panel, so a keyboard user can scroll it.
 */
export function Tabs({
  tabs,
  tabsContent,
  setSelectedTabIndex,
  selectedTabIndex,
}: {
  tabs: Tab[]
  tabsContent: React.ReactNode[]
  setSelectedTabIndex: (index: number) => void
  selectedTabIndex: number
}) {
  const [tabFocus, setTabFocus] = useState(0)
  const [tabsFit, setTabsFit] = useState(true)
  const rootRef = useRef<HTMLDivElement>(null)
  const tabListRef = useRef<HTMLDivElement>(null)
  // The caller builds a new array each render: the names are what the measurement depends on
  const tabNames = tabs.map(({ name }) => name).join('\n')

  useLayoutEffect(() => {
    const tabList = tabListRef.current
    if (!rootRef.current || !tabList) {
      return
    }

    const measure = () => {
      // A row not laid out, in a hidden panel, has no width to measure against
      if (tabList.clientWidth === 0) {
        return
      }
      const tabButtons = Array.from(tabList.querySelectorAll<HTMLButtonElement>('[role="tab"]'))
      const { paddingLeft, paddingRight } = getComputedStyle(tabList)
      const padding = (Number.parseFloat(paddingLeft) || 0) + (Number.parseFloat(paddingRight) || 0)
      const tabsWidth = tabButtons.reduce((width, tab) => width + tab.offsetWidth, padding)
      setTabsFit(tabsWidth <= tabList.clientWidth)
    }

    measure()
    const observer = new ResizeObserver(measure)
    observer.observe(rootRef.current)
    return () => observer.disconnect()
  }, [tabNames])

  const onTabKeyDown = (e: KeyboardEvent<HTMLButtonElement>) => {
    if (tabListRef.current && (e.key === 'ArrowRight' || e.key === 'ArrowLeft')) {
      const tabButtons = tabListRef.current.querySelectorAll<HTMLButtonElement>('[role="tab"]')
      let updatedFocusIndex = 0

      if (tabButtons[tabFocus]) {
        tabButtons[tabFocus].setAttribute('tabindex', '-1')
      }

      if (e.key === 'ArrowRight') {
        updatedFocusIndex = tabFocus + 1 >= tabButtons.length ? 0 : tabFocus + 1
      } else if (e.key === 'ArrowLeft') {
        updatedFocusIndex = tabFocus - 1 < 0 ? tabButtons.length - 1 : tabFocus - 1
      }

      setTabFocus(updatedFocusIndex)
      if (tabButtons[updatedFocusIndex]) {
        tabButtons[updatedFocusIndex].setAttribute('tabindex', '0')
        tabButtons[updatedFocusIndex].focus()
      }
    }
  }

  return (
    <div ref={rootRef} className="ids-tabs ids-tabs--unresponsive flex h-full flex-col">
      {!tabsFit && (
        <div className="ids-mt-2 px-5 pb-2">
          <Dropdown
            id="tabs-select"
            aria-label="Välj flik"
            fullWidth
            light
            value={String(selectedTabIndex)}
            onChange={(e) => setSelectedTabIndex(Number(e.target.value))}
          >
            {tabs.map(({ name }, i) => (
              <option key={name} value={i}>
                {name}
              </option>
            ))}
          </Dropdown>
        </div>
      )}
      <div ref={tabListRef} role="tablist" className={classNames('ids-tabs__tabs', tabsFit ? 'ids-mt-2' : 'invisible h-0 overflow-hidden')}>
        {tabs.map(({ name, description }, i) => {
          return (
            <Tooltip key={name}>
              <TooltipTrigger asChild>
                <button
                  type="button"
                  id={`tab-${i}`}
                  role="tab"
                  aria-selected={selectedTabIndex === i}
                  aria-controls={`panel-${i}`}
                  tabIndex={tabFocus === i ? 0 : -1}
                  onClick={() => setSelectedTabIndex(i)}
                  className={classNames('ids-tab', selectedTabIndex === i && 'ids-tab--selected')}
                  onFocus={() => setTabFocus(i)}
                  onKeyDown={onTabKeyDown}
                >
                  <div className="ids-tab__label">{name}</div>
                </button>
              </TooltipTrigger>
              <TooltipContent small>{description}</TooltipContent>
            </Tooltip>
          )
        })}
      </div>

      <div className="ids-tabs__panels flex min-h-0 grow flex-col overflow-y-auto bg-white">
        {tabsContent.map((tabContent, i) => {
          return (
            <div
              id={`panel-${i}`}
              key={i}
              role="tabpanel"
              tabIndex={0}
              aria-labelledby={`tab-${i}`}
              hidden={i !== selectedTabIndex}
              className={classNames(
                'ids-tab-panel ids-tab-panel--compact min-h-0 grow',
                i === selectedTabIndex && 'ids-tab-panel--selected'
              )}
            >
              <div className="flex h-full flex-col">{tabContent}</div>
            </div>
          )
        })}
      </div>
    </div>
  )
}
