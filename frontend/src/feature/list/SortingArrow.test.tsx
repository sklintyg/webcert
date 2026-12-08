import { render, screen, within } from '@testing-library/react'
import { SortingArrow } from './SortingArrow'

it('Should have correct labels when not ordered', () => {
  render(<SortingArrow id="foo" orderBy="bar" ascending />)
  expect(screen.getByRole('button', { name: 'Sortera på kolumn' })).toBeInTheDocument()
})

it('Should have correct labels when ordered ascending', () => {
  render(<SortingArrow id="foo" orderBy="foo" ascending />)
  expect(screen.getByRole('button', { name: 'Byt till att sortera fallande' })).toBeInTheDocument()
  expect(screen.getByLabelText('Kolumnen sorteras stigande')).toBeInTheDocument()
})

it('Should have correct labels when ordered descending', () => {
  render(<SortingArrow id="foo" orderBy="foo" ascending={false} />)
  expect(screen.getByRole('button', { name: 'Byt till att sortera stigande' })).toBeInTheDocument()
  expect(screen.getByLabelText('Kolumnen sorteras fallande')).toBeInTheDocument()
})

it('Should render the unsorted column as the IDS sort button with the swap-vertical icon', () => {
  render(<SortingArrow id="foo" orderBy="bar" ascending />)
  const button = screen.getByRole('button', { name: 'Sortera på kolumn' })
  expect(button).toHaveClass('ids-data-table__sort-button')
  const icon = within(button).getByTestId('sort-icon')
  expect(icon).toHaveClass('ids-icon-swap-vertical', 'ids-icon--m')
  expect(icon).toHaveAttribute('aria-hidden', 'true')
})

it.each([
  [true, 'Kolumnen sorteras stigande', 'ids-icon-arrow-up-small'],
  [false, 'Kolumnen sorteras fallande', 'ids-icon-arrow-down-small'],
])('Should render the sorted column with the IDS arrow icon when ascending is %s', (ascending, label, icon) => {
  render(<SortingArrow id="foo" orderBy="foo" ascending={ascending} />)
  expect(screen.getByRole('button')).toHaveClass('ids-data-table__sort-button')
  expect(screen.getByLabelText(label)).toHaveClass(icon, 'ids-icon--s')
})
