import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen, within } from '@testing-library/react'
import { Provider } from 'react-redux'
import { MemoryRouter } from 'react-router-dom'
import { fakeResourceLink } from '../../faker/fakeResourceLink'
import { configureApplicationStore } from '../../store/configureApplicationStore'
import dispatchHelperMiddleware from '../../store/test/dispatchHelperMiddleware'
import { utilsMiddleware } from '../../store/utils/utilsMiddleware'
import type { ForwardedListInfo, ListButtonTooltips, ResourceLink } from '../../types'
import { CertificateListItemValueType, ResourceLinkType } from '../../types'
import { ListItemContent } from './ListItemContent'

const forwardedInfo: ForwardedListInfo = {
  forwarded: false,
  unitName: 'Vårdenhet',
  careProviderName: 'Vårdgivare',
  certificateType: 'ag7804',
}

let testStore: EnhancedStore

const FORWARDED_TOOLTIP = 'Utkastet är vidarebefordrat.'

const renderComponent = (
  valueType: CertificateListItemValueType,
  links: ResourceLink[],
  value: string | boolean | ForwardedListInfo = '',
  tooltips: ListButtonTooltips = {}
) =>
  render(
    <Provider store={testStore}>
      <MemoryRouter>
        <table>
          <tbody>
            <tr>
              <ListItemContent
                value={value}
                valueType={valueType}
                tooltips={tooltips}
                links={links}
                certificateId="certificate-id"
              />
            </tr>
          </tbody>
        </table>
      </MemoryRouter>
    </Provider>
  )

describe('ListItemContent', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([dispatchHelperMiddleware, utilsMiddleware])
  })

  it.each([
    [CertificateListItemValueType.OPEN_BUTTON, ResourceLinkType.READ_CERTIFICATE, 'Öppna', ''],
    [CertificateListItemValueType.RENEW_BUTTON, ResourceLinkType.RENEW_CERTIFICATE, 'Förnya', ''],
    [CertificateListItemValueType.FORWARD_BUTTON, ResourceLinkType.FORWARD_CERTIFICATE, 'Vidarebefordra', forwardedInfo],
  ])('renders the %s row button small and secondary', (valueType, linkType, name, value) => {
    renderComponent(valueType, [fakeResourceLink({ type: linkType, name })], value)
    expect(screen.getByRole('button', { name: new RegExp(name) })).toHaveClass('ids-button--secondary', 'ids-button--s')
  })

  it('renders an empty cell for a renew button with no link', () => {
    renderComponent(CertificateListItemValueType.RENEW_BUTTON, [])
    expect(screen.getByRole('cell')).toBeEmptyDOMElement()
  })

  it("starts the Öppna button with IDS's small log glyph", () => {
    renderComponent(CertificateListItemValueType.OPEN_BUTTON, [
      fakeResourceLink({ type: ResourceLinkType.READ_CERTIFICATE, name: 'Öppna' }),
    ])
    expect(screen.getByRole('button', { name: 'Öppna' }).innerHTML).toMatch(/^<span class="ids-icon-log-small" aria-hidden="true"><\/span>/)
  })

  it("shows a forwarded row as IDS's small check in preset 1 blue, hidden from assistive technology and not focusable", () => {
    renderComponent(CertificateListItemValueType.FORWARD, [], true, { [CertificateListItemValueType.FORWARD]: FORWARDED_TOOLTIP })
    const check = within(screen.getByRole('cell')).getByText(() => true, { selector: '.ids-icon-check-small' })
    expect(check).toHaveClass('ids-icon-check-small ids-icon--color-preset-1', { exact: true })
    expect(check).toHaveAttribute('aria-hidden', 'true')
    expect(check).not.toHaveAttribute('role')
    expect(check).not.toHaveAttribute('tabindex')
    expect(check).not.toHaveAttribute('aria-label')
    expect(check).not.toHaveAttribute('src')
    expect(screen.queryByRole('img')).not.toBeInTheDocument()
  })

  it('shows no check for a row that is not forwarded', () => {
    renderComponent(CertificateListItemValueType.FORWARD, [], false, { [CertificateListItemValueType.FORWARD]: FORWARDED_TOOLTIP })
    expect(screen.queryByRole('img')).not.toBeInTheDocument()
    expect(screen.getByRole('cell')).toBeEmptyDOMElement()
  })
})
