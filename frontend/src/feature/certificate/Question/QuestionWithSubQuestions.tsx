import styled, { css } from 'styled-components'
import { getComplementsForQuestions, getQuestion } from '../../../store/certificate/certificateSelectors'
import type { RootState } from '../../../store/reducer'
import { useAppSelector } from '../../../store/store'
import { CertificateDataElementStyleEnum } from '../../../types'
import Question from './Question'
import { QuestionComplements } from './QuestionComplements'
import QuestionWrapper from './QuestionWrapper'

interface HighlightedProps {
  highlight: boolean
}

// A unit stands 20 px under the unit above it. The gap is the lower unit's, so what follows the last unit, the
// category's validation message, keeps IDS's own 16 px; a fixed class, as a highlighted unit's styled class is another.
const Highlighted = styled.div.attrs({ className: 'question-unit' })<HighlightedProps>`
  .question-unit + & {
    margin-top: var(--ids-20);
  }
  :empty {
    display: none;
  }
  ${({ highlight }) =>
    highlight &&
    css`
      border: 3px solid var(--ids-color-feedback-border-attention);
      padding: var(--ids-20) var(--ids-24);
    `}
`

const QuestionWithMargin = styled(Question)`
  :not(:last-child) {
    padding-bottom: var(--ids-12);
  }
`

interface Props {
  questionIds: string[]
}

export const QuestionWithSubQuestions = ({ questionIds }: Props) => {
  const hasComplements = useAppSelector((state) => getComplementsForQuestions(questionIds)(state).length > 0)
  const hasParentQuestion = useAppSelector((state) => getQuestion(questionIds[0])(state)?.visible ?? false)
  const isParentHighlighted = useAppSelector(
    (state: RootState) => getQuestion(questionIds[0])(state)?.style === CertificateDataElementStyleEnum.HIGHLIGHTED
  )

  if (!hasParentQuestion) return null

  return (
    <Highlighted
      highlight={hasComplements}
      data-testid={hasComplements ? `${questionIds.toString()}-highlighted` : ''}
    >
      <QuestionWrapper highlighted={isParentHighlighted}>
        {questionIds.map((id) => (
          <QuestionWithMargin key={id} id={id} />
        ))}
        <QuestionComplements questionIds={questionIds} />
      </QuestionWrapper>
    </Highlighted>
  )
}
