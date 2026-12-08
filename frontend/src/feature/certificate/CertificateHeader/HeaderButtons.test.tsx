import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Provider } from 'react-redux'
import { MemoryRouter } from 'react-router-dom'
import { fakeCertificateMetaData } from '../../../faker'
import { validateCertificateStarted } from '../../../store/certificate/certificateActions'
import store from '../../../store/store'
import type { ResourceLink } from '../../../types'
import { CertificateRelationType, CertificateStatus, ResourceLinkType } from '../../../types'
import { HeaderButtons } from './HeaderButtons'

describe('Verify header buttons', () => {
  const description = 'description'
  const enabled = true

  const renderComponent = (resourceLinks: ResourceLink[]) =>
    render(
      <Provider store={store}>
        <MemoryRouter>
          <div data-testid="slot">
            <HeaderButtons
              functionDisabled={false}
              resourceLinks={resourceLinks}
              certificateMetadata={fakeCertificateMetaData({
                status: CertificateStatus.SIGNED,
                relations: {
                  parent: null,
                  children: [
                    {
                      certificateId: 'xxxxxx-yyyyyyy-zzzzzz',
                      type: CertificateRelationType.REPLACED,
                      status: CertificateStatus.UNSIGNED,
                      created: new Date().toISOString(),
                    },
                  ],
                },
              })}
            />
          </div>
        </MemoryRouter>
      </Provider>
    )

  it('Should include replace certificate button when its resource link type is available', () => {
    const expectedButton = 'Ersätt'
    renderComponent([{ name: expectedButton, description, enabled, type: ResourceLinkType.REPLACE_CERTIFICATE }])
    expect(screen.getByRole('button', { name: expectedButton })).toBeInTheDocument()
  })

  it('Should include replace certificate continue button when its resource link type is available', () => {
    const expectedButton = 'Ersätt'
    renderComponent([{ name: expectedButton, description, enabled, type: ResourceLinkType.REPLACE_CERTIFICATE_CONTINUE }])
    expect(screen.getByRole('button', { name: expectedButton })).toBeInTheDocument()
  })

  it('Should include send certificate button when its resource link type is available', () => {
    const expectedButton = 'Skicka'
    renderComponent([{ name: expectedButton, description, enabled, type: ResourceLinkType.SEND_CERTIFICATE }])
    expect(screen.getByRole('button', { name: expectedButton })).toBeInTheDocument()
  })

  it('Should include copy certificate button when its resource link type is available', () => {
    const expectedButton = 'Kopiera'
    renderComponent([{ name: expectedButton, description, enabled, type: ResourceLinkType.COPY_CERTIFICATE }])
    expect(screen.getByRole('button', { name: expectedButton })).toBeInTheDocument()
  })

  it('Should include print certificate button when its resource link type is available', async () => {
    const expectedButton = 'Skriv ut'
    renderComponent([{ name: expectedButton, description, enabled, type: ResourceLinkType.PRINT_CERTIFICATE }])
    expect(await screen.findByRole('button', { name: expectedButton })).toBeInTheDocument()
  })

  it('Should include print certificate button with modal when its resource link type is available', async () => {
    const expectedButton = 'Skriv ut'
    renderComponent([{ name: expectedButton, description, body: 'Expected body', enabled, type: ResourceLinkType.PRINT_CERTIFICATE }])
    await screen.findByRole('button', { name: expectedButton })
    await userEvent.click(screen.getByText(expectedButton))
    expect(screen.getByText('Skriv ut intyg')).toBeInTheDocument()
    expect(screen.getByText('Expected body')).toBeInTheDocument()
  })

  it('Should include renew certificate button when its resource link type is available', () => {
    const expectedButton = 'Förnya'
    renderComponent([{ name: expectedButton, description, enabled, type: ResourceLinkType.RENEW_CERTIFICATE }])
    expect(screen.getByRole('button', { name: expectedButton })).toBeInTheDocument()
  })

  it('Should include remove certificate button when its resource link type is available', () => {
    const expectedButton = 'Radera'
    renderComponent([{ name: expectedButton, description, enabled, type: ResourceLinkType.REMOVE_CERTIFICATE }])
    expect(screen.getByRole('button', { name: expectedButton })).toBeInTheDocument()
  })

  it('Should enable remove certificate button when not validating certificate', async () => {
    const expectedButton = 'Radera'
    renderComponent([{ name: expectedButton, description, enabled, type: ResourceLinkType.REMOVE_CERTIFICATE }])
    await expect(screen.getByRole('button', { name: expectedButton })).toBeEnabled()
  })

  it('Should disable remove certificate button when validating certificate', async () => {
    const expectedButton = 'Radera'
    store.dispatch(validateCertificateStarted())
    renderComponent([{ name: expectedButton, description, enabled, type: ResourceLinkType.REMOVE_CERTIFICATE }])
    await expect(screen.getByRole('button', { name: expectedButton })).toBeDisabled()
  })

  it('Should include revoke certificate button when its resource link type is available', () => {
    const expectedButton = 'Makulera'
    renderComponent([{ name: expectedButton, description, enabled, type: ResourceLinkType.REVOKE_CERTIFICATE }])
    expect(screen.getByRole('button', { name: expectedButton })).toBeInTheDocument()
  })

  it('Should include create certificate from template button when its resource link type is available', () => {
    const expectedButton = 'Skapa utkast'
    renderComponent([{ name: expectedButton, description, enabled, type: ResourceLinkType.REVOKE_CERTIFICATE }])
    expect(screen.getByRole('button', { name: expectedButton })).toBeInTheDocument()
  })

  it('Should show all eleven actions in their order at size s without opening anything', () => {
    renderComponent([
      { name: 'Visa relaterat intyg', description, enabled, type: ResourceLinkType.SHOW_RELATED_CERTIFICATE },
      { name: 'Skapa AG7804', description, enabled, type: ResourceLinkType.CREATE_CERTIFICATE_FROM_TEMPLATE },
      { name: 'Skicka till Försäkringskassan', description, enabled, type: ResourceLinkType.SEND_CERTIFICATE },
      { name: 'Kopiera', description, enabled, type: ResourceLinkType.COPY_CERTIFICATE },
      { name: 'Fortsätt på kopia', description, enabled, type: ResourceLinkType.COPY_CERTIFICATE_CONTINUE },
      { name: 'Skriv ut', description, enabled, type: ResourceLinkType.PRINT_CERTIFICATE },
      { name: 'Förnya', description, enabled, type: ResourceLinkType.RENEW_CERTIFICATE },
      { name: 'Ersätt', description, enabled, type: ResourceLinkType.REPLACE_CERTIFICATE },
      { name: 'Fortsätt på ersättande utkast', description, enabled, type: ResourceLinkType.REPLACE_CERTIFICATE_CONTINUE },
      { name: 'Radera', description, enabled, type: ResourceLinkType.REMOVE_CERTIFICATE },
      { name: 'Makulera', description, enabled, type: ResourceLinkType.REVOKE_CERTIFICATE },
    ])

    const buttons = screen.getAllByRole('button')
    expect(buttons.map((button) => button.getAttribute('aria-label'))).toEqual([
      'Visa relaterat intyg',
      'Skapa AG7804',
      'Skicka till Försäkringskassan',
      'Kopiera',
      'Fortsätt på kopia',
      'Skriv ut',
      'Förnya',
      'Ersätt',
      'Fortsätt på ersättande utkast',
      'Radera',
      'Makulera',
    ])
    expect(buttons.filter((button) => !button.classList.contains('ids-button--s')).map((button) => button.getAttribute('aria-label'))).toEqual(
      []
    )
  })

  it('Should add no layout box of its own around the buttons', () => {
    renderComponent([
      { name: 'Skicka', description, enabled, type: ResourceLinkType.SEND_CERTIFICATE },
      { name: 'Makulera', description, enabled, type: ResourceLinkType.REVOKE_CERTIFICATE },
    ])

    const slot = screen.getByTestId('slot')
    expect(within(slot).getAllByRole('button')).toHaveLength(2)
    expect(slot).toHaveProperty('childElementCount', 2)
  })

  it.each([
    [ResourceLinkType.SHOW_RELATED_CERTIFICATE, 'Visa relaterat intyg', 'visibility'],
    [ResourceLinkType.CREATE_CERTIFICATE_FROM_TEMPLATE, 'Skapa AG7804', 'document'],
    [ResourceLinkType.SEND_CERTIFICATE, 'Skicka till Försäkringskassan', 'email'],
    [ResourceLinkType.COPY_CERTIFICATE, 'Kopiera', 'copy-file'],
    [ResourceLinkType.COPY_CERTIFICATE_CONTINUE, 'Fortsätt på kopia', 'copy-file'],
    [ResourceLinkType.PRINT_CERTIFICATE, 'Skriv ut', 'print'],
    [ResourceLinkType.RENEW_CERTIFICATE, 'Förnya', 'reload'],
    [ResourceLinkType.REPLACE_CERTIFICATE, 'Ersätt', 'swap-horizontal'],
    [ResourceLinkType.REPLACE_CERTIFICATE_CONTINUE, 'Fortsätt på ersättande utkast', 'swap-horizontal'],
    [ResourceLinkType.REMOVE_CERTIFICATE, 'Radera', 'trash-can'],
    [ResourceLinkType.REVOKE_CERTIFICATE, 'Makulera', 'trash-can'],
  ])('Should show %s "%s" with the small IDS icon %s first in the button', async (type, name, icon) => {
    renderComponent([{ name, description, enabled, type }])

    const button = await screen.findByRole('button', { name })
    expect(button.innerHTML).toMatch(new RegExp(`^<span class="ids-icon-${icon}-small" aria-hidden="true"></span>`))
  })

  it('Should show the print button with a dialog at size s', async () => {
    renderComponent([{ name: 'Skriv ut', description, body: 'Expected body', enabled, type: ResourceLinkType.PRINT_CERTIFICATE }])

    expect(await screen.findByRole('button', { name: 'Skriv ut' })).toHaveClass('ids-button--s')
  })

  it('Should show the print button with a dialog with the small IDS icon print first in the button', async () => {
    renderComponent([{ name: 'Skriv ut', description, body: 'Expected body', enabled, type: ResourceLinkType.PRINT_CERTIFICATE }])

    const button = await screen.findByRole('button', { name: 'Skriv ut' })
    expect(button.innerHTML).toMatch(/^<span class="ids-icon-print-small" aria-hidden="true"><\/span>/)
  })
})
