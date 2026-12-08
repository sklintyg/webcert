import { render, screen } from '@testing-library/react'
import RemovedCertificate from './RemovedCertificate'

const getBySelector = (selector: string) => screen.getByText(() => true, { selector })

it('displays that the certificate is removed', () => {
  render(<RemovedCertificate />)
  expect(screen.getByText(/utkastet är borttaget/i)).toBeInTheDocument()
})

it("shows IDS's large trash can in the first preset colour, hidden from screen readers as the caption says it, and no image", () => {
  render(<RemovedCertificate />)
  const trashCan = getBySelector('.ids-icon-trash-can-large')
  expect(trashCan).toHaveClass('ids-icon--l', 'ids-icon--color-preset-1')
  expect(trashCan).toHaveAttribute('aria-hidden', 'true')
  expect(screen.getByRole('figure')).toContainElement(trashCan)
  expect(screen.queryByRole('img')).not.toBeInTheDocument()
})
