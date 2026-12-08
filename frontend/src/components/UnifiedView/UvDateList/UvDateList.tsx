import React from 'react'
import type { ConfigUeCheckboxMultipleDate, ValueDateList } from '../../../types'
import { Badge } from '../Badge'

// 54:4159: each option's label in Heading XS, 4 px over its date in body text; every label 12 px below what stands above it,
// the first included, so the list stands 12 px under the question's heading (1338:16992).
export const UvDateList = ({ config, value }: { config: ConfigUeCheckboxMultipleDate; value: ValueDateList }) => (
  <>
    {config.list.map((element) => {
      const foundValue = value.list.find((v) => v.id === element.id)
      return (
        <React.Fragment key={element.id}>
          <p className="ids-heading-xs ids-mt-3 ids-mb-1">{element.label}</p>
          <Badge>{foundValue ? foundValue.date : 'Ej angivet'}</Badge>
        </React.Fragment>
      )
    })}
  </>
)
