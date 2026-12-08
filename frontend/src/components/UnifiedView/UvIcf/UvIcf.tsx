import React from 'react'
import styled from 'styled-components'
import { IDSCard } from '../../../commonComponents/Card/Card'
import type { ConfigUeIcf, ValueIcf } from '../../../types'
import { Badge } from '../Badge'

// 1016:15949: the chosen ICF items in a card on the information background, the answer's text after it.
const IcfCard = styled(IDSCard)`
  --IDS-CARD__BACKGROUND-COLOR: var(--ids-color-feedback-background-information);
`

const IcfCode = styled.p`
  flex-shrink: 0;
`

export const UvIcf = ({ value, config }: { value: ValueIcf; config: ConfigUeIcf }) => {
  const icfCodes = value.icfCodes as string[]
  const icfTextValue = value.text as string
  const collectionsLabel = config.collectionsLabel
  if ((icfCodes && icfCodes.length) || (icfTextValue && icfTextValue.length)) {
    return (
      <>
        {icfCodes && icfCodes.length > 0 && (
          <IcfCard className="ids-mb-3">
            <p className="font-bold">{collectionsLabel}</p>
            <div className="flex flex-wrap">
              {icfCodes.map((code, i) => (
                <React.Fragment key={code}>
                  <IcfCode>{code}</IcfCode>
                  {i !== icfCodes.length - 1 && <span className="ids-mx-1">-</span>}
                </React.Fragment>
              ))}
            </div>
          </IcfCard>
        )}
        <Badge>
          <p>{icfTextValue}</p>
        </Badge>
      </>
    )
  }
  return (
    <Badge>
      <p>Ej angivet</p>
    </Badge>
  )
}
