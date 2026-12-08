import '@inera/ids-design/components/tag/tag.css'
import styled from 'styled-components'
import { IDSCard } from '../../commonComponents/Card/Card'
import { ValuesWrapper } from './Styles'

// Figma 413:8868: the chosen values in a card on the information background, as the signed certificate shows them
const ValuesCard = styled(IDSCard)`
  --IDS-CARD__BACKGROUND-COLOR: var(--ids-color-feedback-background-information);
`

interface IcfChosenValuesProps {
  collectionsLabel: string
  chosenIcfCodeValues: string[] | undefined
}

const IcfChosenValues = ({ collectionsLabel, chosenIcfCodeValues }: IcfChosenValuesProps) => {
  return (
    <ValuesCard className="ids-mt-1 ids-mb-2">
      <p className="ids-mb-1 font-bold">{collectionsLabel}</p>
      <ValuesWrapper>
        {chosenIcfCodeValues?.map((code) => (
          <span key={code} className="ids-tag">
            <span className="ids-tag__content">{code}</span>
          </span>
        ))}
      </ValuesWrapper>
    </ValuesCard>
  )
}

export default IcfChosenValues
