import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { StyleSheetManager } from 'styled-components'
import { colors } from '../../colors'
import { FieldLabel } from './FieldLabel'

// The IDS wrapper has no role of its own but generic.
const wrapperWithClass = (className: string) => screen.getAllByRole('generic').find((element) => element.classList.contains(className))

describe('FieldLabel', () => {
  it('renders the label as the IDS label inside the IDS label wrapper', () => {
    render(<FieldLabel id="postort" label="Postort" />)
    const label = screen.getByText('Postort')
    expect(label).toHaveClass('ids-label')
    expect(wrapperWithClass('ids-label-wrapper')).toContainElement(label)
  })

  it('gives the label the id a caller passes, so another element can be named by it', () => {
    render(<FieldLabel id="intygstyp" labelId="intygstyp-label" label="Intygstyp" />)
    expect(screen.getByText('Intygstyp')).toHaveAttribute('id', 'intygstyp-label')
  })

  it('hides the label but for screen readers when asked', () => {
    render(<FieldLabel id="sok" label="Sök" srOnly />)
    const label = screen.getByText('Sök')
    expect(label).toHaveClass('ids-label', 'ids-label--sr-only')
    expect(wrapperWithClass('ids-label-wrapper')).toHaveClass('ids-label-wrapper--sr-only')
  })

  it('shows the label when not asked to hide it', () => {
    render(<FieldLabel id="postort" label="Postort" />)
    expect(screen.getByText('Postort')).not.toHaveClass('ids-label--sr-only')
    expect(wrapperWithClass('ids-label-wrapper')).not.toHaveClass('ids-label-wrapper--sr-only')
  })

  it('keeps the label in italics when asked', () => {
    render(<FieldLabel id="postort" label="Postort" italic />)
    expect(screen.getByText('Postort')).toHaveClass('ids-label', 'italic')
  })

  // happy-dom resolves no IDS token, so the trigger's colour is read from a sheet of this test's own.
  it("draws the tooltip's trigger as IDS's question mark in the interactive colour, focusable, not the old image", () => {
    const sheetTarget = document.createElement('div')
    render(
      <StyleSheetManager target={sheetTarget}>
        <FieldLabel id="postort" label="Postort" tooltip="Ort enligt adressen" />
      </StyleSheetManager>
    )
    const trigger = screen.getByRole('img')
    expect(trigger).toHaveAttribute('tabindex', '0')
    expect(trigger).not.toHaveAttribute('src')
    expect(trigger).toContainHTML('fill="currentColor"')
    expect(sheetTarget).toHaveTextContent('color:var(--ids-color-interactive-text-default)')
  })

  it("names the tooltip's trigger by the tooltip's text once the tooltip is open", async () => {
    render(<FieldLabel id="postort" label="Postort" tooltip="Ort enligt adressen" />)
    const trigger = screen.getByRole('img')
    await userEvent.hover(trigger)
    await screen.findByText('Ort enligt adressen')
    expect(trigger).toHaveAccessibleName('Ort enligt adressen')
  })

  it('shows no tooltip trigger when there is no tooltip', () => {
    render(<FieldLabel id="postort" label="Postort" />)
    expect(screen.queryByRole('img')).not.toBeInTheDocument()
  })

  it('renders the mandatory mark with the Tailwind class text-error, not the inera-core-css colour', () => {
    render(<FieldLabel id="postort" label="Postort" required />)
    const mark = screen.getByText('*')
    expect(mark).toHaveClass('text-error')
    expect(mark).not.toHaveClass('iu-color-error')
  })

  // jsdom runs no Tailwind, so the class above is not proof of a colour: this pins the key it reads.
  it('keeps the error colour the mandatory mark reads as the theme error token', () => {
    expect(colors.error).toBe('var(--ids-color-feedback-text-error)')
  })
})
