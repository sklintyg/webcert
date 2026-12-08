import '@inera/ids-design/components/alert/alert.css'
import { isEqual } from 'lodash-es'
import styled from 'styled-components'
import { getComplementsForQuestions } from '../../../store/certificate/certificateSelectors'
import { useAppSelector } from '../../../store/store'

const ComplementMessage = styled.div`
  white-space: pre-line;
`

export function QuestionComplements({ questionIds }: { questionIds: string[] }) {
  const complements = useAppSelector(getComplementsForQuestions(questionIds), isEqual)
  return (
    <>
      {complements.map((complement) => (
        <div
          key={`${complement.questionId}-${complement.valueId}-${complement.message}`}
          className="ids-alert ids-alert--attention ids-alert--ribbon ids-alert--compact ids-my-4"
          data-testid="question-complement"
        >
          <div className="ids-alert__content">
            <span className="ids-alert__content-icon" aria-hidden="true" />
            <div className="ids-alert__content-text">
              <p className="font-bold">Kompletteringsbegäran:</p>
              <ComplementMessage>{complement.message}</ComplementMessage>
            </div>
          </div>
        </div>
      ))}
    </>
  )
}
