import { render, screen } from '@testing-library/react'
import { vi } from 'vitest'
import ButtonWithConfirmModal from './ButtonWithConfirmModal'

const renderButtonWithConfirmModal = (size?: 's' | 'm' | 'l', icon?: string) =>
  render(
    <ButtonWithConfirmModal
      disabled={false}
      name="Radera"
      description="Raderar utkastet."
      modalTitle="Radera utkast"
      onConfirm={vi.fn()}
      confirmButtonText="Radera"
      size={size}
      icon={icon}
    >
      <p>Utkastet raderas.</p>
    </ButtonWithConfirmModal>
  )

describe('ButtonWithConfirmModal', () => {
  it('renders its trigger at size s when size is s', () => {
    renderButtonWithConfirmModal('s')

    expect(screen.getByRole('button', { name: 'Radera' })).toHaveClass('ids-button', 'ids-button--s')
  })

  it('renders its trigger at the default size when no size is passed', () => {
    renderButtonWithConfirmModal()

    const trigger = screen.getByRole('button', { name: 'Radera' })
    expect(trigger).not.toHaveClass('ids-button--s')
    expect(trigger).not.toHaveClass('ids-button--l')
  })

  it("passes its IDS icon to its trigger, at the trigger's size", () => {
    renderButtonWithConfirmModal('s', 'trash-can')

    expect(screen.getByRole('button', { name: 'Radera' }).innerHTML).toMatch(/^<span class="ids-icon-trash-can-small" aria-hidden="true"><\/span>/)
  })
})
