import { render, screen } from '@testing-library/react'
import { StatusBox } from './StatusBox'

const getBySelector = (selector: string) => screen.getByText(() => true, { selector })

describe('StatusBox', () => {
  it("shows an info message in IDS's ribbon info alert, with IDS's icon and no role", () => {
    render(<StatusBox type="INFO">Inga uppgifter har hämtats.</StatusBox>)

    expect(getBySelector('.ids-alert')).toHaveClass('ids-alert--info', 'ids-alert--ribbon')
    expect(getBySelector('.ids-alert')).not.toHaveClass('ids-alert--compact')
    expect(getBySelector('.ids-alert')).toHaveTextContent('Inga uppgifter har hämtats.')
    expect(getBySelector('.ids-alert__content-icon')).toHaveAttribute('aria-hidden', 'true')
    expect(screen.queryByRole('alert')).not.toBeInTheDocument()
  })

  it("shows an error in IDS's ribbon error alert with the role alert", () => {
    render(<StatusBox type="ERROR">Ett tekniskt fel har uppstått.</StatusBox>)

    expect(screen.getByRole('alert')).toHaveClass('ids-alert', 'ids-alert--error', 'ids-alert--ribbon')
    expect(screen.getByRole('alert')).not.toHaveClass('ids-alert--compact')
    expect(screen.getByRole('alert')).toHaveTextContent('Ett tekniskt fel har uppstått.')
  })
})
