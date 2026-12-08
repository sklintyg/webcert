import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen } from '@testing-library/react'
import { Provider } from 'react-redux'
import { fakeCategoryElement, fakeCauseOfDeathElement, fakeCertificate, fakeTextAreaElement } from '../../../faker'
import { updateCertificate } from '../../../store/certificate/certificateActions'
import { certificateMiddleware } from '../../../store/certificate/certificateMiddleware'
import { configureApplicationStore } from '../../../store/configureApplicationStore'
import type { CertificateData } from '../../../types'
import { getQuestion } from '../../../store/certificate/certificateSelectors'
import { QuestionHeading } from './QuestionHeading'

const QUESTION_ID = 'QUESTION_ID'

let testStore: EnhancedStore

beforeEach(() => {
  testStore = configureApplicationStore([certificateMiddleware])
})

function renderHeading(data: CertificateData) {
  testStore.dispatch(updateCertificate(fakeCertificate({ data })))
  const question = getQuestion(QUESTION_ID)(testStore.getState())
  if (!question) throw new Error(`No question ${QUESTION_ID}`)
  render(
    <Provider store={testStore}>
      <QuestionHeading question={question} />
    </Provider>
  )
}

// The headings compute `display: none` under happy-dom (see Question.test.tsx), so each is found by its tag.
describe('a read-only question', () => {
  it('puts 4 px between its only heading and the value', () => {
    renderHeading({
      ...fakeCategoryElement({ id: 'category' }),
      ...fakeTextAreaElement({ id: QUESTION_ID, parent: 'category', readOnly: true, config: { text: 'Frågans rubrik' } }),
    })
    expect(screen.getByText('Frågans rubrik', { selector: 'h3' })).toHaveClass('ids-mb-1')
  })

  it('puts 12 px between a header and its sub-heading, and 4 px between the sub-heading and the value', () => {
    renderHeading({
      ...fakeTextAreaElement({ id: QUESTION_ID, readOnly: true, config: { header: 'Frågans överrubrik', text: 'Frågans rubrik' } }),
    })
    expect(screen.getByText('Frågans överrubrik', { selector: 'h3' })).toHaveClass('ids-mb-3')
    expect(screen.getByText('Frågans rubrik', { selector: 'h4' })).toHaveClass('ids-mb-1')
  })

  it('puts 12 px between its text and its label, and 4 px between the label and the value', () => {
    renderHeading({
      ...fakeTextAreaElement({ id: QUESTION_ID, readOnly: true, config: { text: 'Frågans rubrik', label: 'Frågans etikett' } }),
    })
    expect(screen.getByText('Frågans rubrik', { selector: 'h4' })).toHaveClass('ids-mb-3')
    expect(screen.getByText('Frågans etikett', { selector: 'h4' })).toHaveClass('ids-mb-1')
  })

  it('puts 4 px under a header whose text is empty, since the empty heading is not shown', () => {
    renderHeading({
      ...fakeTextAreaElement({ id: QUESTION_ID, readOnly: true, config: { header: 'Frågans överrubrik', text: '' } }),
    })
    expect(screen.getByText('Frågans överrubrik', { selector: 'h3' })).toHaveClass('ids-mb-1')
  })

  it('puts 4 px under the text of a cause-of-death question, whose label is not rendered', () => {
    renderHeading({
      ...fakeCauseOfDeathElement({ id: QUESTION_ID, readOnly: true, config: { text: 'Den terminala dödsorsaken' } }),
    })
    expect(screen.getByText('Den terminala dödsorsaken', { selector: 'h4' })).toHaveClass('ids-mb-1')
  })
})

describe('an editable question', () => {
  it('keeps 8 px under each heading', () => {
    renderHeading({
      ...fakeTextAreaElement({ id: QUESTION_ID, config: { header: 'Frågans överrubrik', text: 'Frågans rubrik' } }),
    })
    expect(screen.getByText('Frågans överrubrik', { selector: 'h3' })).toHaveClass('ids-mb-2')
    expect(screen.getByText('Frågans rubrik', { selector: 'h4' })).toHaveClass('ids-mb-2')
  })
})
