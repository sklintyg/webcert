import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { vi } from 'vitest'
import ButtonWithConfirmModal from './ButtonWithConfirmModal'
import { ConfirmModal } from './ConfirmModal'

const renderButtonWithConfirmModal = (onClose: () => void) =>
  render(
    <ButtonWithConfirmModal
      disabled={false}
      name="Radera"
      description="Raderar utkastet."
      modalTitle="Radera utkast"
      onConfirm={vi.fn()}
      confirmButtonText="Radera"
      onClose={onClose}
      buttonTestId="trigger"
    >
      <p>Utkastet raderas.</p>
    </ButtonWithConfirmModal>
  )

describe('ConfirmModal', () => {
  it('calls neither onClose nor setOpen on an Escape while it is closed', async () => {
    const onClose = vi.fn()
    const setOpen = vi.fn()
    render(
      <ConfirmModal
        disabled={false}
        open={false}
        setOpen={setOpen}
        onClose={onClose}
        onConfirm={vi.fn()}
        confirmButtonText="Gå vidare"
        declineButtonText="Radera"
        modalTitle="Utkastet skapas"
      >
        <p>Utkastet skapas från journalsystemet.</p>
      </ConfirmModal>
    )
    await userEvent.keyboard('{Escape}')
    expect(onClose).not.toHaveBeenCalled()
    expect(setOpen).not.toHaveBeenCalled()
  })
})

describe('ButtonWithConfirmModal', () => {
  it('calls no onClose on an Escape when its dialog was never opened', async () => {
    const onClose = vi.fn()
    renderButtonWithConfirmModal(onClose)
    await userEvent.keyboard('{Escape}')
    expect(onClose).not.toHaveBeenCalled()
  })

  it('closes its dialog on Escape, calling onClose once', async () => {
    const onClose = vi.fn()
    const user = userEvent.setup()
    renderButtonWithConfirmModal(onClose)
    await user.click(screen.getByTestId('trigger'))
    await waitFor(() => expect(screen.getByRole('heading', { name: 'Radera utkast' })).toHaveFocus())
    await user.keyboard('{Escape}')
    await waitFor(() => expect(screen.queryByRole('dialog')).not.toBeInTheDocument())
    expect(onClose).toHaveBeenCalledTimes(1)
  })
})
