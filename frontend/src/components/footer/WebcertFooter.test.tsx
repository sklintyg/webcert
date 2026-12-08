import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { readFileSync } from 'node:fs'
import path from 'node:path'
import { Provider } from 'react-redux'
import { configureApplicationStore } from '../../store/configureApplicationStore'
import dispatchHelperMiddleware, { clearDispatchedActions } from '../../store/test/dispatchHelperMiddleware'
import { updateDynamicLinks } from '../../store/utils/utilsActions'
import { utilsMiddleware } from '../../store/utils/utilsMiddleware'
import type { DynamicLinkData } from '../../types'
import { WebcertFooter } from './WebcertFooter'

let testStore: EnhancedStore

// Every key's URL is its own, so a link that reads the wrong key has the wrong href
const url = (key: string) => `https://example.org/${key}`

const link = (key: string, text: string) => ({ key, url: url(key), text, target: '_blank', tooltip: '' })

// The footer's keys, and the older keys with the same texts that it must not read
const links = {
  webcertManual: link('webcertManual', 'Manual Webcert'),
  webcertInformationsyta: link('webcertInformationsyta', 'Webcerts informationsyta'),
  webcertTillganglighet: link('webcertTillganglighet', 'Tillgänglighet'),
  ineraSupportFooter: link('ineraSupportFooter', 'Inera Support'),
  ineraIntegritetspolicy: link('ineraIntegritetspolicy', 'Behandling av personuppgifter'),
  ineraStartsida: link('ineraStartsida', 'Inera AB'),
  intygstjansterInformationFAQ: link('intygstjansterInformationFAQ', 'Webcerts informationsyta'),
  ineraKundserviceAnmalFel: link('ineraKundserviceAnmalFel', 'Inera Support'),
  ineraPersonuppgifter: link('ineraPersonuppgifter', 'Behandling av personuppgifter'),
}

// The links file the application serves at /api/configuration/links, from the repository's root
const LINKS_FILE = path.resolve(__dirname, '..', '..', '..', '..', 'app/src/main/resources/links/webcert.links.json')

type LinksFileEntry = Omit<DynamicLinkData, 'tooltip'>

const linksFromFile = () => {
  const entries: unknown = JSON.parse(readFileSync(LINKS_FILE, 'utf8'))
  if (!Array.isArray(entries)) {
    throw new Error(`${LINKS_FILE} is not a list of links`)
  }
  return Object.fromEntries(entries.map((entry: LinksFileEntry) => [entry.key, { ...entry, tooltip: '' }]))
}

const BRAND_SENTENCE = 'Webcert drivs av Inera AB på uppdrag av Sveriges regioner.'

const renderFooter = () =>
  render(
    <Provider store={testStore}>
      <WebcertFooter />
    </Provider>
  )

// Every role the footer's markup has, hidden ones included, so that every element it renders is reached
const footerRoles = ['contentinfo', 'heading', 'paragraph', 'list', 'listitem', 'link', 'button', 'generic']

const hrefsOf = (name: string) => screen.getAllByRole('link', { name }).map((element) => element.getAttribute('href'))

