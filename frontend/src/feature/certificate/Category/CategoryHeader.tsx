import type { ReactNode } from 'react'
import type { FlattenSimpleInterpolation } from 'styled-components'

interface Props {
  additionalStyles?: FlattenSimpleInterpolation
  children: ReactNode
}

// The heading, then IDS's divider with 12 px above and below it, then the category's first question.
const CategoryHeader = ({ additionalStyles, children }: Props) => {
  return (
    <div css={additionalStyles}>
      {children}
      <hr className="ids-divider ids-my-3" />
    </div>
  )
}

export default CategoryHeader
