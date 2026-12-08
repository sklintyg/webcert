import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import type { ComponentProps } from 'react'
import RadioButton from './RadioButton'

const renderRadio = (props: Partial<ComponentProps<typeof RadioButton>> = {}) => {
  render(<RadioButton id="ja" name="svar" label="Ja" onChange={() => undefined} {...props} />)
}

const theRadio = () => screen.getByRole('radio', { name: 'Ja' })

// The IDS wrapper has no role of its own but generic.
const wrapperWithClass = (className: string) => screen.getAllByRole('generic').find((element) => element.classList.contains(className))

describe('RadioButton', () => {
  it('renders the input and its clickable IDS label inside the IDS radio, with no inera-core-css class', () => {
    renderRadio({ wrapperAdditionalStyles: 'wrapper-class' })
    const radio = theRadio()
    const label = screen.getByText('Ja')
    const wrapper = wrapperWithClass('ids-radio')
    expect(radio).not.toHaveClass('ic-forms__radio')
    expect(radio).not.toHaveClass('undefined')
    expect(wrapper).toContainElement(radio)
    expect(wrapper).toHaveClass('wrapper-class')
    expect(label).toHaveClass('ids-label', 'ids-label--clickable')
    expect(label).toHaveAttribute('for', 'ja')
  })

  // IDS's .ids-radio is inline-flex; the radios have always stacked as blocks.
  it('lays the IDS radio out as a block-level flex, so radios stack', () => {
    renderRadio()
    expect(wrapperWithClass('ids-radio')).toHaveClass('flex')
  })

  it('keeps the tooltip trigger around the radio', () => {
    renderRadio({ tooltip: 'Välj ja' })
    const wrapper = wrapperWithClass('ids-radio')
    expect(wrapper).toContainElement(theRadio())
    expect(wrapper).toHaveAttribute('data-state', 'closed')
  })

  it('makes the radio itself the only tab stop', async () => {
    renderRadio({ tooltip: 'Välj ja' })
    await userEvent.tab()
    expect(theRadio()).toHaveFocus()
  })

  // A disabled input takes no focus, so the wrapper does, for the tooltip that says why.
  it('lets the keyboard reach a disabled radio with a tooltip through its wrapper', async () => {
    renderRadio({ disabled: true, tooltip: 'Det finns inget FMB-stöd för den angivna diagnosen.' })
    await userEvent.tab()
    expect(wrapperWithClass('ids-radio')).toHaveFocus()
  })

  it('leaves a disabled radio without a tooltip out of the tab order', async () => {
    renderRadio({ disabled: true })
    await userEvent.tab()
    expect(document.body).toHaveFocus()
  })

  it('marks the input invalid when it has a validation error', () => {
    renderRadio({ hasValidationError: true })
    const radio = theRadio()
    expect(radio).toHaveAttribute('aria-invalid', 'true')
    expect(radio).not.toHaveClass('ic-forms__radio-error')
  })

  it('leaves the invalid mark out when it has no validation error', () => {
    renderRadio({ hasValidationError: false })
    expect(theRadio()).not.toHaveAttribute('aria-invalid')
  })

  it("puts IDS's light variant on the radio when light", () => {
    renderRadio({ light: true })
    expect(theRadio()).toHaveClass('ids-input--light')
  })

  it("leaves IDS's light variant out by default", () => {
    renderRadio()
    expect(theRadio()).not.toHaveClass('ids-input--light')
  })

  it('adds the class a caller gives the label to the IDS label', () => {
    renderRadio({ labelClassName: 'font-semibold' })
    expect(screen.getByText('Ja')).toHaveClass('ids-label', 'ids-label--clickable', 'font-semibold')
  })

  it('describes the radio by the element a caller names', () => {
    render(
      <>
        <RadioButton id="ja" name="svar" label="Ja" aria-describedby="ja-details" />
        <p id="ja-details">Läkare</p>
      </>
    )
    expect(theRadio()).toHaveAccessibleDescription('Läkare')
  })

  // FMBPanelDiagnoses passes '' until the diagnosis title arrives; the radio's tree must not change then.
  it('keeps the tooltip trigger around the radio when the tooltip is empty', () => {
    renderRadio({ tooltip: '' })
    expect(wrapperWithClass('ids-radio')).toHaveAttribute('data-state', 'closed')
  })

  it('renders no tooltip trigger without a tooltip', () => {
    renderRadio()
    expect(wrapperWithClass('ids-radio')).not.toHaveAttribute('data-state')
  })
})
