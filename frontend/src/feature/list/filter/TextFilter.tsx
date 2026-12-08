import { useAppSelector } from '../../../store/store'
import type { ChangeEvent } from 'react'
import { getActiveListFilterValue } from '../../../store/list/listSelectors'
import { FilterWrapper } from './filterStyles'
import TextInput from '../../../components/Inputs/TextInput'
import type { ListFilterConfig, ListFilterValue, ListFilterValueText } from '../../../types'
import { ListFilterType } from '../../../types'

interface Props {
  config: ListFilterConfig
  onChange: (value: ListFilterValue, id: string) => void
}

const ListFilterComponent = ({ config, onChange }: Props) => {
  const value = useAppSelector(getActiveListFilterValue(config.id)) as ListFilterValue

  const onTextFilterChange = (event: ChangeEvent<HTMLInputElement>) => {
    const value: ListFilterValueText = {
      type: ListFilterType.TEXT,
      value: event.target.value,
    }
    onChange(value, config.id)
  }

  return (
    <FilterWrapper cell>
      <TextInput
        onChange={onTextFilterChange}
        value={value ? (value as ListFilterValueText).value : ''}
        label={config.title}
        id={config.id}
        light
      />
    </FilterWrapper>
  )
}

export default ListFilterComponent
