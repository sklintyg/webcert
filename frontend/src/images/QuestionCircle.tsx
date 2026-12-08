import { Tooltip, TooltipContent, TooltipTrigger } from '../commonComponents'
import styled from 'styled-components'
import { QuestionCircleIcon } from './QuestionCircleIcon'

// The icon in IDS's interactive text colour, so it follows the theme. The span, not the svg, is the tooltip's trigger,
// which needs an element it can hold a ref to.
const Logo = styled.span`
  display: inline-block;
  vertical-align: middle;
  height: 20px;
  width: 20px;
  flex-shrink: 0;
  color: var(--ids-color-interactive-text-default);
`

interface Props {
  className?: string
  tooltip?: string
  tabIndex?: number
  testId?: string
}

const QuestionCircle = ({ className, tooltip, tabIndex, testId }: Props) => {
  return (
    <Tooltip>
      <TooltipTrigger asChild>
        <Logo role="img" aria-label="Hjälp" className={className} tabIndex={tabIndex} data-testid={testId}>
          <QuestionCircleIcon style={{ width: '100%', height: '100%', verticalAlign: 'top' }} />
        </Logo>
      </TooltipTrigger>
      <TooltipContent small>{tooltip}</TooltipContent>
    </Tooltip>
  )
}

export default QuestionCircle
