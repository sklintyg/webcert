import { render, screen } from '@testing-library/react'
import type { ComponentProps } from 'react'
import protectedPersonIcon from '../../images/lock-closed.svg'
import deceasedIcon from '../../images/warning.svg'
import InfoBox from './InfoBox'

const renderInfoBox = (props: Partial<Omit<ComponentProps<typeof InfoBox>, 'children'>> = {}) => {
  render(
    <InfoBox type="info" {...props}>
      Meddelandets text
    </InfoBox>
  )
}

// The alert has no role of its own (it is no live region), so its parts are found as generic elements by class.
const elementWithClass = (className: string) =>
  screen.getAllByRole('generic', { hidden: true }).find((element) => element.classList.contains(className))

const theAlert = () => elementWithClass('ids-alert')

const theContent = () => elementWithClass('ids-alert__content')

const theGlyph = () => elementWithClass('ids-alert__content-icon')

const aLegacyClass = /class="([^"]*\s)?(ic|iu)-/

describe('InfoBox', () => {
  it.each([
    ['info', 'ids-alert--info'],
    ['error', 'ids-alert--error'],
    ['success', 'ids-alert--success'],
    ['observe', 'ids-alert--attention'],
  ] as const)('renders %s as the compact IDS alert %s, with no legacy class', (type, variant) => {
    renderInfoBox({ type })
    expect(theAlert()).toHaveClass('ids-alert', 'ids-alert--compact', variant)
    expect(screen.getByText('Meddelandets text')).toHaveClass('ids-alert__content-text')
    expect(document.body.innerHTML).not.toMatch(aLegacyClass)
  })

  it.each(['info', 'error', 'success', 'observe'] as const)(
    'renders the IDS glyph, hidden from screen readers, as the icon of %s',
    (type) => {
      renderInfoBox({ type })
      expect(theGlyph()).toHaveAttribute('aria-hidden', 'true')
      expect(screen.queryByRole('img')).not.toBeInTheDocument()
      expect(screen.queryByRole('presentation')).not.toBeInTheDocument()
    }
  )

  it.each([
    ['protected_person', protectedPersonIcon],
    ['deceased', deceasedIcon],
  ] as const)('renders %s as the info alert with its own decorative image in place of the glyph', (type, icon) => {
    renderInfoBox({ type })
    expect(theAlert()).toHaveClass('ids-alert--info')
    // alt="" makes the image decorative, so its role is presentation, not img: the text carries the cue.
    const image = screen.getByRole('presentation')
    expect(image).toHaveAttribute('src', icon)
    expect(image).toHaveAttribute('alt', '')
    expect(theGlyph()).toBeUndefined()
  })

  it('gives the alert no role, so screen readers do not announce it', () => {
    renderInfoBox({ type: 'error' })
    expect(screen.queryByRole('alert')).not.toBeInTheDocument()
    expect(theAlert()).not.toHaveAttribute('role')
  })

  it('appends additionalStyles to the alert and additionalWrapperStyles to its content', () => {
    renderInfoBox({ additionalStyles: 'caller-alert', additionalWrapperStyles: 'caller-content' })
    expect(theAlert()).toHaveClass('caller-alert')
    expect(theContent()).toHaveClass('caller-content')
  })

  it('writes no class undefined when neither additionalStyles nor additionalWrapperStyles is set', () => {
    renderInfoBox()
    expect(document.body.innerHTML).not.toMatch(/\bundefined\b/)
  })

  it('squares the corners with rounded-none when squared is set', () => {
    renderInfoBox({ squared: true })
    expect(theAlert()).toHaveClass('ids-alert', 'rounded-none')
  })

  it('keeps the rounded corners when squared is not set', () => {
    renderInfoBox()
    expect(theAlert()).toHaveClass('ids-alert')
    expect(theAlert()).not.toHaveClass('rounded-none')
  })

  it.each(['info', 'error', 'success', 'observe', 'protected_person', 'deceased'] as const)(
    'keeps the compact size of the legacy alert on %s: its padding, 10 px corners, small text and line height',
    (type) => {
      renderInfoBox({ type })
      expect(theAlert()).toHaveClass('px-2', 'py-1', 'rounded-[10px]')
      expect(theContent()).toHaveClass('text-sm')
      expect(screen.getByText('Meddelandets text')).toHaveClass('leading-[23px]')
    }
  )

  it('squares the compact alert with rounded-none alone, without the 10 px corners that would outrank it', () => {
    renderInfoBox({ squared: true })
    expect(theAlert()).toHaveClass('px-2', 'py-1', 'rounded-none')
    expect(theAlert()).not.toHaveClass('rounded-[10px]')
  })

  it('lets the text wrap under the icon, with block on the content, when activateIconWrap is set', () => {
    renderInfoBox({ activateIconWrap: true })
    expect(theContent()).toHaveClass('ids-alert__content', 'block')
  })

  it("keeps IDS's icon beside the text when activateIconWrap is not set", () => {
    renderInfoBox()
    expect(theContent()).toHaveClass('ids-alert__content')
    expect(theContent()).not.toHaveClass('block')
  })
})
