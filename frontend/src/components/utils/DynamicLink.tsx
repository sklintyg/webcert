import { Tooltip, TooltipContent, TooltipTrigger } from '../../commonComponents'
import styled from 'styled-components'
import type { DynamicLinkData } from '../../types/utils'
import ExternalLinkIcon from '../image/image/ExternalLinkIcon'

interface Props {
  link: DynamicLinkData
}

const Wrapper = styled.span`
  white-space: nowrap;
`

const DynamicLink = ({ link }: Props) => {
  return (
    <>
      {link ? (
        <Wrapper>
          <a target={link.target} href={link.url} className="ids-link">
            <Tooltip>
              <TooltipTrigger asChild>
                <span tabIndex={0}>{link.text}</span>
              </TooltipTrigger>
              <TooltipContent small>{link.tooltip}</TooltipContent>
            </Tooltip>
            <ExternalLinkIcon />
          </a>
        </Wrapper>
      ) : (
        <span>{'WARNING: could not resolve dynamic link'}</span>
      )}
    </>
  )
}

export default DynamicLink
