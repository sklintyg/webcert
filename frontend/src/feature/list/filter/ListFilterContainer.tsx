import { performListSearch, updateActiveListFilterValue, updateDefaultListFilterValues } from '../../../store/list/listActions'
import { getActiveListFilterValue, getHasValidationErrors, getListTotalCount } from '../../../store/list/listSelectors'
import { useAppDispatch, useAppSelector } from '../../../store/store'
import type { ListConfig, ListFilter, ListFilterValue } from '../../../types'
import { CertificateListItemValueType, ListFilterType } from '../../../types'
import ListFilterButtons from '../ListFilterButtons'
import ListPageSizeFilter from '../ListPageSizeFilter'
import { getTooltip } from '../listUtils'
import ListFilterComponent from './ListFilterComponent'

function ListFilterContainer({ config }: Readonly<{ config: ListConfig | undefined; filter: ListFilter | undefined }>) {
  const dispatch = useAppDispatch()
  const totalCount = useAppSelector(getListTotalCount)
  const hasValidationErrors = useAppSelector(getHasValidationErrors)
  const pageSizeFilter = config?.filters.find((filter) => filter.type === ListFilterType.PAGESIZE)
  const pageSizeValue = useAppSelector(getActiveListFilterValue(pageSizeFilter?.id ?? '', ListFilterType.NUMBER))

  if (!config) {
    return null
  }

  const hasSelectFilter = config?.filters.some((filterConfig) => filterConfig.type === ListFilterType.SELECT) ?? false

  const onSearch = () => {
    dispatch(performListSearch())
  }

  const onReset = () => {
    dispatch(updateDefaultListFilterValues(config))
  }

  const onUpdateList = (value: ListFilterValue, id: string) => {
    onFilterChange(value, id)
    onSearch()
  }

  const onFilterChange = (value: ListFilterValue, id: string) => {
    dispatch(updateActiveListFilterValue({ filterValue: value, id: id }))
    if (config.excludeFilterButtons) {
      onSearch()
    }
  }

  return (
    <>
      {/* One wrapping row, Figma 50:3268: the two groups are `ids-contents`, so their filters wrap together. */}
      <div className="flex flex-wrap items-end gap-5 ids-pt-3 ids-pb-5">
        {hasSelectFilter && (
          <div className="ids-contents">
            {config.filters.map(
              (filterConfig) =>
                filterConfig.type === ListFilterType.SELECT && (
                  <ListFilterComponent key={filterConfig.id} config={filterConfig} onChange={onFilterChange} />
                )
            )}
          </div>
        )}
        <div className="ids-contents">
          {config.filters.map(
            (filterConfig) =>
              filterConfig.type !== ListFilterType.SELECT && (
                <ListFilterComponent key={filterConfig.id} config={filterConfig} onChange={onFilterChange} />
              )
          )}
          {!config?.excludeFilterButtons && (
            <ListFilterButtons
              searchTooltip={getTooltip(config, CertificateListItemValueType.SEARCH_BUTTON)}
              resetTooltip={getTooltip(config, CertificateListItemValueType.RESET_BUTTON)}
              onSearch={onSearch}
              onReset={onReset}
              isSearchEnabled={!hasValidationErrors}
            />
          )}
        </div>
      </div>
      <ListPageSizeFilter filter={pageSizeFilter} value={pageSizeValue} totalCount={totalCount ?? 0} onFilterChange={onUpdateList} />
    </>
  )
}

export default ListFilterContainer
