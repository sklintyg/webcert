import { Tooltip, TooltipContent, TooltipTrigger } from '../../commonComponents'
import styled from 'styled-components'
import type { PatientListInfo } from '../../types/list'
import { formatPersonId } from '../../utils/personIdValidatorUtils'

const Wrapper = styled.div`
  display: flex;
  align-items: center;
  gap: 12px;
`

const IconsWrapper = styled.div`
  display: flex;
  align-items: center;
  gap: 6px;
`

interface Props {
  info: PatientListInfo
}

/** The patient's id and flags, each flag IDS 9.6.1's small glyph, a focusable tooltip trigger named by its text. */
const PatientListInfoContent = ({ info }: Props) => {
  return (
    <Wrapper>
      {formatPersonId(info.id)}
      <IconsWrapper>
        {info.protectedPerson && (
          <Tooltip>
            <TooltipTrigger asChild>
              <span
                className="ids-icon-locked-small ids-icon--color-preset-1"
                role="img"
                tabIndex={0}
                aria-label="Symbol för att visa att patienten har skyddade personuppgifter."
              />
            </TooltipTrigger>
            <TooltipContent small>Patienten har skyddade personuppgifter.</TooltipContent>
          </Tooltip>
        )}
        {info.testIndicated && (
          <Tooltip>
            <TooltipTrigger asChild>
              <span
                className="ids-icon-information-small ids-icon--color-information"
                role="img"
                tabIndex={0}
                aria-label="Symbol för att visa att patienten är en valideringsperson."
              />
            </TooltipTrigger>
            <TooltipContent small>Patienten är en valideringsperson.</TooltipContent>
          </Tooltip>
        )}
        {info.deceased && (
          <Tooltip>
            <TooltipTrigger asChild>
              <span
                className="ids-icon-attention-small ids-icon--color-error"
                role="img"
                tabIndex={0}
                aria-label="Symbol för att visa att patienten är avliden."
              />
            </TooltipTrigger>
            <TooltipContent small>Patienten är avliden.</TooltipContent>
          </Tooltip>
        )}
      </IconsWrapper>
    </Wrapper>
  )
}

export default PatientListInfoContent
