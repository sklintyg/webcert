import { Tooltip, TooltipContent, TooltipTrigger } from '../../commonComponents'
import parse from 'html-react-parser'
import { Table } from '../../components/Table/Table'
import { HTML_LIST_CLASSES } from '../../components/utils/htmlListClasses'
import DisplayError from '../../components/error/DisplayError'
import InfoBox from '../../components/utils/InfoBox'
import Spinner from '../../components/utils/Spinner'
import { performListSearch, updateActiveListFilterValue, updateIsSortingList } from '../../store/list/listActions'
import { getListError } from '../../store/list/listSelectors'
import { useAppDispatch, useAppSelector } from '../../store/store'
import type { ListConfig, ListFilter, TableHeading } from '../../types'
import { CertificateListItemValueType, ListFilterType } from '../../types'
import { SortingArrow } from './SortingArrow'

const getOrderBy = (filter: ListFilter | undefined) => {
  const val = filter?.values?.['ORDER_BY']
  if (val?.type === ListFilterType.ORDER) {
    return val.value ?? ''
  }
  return ''
}

const getAscending = (filter: ListFilter | undefined) => {
  const val = filter?.values?.['ASCENDING']
  if (val?.type === ListFilterType.BOOLEAN) {
    return val.value
  }
  return false
}

const getAriaSort = (headingId: string, filter: ListFilter | undefined): React.AriaAttributes['aria-sort'] => {
  if (getOrderBy(filter) !== headingId) {
    return 'none'
  }
  return getAscending(filter) ? 'ascending' : 'descending'
}

/**
 * The lists' table: S1's `Table`, `@inera/ids-design` 9.6.1's `ids-data-table`, as Figma 50:7257
 * draws it. The caption names the table for screen readers only, the page's heading says the same
 * on screen. A header with a title carries `aria-sort`; the sorted column has no tint of its own,
 * its sort button's arrow shows the order, centred on the heading's text. The forwarded column is
 * no wider than its heading, so its check sits under it. The loading and empty
 * rows' cell spans every column, the spinner centred in it: its top margin matches the padding of
 * the empty text line `Spinner` renders under it.
 */
export function ListTable({
  caption,
  isLoadingContent,
  isEmptyList,
  children,
  headings,
  filter,
  config,
}: Readonly<{
  caption?: string
  children: React.ReactNode
  headings: TableHeading[]
  isLoadingContent: boolean
  isEmptyList: boolean
  filter: ListFilter | undefined
  config: ListConfig
}>) {
  const dispatch = useAppDispatch()
  const listError = useAppSelector(getListError)

  if (listError) {
    return (
      <InfoBox type="error">
        <DisplayError errorCode={listError?.errorCode} fallback="Sökningen kunde inte utföras." />
      </InfoBox>
    )
  }

  const updateSortingOfList = (event: React.MouseEvent<HTMLTableCellElement>) => {
    if (event.currentTarget.innerHTML) {
      const updatedOrderBy = event.currentTarget.id
      const isCurrentSorting = getOrderBy(filter) === updatedOrderBy
      const defaultSortOrder = config.tableHeadings.find((heading) => heading.id === updatedOrderBy)?.defaultAscending
      const ascendingValue = isCurrentSorting ? !getAscending(filter) : Boolean(defaultSortOrder)

      dispatch(
        updateActiveListFilterValue({
          filterValue: { type: ListFilterType.ORDER, value: updatedOrderBy },
          id: 'ORDER_BY',
        })
      )

      dispatch(
        updateActiveListFilterValue({
          filterValue: { type: ListFilterType.BOOLEAN, value: ascendingValue },
          id: 'ASCENDING',
        })
      )

      dispatch(updateIsSortingList(true))
      dispatch(performListSearch())
    }
  }

  return (
    <Table>
      <thead>
        <tr>
          {headings.map((heading) => {
            const headerCell = (
              <th
                key={heading.id + '-heading'}
                id={heading.id}
                tabIndex={0}
                scope="col"
                aria-sort={heading.title ? getAriaSort(heading.id, filter) : undefined}
                onClick={updateSortingOfList}
                className={heading.type === CertificateListItemValueType.FORWARD ? 'cursor-pointer w-[1%]' : 'cursor-pointer'}
              >
                <span className="inline-flex items-center">
                  <span className="ids-mr-2">{heading.title}</span>
                  {heading.title && <SortingArrow id={heading.id} orderBy={getOrderBy(filter)} ascending={getAscending(filter)} />}
                </span>
              </th>
            )

            // A header without a description gets no tooltip: an empty one would open on hover.
            if (!heading.description) {
              return headerCell
            }

            return (
              <Tooltip key={heading.id + '-heading'}>
                <TooltipTrigger asChild>{headerCell}</TooltipTrigger>
                <TooltipContent small>
                  {/* The description is backend HTML: its lists get IDS's bullets and indent, at the tooltip's text size. */}
                  <div data-testid="heading-description" className={HTML_LIST_CLASSES}>
                    {parse(heading.description)}
                  </div>
                </TooltipContent>
              </Tooltip>
            )
          })}
        </tr>
      </thead>
      {caption && <caption className="ids-sr-only">{caption}</caption>}
      <tbody>
        {!isLoadingContent && !isEmptyList && <>{children}</>}
        {isLoadingContent && (
          <tr>
            <td colSpan={headings.length}>
              <Spinner className="mx-auto ids-mt-3" />
            </td>
          </tr>
        )}
        {!isLoadingContent && isEmptyList && (
          <tr>
            <td colSpan={headings.length}>
              <p>Inga resultat att visa.</p>
            </td>
          </tr>
        )}
      </tbody>
    </Table>
  )
}
