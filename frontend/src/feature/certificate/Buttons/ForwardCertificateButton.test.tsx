import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen } from '@testing-library/react'
import { Provider } from 'react-redux'
import { vi } from 'vitest'
import { configureApplicationStore } from '../../../store/configureApplicationStore'
import dispatchHelperMiddleware from '../../../store/test/dispatchHelperMiddleware'
import { ResourceLinkType } from '../../../types'
import ForwardCertificateButton from './ForwardCertificateButton'
import { utilsMiddleware } from '../../../store/utils/utilsMiddleware'
import { updateConfig } from '../../../store/utils/utilsActions'

const NAME = 'Forward button name'
const DESCRIPTION = 'Forward button description'
const UNIT_NAME = 'Vårdenhet'
const CARE_PROVIDER_NAME = 'Vårdgivare'
const CERTIFICATE_ID = 'xxx'
const CERTIFICATE_TYPE = 'type'

let testStore: EnhancedStore

let location: Location

const renderDefaultComponent = (
  type: ResourceLinkType = ResourceLinkType.FORWARD_CERTIFICATE,
  size?: 's' | 'm' | 'l',
  forwarded = false,
  buttonStyle?: 'primary' | 'secondary'
) =>
  render(
    <Provider store={testStore}>
      <ForwardCertificateButton
        name={NAME}
        description={DESCRIPTION}
        unitName={UNIT_NAME}
        careProviderName={CARE_PROVIDER_NAME}
        certificateId={CERTIFICATE_ID}
        type={type}
        certificateType={CERTIFICATE_TYPE}
        enabled
        forwarded={forwarded}
        functionDisabled={false}
        size={size}
        buttonStyle={buttonStyle}
      />
    </Provider>
  )

vi.spyOn(window, 'open').mockImplementation(() => null)

describe('Forward certificate button', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([dispatchHelperMiddleware, utilsMiddleware])
  })

  it('opens email with text about draft', () => {
    const openSpy = vi.spyOn(window, 'open')
    renderDefaultComponent()
    screen.getByText(NAME).click()
    expect(openSpy).toHaveBeenCalledWith(expect.stringContaining('utkast'), '_blank')
  })

  it('opens email with text about question', () => {
    const openSpy = vi.spyOn(window, 'open')
    renderDefaultComponent(ResourceLinkType.FORWARD_QUESTION)
    screen.getByText(NAME).click()
    expect(openSpy).toHaveBeenCalledWith(expect.stringContaining('%A4rende'), '_blank')
  })

  it('opens email with correct link', () => {
    const openSpy = vi.spyOn(window, 'open')
    const forwardDraftOrQuestionUrl = 'https://wc.localtest.me/webcert/web/user/launch/'

    testStore.dispatch(
      updateConfig({
        version: '',
        banners: [],
        cgiFunktionstjansterIdpUrl: '',
        sakerhetstjanstIdpUrl: '',
        ppHost: '',
        forwardDraftOrQuestionUrl,
        idpConnectUrls: [],
        webcertFrontendApiTimeout: 30000,
      })
    )
    renderDefaultComponent(ResourceLinkType.FORWARD_QUESTION)
    screen.getByText(NAME).click()
    expect(openSpy).toHaveBeenCalledWith(expect.stringContaining(encodeURIComponent(`${forwardDraftOrQuestionUrl}xxx/question`)), '_blank')
  })

  it.each([true, false])('renders the button small and secondary when size is s and buttonStyle secondary (forwarded %s)', (forwarded) => {
    renderDefaultComponent(ResourceLinkType.FORWARD_CERTIFICATE, 's', forwarded, 'secondary')
    expect(screen.getByRole('button', { name: NAME })).toHaveClass('ids-button--s', 'ids-button--secondary')
  })

  it.each([true, false])('renders the button primary at its default size when neither is passed (forwarded %s)', (forwarded) => {
    renderDefaultComponent(ResourceLinkType.FORWARD_CERTIFICATE, undefined, forwarded)
    const button = screen.getByRole('button', { name: NAME })
    expect(button).not.toHaveClass('ids-button--s')
    expect(button).not.toHaveClass('ids-button--secondary')
  })

  it.each([
    [true, 's', 'ids-icon-share-small'],
    [false, 's', 'ids-icon-share-small'],
    [true, undefined, 'ids-icon-share'],
    [false, undefined, 'ids-icon-share'],
  ] as const)("starts the button with IDS's share glyph (forwarded %s, size %s): %s", (forwarded, size, glyph) => {
    renderDefaultComponent(ResourceLinkType.FORWARD_CERTIFICATE, size, forwarded)
    expect(screen.getByRole('button', { name: NAME }).innerHTML).toMatch(new RegExp(`^<span class="${glyph}" aria-hidden="true"></span>`))
  })
})
