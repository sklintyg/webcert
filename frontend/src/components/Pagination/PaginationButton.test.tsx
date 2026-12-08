import { render, screen } from '@testing-library/react'
import { vi } from 'vitest'
import { PaginationButton } from './PaginationButton'

describe('PaginationButton', () => {
  it('should render a text button as an IDS tertiary small button', () => {
    render(<PaginationButton onClick={vi.fn()}>Nästa</PaginationButton>)
    const button = screen.getByRole('button', { name: 'Nästa' })
    expect(button).toHaveClass('ids-button', 'ids-button--tertiary', 'ids-button--s')
    expect(button.className).not.toMatch(/\biu-/)
  })

  it('should render the current page as the list pagination current button', () => {
    render(
      <PaginationButton variant="page" active onClick={vi.fn()}>
        3
      </PaginationButton>
    )
    const button = screen.getByRole('button', { name: '3' })
    expect(button).toHaveClass('ids-list-pagination__button', 'ids-list-pagination__button--current')
    expect(button).not.toHaveClass('ids-button')
    expect(button.className).not.toMatch(/\biu-/)
  })

  it('should render a disabled text button as a disabled IDS tertiary small button', () => {
    render(
      <PaginationButton disabled onClick={vi.fn()}>
        Föregående
      </PaginationButton>
    )
    const button = screen.getByRole('button', { name: 'Föregående' })
    expect(button).toBeDisabled()
    expect(button).toHaveClass('ids-button', 'ids-button--tertiary', 'ids-button--s')
    expect(button.className).not.toMatch(/\biu-/)
  })
})
