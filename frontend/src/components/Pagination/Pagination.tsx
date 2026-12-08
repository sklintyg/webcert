import '@inera/ids-design/components/list-pagination/list-pagination.css'
import classNames from 'classnames'
import { range } from 'lodash-es'
import { useState } from 'react'
import { NumberOfHitsText } from './NumberOfHitsText'
import { PaginationButton } from './PaginationButton'

const getStartFrom = (index: number, pageSize: number) => {
  return (index - 1) * pageSize
}

/**
 * The list's pagination in CSS only, from `@inera/ids-design` 9.6.1's `list-pagination`: the hit
 * count is its summary, and the page numbers are its list, items and buttons. Its own prev and next
 * icon buttons are not used: the four text buttons Figma draws stay, as tertiary small buttons, and
 * the hit count and the buttons share one row, as Figma draws them.
 */
export function Pagination({
  onPageChange,
  pageSize,
  totalCount,
  startFrom,
  pagesPerTuple,
}: {
  onPageChange: (startFrom: number) => void
  pageSize: number
  totalCount: number
  startFrom: number
  pagesPerTuple: number
}) {
  const startAt = Math.min(totalCount - 1, startFrom)
  const currentPage = Math.floor(startAt / pageSize) + 1
  const totalPages = Math.ceil(totalCount / pageSize)
  const finalPageTuple = Math.ceil(totalPages / pagesPerTuple)
  const [currentPageTuple, updateCurrentPageTuple] = useState(
    Math.min(finalPageTuple, Math.floor(startAt / (pageSize * pagesPerTuple) + 1))
  )
  const numberOfPages = currentPageTuple === finalPageTuple ? totalPages - (finalPageTuple - 1) * pagesPerTuple : pagesPerTuple
  const pageTupleStartAt = (currentPageTuple - 1) * pagesPerTuple + 1

  if (totalPages === 0) {
    return null
  }

  return (
    <div className="ids-list-pagination ids-pt-3 ids-pb-5">
      <div className="flex items-baseline justify-between">
        <NumberOfHitsText
          totalPages={totalPages}
          page={currentPage}
          startFrom={getStartFrom(currentPage, pageSize)}
          totalCount={totalCount}
          pageSize={pageSize}
        />
        {totalPages > 1 && (
          <div className="flex items-center gap-2">
            <PaginationButton disabled={currentPageTuple === 1} onClick={() => updateCurrentPageTuple(currentPageTuple - 1)}>
              Visa färre
            </PaginationButton>
            <PaginationButton disabled={currentPage === 1} onClick={() => onPageChange(getStartFrom(currentPage - 1, pageSize))}>
              Föregående
            </PaginationButton>
            <div aria-activedescendant={'page-button-' + currentPage} tabIndex={-1} className="ids-list-pagination__content">
              <ul className="ids-list-pagination__list">
                {range(pageTupleStartAt, pageTupleStartAt + numberOfPages).map((pageIndex) => (
                  <li
                    key={pageIndex}
                    className={classNames('ids-list-pagination__list-item', {
                      'ids-list-pagination__list-item--current': currentPage === pageIndex,
                    })}
                  >
                    <PaginationButton
                      variant="page"
                      onClick={() => onPageChange(getStartFrom(pageIndex, pageSize))}
                      active={currentPage === pageIndex}
                    >
                      {pageIndex}
                    </PaginationButton>
                  </li>
                ))}
              </ul>
            </div>
            <PaginationButton disabled={currentPage === totalPages} onClick={() => onPageChange(getStartFrom(currentPage + 1, pageSize))}>
              Nästa
            </PaginationButton>
            <PaginationButton disabled={currentPageTuple === finalPageTuple} onClick={() => updateCurrentPageTuple(currentPageTuple + 1)}>
              Visa mer
            </PaginationButton>
          </div>
        )}
      </div>
    </div>
  )
}
