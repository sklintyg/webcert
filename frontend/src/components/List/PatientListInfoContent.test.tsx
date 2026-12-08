import { render, screen } from '@testing-library/react'
import PatientListInfoContent from './PatientListInfoContent'

const PATIENT_ID = '191212121212'
const FORMATTED_PATIENT_ID = '19121212-1212'

const getInfo = (protectedPerson: boolean, deceased: boolean, testIndicated: boolean) => ({
  id: PATIENT_ID,
  protectedPerson,
  deceased,
  testIndicated,
})

const renderComponent = (protectedPerson: boolean, deceased: boolean, testIndicated: boolean) => {
  render(<PatientListInfoContent info={getInfo(protectedPerson, deceased, testIndicated)} />)
}

describe('PatientListInfoContent', () => {
  it('should render person id', () => {
    renderComponent(false, false, false)
    expect(screen.getByText(FORMATTED_PATIENT_ID)).toBeInTheDocument()
  })

  it("should render protected person symbol as IDS's small lock in the first preset colour", () => {
    renderComponent(true, false, false)
    const symbol = screen.getByRole('img', { name: /skyddade personuppgifter/ })
    expect(symbol).toHaveClass('ids-icon-locked-small', 'ids-icon--color-preset-1')
    expect(symbol).toHaveAttribute('tabindex', '0')
    expect(symbol).not.toHaveAttribute('src')
  })

  it("should render deceased symbol as IDS's small attention triangle in the error colour", () => {
    renderComponent(false, true, false)
    const symbol = screen.getByRole('img', { name: /avliden/ })
    expect(symbol).toHaveClass('ids-icon-attention-small', 'ids-icon--color-error')
    expect(symbol).toHaveAttribute('tabindex', '0')
    expect(symbol).not.toHaveAttribute('src')
  })

  it("should render test indicated symbol as IDS's small information in the information colour", () => {
    renderComponent(false, false, true)
    const symbol = screen.getByRole('img', { name: /valideringsperson/ })
    expect(symbol).toHaveClass('ids-icon-information-small', 'ids-icon--color-information')
    expect(symbol).toHaveAttribute('tabindex', '0')
    expect(symbol).not.toHaveAttribute('src')
  })

  it('should render no symbol if patient info has no flags', () => {
    renderComponent(false, false, false)
    expect(screen.queryAllByRole('img')).toHaveLength(0)
  })
})
