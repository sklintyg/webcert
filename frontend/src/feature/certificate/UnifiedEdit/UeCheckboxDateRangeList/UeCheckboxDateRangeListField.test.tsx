/* eslint-disable react/function-component-definition */
import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { DetachedWindowAPI } from 'happy-dom'
import type { ComponentProps } from 'react'
import { useState } from 'react'
import { Provider } from 'react-redux'
import { fakeCertificateValue } from '../../../../faker'
import { certificateMiddleware } from '../../../../store/certificate/certificateMiddleware'
import { configureApplicationStore } from '../../../../store/configureApplicationStore'
import type { ValueDateRange } from '../../../../types'
import { formatDateToString } from '../../../../utils'
import { UeCheckboxDateRangeListField } from './UeCheckboxDateRangeListField'

let testStore: EnhancedStore

// The window width the CSS media queries see: happy-dom's viewport, which a stubbed innerWidth does not reach.
const setViewportWidth = (width: number) => {
  if (!('happyDOM' in window) || !(window.happyDOM instanceof DetachedWindowAPI)) throw new Error('Not run in happy-dom')
  window.happyDOM.setViewport({ width })
}

const DateRangePickerWrapper = ({ value, ...props }: Omit<ComponentProps<typeof UeCheckboxDateRangeListField>, 'onChange'>) => {
  const [val, setValue] = useState<ValueDateRange>(value)

  return <UeCheckboxDateRangeListField onChange={setValue} value={val} {...props} />
}

const renderDefaultComponent = (fromDate: string | undefined = undefined, toDate: string | undefined = undefined, baseWorkHours = '0') =>
  render(
    <Provider store={testStore}>
      <DateRangePickerWrapper
        baseWorkHours={baseWorkHours}
        disabled={false}
        field="EN_FJARDEDEL"
        periodStartingDate={formatDateToString(new Date())}
        label="25 procent"
        value={fakeCertificateValue.dateRange({ from: fromDate, to: toDate })}
        validationErrors={[]}
        hasValidationError={false}
      />
    </Provider>
  )

