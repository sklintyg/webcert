import { render, screen, within } from '@testing-library/react'
import { fakeICFDataElement } from '../../../faker'
import type { ConfigUeIcf, ValueIcf } from '../../../types'
import { UvIcf } from './UvIcf'

const QUESTION_ID = 'funktionsnedsattning'
const COLLECTIONS_LABEL = 'Problem som påverkar patientens möjlighet att utföra sin sysselsättning:'
const TEXT = 'Patienten har svårt att koncentrera sig'

const renderIcf = (icfCodes: string[], text: string | null) => {
  const question = fakeICFDataElement({
    id: QUESTION_ID,
    config: { collectionsLabel: COLLECTIONS_LABEL },
    value: { icfCodes, text },
  })[QUESTION_ID]
  return render(<UvIcf config={question.config as ConfigUeIcf} value={question.value as ValueIcf} />)
}

describe('UvIcf', () => {
  it('shows the chosen titles with one dash between them in an information card, and the text after it', () => {
    renderIcf(['Lärande', 'Kommunikation'], TEXT)

    // eslint-disable-next-line testing-library/no-node-access -- the IDS card has no role
    const card = screen.getByText(COLLECTIONS_LABEL).closest('.ids-card') as HTMLElement
    // IDSCard's content element carries the card's body-text font and colour.
    // eslint-disable-next-line testing-library/no-node-access -- the card's content element has no role
    expect(within(card).getByText(COLLECTIONS_LABEL).closest('.ids-card__content')).not.toBeNull()
    expect(within(card).getByText('Lärande')).toBeInTheDocument()
    expect(within(card).getByText('Kommunikation')).toBeInTheDocument()
    expect(screen.getAllByText('-')).toHaveLength(1)
    expect(card).not.toContainElement(screen.getByText(TEXT))
  })

  it('shows a text without titles with no card, no dash and no collections label', () => {
    const { container } = renderIcf([], TEXT)

    expect(screen.getByText(TEXT)).toBeInTheDocument()
    // eslint-disable-next-line testing-library/no-container, testing-library/no-node-access -- the IDS card has no role
    expect(container.querySelector('.ids-card')).toBeNull()
    expect(screen.queryByText('-')).not.toBeInTheDocument()
    expect(screen.queryByText(COLLECTIONS_LABEL)).not.toBeInTheDocument()
  })

  it('shows "Ej angivet" when neither titles nor a text are given', () => {
    renderIcf([], null)

    expect(screen.getByText('Ej angivet')).toBeInTheDocument()
  })
})
