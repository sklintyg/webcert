import { render, screen } from '@testing-library/react'
import { expect, it } from 'vitest'
import { LinkButton } from './LinkButton'

it('Should render as expected', () => {
  render(<LinkButton href="//some-link">Test</LinkButton>)
  expect(screen.getByRole('link', { name: 'Test' })).toBeInTheDocument()
})

it('renders as an IDS text link, not a button', () => {
  render(<LinkButton href="//some-link">Test</LinkButton>)
  const link = screen.getByRole('link', { name: 'Test' })
  expect(link).toHaveClass('ids-link')
  expect(link).not.toHaveClass('ids-button')
})

it('stays an IDS text link with the kept button props passed', () => {
  render(
    <LinkButton href="//some-link" secondary block sBlock mBlock>
      Test
    </LinkButton>
  )
  const link = screen.getByRole('link', { name: 'Test' })
  expect(link).toHaveClass('ids-link')
  expect(link).not.toHaveClass('ids-button--secondary')
  expect(link).not.toHaveClass('ids-button--block')
  expect(link).not.toHaveClass('ids-button--s-block')
  expect(link).not.toHaveClass('ids-button--m-block')
})
