import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Provider } from 'react-redux'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { vi } from 'vitest'
import { fakeResourceLink, fakeUser } from '../../faker'
import * as useLogoutModule from '../../hooks/useLogout'
import { configureApplicationStore } from '../../store/configureApplicationStore'
import dispatchHelperMiddleware, { clearDispatchedActions } from '../../store/test/dispatchHelperMiddleware'
import { updateUser, updateUserResourceLinks } from '../../store/user/userActions'
import { ResourceLinkType } from '../../types'
import { PPRegistrationStart } from './PPRegistrationStart'

let testStore: EnhancedStore

const renderComponent = () => {
  render(
    <Provider store={testStore}>
      <MemoryRouter>
        <PPRegistrationStart />
      </MemoryRouter>
    </Provider>
  )
}

const renderAtRegisterWithStepOneRoute = () => {
  render(
    <Provider store={testStore}>
      <MemoryRouter initialEntries={['/register']}>
        <Routes>
          <Route path="/register" element={<PPRegistrationStart />} />
          <Route path="/register/step-1" element={<p>Steg 1 av registreringen</p>} />
        </Routes>
      </MemoryRouter>
    </Provider>
  )
}

const getBySelector = (selector: string) => screen.getByText(() => true, { selector })

const theFirstIntroParagraph = () => screen.getByText(/Du har genomfört en beställning av abonnemang för Webcert i Ineras kundportal/)

const theSecondIntroParagraph = () => screen.getByText(/Intyg som utfärdas med BankID är enbart den enskilde läkarens intyg/)

const theStepHeadings = () => screen.getAllByRole('heading', { level: 3 })