describe('Date range picker', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([certificateMiddleware])
    vi.useFakeTimers({ shouldAdvanceTime: true })
    // IDS's token, as its theme declares it: happy-dom leaves an undeclared var() empty.
    document.documentElement.style.setProperty('--ids-120', '7.5rem')
  })

  afterEach(() => {
    vi.runOnlyPendingTimers()
    vi.useRealTimers()
    document.documentElement.style.removeProperty('--ids-120')
    setViewportWidth(1024) // happy-dom's default
  })

  it('renders without crashing', () => {
    expect(() => renderDefaultComponent()).not.toThrow()
  })

  it("keeps the period's label on one line where the row shrinks it", () => {
    renderDefaultComponent()
    expect(screen.getByText('25 procent')).toHaveStyle({ whiteSpace: 'nowrap' })
  })

  it('sizes each date field to a full date beside its calendar button, not to half the row', () => {
    renderDefaultComponent()
    for (const field of [screen.getByLabelText('Fr.o.m'), screen.getByLabelText('t.o.m')]) {
      // happy-dom resolves the token and leaves the sum unevaluated: 7.5rem + 4.25rem = 188px
      // eslint-disable-next-line testing-library/no-node-access -- IDS sizes the field by its wrapper, which has no role
      expect(field.parentElement).toHaveStyle({ width: 'calc(120px + 68px)' })
    }
  })

  it("stacks the date fields at 1284 px, where beside each other they would crowd the period's label", () => {
    setViewportWidth(1284)
    renderDefaultComponent()
    // eslint-disable-next-line testing-library/no-node-access -- the grid that places the two date fields has no role
    expect(document.getElementById('fromWrapper')?.parentElement).toHaveStyle({ gridTemplateColumns: '1fr' })
  })

  it('Fr.o.m has a valid value after checkbox is clicked', async () => {
    renderDefaultComponent()

    const checkbox = screen.getByRole('checkbox')
    await userEvent.click(checkbox)

    expect(screen.getByLabelText<HTMLInputElement>('Fr.o.m').value).toBeTruthy()
  })

  it('Calculates 1 day with 1d/d1', async () => {
    vi.setSystemTime(new Date(2000, 1, 1, 13))
    renderDefaultComponent()

    const checkbox = screen.getByRole('checkbox')
    await userEvent.click(checkbox)
    await userEvent.type(screen.getByLabelText('t.o.m'), '1d{enter}')
    expect(screen.getByLabelText('Fr.o.m')).toHaveValue('2000-02-01')
    expect(screen.getByLabelText('t.o.m')).toHaveValue('2000-02-01')
  })

  it('Calculates 1 week ahead with 1v/v1', async () => {
    vi.setSystemTime(new Date(2000, 1, 1, 13))
    renderDefaultComponent()

    const checkbox = screen.getByRole('checkbox')
    await userEvent.click(checkbox)
    await userEvent.type(screen.getByLabelText('t.o.m'), '1v{enter}')
    expect(screen.getByLabelText('Fr.o.m')).toHaveValue('2000-02-01')
    expect(screen.getByLabelText('t.o.m')).toHaveValue('2000-02-07')
  })

  it('Calculates 1 month ahead with 1m/m1', async () => {
    vi.setSystemTime(new Date(2000, 1, 1, 13))
    renderDefaultComponent()

    const checkbox = screen.getByRole('checkbox')
    await userEvent.click(checkbox)
    await userEvent.type(screen.getByLabelText('t.o.m'), '1m{enter}')
    expect(screen.getByLabelText('Fr.o.m')).toHaveValue('2000-02-01')
    expect(screen.getByLabelText('t.o.m')).toHaveValue('2000-03-02')
  })

  it('displays correct number of sick hours and days for one week', async () => {
    renderDefaultComponent(undefined, undefined, '40')

    await userEvent.click(screen.getByRole('checkbox'))
    await userEvent.type(screen.getByLabelText('t.o.m'), '1v{enter}')

    expect(await screen.findByText('Arbetstid: 30 timmar/vecka')).toBeInTheDocument()
    expect(screen.getByText('i 7 dagar.', { exact: false })).toBeInTheDocument()
  })

  it('displays correct number of sick hours and days for one month', async () => {
    renderDefaultComponent(undefined, undefined, '40')

    await userEvent.click(screen.getByRole('checkbox'))
    await userEvent.type(screen.getByLabelText('t.o.m'), '1m{enter}')

    expect(await screen.findByText('Arbetstid: 30 timmar/vecka')).toBeInTheDocument()
    expect(screen.getByText('i 31 dagar', { exact: false })).toBeInTheDocument()
  })

  it('displays no sick hours/days when missing base work hours', async () => {
    renderDefaultComponent(undefined, undefined, '')

    await userEvent.click(screen.getByRole('checkbox'))
    await userEvent.type(screen.getByLabelText('t.o.m'), '1m{enter}')

    expect(screen.queryByText('Arbetstid:')).not.toBeInTheDocument()
  })

  it('displays no sick hours/days when missing period dates', () => {
    renderDefaultComponent(undefined, undefined, '40')
    expect(screen.queryByText('Arbetstid:')).not.toBeInTheDocument()
  })

  it("opens the t.o.m calendar on the fr.o.m's month while t.o.m is empty, and on its own month once it holds a date", async () => {
    vi.setSystemTime(new Date(2026, 10, 3, 12))
    const { unmount } = renderDefaultComponent('2027-01-10', undefined)

    await userEvent.click(screen.getAllByRole('button', { name: 'Öppna kalendern' })[1])
    expect(screen.getByText('januari 2027', { ignore: '[aria-live]' })).toBeInTheDocument()

    unmount()
    renderDefaultComponent('2027-01-10', '2027-02-10')

    await userEvent.click(screen.getAllByRole('button', { name: 'Öppna kalendern' })[1])
    expect(screen.getByText('februari 2027', { ignore: '[aria-live]' })).toBeInTheDocument()
  })

  it('displays no sick hours when value is cleared', async () => {
    renderDefaultComponent(undefined, undefined, '0')

    await userEvent.click(screen.getByRole('checkbox'))
    await userEvent.type(screen.getByLabelText('t.o.m'), '1v{enter}')

    expect(screen.queryByText('Arbetstid:', { exact: false })).not.toBeInTheDocument()
  })
})
