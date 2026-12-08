import { render, screen } from '@testing-library/react'
import Spinner from './Spinner'

const elementWithClass = (className: string) => screen.getAllByRole('generic').find((element) => element.classList.contains(className))

const threeBounces = '<div class="ids-bounce-1"></div><div class="ids-bounce-2"></div><div class="ids-bounce-3"></div>'

describe('Spinner', () => {
  it('renders the IDS spinner with its three bounces, inside the test id callers query', () => {
    render(<Spinner text="Laddar" />)
    const spinner = elementWithClass('ids-spinner')
    expect(spinner?.innerHTML).toBe(threeBounces)
    expect(screen.getByTestId('spinner')).toContainElement(spinner ?? null)
  })

  it.each([
    ['small', 'ids-small', 'ids-preamble'],
    ['large', 'ids-preamble', 'ids-small'],
    [undefined, 'ids-preamble', 'ids-small'],
  ] as const)('renders the text of size %s as %s, padded by ids-pt-3', (size, sizeClass, otherSizeClass) => {
    render(<Spinner text="Laddar" size={size} />)
    const text = screen.getByText('Laddar')
    expect(text).toHaveClass(sizeClass, 'ids-pt-3')
    expect(text).not.toHaveClass(otherSizeClass)
  })

  it('appends className to the spinner', () => {
    render(<Spinner text="Laddar" className="caller-spinner" />)
    expect(elementWithClass('ids-spinner')).toHaveClass('caller-spinner')
  })

  it('writes no class undefined without className, and no legacy class', () => {
    render(<Spinner text="Laddar" />)
    expect(document.body.innerHTML).not.toMatch(/\bundefined\b/)
    expect(document.body.innerHTML).not.toMatch(/class="([^"]*\s)?(ic|iu)-/)
  })
})
