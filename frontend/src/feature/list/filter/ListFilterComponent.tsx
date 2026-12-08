import type {
  ListFilterConfig,
  ListFilterDateRangeConfig,
  ListFilterRadioConfig,
  ListFilterSelectConfig,
  ListFilterValue,
} from '../../../types'
import { ListFilterType } from '../../../types'
import DateRangeFilter from './DateRangeFilter'
import PersonIdFilter from './PersonIdFilter'
import RadioFilter from './RadioFilter'
import SelectFilter from './SelectFilter'
import TextFilter from './TextFilter'

interface Props {
  /** For this filter and sub-components */
  config: ListFilterConfig
  /** Action to trigger when something changes. */
  onChange: (value: ListFilterValue, id: string) => void
}

/**
 * Generates a components for filtering a table based on provided configuration.
 */
const ListFilterComponent = ({ config, onChange }: Props) => {
  const getFilterComponent = (): React.ReactNode => {
    switch (config.type) {
      case ListFilterType.TEXT:
        return <TextFilter config={config} onChange={onChange} />
      case ListFilterType.PERSON_ID:
        return <PersonIdFilter config={config} onChange={onChange} />
      case ListFilterType.SELECT:
        return <SelectFilter config={config as ListFilterSelectConfig} onChange={onChange} />
      case ListFilterType.DATE_RANGE:
        return <DateRangeFilter config={config as ListFilterDateRangeConfig} onChange={onChange} />
      case ListFilterType.RADIO:
        return <RadioFilter config={config as ListFilterRadioConfig} onChange={onChange} />
      default:
        return null
    }
  }

  return <>{getFilterComponent()}</>
}

export default ListFilterComponent
