import type { ConfigUeCauseOfDeath, ValueCauseOfDeath } from '../../../types'
import { Badge } from '../Badge'
import { CauseOfDeathLetter } from './CauseOfDeathLetter'

export const UvCauseOfDeath = ({ value, config }: { value: ValueCauseOfDeath; config: ConfigUeCauseOfDeath }) => {
  const chosenSpec = config.causeOfDeath.specifications.find((item) => item.code === value.specification.code)
  const description = value.description?.text ?? 'Ej angivet'
  const debut = value.debut?.date ?? 'Ej angivet'
  const specification = chosenSpec?.label ?? 'Ej angivet'
  return (
    <div className="flex">
      {config.label && <CauseOfDeathLetter data-testid="cause-of-death-letter">{config.label}</CauseOfDeathLetter>}
      <div>
        <div>
          <p className="ids-heading-xs ids-mb-3">Beskrivning</p>
          <Badge>{description}</Badge>
        </div>
        <div className="ids-mt-3">
          <p className="ids-heading-xs ids-mb-3">Ungefärlig debut</p>
          <Badge>{debut}</Badge>
        </div>
        <div className="ids-mt-3">
          <p className="ids-heading-xs ids-mb-3">Specificera tillståndet</p>
          <Badge>{specification}</Badge>
        </div>
      </div>
    </div>
  )
}
