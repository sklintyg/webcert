import { render, screen } from '@testing-library/react'
import { fakeCertificateConfig, fakeCertificateValue, fakeCheckboxMultipleDate } from '../../../faker'
import type { ConfigUeCheckboxMultipleDate, ValueDateList } from '../../../types'
import { UvDateList } from './UvDateList'

const QUESTION_ID = 'grund'
const LABEL = 'Min undersökning av patienten'
const SECOND_LABEL = 'Journaluppgifter'

const renderDateList = (date?: string) => {
  const question = fakeCheckboxMultipleDate({
    id: QUESTION_ID,
    config: { list: [fakeCertificateConfig.checkboxDate({ id: 'undersokning', label: LABEL })] },
    value: { list: date ? [fakeCertificateValue.date({ id: 'undersokning', date })] : [] },
  })[QUESTION_ID]
  render(<UvDateList config={question.config as ConfigUeCheckboxMultipleDate} value={question.value as ValueDateList} />)
}

describe('UvDateList', () => {
  it('shows a set date 4 px under its label in Heading XS, and every label 12 px below what stands above it', () => {
    const question = fakeCheckboxMultipleDate({
      id: QUESTION_ID,
      config: {
        list: [
          fakeCertificateConfig.checkboxDate({ id: 'undersokning', label: LABEL }),
          fakeCertificateConfig.checkboxDate({ id: 'journal', label: SECOND_LABEL }),
        ],
      },
      value: { list: [fakeCertificateValue.date({ id: 'undersokning', date: '2026-09-01' })] },
    })[QUESTION_ID]
    render(<UvDateList config={question.config as ConfigUeCheckboxMultipleDate} value={question.value as ValueDateList} />)

    expect(screen.getByText(LABEL)).toHaveClass('ids-heading-xs', 'ids-mt-3', 'ids-mb-1')
    expect(screen.getByText(LABEL)).not.toHaveClass('ids-mb-3')
    expect(screen.getByText(SECOND_LABEL)).toHaveClass('ids-heading-xs', 'ids-mt-3', 'ids-mb-1')
    expect(screen.getByText(SECOND_LABEL)).not.toHaveClass('ids-mb-3')
    expect(screen.getByText('2026-09-01')).toBeInTheDocument()
    expect(screen.getAllByText('Ej angivet')).toHaveLength(1)
  })

  it('shows "Ej angivet" under the label of a date that is not set', () => {
    renderDateList()

    expect(screen.getByText(LABEL)).toHaveClass('ids-heading-xs')
    expect(screen.getByText('Ej angivet')).toBeInTheDocument()
  })
})
