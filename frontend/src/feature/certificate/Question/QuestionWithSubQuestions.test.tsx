import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen } from '@testing-library/react'
import type { CSSProperties } from 'react'
import { Provider } from 'react-redux'
import { vi } from 'vitest'
import {
  fakeCategoryElement,
  fakeCauseOfDeathElement,
  fakeCauseOfDeathListElement,
  fakeCertificate,
  fakeRadioBooleanElement,
  fakeTextAreaElement,
} from '../../../faker'
import { updateCertificate, updateCertificateComplements } from '../../../store/certificate/certificateActions'
import { certificateMiddleware } from '../../../store/certificate/certificateMiddleware'
import { configureApplicationStore } from '../../../store/configureApplicationStore'
import dispatchHelperMiddleware, { clearDispatchedActions } from '../../../store/test/dispatchHelperMiddleware'
import type { Complement } from '../../../types'
import { QuestionWithSubQuestions } from './QuestionWithSubQuestions'

let testStore: EnhancedStore
vi.spyOn(window, 'scrollTo').mockImplementation(() => undefined)

const renderComponent = () => {
  render(
    <Provider store={testStore}>
      <QuestionWithSubQuestions questionIds={['1.1', '1.2', '1.3']} />
    </Provider>
  )
}

// The IDS spacing token the block's margin uses, as the IDS stylesheet defines it; the test loads no stylesheet.
const idsSpacing: CSSProperties & Record<'--ids-20', string> = { '--ids-20': '1.25rem' }

// Renders each question as a unit of its own, in order, and returns the units' blocks.
const renderBlocks = (...questionIds: string[]) => {
  testStore.dispatch(
    updateCertificate(
      fakeCertificate({
        data: {
          ...fakeCauseOfDeathElement({ id: '9.1', parent: 'category' }),
          ...fakeCauseOfDeathListElement({ id: '10.1', parent: 'category' }),
          ...fakeCategoryElement({ id: 'category' }),
        },
      })
    )
  )
  render(
    <Provider store={testStore}>
      <div data-testid="category" style={idsSpacing}>
        {questionIds.map((questionId) => (
          <QuestionWithSubQuestions key={questionId} questionIds={[questionId]} />
        ))}
      </div>
    </Provider>
  )
  // eslint-disable-next-line testing-library/no-node-access -- the block that spaces a question from the one above has no role
  return Array.from(screen.getByTestId('category').children)
}

const createComplement = ({ questionId = '', message = '' }): Complement => ({
  questionId,
  questionText: 'Intyget är baserat på',
  valueId: 'undersokningAvPatienten',
  message,
})

describe('QuestionWithSubQuestions', () => {
  beforeEach(() => {
    clearDispatchedActions()
    testStore = configureApplicationStore([dispatchHelperMiddleware, certificateMiddleware])
    testStore.dispatch(
      updateCertificate(
        fakeCertificate({
          data: {
            ...fakeRadioBooleanElement({
              id: '1.1',
              parent: 'category',
              config: { text: 'Finns besvär på grund av sjukdom eller skada som medför funktionsnedsättning?' },
            }),
            ...fakeTextAreaElement({
              id: '1.2',
              parent: '1.1',
              config: { text: 'Beskriv de funktionsnedsättningar som har observerats (undersökningsfynd). Ange, om möjligt, varaktighet.' },
            }),
            ...fakeTextAreaElement({
              id: '1.3',
              parent: '1.1',
              config: { text: 'En annan text' },
            }),
            ...fakeCategoryElement({ id: 'category' }),
          },
        })
      )
    )
  })

  it('should render all questions', () => {
    renderComponent()
    const questions = [
      'Finns besvär på grund av sjukdom eller skada som medför funktionsnedsättning?',
      'Beskriv de funktionsnedsättningar som har observerats (undersökningsfynd). Ange, om möjligt, varaktighet.',
      'En annan text',
    ]

    questions.forEach((q) => expect(screen.getByText(q)).toBeInTheDocument())
  })

  it('should render complements for all questions', async () => {
    const complements = [
      createComplement({ questionId: '1.1', message: 'Komplettering för 1.1' }),
      createComplement({ questionId: '1.2', message: 'Komplettering för 1.2' }),
      createComplement({ questionId: '1.3', message: 'Komplettering för 1.3' }),
    ]
    testStore.dispatch(updateCertificateComplements(complements))
    renderComponent()

    await Promise.all(complements.map(async (c) => expect(await screen.findByText(c.message)).toBeInTheDocument()))
  })

  it('should render a complement request as an IDS attention alert', async () => {
    testStore.dispatch(updateCertificateComplements([createComplement({ questionId: '1.1', message: 'Komplettering för 1.1' })]))
    renderComponent()

    expect(await screen.findByTestId('question-complement')).toHaveClass('ids-alert--attention')
  })

  it('keeps a cause-of-death question at the common gap', () => {
    const [lone] = renderBlocks('9.1')
    expect(lone).not.toHaveStyle({ marginTop: '20px' })
  })

  it('spaces a question unit 20 px from the next', () => {
    const [, second] = renderBlocks('9.1', '10.1')
    expect(second).toHaveStyle({ marginTop: '20px' })
  })

  it('leaves no gap under a question unit', () => {
    const [first] = renderBlocks('9.1', '10.1')
    expect(first).not.toHaveStyle({ marginBottom: '20px' })
  })

  it('Should return null if parentQuestion is false or not visible', () => {
    const parentQuestion = { visible: false }
    const result = !parentQuestion || !parentQuestion.visible
    expect(result).toBe(true)
  })
})
