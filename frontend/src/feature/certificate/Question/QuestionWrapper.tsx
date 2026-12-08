import type { ReactNode } from 'react'
import type { FlattenSimpleInterpolation } from 'styled-components'
import styled, { css } from 'styled-components'

interface WrapperProps {
  highlighted: boolean
}

// A highlighted question is inset 12 px all round on its background; the others are 12 px apart.
const Wrapper = styled.section<WrapperProps>`
  ${({ highlighted }) =>
    highlighted
      ? css`
          background-color: var(--ids-color-feedback-background-attention);
          padding: var(--ids-12);
        `
      : css`
          :not(:last-child) {
            padding-bottom: var(--ids-12);
          }
        `}
`

interface Props {
  additionalStyles?: FlattenSimpleInterpolation
  highlighted?: boolean
  children: ReactNode
}

const QuestionWrapper = ({ additionalStyles, highlighted, children }: Props) => {
  return (
    <Wrapper highlighted={Boolean(highlighted)} css={additionalStyles} className="questionWrapper">
      {children}
    </Wrapper>
  )
}

export default QuestionWrapper
