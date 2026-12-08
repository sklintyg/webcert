import { render, screen } from '@testing-library/react'
import { fakeCertificateConfig, fakeCertificateValue } from '../../../faker'
import { UvDouble } from './UvDouble'

const renderDouble = (value: number | null, unitOfMeasurement?: string) => {
  render(<UvDouble value={fakeCertificateValue.double({ value })} config={fakeCertificateConfig.double({ unitOfMeasurement })} />)
}

describe('UvDouble', () => {
  it.each([
    [2.5, '2,5 timmar'],
    [2, '2,0 timmar'],
    [0, '0,0 timmar'],
  ])('shows %s with the unit as %s', (value, expected) => {
    renderDouble(value, 'timmar')
    expect(screen.getByText(expected)).toBeInTheDocument()
  })

  it('shows the number alone, with no trailing space, when there is no unit', () => {
    renderDouble(2.5)
    expect(screen.getByText('2,5')).toHaveTextContent(/^2,5$/, { normalizeWhitespace: false })
  })

  it('shows "Ej angivet" when there is no value', () => {
    renderDouble(null, 'timmar')
    expect(screen.getByText('Ej angivet')).toBeInTheDocument()
  })
})
