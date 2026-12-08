import { render, screen } from '@testing-library/react'
import MandatoryIcon from './MandatoryIcon'

// IDS's spacing tokens, as its theme declares them: happy-dom leaves an undeclared var() empty.
const tokens = { '--ids-4': '0.25rem', '--ids-6': '0.375rem' }

describe('MandatoryIcon', () => {
  beforeEach(() => Object.entries(tokens).forEach(([name, value]) => document.documentElement.style.setProperty(name, value)))
  afterEach(() => Object.keys(tokens).forEach((name) => document.documentElement.style.removeProperty(name)))

  it('renders the mandatory mark with the Tailwind class text-error, not the inera-core-css colour', () => {
    render(<MandatoryIcon />)
    const mark = screen.getByTestId('mandatory-icon')
    expect(mark).toHaveTextContent('*')
    expect(mark).toHaveClass('text-error')
    expect(mark).not.toHaveClass('iu-color-error')
  })

  it('floats the mark before its text instead of hanging it outside the text by absolute positioning', () => {
    render(<MandatoryIcon />)
    const mark = screen.getByTestId('mandatory-icon')
    expect(mark).toHaveStyle({ float: 'left' })
    expect(mark).not.toHaveStyle({ position: 'absolute' })
  })

  it('is no taller than the smallest line it precedes, so a wrapped heading is not indented on its second line', () => {
    render(<MandatoryIcon />)
    // happy-dom computes the 1.25rem line in px
    expect(screen.getByTestId('mandatory-icon')).toHaveStyle({ lineHeight: '20px' })
  })

  it('lowers the asterisk, drawn high in its glyph, to the middle of a 1.25rem line without moving its line', () => {
    render(<MandatoryIcon />)
    expect(screen.getByTestId('mandatory-icon')).toHaveStyle({ position: 'relative', top: '4px' })
  })

  it.each([
    ['a Heading S', <h3 key="h3">Rubrik</h3>],
    ['a label', <label key="label">Postadress</label>],
  ])('lowers the asterisk to the middle of the 1.5rem line of %s after it', (_, text) => {
    render(
      <div>
        <MandatoryIcon />
        {text}
      </div>
    )
    expect(screen.getByTestId('mandatory-icon')).toHaveStyle({ top: '6px' })
  })
})
