import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen, within } from '@testing-library/react'
import { Provider } from 'react-redux'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { configureApplicationStore } from '../store/configureApplicationStore'
import dispatchHelperMiddleware, { clearDispatchedActions } from '../store/test/dispatchHelperMiddleware'
import { updateConfig, updateIsLoadingConfig } from '../store/utils/utilsActions'
import { utilsMiddleware } from '../store/utils/utilsMiddleware'
import type { Configuration } from '../store/utils/utilsReducer'
import { StartPage } from './StartPage'

let testStore: EnhancedStore

const renderComponent = () => {
  render(
    <Provider store={testStore}>
      <MemoryRouter>
        <Routes>
          <Route path="/" element={<StartPage />} />
        </Routes>
      </MemoryRouter>
    </Provider>
  )
}

const config: Configuration = {
  version: '',
  banners: [],
  cgiFunktionstjansterIdpUrl: '#elegIdp',
  sakerhetstjanstIdpUrl: '#sithsIdp',
  ppHost: '#ppHostUrl',
  forwardDraftOrQuestionUrl: '',
  idpConnectUrls: [],
  webcertFrontendApiTimeout: 30000,
}

describe('StartPage', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([dispatchHelperMiddleware, utilsMiddleware])
  })

  afterEach(() => {
    clearDispatchedActions()
  })

  it('should show loading info when config is loading', () => {
    testStore.dispatch(updateIsLoadingConfig(true))
    renderComponent()

    expect(screen.getByText('Laddar inloggningsalternativ...')).toBeInTheDocument()
  })

  it('should render the SITHS-kort link', () => {
    testStore.dispatch(updateConfig(config))
    renderComponent()

    expect(screen.getByRole('link', { name: 'SITHS-kort' })).toHaveAttribute('href', '/saml2/authenticate/sithsNormal')
  })

  it('should render the BankID link', () => {
    testStore.dispatch(updateConfig(config))
    renderComponent()

    expect(screen.getByRole('link', { name: 'BankID' })).toHaveAttribute('href', '/saml2/authenticate/eleg')
  })

  it('should render the account link to ppHost in the header', () => {
    testStore.dispatch(updateConfig(config))
    renderComponent()

    expect(within(screen.getByRole('banner')).getByRole('link', { name: 'Skapa konto som privatläkare' })).toHaveAttribute(
      'href',
      '#ppHostUrl'
    )
  })

  it('has the IDS header with the brand text, and the page headings', () => {
    testStore.dispatch(updateConfig(config))
    renderComponent()

    // The brand is text in the IDS header; the old header had it only as the logo's alt text
    expect(within(screen.getByRole('banner')).getByText('Webcert')).toBeInTheDocument()
    expect(screen.getByRole('heading', { level: 1, name: 'Välkommen till Webcert' })).toBeInTheDocument()
    expect(screen.getByRole('heading', { level: 2, name: 'Välj hur du vill logga in' })).toBeInTheDocument()
    // The header's skip link targets #content, which the start page renders itself where CommonLayout does it for the other pages
    expect(screen.getByRole('link', { name: 'Till sidans huvudinnehåll' })).toHaveAttribute('href', '#content')
    const content = screen.getByText((_, element) => element?.id === 'content')
    expect(content).toHaveAttribute('tabindex', '-1')
    expect(content).toContainElement(screen.getByRole('heading', { level: 1, name: 'Välkommen till Webcert' }))
  })

  it('shows the decorative IDS user icon above the heading', () => {
    testStore.dispatch(updateConfig(config))
    renderComponent()

    const icon = screen.getByTestId('start-page-icon')
    expect(icon).toHaveClass('ids-icon-user')
    expect(icon).toHaveAttribute('aria-hidden', 'true')
    expect(icon.compareDocumentPosition(screen.getByRole('heading', { level: 1 }))).toBe(Node.DOCUMENT_POSITION_FOLLOWING)
  })

  it('shows no image in the page content', () => {
    testStore.dispatch(updateConfig(config))
    renderComponent()

    const content = screen.getByText((_, element) => element?.id === 'content')
    expect(within(content).queryAllByRole('img')).toHaveLength(0)
  })
})
