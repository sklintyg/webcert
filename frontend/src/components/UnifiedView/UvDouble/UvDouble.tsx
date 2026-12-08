import type { ConfigUeDouble, ValueDouble } from '../../../types/certificate'
import { formatDouble } from '../../../utils/format/formatDouble'
import { Badge } from '../Badge'

export const UvDouble = ({ value, config }: { value: ValueDouble; config: ConfigUeDouble }) => (
  <Badge>
    {typeof value.value === 'number'
      ? formatDouble(value.value) + (config.unitOfMeasurement ? ' ' + config.unitOfMeasurement : '')
      : 'Ej angivet'}
  </Badge>
)
