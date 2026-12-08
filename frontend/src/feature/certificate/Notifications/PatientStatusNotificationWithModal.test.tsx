import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import PatientStatusNotificationWithModal from './PatientStatusNotificationWithModal'

const INFO_TEXT = 'Patientstatus'
const MODAL_TITLE = 'Modal title'
const MODAL_BODY = 'Modal body'

const renderDefaultComponent = (status: boolean) => {
  render(
    <PatientStatusNotificationWithModal status={status} title={INFO_TEXT} modalTitle={MODAL_TITLE} type="info">
      {MODAL_BODY}
    </PatientStatusNotificationWithModal>
  )
}

describe('PatientStatusNotificationWithModal', () => {
  it('shall render notification if status is set', () => {
    renderDefaultComponent(true)
    expect(screen.getByText(INFO_TEXT)).toBeInTheDocument()
  })

  it('shall not render notification if status is not set', () => {
    renderDefaultComponent(false)
    expect(screen.queryByText(INFO_TEXT)).not.toBeInTheDocument()
  })

  it('shall open modal if user clicks on status', async () => {
    renderDefaultComponent(true)
    await userEvent.click(screen.getByText(INFO_TEXT))
    expect(screen.getByText(MODAL_TITLE)).toBeInTheDocument()
    expect(screen.getByText(MODAL_BODY)).toBeInTheDocument()
  })

  it('shows the test person as an attention badge whose text still opens its modal', async () => {
    render(
      <div data-testid="flag">
        <PatientStatusNotificationWithModal status title={INFO_TEXT} modalTitle={MODAL_TITLE} type="test_indicated">
          {MODAL_BODY}
        </PatientStatusNotificationWithModal>
      </div>
    )

    expect(screen.getByTestId('flag').innerHTML).toMatch(/^<div class="ids-badge ids-badge--attention">/)

    await userEvent.click(screen.getByRole('button', { name: INFO_TEXT }))
    expect(screen.getByText(MODAL_BODY)).toBeInTheDocument()
  })

  it('shows a different name as an info badge with the attention icon', () => {
    render(
      <div data-testid="flag">
        <PatientStatusNotificationWithModal status title={INFO_TEXT} modalTitle={MODAL_TITLE} type="observe">
          {MODAL_BODY}
        </PatientStatusNotificationWithModal>
      </div>
    )

    expect(screen.getByTestId('flag').innerHTML).toMatch(
      /^<div class="ids-badge ids-badge--info"><div class="ids-badge__inner"><span class="ids-badge__icon"><span class="ids-icon-attention-small" aria-hidden="true"><\/span><\/span>/
    )
  })
})
