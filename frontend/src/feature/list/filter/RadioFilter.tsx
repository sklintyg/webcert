import { useAppSelector } from '../../../store/store'
import type { ChangeEvent } from 'react'
import RadioButton from '../../../components/Inputs/RadioButton'
import { getActiveListFilterValue } from '../../../store/list/listSelectors'
import type { ListFilterRadioConfig, ListFilterValue, ListFilterValueRadio } from '../../../types'
import { ListFilterType } from '../../../types'
import { FilterWrapper } from './filterStyles'

interface Props {
  config: ListFilterRadioConfig
  onChange: (value: ListFilterValue, id: string) => void
}

const RadioFilter = ({ config, onChange }: Props) => {
  const val = useAppSelector(getActiveListFilterValue(config.id)) as ListFilterValueRadio

  const onFilterChange = (event: ChangeEvent<HTMLInputElement>) => {
    const value: ListFilterValueRadio = {
      type: ListFilterType.RADIO,
      value: event.target.value,
    }
    onChange(value, config.id)
  }

  return (
    <FilterWrapper role="radiogroup" className="flex flex-wrap gap-5">
      {config.values.map(({ id, name }) => (
        <RadioButton key={id} light label={name} onChange={onFilterChange} id={id} value={id} checked={val?.value === id} />
      ))}
    </FilterWrapper>
  )
}

export default RadioFilter
