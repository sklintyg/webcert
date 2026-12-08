import { render, screen } from '@testing-library/react'
import { Provider } from 'react-redux'
import store from '../../../store/store'
import type { SrsRecommendation } from '../../../types'
import { SrsRecommendationsBox } from './SrsRecommendationBox'

const recommendations = (count: number): SrsRecommendation[] =>
  Array.from({ length: count }, (_, index) => ({ recommendationTitle: `Titel ${index + 1}`, recommendationText: `Text ${index + 1}` }))

const renderComponent = (items: SrsRecommendation[]) => {
  render(
    <Provider store={store}>
      <SrsRecommendationsBox
        recommendations={items}
        isEmpty={false}
        title="Tänk på att"
        id="OBS-"
        diagnosisCode="M18"
        diagnosisDescription="Beskrivning"
      />
    </Provider>
  )
}

describe('SrsRecommendationsBox', () => {
  it("shows the title as IDS's extra small heading and the diagnosis line", () => {
    renderComponent(recommendations(2))
    expect(screen.getByRole('heading', { name: 'Tänk på att' })).toHaveClass('ids-heading-xs')
    expect(screen.getByText('M18 - Beskrivning')).toBeInTheDocument()
  })

  it('shows four of five recommendations and offers the rest', () => {
    renderComponent(recommendations(5))
    expect(screen.getAllByRole('listitem')).toHaveLength(4)
    expect(screen.getByRole('button', { name: /Se fler/ })).toBeInTheDocument()
  })
})
