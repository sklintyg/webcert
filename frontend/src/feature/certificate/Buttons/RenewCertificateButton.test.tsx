import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Provider } from 'react-redux'
import { expect } from 'vitest'
import { fakeUser } from '../../../faker'
import store from '../../../store/store'
import { updateUser } from '../../../store/user/userActions'
import type { CertificateMetadata, Unit } from '../../../types'
import RenewCertificateButton from './RenewCertificateButton'

const NAME = 'Renew button name'
const DESCRIPTION = 'Renew button description'
const BODY = 'Renew button body'
const DONT_SHOW_FORNYA_DIALOG = 'wc.dontShowFornyaDialog'

const certificateMetadata = {} as CertificateMetadata

const renderDefaultComponent = (
  enabled: boolean,
  functionDisabled = false,
  size?: 's' | 'm' | 'l',
  buttonStyle?: 'primary' | 'secondary'
) => {
  render(
    <Provider store={store}>
      <RenewCertificateButton
        certificateId={certificateMetadata.id}
        name={NAME}
        description={DESCRIPTION}
        body={BODY}
        enabled={enabled}
        functionDisabled={functionDisabled}
        size={size}
        buttonStyle={buttonStyle}
      />
    </Provider>
  )
}

const renderComponentWithSize = (size?: 's') => {
  render(
    <Provider store={store}>
      <RenewCertificateButton
        certificateId={certificateMetadata.id}
        name={NAME}
        description={DESCRIPTION}
        body={BODY}
        enabled
        functionDisabled={false}
        size={size}
      />
    </Provider>
  )
}

const setDontShowFornyaDialog = (value: 'true' | 'false') => {
  store.dispatch(updateUser(fakeUser({ preferences: { [DONT_SHOW_FORNYA_DIALOG]: value } })))
}

