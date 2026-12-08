import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import type { ComponentProps } from 'react'
import { createRef } from 'react'
import { CustomButton } from './CustomButton'

const renderButton = (props: ComponentProps<typeof CustomButton> = {}) => {
  render(<CustomButton text="Fortsätt" {...props} />)
}

const theButton = () => screen.getByRole('button', { name: 'Fortsätt' })

describe('CustomButton', () => {
  it.each(['primary', 'success'] as const)('renders buttonStyle %s as the IDS primary button, the bare class', (buttonStyle) => {
    renderButton({ buttonStyle })
    const button = theButton()
    expect(button).toHaveClass('ids-button')
    expect(button).not.toHaveClass('ids-button--secondary')
    expect(button.className).not.toMatch(/(^|\s)ic-/)
  })

  it.each(['secondary', 'default', undefined] as const)('renders buttonStyle %s as the IDS secondary button', (buttonStyle) => {
    renderButton({ buttonStyle })
    expect(theButton()).toHaveClass('ids-button', 'ids-button--secondary')
  })

  it.each([
    ['s', 'ids-button--s'],
    ['l', 'ids-button--l'],
  ] as const)('adds the IDS size class for size %s', (size, sizeClass) => {
    renderButton({ size })
    expect(theButton()).toHaveClass('ids-button', sizeClass)
  })

  it.each(['m', undefined] as const)('adds no size class for size %s, IDS medium being the bare class', (size) => {
    renderButton({ size })
    const button = theButton()
    expect(button).not.toHaveClass('ids-button--s')
    expect(button).not.toHaveClass('ids-button--m')
    expect(button).not.toHaveClass('ids-button--l')
  })

  it('keeps the secondary class on a disabled secondary button', () => {
    renderButton({ buttonStyle: 'secondary', disabled: true })
    const button = theButton()
    expect(button).toBeDisabled()
    expect(button).toHaveClass('ids-button', 'ids-button--secondary')
  })

  it('keeps a disabled primary button primary', () => {
    renderButton({ buttonStyle: 'primary', disabled: true })
    const button = theButton()
    expect(button).toBeDisabled()
    expect(button).toHaveClass('ids-button')
    expect(button).not.toHaveClass('ids-button--secondary')
  })

  it('adds no class named undefined when buttonClasses is not set', () => {
    renderButton()
    expect(theButton()).not.toHaveClass('undefined')
  })

  it('appends buttonClasses when set', () => {
    renderButton({ buttonClasses: 'extra-class' })
    expect(theButton()).toHaveClass('ids-button', 'extra-class')
  })

  it('ties the button to the form named by form, so it can submit a form it is outside of', () => {
    renderButton({ type: 'submit', form: 'login-form' })
    expect(theButton()).toHaveAttribute('form', 'login-form')
  })

  it('renders an inline button at IDS size l', () => {
    renderButton({ inline: true })
    expect(theButton()).toHaveClass('ids-button--l')
  })

  it('lets a size the caller passes win over inline', () => {
    renderButton({ inline: true, size: 's' })
    const button = theButton()
    expect(button).toHaveClass('ids-button--s')
    expect(button).not.toHaveClass('ids-button--l')
  })

  it("renders an IDS icon at size s as IDS's small glyph, first in the button", () => {
    renderButton({ size: 's', icon: 'print' })
    expect(theButton().innerHTML).toMatch(/^<span class="ids-icon-print-small" aria-hidden="true"><\/span>/)
  })

  it.each(['s', 'm', 'l', undefined] as const)('renders no icon, nor a box for one, at size %s when no icon is passed', (size) => {
    renderButton({ size })
    expect(theButton().innerHTML).not.toContain('<span')
  })

  it.each(['m', 'l', undefined] as const)("renders an IDS icon at size %s as IDS's default glyph, not the small one", (size) => {
    renderButton({ size, icon: 'print' })
    expect(theButton().innerHTML).toMatch(/^<span class="ids-icon-print" aria-hidden="true"><\/span>/)
  })

  it('sets the ref it is given to the button', () => {
    const ref = createRef<HTMLButtonElement>()
    renderButton({ ref })
    expect(ref.current).toBe(theButton())
  })

  it('shows its tooltip on hover when it is given a ref', async () => {
    renderButton({ tooltip: 'Hjälptext', ref: createRef<HTMLButtonElement>() })
    await userEvent.hover(theButton())
    expect(await screen.findByRole('tooltip')).toHaveTextContent('Hjälptext')
  })
})
