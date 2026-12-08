import { render, screen, within } from '@testing-library/react'
import { fakeCauseOfDeathElement } from '../../../faker'
import type { ConfigUeCauseOfDeath, ValueCauseOfDeath } from '../../../types'
import { UvCauseOfDeath } from './UvCauseOfDeath'

const QUESTION_ID = 'dodsorsak'

const renderCauseOfDeath = (label: string) => {
  const question = fakeCauseOfDeathElement({
    id: QUESTION_ID,
    config: { label },
    value: {
      description: undefined,
      debut: { date: '2026-08-15' },
      specification: { code: 'KRONISK' },
    },
  })[QUESTION_ID]
  render(<UvCauseOfDeath config={question.config as ConfigUeCauseOfDeath} value={question.value as ValueCauseOfDeath} />)
}

const itemOf = (label: string) => {
  const term = screen.getByText(label)
  expect(term).toHaveClass('ids-heading-xs')
  // 12 px over its value, as the date list's labels.
  expect(term).toHaveClass('ids-mb-3')
  // eslint-disable-next-line testing-library/no-node-access -- the item that holds a label and its value has no role
  return within(term.parentElement as HTMLElement)
}

describe('UvCauseOfDeath', () => {
  it('shows the letter once and each value under its own label in Heading XS', () => {
    renderCauseOfDeath('A')

    const letter = screen.getByTestId('cause-of-death-letter')
    expect(letter).toHaveTextContent('A')
    // Not a p: IDS's `.ids--light p { margin: 0 }` outranks the letter's own margin. happy-dom applies
    // no cascade, so this pins the element, not the 48 px the browser draws.
    expect(letter.tagName).not.toBe('P')
    // 1016:16050 sets the letter level with the first item, not centred on the three. A class, not the
    // layout: the ui lens sees that.
    // eslint-disable-next-line testing-library/no-node-access -- the row that holds the letter has no role
    expect(letter.parentElement).not.toHaveClass('items-center')
    expect(itemOf('Beskrivning').getByText('Ej angivet')).toBeInTheDocument()
    expect(itemOf('Ungefärlig debut').getByText('2026-08-15')).toBeInTheDocument()
    expect(itemOf('Specificera tillståndet').getByText('Kronisk')).toBeInTheDocument()
  })

  it('renders no letter when the question has no label', () => {
    renderCauseOfDeath('')

    expect(screen.queryByTestId('cause-of-death-letter')).not.toBeInTheDocument()
    expect(screen.getByText('Beskrivning')).toBeInTheDocument()
  })
})