describe('WebcertFooter', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([dispatchHelperMiddleware, utilsMiddleware])
    testStore.dispatch(updateDynamicLinks(links))
  })

  afterEach(() => {
    clearDispatchedActions()
  })

  it("shows the footer's heading and description", () => {
    renderFooter()

    expect(screen.getByRole('contentinfo')).toContainElement(screen.getByRole('heading', { name: 'Webcert' }))
    expect(
      screen.getByText(
        'Webcert används för att utfärda och hantera digitala intyg. Här får du överblick över dina patienters intyg, kan se aktuell status, historik och händelser i intygen samt skicka intygen digitalt till mottagaren.'
      )
    ).toBeInTheDocument()
  })

  it.each([
    ['Manual Webcert', 'webcertManual'],
    ['Webcerts informationsyta', 'webcertInformationsyta'],
    ['Tillgänglighet', 'webcertTillganglighet'],
    ['Inera Support', 'ineraSupportFooter'],
  ])('links each column link to its URL in a new tab: %s', (name, key) => {
    renderFooter()

    const found = screen.getAllByRole('link', { name })
    expect(found.map((element) => [element.getAttribute('href'), element.getAttribute('target')])).toEqual(
      found.map(() => [url(key), '_blank'])
    )
  })

  it('renders each link for desktop and for mobile', () => {
    renderFooter()

    const names = [
      'Manual Webcert',
      'Webcerts informationsyta',
      'Tillgänglighet',
      'Inera Support',
      'Behandling av personuppgifter',
      'Inera AB',
    ]
    expect(names.map((name) => [name, screen.getAllByRole('link', { name }).length])).toEqual(names.map((name) => [name, 2]))
    expect(screen.getAllByRole('button', { name: 'Hantering av kakor' })).toHaveLength(2)
  })

  it('links Behandling av personuppgifter and Inera AB', () => {
    renderFooter()

    expect(hrefsOf('Behandling av personuppgifter')).toEqual([url('ineraIntegritetspolicy'), url('ineraIntegritetspolicy')])
    expect(hrefsOf('Inera AB')).toEqual([url('ineraStartsida'), url('ineraStartsida')])
  })

  it('says who runs Webcert, for desktop and for mobile', () => {
    renderFooter()

    expect(screen.getAllByRole('paragraph').filter((paragraph) => paragraph.textContent === BRAND_SENTENCE)).toHaveLength(2)
  })

  it("links Figma's URLs from the application's links file", () => {
    testStore.dispatch(updateDynamicLinks(linksFromFile()))
    renderFooter()

    expect(
      ['Manual Webcert', 'Webcerts informationsyta', 'Tillgänglighet', 'Inera Support', 'Behandling av personuppgifter', 'Inera AB'].map(
        (name) => [name, hrefsOf(name)]
      )
    ).toEqual([
      ['Manual Webcert', ['https://inera.atlassian.net/wiki/x/I4aVG', 'https://inera.atlassian.net/wiki/x/I4aVG']],
      ['Webcerts informationsyta', ['https://inera.atlassian.net/wiki/x/hYFi', 'https://inera.atlassian.net/wiki/x/hYFi']],
      ['Tillgänglighet', ['https://inera.atlassian.net/wiki/x/xwGv2', 'https://inera.atlassian.net/wiki/x/xwGv2']],
      ['Inera Support', ['https://www.inera.se/kontakta-oss/anmal-fel/', 'https://www.inera.se/kontakta-oss/anmal-fel/']],
      ['Behandling av personuppgifter', ['https://www.inera.se/integritetspolicy/', 'https://www.inera.se/integritetspolicy/']],
      ['Inera AB', ['https://www.inera.se', 'https://www.inera.se']],
    ])
  })

  it('renders no link, and no empty row for one, before the links have loaded', () => {
    testStore = configureApplicationStore([dispatchHelperMiddleware, utilsMiddleware])
    renderFooter()

    expect(screen.queryAllByRole('link', { hidden: true })).toEqual([])
    expect(screen.queryAllByRole('listitem', { hidden: true })).toEqual([])
    expect(screen.getByRole('heading', { name: 'Webcert' })).toBeInTheDocument()
    expect(screen.getAllByRole('button', { name: 'Hantering av kakor' })).toHaveLength(2)
    expect(screen.getAllByRole('paragraph').filter((paragraph) => paragraph.textContent === BRAND_SENTENCE)).toHaveLength(2)
  })

  it('opens Om kakor from Hantering av kakor', async () => {
    renderFooter()

    await userEvent.click(screen.getAllByRole('button', { name: 'Hantering av kakor' })[0])

    expect(await screen.findByRole('dialog', { name: 'Om kakor (cookies)' })).toBeInTheDocument()
  })

  it('closes Om kakor by its cross', async () => {
    renderFooter()
    await userEvent.click(screen.getAllByRole('button', { name: 'Hantering av kakor' })[0])

    await userEvent.click(within(screen.getByRole('dialog', { name: 'Om kakor (cookies)' })).getByRole('button', { name: 'Close modal' }))

    expect(screen.queryByRole('dialog', { name: 'Om kakor (cookies)' })).not.toBeInTheDocument()
  })

  it('gives Om kakor a primary Stäng', async () => {
    renderFooter()
    await userEvent.click(screen.getAllByRole('button', { name: 'Hantering av kakor' })[0])

    expect(within(screen.getByRole('dialog', { name: 'Om kakor (cookies)' })).getByRole('button', { name: 'Stäng' })).not.toHaveClass(
      'ids-button--secondary'
    )
  })

  it('has no mode toggle', () => {
    renderFooter()

    expect(screen.queryByRole('switch')).not.toBeInTheDocument()
    expect(screen.queryByText(/Mörkt läge/)).not.toBeInTheDocument()
  })

  it('renders no legacy class', () => {
    renderFooter()

    const classNames = footerRoles
      .flatMap((role) => screen.queryAllByRole(role, { hidden: true }))
      .map((element) => element.getAttribute('class') ?? '')
      .filter((className) => /(^|\s)(wc-legacy-|ic-|iu-)/.test(className))
    expect(classNames).toEqual([])
  })
})
