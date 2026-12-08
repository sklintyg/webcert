import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Provider } from 'react-redux'
import { fakeListConfig } from '../../faker/list/fakeListConfig'
import { fakeListFilter } from '../../faker/list/fakeListFilter'
import { configureApplicationStore } from '../../store/configureApplicationStore'
import { ErrorCode, ErrorType } from '../../store/error/errorReducer'
import { performListSearch, setListError, updateActiveListFilterValue } from '../../store/list/listActions'
import dispatchHelperMiddleware, { clearDispatchedActions, dispatchedActions } from '../../store/test/dispatchHelperMiddleware'
import type { ListFilter, TableHeading } from '../../types'
import { CertificateListItemValueType, ListFilterType } from '../../types'
import { ListTable } from './ListTable'

const CAPTION = 'Ej signerade utkast'

const headings: TableHeading[] = [
  {
    id: 'SAVED',
    title: 'Senast sparat',
    type: CertificateListItemValueType.DATE,
    description: '<ul><li>Senast sparat utkast</li></ul>',
    defaultAscending: false,
  },
  {
    id: 'PATIENT',
    title: 'Patient',
    type: CertificateListItemValueType.TEXT,
    description: 'Patienten',
    defaultAscending: true,
  },
]

const sortedBy = (orderBy: string, ascending: boolean): ListFilter =>
  fakeListFilter({
    values: {
      ORDER_BY: { type: ListFilterType.ORDER, value: orderBy },
      ASCENDING: { type: ListFilterType.BOOLEAN, value: ascending },
    },
  })

let testStore: EnhancedStore

const buttonHeading: TableHeading = {
  id: 'OPEN',
  title: '',
  type: CertificateListItemValueType.OPEN_BUTTON,
  description: '',
  defaultAscending: false,
}

const renderComponent = ({
  filter = sortedBy('SAVED', true),
  isLoadingContent = false,
  isEmptyList = false,
  tableHeadings = headings,
}: { filter?: ListFilter; isLoadingContent?: boolean; isEmptyList?: boolean; tableHeadings?: TableHeading[] } = {}) =>
  render(
    <Provider store={testStore}>
      <ListTable
        caption={CAPTION}
        headings={tableHeadings}
        isLoadingContent={isLoadingContent}
        isEmptyList={isEmptyList}
        filter={filter}
        config={fakeListConfig({ tableHeadings })}
      >
        <tr>
          <td>2026-10-23</td>
          <td>Tolvan Tolvansson</td>
        </tr>
      </ListTable>
    </Provider>
  )

describe('ListTable', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([dispatchHelperMiddleware])
    clearDispatchedActions()
  })

  it('should render the IDS data table, not the legacy table', () => {
    renderComponent()
    expect(screen.getByRole('table')).toHaveClass('ids-data-table')
    expect(screen.getByRole('table')).not.toHaveClass('ic-table')
  })

  it('should name the table by its caption', () => {
    renderComponent()
    expect(screen.getByRole('table', { name: CAPTION })).toBeInTheDocument()
  })

  it('should hide the caption visually', () => {
    renderComponent()
    expect(screen.getByText(CAPTION)).toHaveClass('ids-sr-only')
  })

  it('should sort by a column when its header is clicked', async () => {
    renderComponent()
    await userEvent.click(screen.getByRole('columnheader', { name: /Patient/ }))
    expect(dispatchedActions).toContainEqual(
      updateActiveListFilterValue({ filterValue: { type: ListFilterType.ORDER, value: 'PATIENT' }, id: 'ORDER_BY' })
    )
    expect(dispatchedActions).toContainEqual(performListSearch())
  })

  it.each([
    [true, 'ascending'],
    [false, 'descending'],
  ])('should mark the sorted column with aria-sort when ascending is %s', (ascending, ariaSort) => {
    renderComponent({ filter: sortedBy('SAVED', ascending) })
    expect(screen.getByRole('columnheader', { name: /Senast sparat/ })).toHaveAttribute('aria-sort', ariaSort)
    expect(screen.getByRole('columnheader', { name: /Patient/ })).toHaveAttribute('aria-sort', 'none')
  })

  it('should give a header without a title no aria-sort and no sort button', () => {
    renderComponent({ tableHeadings: [...headings, buttonHeading] })
    const untitled = screen.getByRole('columnheader', { name: '' })
    expect(untitled).not.toHaveAttribute('aria-sort')
    expect(within(untitled).queryByRole('button')).not.toBeInTheDocument()
  })

  it("should give the header tooltip's lists bullets and numbers at the tooltip's own text size", async () => {
    renderComponent()
    await userEvent.hover(screen.getByRole('columnheader', { name: /Senast sparat/ }))
    const description = screen.getByTestId('heading-description')
    expect(description).toHaveClass('[&_ul]:list-disc', '[&_ul]:ml-6', '[&_ol]:list-decimal', '[&_ol]:ml-6')
    expect(description.className).not.toMatch(/\btext-/)
  })

  it('should open no tooltip on a header without a description', async () => {
    renderComponent({ tableHeadings: [...headings, buttonHeading] })
    await userEvent.hover(screen.getByRole('columnheader', { name: '' }))
    expect(screen.queryByTestId('heading-description')).not.toBeInTheDocument()
  })

  it('should show that there are no results when the list is empty', () => {
    renderComponent({ isEmptyList: true })
    expect(screen.getByText('Inga resultat att visa.')).toBeInTheDocument()
    expect(screen.queryByText('Tolvan Tolvansson')).not.toBeInTheDocument()
  })

  it('should span every column with the no results cell', () => {
    renderComponent({ isEmptyList: true })
    expect(screen.getByRole('cell')).toHaveAttribute('colspan', String(headings.length))
  })

  it('should show the spinner and no rows while the list loads', () => {
    renderComponent({ isLoadingContent: true })
    expect(screen.getByTestId('spinner')).toBeInTheDocument()
    expect(screen.queryByText('Tolvan Tolvansson')).not.toBeInTheDocument()
  })

  it('should span every column with the spinner cell', () => {
    renderComponent({ isLoadingContent: true })
    expect(screen.getByRole('cell')).toHaveAttribute('colspan', String(headings.length))
  })

  it('should show the error in place of the table when the search fails', () => {
    testStore.dispatch(setListError({ errorCode: ErrorCode.UNKNOWN_INTERNAL_PROBLEM, type: ErrorType.SILENT, errorId: '1' }))
    renderComponent()
    expect(screen.getByText('Sökningen kunde inte utföras.')).toBeInTheDocument()
    expect(screen.queryByRole('table')).not.toBeInTheDocument()
  })
})