describe('Renew certificate button', () => {
  beforeEach(() => {
    store.dispatch(
      updateUser(
        fakeUser({
          hsaId: '1234abc',
          name: 'Test Testtest',
          loggedInUnit: { unitName: 'testUnit' } as Unit,
          loggedInCareProvider: { unitName: 'testProvider' } as Unit,
          role: 'doctor',
          preferences: { [DONT_SHOW_FORNYA_DIALOG]: 'false' },
        })
      )
    )
  })
  it('renders without crashing', () => {
    expect(() => renderDefaultComponent(true)).not.toThrow()
  })

  it('correctly disables button', async () => {
    renderDefaultComponent(false)
    const button = screen.queryByRole('button')
    await expect(button).toBeDisabled()
  })

  it('shall disable button if disableFunction is true', async () => {
    renderDefaultComponent(false)
    const button = screen.queryByRole('button')
    await expect(button).toBeDisabled()
  })

  it('sets correct name for button', () => {
    renderDefaultComponent(true)
    const name = screen.queryByText(NAME)
    expect(name).toBeInTheDocument()
  })

  it('sets correct description for button', async () => {
    renderDefaultComponent(true)
    await userEvent.hover(screen.getByText(NAME))
    expect(await screen.findByText(DESCRIPTION)).toBeInTheDocument()
  })

  it('sets correct body for button', () => {
    renderDefaultComponent(true)
    const body = screen.queryByText(BODY)
    expect(body).not.toBeInTheDocument()
  })

  it('renders modal when button is clicked', async () => {
    renderDefaultComponent(true)
    await expect(screen.getByRole('button')).toBeEnabled()
    expect(screen.queryByText(BODY)).not.toBeInTheDocument()
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
    await userEvent.click(screen.getByRole('button'))
    expect(screen.getByRole('dialog')).toBeInTheDocument()
    expect(screen.getByText(BODY)).toBeInTheDocument()
  })

  it('allows user to interact with modal', async () => {
    renderDefaultComponent(true)
    await userEvent.click(screen.getByRole('button'))
    expect(screen.getByRole('dialog')).toBeInTheDocument()
    const checkbox = screen.queryByRole('checkbox') as HTMLInputElement
    expect(checkbox).toBeInTheDocument()
    await expect(checkbox).not.toBeChecked()
    await userEvent.click(checkbox)
    expect(screen.getByRole('dialog')).toBeInTheDocument()
    await expect(checkbox).toBeChecked()
    await userEvent.click(checkbox)
    await expect(checkbox).not.toBeChecked()
    await userEvent.click(screen.getByText('Förnya'))
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
    await userEvent.click(screen.getByRole('button'))
    expect(screen.getByRole('dialog')).toBeInTheDocument()
    await userEvent.click(screen.getByText('Avbryt'))
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
  })

  it('does not show dialog if preference to hide renewal dialog is set', async () => {
    store.dispatch(
      updateUser(
        fakeUser({
          preferences: { [DONT_SHOW_FORNYA_DIALOG]: 'true' },
        })
      )
    )
    renderDefaultComponent(true)
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
    await userEvent.click(screen.getByRole('button'))
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
  })

  it('renders the button small and secondary when size is s and buttonStyle secondary', () => {
    renderDefaultComponent(true, false, 's', 'secondary')
    expect(screen.getByRole('button', { name: NAME })).toHaveClass('ids-button--s', 'ids-button--secondary')
  })

  it('renders the button primary at its default size when neither is passed', () => {
    renderDefaultComponent(true)
    const button = screen.getByRole('button', { name: NAME })
    expect(button).not.toHaveClass('ids-button--s')
    expect(button).not.toHaveClass('ids-button--secondary')
  })

  it('renders the button small and secondary without the dialog when the preference hides it', () => {
    store.dispatch(updateUser(fakeUser({ preferences: { [DONT_SHOW_FORNYA_DIALOG]: 'true' } })))
    renderDefaultComponent(true, false, 's', 'secondary')
    expect(screen.getByRole('button', { name: NAME })).toHaveClass('ids-button--s', 'ids-button--secondary')
  })

  it('renders the button primary at its default size without the dialog when neither is passed', () => {
    store.dispatch(updateUser(fakeUser({ preferences: { [DONT_SHOW_FORNYA_DIALOG]: 'true' } })))
    renderDefaultComponent(true)
    const button = screen.getByRole('button', { name: NAME })
    expect(button).not.toHaveClass('ids-button--s')
    expect(button).not.toHaveClass('ids-button--secondary')
  })

  it('renders its dialog button at size s when size is s', () => {
    setDontShowFornyaDialog('false')
    renderComponentWithSize('s')
    expect(screen.getByRole('button', { name: NAME })).toHaveClass('ids-button--s')
  })

  it('renders its button without a dialog at size s when size is s', () => {
    setDontShowFornyaDialog('true')
    renderComponentWithSize('s')
    expect(screen.getByRole('button', { name: NAME })).toHaveClass('ids-button--s')
  })

  it('renders its dialog button at the default size when no size is passed', () => {
    setDontShowFornyaDialog('false')
    renderComponentWithSize()
    expect(screen.getByRole('button', { name: NAME })).not.toHaveClass('ids-button--s')
  })

  it('renders its button without a dialog at the default size when no size is passed', () => {
    setDontShowFornyaDialog('true')
    renderComponentWithSize()
    expect(screen.getByRole('button', { name: NAME })).not.toHaveClass('ids-button--s')
  })

  it.each(['false', 'true'] as const)(
    "shows IDS's default reload glyph, not the small one, when no size is passed (dontShowFornyaDialog %s)",
    (dontShowFornyaDialog) => {
      setDontShowFornyaDialog(dontShowFornyaDialog)
      renderComponentWithSize()
      expect(screen.getByRole('button', { name: NAME }).innerHTML).toMatch(/^<span class="ids-icon-reload" aria-hidden="true"><\/span>/)
    }
  )
})
