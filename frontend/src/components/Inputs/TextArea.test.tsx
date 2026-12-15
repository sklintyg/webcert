import { render, screen } from '@testing-library/react'
import type { ComponentProps } from 'react'
import TextArea from './TextArea'

const renderTextArea = (props: ComponentProps<typeof TextArea> = {}) => {
  render(<TextArea aria-label="Svar" {...props} />)
}

const theTextArea = () => screen.getByRole('textbox', { name: 'Svar' })

// The IDS wrapper has no role of its own but generic.
const wrapperWithClass = (className: string) => screen.getAllByRole('generic').find((element) => element.classList.contains(className))

describe('TextArea', () => {
  it('renders the IDS textarea inside the IDS textarea wrapper', () => {
    renderTextArea()
    const textarea = theTextArea()
    expect(textarea).toHaveClass('ids-textarea__textarea')
    expect(wrapperWithClass('ids-textarea')).toContainElement(textarea)
  })

  it('adds no class named undefined and no inera-core-css class when additionalStyles is not set', () => {
    renderTextArea()
    const textarea = theTextArea()
    expect(textarea).not.toHaveClass('undefined')
    expect(textarea).not.toHaveClass('iu-no-resize')
    expect(textarea.className).not.toMatch(/(^|\s)(ic|iu)-/)
  })

  it('appends additionalStyles when set', () => {
    renderTextArea({ additionalStyles: 'extra-class' })
    expect(theTextArea()).toHaveClass('ids-textarea__textarea', 'extra-class')
  })

  it("puts IDS's light variant on the textarea when light", () => {
    renderTextArea({ light: true })
    expect(theTextArea()).toHaveClass('ids-textarea__textarea', 'ids-input--light')
    expect(wrapperWithClass('ids-textarea')).not.toHaveClass('ids-input--light')
  })

  it("leaves IDS's light variant out by default", () => {
    renderTextArea()
    expect(theTextArea()).not.toHaveClass('ids-input--light')
  })

  it('keeps the textarea at the full width of its container', () => {
    renderTextArea()
    expect(theTextArea()).toHaveClass('w-full')
    expect(wrapperWithClass('ids-textarea')).toHaveClass('w-full')
  })

  it('lets the user resize the textarea in height only', () => {
    renderTextArea()
    const textarea = theTextArea()
    expect(textarea).toHaveStyle({ resize: 'vertical' })
    expect(textarea).not.toHaveStyle({ resize: 'both' })
  })

  it('offers no resize handle when the textarea sizes itself to its content', () => {
    renderTextArea({ autoResize: true })
    expect(theTextArea()).toHaveStyle({ resize: 'none' })
  })

  it('marks the textarea invalid when it has a validation error', () => {
    renderTextArea({ hasValidationError: true })
    expect(theTextArea()).toHaveAttribute('aria-invalid', 'true')
  })

  it('leaves the invalid mark out when it has no validation error', () => {
    renderTextArea({ hasValidationError: false })
    expect(theTextArea()).not.toHaveAttribute('aria-invalid')
  })

  it("labels the textarea with IDS's label when label is set", () => {
    render(<TextArea name="svar" label="Beskriv" />)
    const textarea = screen.getByRole('textbox', { name: 'Beskriv' })
    expect(screen.getByText('Beskriv')).toHaveClass('ids-label')
    expect(wrapperWithClass('ids-textarea')).toContainElement(textarea)
  })

  it('labels a textarea that has no name', () => {
    render(<TextArea label="Beskriv" />)
    expect(screen.getByRole('textbox', { name: 'Beskriv' })).toBeInTheDocument()
  })

  it('renders the character counter inside the IDS textarea wrapper', () => {
    renderTextArea({ maxLength: 100, value: 'Hej' })
    expect(wrapperWithClass('ids-textarea')).toContainElement(screen.getByText('3 av 100 tecken'))
  })

  it('renders no character counter for a limit of 35 characters or less', () => {
    renderTextArea({ maxLength: 20, value: 'Hej' })
    expect(screen.queryByText(/tecken/)).not.toBeInTheDocument()
  })
})
