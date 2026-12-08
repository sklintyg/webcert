import type { CertificateDataConfig, CheckboxCode, ConfigUeCheckboxMultipleCodes, ValueCode, ValueCodeList } from '../../../types'
import { ConfigLayout, ConfigTypes } from '../../../types'
import { Badge } from '../Badge'

const getCodeListText = (id: string, config: CertificateDataConfig) => {
  const item = (config.list as CheckboxCode[]).find((item) => item.id === id)
  return item ? item.label : ''
}
const getCodeListConfigIndex = (id: string, config: CertificateDataConfig) => {
  return (config.list as CheckboxCode[]).findIndex((item) => item.id === id)
}

const isInline = (config: CertificateDataConfig) => {
  return config.type === ConfigTypes.UE_CHECKBOX_MULTIPLE_CODE && (config as ConfigUeCheckboxMultipleCodes).layout === ConfigLayout.INLINE
}

function getCompareFunction(config: CertificateDataConfig) {
  return (a: ValueCode, b: ValueCode) => getCodeListConfigIndex(a.id, config) - getCodeListConfigIndex(b.id, config)
}

export const UvCodeList = ({ value, config }: { value: ValueCodeList; config: CertificateDataConfig }) => {
  if (value.list.length > 0) {
    return (
      <Badge>
        {isInline(config) ? (
          // One text, so that the codes wrap at the answer's width as a sentence does: Badge is a block.
          (value.list as ValueCode[])
            .slice()
            .sort(getCompareFunction(config))
            .map((v) => getCodeListText(v.id, config))
            .join(', ')
        ) : (
          <ul>
            {(value.list as ValueCode[])
              .slice()
              .sort(getCompareFunction(config))
              .map((v) => (
                <li key={v.id}>{getCodeListText(v.id, config)}</li>
              ))}
          </ul>
        )}
      </Badge>
    )
  }
  return (
    <Badge>
      <p>Ej angivet</p>
    </Badge>
  )
}
