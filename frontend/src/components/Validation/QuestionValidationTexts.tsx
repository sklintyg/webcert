import type { FlattenSimpleInterpolation } from 'styled-components'
import type { ValidationError } from '../../types'
import ValidationText from './ValidationText'

interface QuestionValidationTextsProps {
  validationErrors: ValidationError[]
  additionalStyles?: FlattenSimpleInterpolation
}

/**
 * A question's validation messages, one `ValidationText` for each error with a text. An error with
 * no text, a category's error copied onto its questions, marks the question invalid but shows no
 * message here: the category shows it once, under the category.
 */
const QuestionValidationTexts = ({ validationErrors, additionalStyles }: QuestionValidationTextsProps) => {
  const errorsWithText = validationErrors.filter((validationError) => validationError.text)
  return errorsWithText.length > 0 ? (
    <div css={additionalStyles}>
      {errorsWithText.map((validationError, index) => (
        <ValidationText key={index} id={validationError.id} message={validationError.text} />
      ))}
    </div>
  ) : null
}

export default QuestionValidationTexts
