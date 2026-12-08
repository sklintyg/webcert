/* eslint-disable jest/no-disabled-tests */
import type { EnhancedStore } from '@reduxjs/toolkit'
import { act, render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Provider } from 'react-redux'
import { MemoryRouter } from 'react-router-dom'
import { onTestFinished, vi } from 'vitest'
import { fakeIcfResponse } from '../../faker'
import { apiMiddleware } from '../../store/api/apiMiddleware'
import { configureApplicationStore } from '../../store/configureApplicationStore'
import { setOriginalIcd10Codes, updateIcfCodes } from '../../store/icf/icfActions'
import { icfMiddleware } from '../../store/icf/icfMiddleware'
import type { AvailableIcfCodes } from '../../store/icf/icfReducer'
import dispatchHelperMiddleware, { clearDispatchedActions } from '../../store/test/dispatchHelperMiddleware'
import IcfDropdown from './IcfDropdown'

let testStore: EnhancedStore

const COLLECTIONS_LABEL = 'collectionsLabel'

vi.spyOn(window, 'scrollTo').mockImplementation(() => undefined)

const getIcfValues = () => ['1', '2']

const renderComponent = (
  infoText = 'infoText test',
  icfData = fakeIcfResponse().activityLimitation,
  icfValues = getIcfValues(),
  disabled = false,
  onAddCode: (icfCodeToAdd: string) => void = () => null
) => {
  render(
    <Provider store={testStore}>
      <MemoryRouter>
        <IcfDropdown
          modalLabel={infoText}
          icfData={icfData}
          chosenIcfCodeValues={icfValues}
          collectionsLabel={COLLECTIONS_LABEL}
          disabled={disabled}
          onAddCode={onAddCode}
          onRemoveCode={() => null}
          id="test"
        />
      </MemoryRouter>
    </Provider>
  )
}

const updateOriginalIcd10Codes = () => {
  const codeInfo: string[] = ['A02', 'U071']

  testStore.dispatch(setOriginalIcd10Codes(codeInfo))
}
const setDefaultIcfState = () => {
  const icfData = fakeIcfResponse()
  testStore.dispatch(updateIcfCodes(icfData))
  updateOriginalIcd10Codes()
}

const toggleIcfDropdown = async () => {
  await userEvent.click(screen.getByText('Ta hjälp av ICF'))
}

const renderAndOpenDropdown = (title?: string, icfData?: AvailableIcfCodes, icfValues?: string[]) => {
  renderComponent(title, icfData, icfValues)
  setDefaultIcfState()
  toggleIcfDropdown()
}

