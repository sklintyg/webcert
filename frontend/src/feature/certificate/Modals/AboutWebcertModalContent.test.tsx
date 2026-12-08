import type { EnhancedStore } from '@reduxjs/toolkit'
import { act, render, screen } from '@testing-library/react'
import { readFileSync } from 'node:fs'
import path from 'node:path'
import { Provider } from 'react-redux'
import { configureApplicationStore } from '../../../store/configureApplicationStore'
import dispatchHelperMiddleware, { clearDispatchedActions } from '../../../store/test/dispatchHelperMiddleware'
import { updateDynamicLinks } from '../../../store/utils/utilsActions'
import { utilsMiddleware } from '../../../store/utils/utilsMiddleware'
import type { DynamicLinkData } from '../../../types'
import AboutWebcertModalContent from './AboutWebcertModalContent'

let testStore: EnhancedStore

// The links file the application serves at /api/configuration/links, from the repository's root
const LINKS_FILE = path.resolve(__dirname, '..', '..', '..', '..', '..', 'app/src/main/resources/links/webcert.links.json')

type LinksFileEntry = Omit<DynamicLinkData, 'tooltip'>

const linksFromFile = () => {
  const entries: unknown = JSON.parse(readFileSync(LINKS_FILE, 'utf8'))
  if (!Array.isArray(entries)) {
    throw new Error(`${LINKS_FILE} is not a list of links`)
  }
  return Object.fromEntries(entries.map((entry: LinksFileEntry) => [entry.key, { ...entry, tooltip: '' }]))
}

// The five links drawn with an arrow before the text, each on a line of its own
const ARROW_LINKS = [
  'Webcerts tillgänglighetsredogörelse',
  'Om hur personuppgifter behandlas på Inera.se',
  'Läs om kakor på Post- och telestyrelsens webbplats',
  'Manual Webcert',
  'Webcerts informationsyta',
]

const renderContent = () =>
  render(
    <Provider store={testStore}>
      <AboutWebcertModalContent />
    </Provider>
  )

describe('AboutWebcertModalContent', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([dispatchHelperMiddleware, utilsMiddleware])
    testStore.dispatch(updateDynamicLinks(linksFromFile()))
  })

  afterEach(() => {
    clearDispatchedActions()
  })

  it('shows the six sections in order', () => {
    renderContent()

    expect(screen.getAllByRole('heading', { level: 3 }).map((heading) => heading.textContent)).toEqual([
      'Användning av iText',
      'Tillgänglighetsredogörelse',
      'Behandling av personuppgifter',
      'Användandet av kakor (cookies)',
      'Kontakt och support',
      'Läs mer om Webcert',
    ])
  })

  it("links each text to the links file's URL", () => {
    renderContent()

    expect(screen.getAllByRole('link').map((link) => [link.textContent, link.getAttribute('href'), link.getAttribute('target')])).toEqual([
      ['Inera AB', 'https://www.inera.se', '_blank'],
      ['iText7', 'https://itextpdf.com', '_blank'],
      ['gnu.org', 'https://www.gnu.org/licenses/agpl-3.0.en.html', '_blank'],
      ['GitHub', 'https://github.com/sklintyg/webcert', '_blank'],
      ['Webcerts tillgänglighetsredogörelse', 'https://inera.atlassian.net/wiki/x/xwGv2', '_blank'],
      ['Om hur personuppgifter behandlas på Inera.se', 'https://www.inera.se/integritetspolicy/', '_blank'],
      ['Läs om kakor på Post- och telestyrelsens webbplats', 'https://pts.se/internet-och-telefoni/kakor-cookies/', '_blank'],
      ['Inera Support', 'https://www.inera.se/kontakta-oss/anmal-fel/', '_blank'],
      ['Inera Support', 'https://www.inera.se/kontakta-oss/anmal-fel/', '_blank'],
      ['Manual Webcert', 'https://inera.atlassian.net/wiki/x/I4aVG', '_blank'],
      ['Webcerts informationsyta', 'https://inera.atlassian.net/wiki/x/hYFi', '_blank'],
    ])
  })

  it('renders the arrow links only once the links have loaded', () => {
    testStore = configureApplicationStore([dispatchHelperMiddleware, utilsMiddleware])
    renderContent()

    expect(screen.queryAllByRole('link')).toEqual([])
    // The six inline links' warning, as every link in the text shows it before the links load; none for an arrow link
    expect(screen.getAllByText('WARNING: could not resolve dynamic link')).toHaveLength(6)

    act(() => {
      testStore.dispatch(updateDynamicLinks(linksFromFile()))
    })

    expect(ARROW_LINKS.map((name) => screen.getByRole('link', { name }).getAttribute('href'))).toEqual([
      'https://inera.atlassian.net/wiki/x/xwGv2',
      'https://www.inera.se/integritetspolicy/',
      'https://pts.se/internet-och-telefoni/kakor-cookies/',
      'https://inera.atlassian.net/wiki/x/I4aVG',
      'https://inera.atlassian.net/wiki/x/hYFi',
    ])
  })

  it('has no postal address', () => {
    renderContent()

    expect(screen.queryByText(/Box 17703/)).not.toBeInTheDocument()
    expect(screen.queryByText(/Organisationsnummer/)).not.toBeInTheDocument()
  })
})
