import { useAppSelector } from '../../../store/store'
import { isEqual } from 'lodash-es'
import type { ReactElement } from 'react'
import styled from 'styled-components'
import QuestionValidationTexts from '../../../components/Validation/QuestionValidationTexts'
import { getVisibleValidationErrors } from '../../../store/certificate/certificateSelectors'

const ValidationErrorWrapper = styled.div`
  :not(:last-child) {
    padding-bottom: var(--ids-16);
  }
`

export const QuestionValidationError = ({ id }: { id: string }): ReactElement | null => {
  const validationErrors = useAppSelector(getVisibleValidationErrors(id), isEqual)
  return validationErrors.length > 0 ? (
    <ValidationErrorWrapper>
      <QuestionValidationTexts validationErrors={validationErrors} />
    </ValidationErrorWrapper>
  ) : null
}