describe('PPRegistrationStart', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([dispatchHelperMiddleware])
    testStore.dispatch(updateUser(fakeUser()))
    testStore.dispatch(
      updateUserResourceLinks([
        fakeResourceLink({
          type: ResourceLinkType.LOG_OUT,
          name: 'Logga ut',
          enabled: true,
        }),
      ])
    )
  })

  afterEach(() => {
    clearDispatchedActions()
    vi.restoreAllMocks()
  })

  describe('Page content', () => {
    it('should render page title', () => {
      renderComponent()

      expect(screen.getByRole('heading', { name: 'Skapa konto i Webcert', level: 1 })).toBeInTheDocument()
    })

    it('should render introductory text', () => {
      renderComponent()

      expect(
        screen.getByText(/Du har genomfört en beställning av abonnemang för Webcert i Ineras kundportal/, { exact: false })
      ).toBeInTheDocument()
      expect(screen.getByText(/Intyg som utfärdas med BankID är enbart den enskilde läkarens intyg/, { exact: false })).toBeInTheDocument()
    })

    it('should render "Så fungerar det" section', () => {
      renderComponent()

      expect(screen.getByRole('heading', { name: 'Så fungerar det', level: 2 })).toBeInTheDocument()
    })

    it("shows the title in IDS's Heading L", () => {
      renderComponent()

      expect(screen.getByRole('heading', { name: 'Skapa konto i Webcert', level: 1 })).toHaveClass('ids-heading-l')
    })

    it('shows the intro as two IDS preamble paragraphs across the column, not capped at max-w-xl', () => {
      renderComponent()

      expect(theFirstIntroParagraph()).not.toBe(theSecondIntroParagraph())
      for (const paragraph of [theFirstIntroParagraph(), theSecondIntroParagraph()]) {
        expect(paragraph).toHaveClass('ids-preamble')
        expect(paragraph).not.toHaveClass('max-w-xl')
      }
    })

    it("shows IDS's divider under the intro", () => {
      renderComponent()

      expect(screen.getByRole('separator')).toHaveClass('ids-divider')
    })

    it("shows the steps' heading in IDS's Heading M and each step's heading in Heading S", () => {
      renderComponent()

      expect(screen.getByRole('heading', { name: 'Så fungerar det', level: 2 })).toHaveClass('ids-heading-m')
      expect(theStepHeadings()).toHaveLength(3)
      for (const heading of theStepHeadings()) {
        expect(heading).toHaveClass('ids-heading-s')
      }
    })

    it("puts the steps in the registration pages' 620 px column, and not the intro", () => {
      renderComponent()

      const column = getBySelector('.w-\\[620px\\]')
      expect(column).toContainElement(screen.getByRole('heading', { name: 'Så fungerar det', level: 2 }))
      for (const heading of theStepHeadings()) {
        expect(column).toContainElement(heading)
      }
      expect(column).not.toContainElement(theFirstIntroParagraph())
      expect(column).not.toContainElement(theSecondIntroParagraph())
    })
  })

  describe('Steps', () => {
    it('should render step 1 - Lämna uppgifter', () => {
      renderComponent()

      expect(screen.getByRole('heading', { name: 'Steg 1 - Lämna uppgifter', level: 3 })).toBeInTheDocument()
      expect(screen.getByText(/Du lämnar uppgifter om dig själv och din verksamhet/, { exact: false })).toBeInTheDocument()
    })

    it('should render step 2 - Uppgifter verifieras', () => {
      renderComponent()

      expect(screen.getByRole('heading', { name: 'Steg 2 - Uppgifter verifieras', level: 3 })).toBeInTheDocument()
      expect(
        screen.getByText(/Din yrkeslegitimation verifieras automatiskt mot Socialstyrelsens register/, { exact: false })
      ).toBeInTheDocument()
    })

    it('should render step 3 - börja använda Webcert', () => {
      renderComponent()

      expect(screen.getByRole('heading', { name: 'Steg 3 - börja använda Webcert', level: 3 })).toBeInTheDocument()
      expect(screen.getByText(/Efter godkänd verifiering mot Socialstyrelsens register/, { exact: false })).toBeInTheDocument()
    })

    it('shows an illustration beside each step, decorative, so none is read aloud', () => {
      renderComponent()

      expect(screen.queryAllByRole('img')).toHaveLength(0)
      expect(screen.getAllByRole('presentation')).toHaveLength(3)
    })
  })

  describe('Buttons', () => {
    it('should render "Skapa konto" button', () => {
      renderComponent()

      expect(screen.getByRole('button', { name: 'Skapa konto' })).toBeInTheDocument()
    })

    it('should render "Avbryt och logga ut" button with modified text when log out link is available', () => {
      testStore.dispatch(
        updateUserResourceLinks([
          fakeResourceLink({
            type: ResourceLinkType.LOG_OUT,
            name: 'Logga ut',
            enabled: true,
          }),
        ])
      )

      renderComponent()

      expect(screen.getByText('Avbryt och logga ut')).toBeInTheDocument()
    })

    it('should not render "Avbryt och logga ut" button when log out link is not available', () => {
      testStore.dispatch(updateUserResourceLinks([]))

      renderComponent()

      expect(screen.queryByText(/Avbryt och/)).not.toBeInTheDocument()
    })

    it('shows "Avbryt och logga ut" first as the secondary button and "Skapa konto" as the primary one', () => {
      renderComponent()

      const cancel = screen.getByRole('button', { name: 'Avbryt och logga ut' })
      expect(screen.getAllByRole('button')[0]).toBe(cancel)
      expect(cancel).toHaveClass('ids-button--secondary')
      expect(screen.getByRole('button', { name: 'Skapa konto' })).not.toHaveClass('ids-button--secondary')
    })

    it('goes to the first registration step when "Skapa konto" is pressed', async () => {
      renderAtRegisterWithStepOneRoute()

      await userEvent.click(screen.getByRole('button', { name: 'Skapa konto' }))

      expect(await screen.findByText('Steg 1 av registreringen')).toBeInTheDocument()
    })

    it('logs out once when "Avbryt och logga ut" is pressed', async () => {
      // A spy, not vi.mock: a module mock would outlive this file where test files share modules
      const logout = vi.fn()
      vi.spyOn(useLogoutModule, 'useLogout').mockReturnValue({
        logout,
        link: fakeResourceLink({ type: ResourceLinkType.LOG_OUT, name: 'Logga ut', enabled: true }),
      })
      renderAtRegisterWithStepOneRoute()

      await userEvent.click(screen.getByRole('button', { name: 'Avbryt och logga ut' }))

      expect(logout).toHaveBeenCalledTimes(1)
      expect(screen.queryByText('Steg 1 av registreringen')).not.toBeInTheDocument()
    })
  })

  describe('Resource links', () => {
    it('should use LOG_OUT resource link type', () => {
      const logoutLink = fakeResourceLink({
        type: ResourceLinkType.LOG_OUT,
        name: 'Logga ut',
        enabled: true,
      })

      testStore.dispatch(updateUserResourceLinks([logoutLink]))

      renderComponent()

      expect(screen.getByText('Avbryt och logga ut')).toBeInTheDocument()
    })

    it('should transform logout link name to lowercase', () => {
      const logoutLink = fakeResourceLink({
        type: ResourceLinkType.LOG_OUT,
        name: 'LOGGA UT',
        enabled: true,
      })

      testStore.dispatch(updateUserResourceLinks([logoutLink]))

      renderComponent()

      expect(screen.getByText('Avbryt och logga ut')).toBeInTheDocument()
    })
  })
})