// Scroll library is not working correctly with jsdom
describe.skip('IcfDropdown', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([dispatchHelperMiddleware, apiMiddleware, icfMiddleware])
  })

  afterEach(() => {
    clearDispatchedActions()
  })

  afterAll(() => {
    vi.clearAllMocks()
  })

  it('renders without crashing', () => {
    expect(() => renderComponent()).not.toThrow()
  })

  it('display disabled button if no icd codes', async () => {
    renderComponent()

    await expect(screen.getByText('Ta hjälp av ICF')).toBeDisabled()
  })

  it('display disabled button if disabled prop is true', async () => {
    renderComponent(undefined, undefined, undefined, true)
    setDefaultIcfState()

    await expect(screen.getByText('Ta hjälp av ICF')).toBeDisabled()
  })

  it.skip('display tooltip if no icd codes', async () => {
    renderComponent()
    const expected = 'Ange minst en diagnos för att få ICF-stöd.'

    await userEvent.hover(screen.getByText('Ta hjälp av ICF'))

    expect(screen.getByText(expected)).toBeInTheDocument()
  })

  it('display enabled button if icd codes exist', async () => {
    renderComponent()
    setDefaultIcfState()

    await expect(screen.getByText('Ta hjälp av ICF')).toBeEnabled()
  })

  it('display no infoText before ICF button is clicked', () => {
    const expected = 'Välj enbart de problem som påverkar patienten.'
    renderComponent(expected)
    setDefaultIcfState()

    expect(screen.queryByText(expected)).not.toBeInTheDocument()
  })

  it('display infoText after ICF button is clicked', async () => {
    const expected = 'Välj enbart de problem som påverkar patienten.'
    renderAndOpenDropdown(expected)

    await expect(screen.getByText(expected)).toBeVisible()
  })

  it('display icd codes after ICF button is clicked', () => {
    const icfData = fakeIcfResponse()
    renderAndOpenDropdown()
    expect(screen.getAllByText(icfData.activityLimitation?.commonCodes.icd10Codes[0].title ?? '')[0]).toBeInTheDocument()
    expect(screen.getAllByText(icfData.activityLimitation?.commonCodes.icd10Codes[1].title ?? '')[0]).toBeInTheDocument()
  })

  it('display description when expanding show more', async () => {
    const icfData = fakeIcfResponse()
    const sut = icfData.activityLimitation?.commonCodes.icfCodes[0]
    const expected = sut?.description
    renderAndOpenDropdown()

    await userEvent.click(screen.getAllByTestId(`${sut?.title}-showmore`)[0])

    expect(screen.getByText(`${expected}`)).toBeInTheDocument()
  })

  it('hides description when expanding and de-expanding show more', async () => {
    const icfData = fakeIcfResponse()
    const sut = icfData.activityLimitation?.commonCodes.icfCodes[0]
    const expected = sut?.description
    renderAndOpenDropdown()

    await userEvent.click(screen.getAllByTestId(`${sut?.title}-showmore`)[0])
    await userEvent.click(screen.getAllByTestId(`${sut?.title}-showmore`)[0])

    expect(screen.queryByText(`${expected}`)).not.toBeInTheDocument()
  })

  it('display link in footer to socialstyrelsen', async () => {
    renderAndOpenDropdown()

    expect(screen.getByText('Läs mer om ICF hos Socialstyrelsen')).toBeInTheDocument()
    await expect(screen.getByText('Läs mer om ICF hos Socialstyrelsen')).toHaveAttribute(
      'href',
      'https://www.socialstyrelsen.se/statistik-och-data/klassifikationer-och-koder/icf'
    )
  })

  it('shall display close button in modal', () => {
    renderAndOpenDropdown()

    expect(screen.getByRole('button', { name: /stäng/i })).toBeInTheDocument()
  })

  it('checkbox is checked if icf id is passed to component', async () => {
    const icfData = fakeIcfResponse()
    const icfValues = icfData.activityLimitation?.commonCodes.icfCodes.map((code) => code.title)
    renderAndOpenDropdown(undefined, icfData.activityLimitation, icfValues)

    await expect(screen.getByRole('checkbox', { name: icfData.activityLimitation?.commonCodes.icfCodes[0].title })).toBeChecked()
  })

  it('shall display chosen values', () => {
    const icfData = fakeIcfResponse()
    const icfValues = icfData.activityLimitation?.commonCodes.icfCodes.map((code) => code.title)
    updateOriginalIcd10Codes()
    renderComponent(undefined, icfData.activityLimitation, icfValues)

    icfValues?.forEach(async (value) => {
      const valueTitle = screen.getByText(value)
      await expect(valueTitle).toBeVisible()
    })
  })

  it('shall display collections label', () => {
    const icfData = fakeIcfResponse()
    const icfValues = icfData.activityLimitation?.commonCodes.icfCodes.map((code) => code.title)
    updateOriginalIcd10Codes()
    renderComponent(undefined, icfData.activityLimitation, icfValues)

    expect(screen.getByText(COLLECTIONS_LABEL)).toBeInTheDocument()
  })

  it('shall display chosen values if no icd codes', () => {
    const icfData = fakeIcfResponse()
    const icfValues = icfData.activityLimitation?.commonCodes.icfCodes.map((code) => code.title)
    renderComponent(undefined, icfData.activityLimitation, icfValues)

    icfValues?.forEach(async (value) => {
      const valueTitle = screen.getByText(value)
      await expect(valueTitle).toBeVisible()
    })
  })

  it('shall show info symbol that support is for another icd10 code', () => {
    const icfData = fakeIcfResponse()
    const icfValues = icfData.activityLimitation?.commonCodes.icfCodes.map((code) => code.title)
    renderAndOpenDropdown(undefined, icfData.activityLimitation, icfValues)
    testStore.dispatch(setOriginalIcd10Codes(['A02'])) // remove one original code
    expect(screen.getByTestId('originalWarningIcf')).toBeInTheDocument()
  })

  it('shall not show info symbol that support exists for another icd10 code', () => {
    const icfData = fakeIcfResponse()
    updateOriginalIcd10Codes()
    const icfValues = icfData.activityLimitation?.commonCodes.icfCodes.map((code) => code.title)
    renderAndOpenDropdown(undefined, icfData.activityLimitation, icfValues)
    expect(screen.queryByTestId('originalWarningIcf')).not.toBeInTheDocument()
  })

  it('should close dropdown on escape press', async () => {
    const expectedText = 'Test'
    const icfData = fakeIcfResponse()
    const icfValues = icfData.activityLimitation?.commonCodes.icfCodes.map((code) => code.title)
    renderAndOpenDropdown(expectedText, icfData.activityLimitation, icfValues)
    await userEvent.keyboard('{escape}')
    expect(screen.queryByText(expectedText)).not.toBeInTheDocument()
  })

  it('should have correct tab order', async () => {
    const expectedText = 'Test'
    const icfData = fakeIcfResponse()
    const icfValues = icfData.activityLimitation?.commonCodes.icfCodes.map((code) => code.title)
    renderAndOpenDropdown(expectedText, icfData.activityLimitation, icfValues)
    testStore.dispatch(setOriginalIcd10Codes(['A02'])) // remove one code

    // eslint-disable-next-line testing-library/no-node-access
    screen.getAllByText('Covid-19, virus identifierat')[0].closest('#icfDropdown-test') as Element

    await userEvent.tab()
    // eslint-disable-next-line testing-library/no-node-access
    await expect(screen.getByText('Covid-19, virus identifierat').querySelector('img')).toHaveFocus()

    await userEvent.tab()
    await expect(screen.getByLabelText('title 0')).toHaveFocus()

    await userEvent.tab()
    await expect(screen.getByTestId('title 0-showmore')).toHaveFocus()
  })
})

