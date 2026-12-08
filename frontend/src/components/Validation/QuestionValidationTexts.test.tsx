import { render, screen } from '@testing-library/react'
import { fakeCertificateValidationError } from '../../faker'
import QuestionValidationTexts from './QuestionValidationTexts'

// IDS's error message is a div, whose role is generic.
const idsErrorMessages = () => screen.queryAllByRole('generic').filter((element) => element.classList.contains('ids-error-message'))

describe('QuestionValidationTexts', () => {
  // A category's error is copied onto its questions with no text: the question turns red, the
  // category's own message shows once under the category.
  it('renders nothing for an error with no text', () => {
    const { container } = render(<QuestionValidationTexts validationErrors={[fakeCertificateValidationError({ text: '' })]} />)

    expect(idsErrorMessages()).toHaveLength(0)
    expect(container).toBeEmptyDOMElement()
  })

  it('renders a message for each error with a text and none for an error without', () => {
    render(
      <QuestionValidationTexts
        validationErrors={[fakeCertificateValidationError({ text: 'Ange ett svar.' }), fakeCertificateValidationError({ text: '' })]}
      />
    )

    const messages = idsErrorMessages()
    expect(messages).toHaveLength(1)
    expect(messages[0]).toHaveTextContent('Ange ett svar.')
  })
})
