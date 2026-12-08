import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import TextWithInfoModal from './TextWithInfoModal'

describe('TextWithInfoModal', () => {
  it('renders the trigger with the IDS link class in place of the legacy link classes', () => {
    render(
      <TextWithInfoModal text="Om intyget" modalTitle="Om intyget">
        <p>Intygets beskrivning.</p>
      </TextWithInfoModal>
    )
    const trigger = screen.getByRole('button', { name: 'Om intyget' })
    expect(trigger).toHaveClass('ids-link')
    expect(trigger).not.toHaveClass('ic-link')
    expect(trigger).not.toHaveClass('iu-color-cta-dark')
  })

  it('closes by the cross with enableCross', async () => {
    render(
      <TextWithInfoModal text="Om intyget" modalTitle="Om intyget" enableCross>
        <p>Intygets beskrivning.</p>
      </TextWithInfoModal>
    )
    await userEvent.click(screen.getByRole('button', { name: 'Om intyget' }))

    await userEvent.click(screen.getByRole('button', { name: 'Close modal' }))

    expect(screen.queryByRole('dialog', { name: 'Om intyget' })).not.toBeInTheDocument()
  })

  it('has no cross without it', async () => {
    render(
      <TextWithInfoModal text="Om intyget" modalTitle="Om intyget">
        <p>Intygets beskrivning.</p>
      </TextWithInfoModal>
    )
    await userEvent.click(screen.getByRole('button', { name: 'Om intyget' }))

    expect(screen.getByRole('dialog', { name: 'Om intyget' })).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Close modal' })).not.toBeInTheDocument()
  })

  it('closes by a primary "Stäng" with primaryButton', async () => {
    render(
      <TextWithInfoModal text="Om intyget" modalTitle="Om intyget" primaryButton>
        <p>Intygets beskrivning.</p>
      </TextWithInfoModal>
    )
    await userEvent.click(screen.getByRole('button', { name: 'Om intyget' }))

    expect(screen.getByRole('button', { name: 'Stäng' })).not.toHaveClass('ids-button--secondary')
  })

  it('closes by a secondary "Stäng" without it', async () => {
    render(
      <TextWithInfoModal text="Om intyget" modalTitle="Om intyget">
        <p>Intygets beskrivning.</p>
      </TextWithInfoModal>
    )
    await userEvent.click(screen.getByRole('button', { name: 'Om intyget' }))

    expect(screen.getByRole('button', { name: 'Stäng' })).toHaveClass('ids-button--secondary')
  })
})