// The diagnoses are in the store before the render, and the open is awaited, so the panel is there when a test reads it.
// The cases above it predate that and are skipped.
describe('IcfDropdown, open', () => {
  const DIAGNOSES = ['Andra salmonellainfektioner', 'Covid-19, virus identifierat']

  const renderOpen = async (onAddCode?: (icfCodeToAdd: string) => void) => {
    setDefaultIcfState()
    renderComponent(undefined, undefined, undefined, undefined, onAddCode)
    await toggleIcfDropdown()
  }

  beforeEach(() => {
    testStore = configureApplicationStore([])
  })

  it('heads each group with its diagnoses alone, with no line before them', async () => {
    await renderOpen()

    expect(screen.queryByText(/ICF-kategorier gemensamma för/)).not.toBeInTheDocument()
    expect(screen.queryByText(/ICF-kategorier för/)).not.toBeInTheDocument()
    // the common group's heading names both diagnoses, and each unique group's its own
    for (const diagnosis of DIAGNOSES) {
      expect(screen.getAllByText(diagnosis)).toHaveLength(2)
    }
  })

  it('shows the rows without stripes', async () => {
    await renderOpen()

    // a row, which holds a checkbox and its toggle, has no role: it is found from its toggle's test id
    const rows = screen
      .getAllByTestId(/-showmore$/)
      // eslint-disable-next-line testing-library/no-node-access -- see above
      .map((toggle) => toggle.closest('.ids-pb-4'))
    expect(rows[0]).toBeInstanceOf(HTMLElement)
    expect(rows[1]).toBeInstanceOf(HTMLElement)
    expect(rows[0]?.className).toBe(rows[1]?.className)
  })

  it('reads "Visa mer" on the toggle, then "Visa mindre" once the description shows', async () => {
    await renderOpen()

    const toggle = screen.getAllByRole('button', { name: /visa mer/i })[0]
    expect(toggle).toHaveTextContent(/^Visa mer$/)
    await userEvent.click(toggle)
    expect(toggle).toHaveTextContent(/^Visa mindre$/)
  })

  it('tabs from the last row to the link to Socialstyrelsen, then to "Stäng", in the order they are shown', async () => {
    await renderOpen()

    const toggles = screen.getAllByRole('button', { name: /visa mer/i })
    act(() => toggles[toggles.length - 1].focus())

    await userEvent.tab()
    expect(screen.getByRole('link', { name: 'Läs mer om ICF hos Socialstyrelsen' })).toHaveFocus()
    await userEvent.tab()
    expect(screen.getByRole('button', { name: 'Stäng' })).toHaveFocus()
  })

  it('closes on a second click on "Ta hjälp av ICF"', async () => {
    await renderOpen()

    await toggleIcfDropdown()

    expect(screen.queryByRole('button', { name: 'Stäng' })).not.toBeInTheDocument()
  })

  // In a browser a scroll on focus moves the page between mousedown and mouseup, so the first click checks nothing.
  it("scrolls nothing when a click focuses an option's checkbox", async () => {
    await renderOpen()
    const scrollIntoView = vi.spyOn(HTMLElement.prototype, 'scrollIntoView')
    onTestFinished(() => scrollIntoView.mockRestore())

    await userEvent.click(screen.getAllByRole('checkbox')[0])

    expect(scrollIntoView).not.toHaveBeenCalled()
  })

  it("adds an option's code on a click on its checkbox", async () => {
    const onAddCode = vi.fn()
    await renderOpen(onAddCode)
    // the faker's titles are random words, each shown once per group, so the checkbox is picked by its place
    const checkbox = screen.getAllByRole('checkbox')[0]

    await userEvent.click(checkbox)

    expect(onAddCode).toHaveBeenCalledOnce()
    expect(onAddCode).toHaveBeenCalledWith(checkbox.getAttribute('value'))
  })
})
