import { classNames } from '../../../commonComponents'
import { isEmpty } from 'lodash-es'

export function PPResultPart({ title, value, fallback = 'Ej angivet' }: { title: string; value?: string; fallback?: string }) {
  return (
    <div>
      <p className="ids-heading-xs">{title}</p>
      <p className={classNames('ids-body', !value && 'italic')}>{isEmpty(value) ? fallback : value}</p>
    </div>
  )
}
