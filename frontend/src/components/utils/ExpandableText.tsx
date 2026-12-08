import { useState } from 'react'
import styled from 'styled-components'
import type { FlattenSimpleInterpolation } from 'styled-components/macro'
import { ChevronDownIcon, ChevronUpIcon } from '../../images'
import { sanitizeText } from '../../utils'

const StyledLink = styled.button`
  display: flex;
  align-items: center;
`

export function ExpandableText({
  text,
  maxLength,
  additionalStyles,
}: {
  text?: string
  maxLength: number
  additionalStyles?: FlattenSimpleInterpolation
}) {
  const isExpandable = text && text.length > maxLength
  const [expand, setExpand] = useState(!isExpandable)
  const buttonLabel = expand ? 'Visa mindre' : 'Visa mer'

  if (!text || text.length === 0) {
    return null
  }

  return (
    <>
      <p
        dangerouslySetInnerHTML={sanitizeText(expand ? text : text.substring(0, text.lastIndexOf(' ', maxLength)))}
        css={additionalStyles}
      />
      {isExpandable && (
        <StyledLink type="button" aria-label={buttonLabel} className="ids-link" onClick={() => setExpand(!expand)}>
          {buttonLabel}
          {expand ? <ChevronUpIcon size="sm" className="ids-ml-2" /> : <ChevronDownIcon size="sm" className="ids-ml-2" />}
        </StyledLink>
      )}
    </>
  )
}
