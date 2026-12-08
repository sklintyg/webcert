import { Tooltip, TooltipContent, TooltipTrigger } from '../../../commonComponents'
import styled from 'styled-components'
import { LightbulpIcon } from '../../../images'

interface Props {
  iconType: string
  includeTooltip?: boolean
  size?: 'sm' | 'lg'
}

const StyledLightbulpIcon = styled(LightbulpIcon)`
  height: 1rem;
  width: 1rem;
  color: var(--ids-color-interactive-text-default);
`

const Icon = ({ iconType, includeTooltip, size }: Props) => {
  const getIconTooltip = (id: string) => {
    switch (id) {
      case 'lightbulb_outline':
        return 'Funktionen är ett stöd för ifyllnad och bedömning.'
      default:
        return ''
    }
  }

  switch (iconType) {
    case 'lightbulb_outline':
      return (
        <Tooltip>
          <TooltipTrigger asChild>
            <StyledLightbulpIcon tabIndex={0} className={size === 'sm' ? 'ids-mr-1' : 'ids-mr-2'} size={size} />
          </TooltipTrigger>
          <TooltipContent small>{includeTooltip ? getIconTooltip(iconType) : ''}</TooltipContent>
        </Tooltip>
      )
    default:
      return null
  }
}

export default Icon
