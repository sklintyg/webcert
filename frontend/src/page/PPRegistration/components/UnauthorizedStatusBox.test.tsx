import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen, within } from '@testing-library/react'
import { Provider } from 'react-redux'
import { fakeResourceLink, fakeUser } from '../../../faker'
import { configureApplicationStore } from '../../../store/configureApplicationStore'
import dispatchHelperMiddleware, { clearDispatchedActions } from '../../../store/test/dispatchHelperMiddleware'
import { updateUser, updateUserResourceLinks } from '../../../store/user/userActions'
import { updateDynamicLinks } from '../../../store/utils/utilsActions'
import { ResourceLinkType } from '../../../types'
import { UnauthorizedStatusBox } from './UnauthorizedStatusBox'

let testStore: EnhancedStore

const renderComponent = () =>
  render(
    <Provider store={testStore}>
      <UnauthorizedStatusBox />
    </Provider>
  )

const getBySelector = (selector: string) => screen.getByText(() => true, { selector })

const theAlert = () => getBySelector('.ids-alert')

const theReasons = () => screen.getByRole('list')

describe('UnauthorizedStatusBox', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([dispatchHelperMiddleware])
    testStore.dispatch(updateUser(fakeUser()))
    testStore.dispatch(
      updateDynamicLinks({
        ineraNationellaKundservice: {
          key: 'ineraNationellaKundservice',
          url: 'https://www.inera.se/kundservice',
          text: 'Inera Support',
          target: '_blank',
          tooltip: 'Länk till Inera Support',
        },
      })
    )
  })

  afterEach(() => {
    clearDispatchedActions()
  })

  describe('for a practitioner who is not authorized', () => {
    beforeEach(() => {
      testStore.dispatch(updateUserResourceLinks([fakeResourceLink({ type: ResourceLinkType.NOT_AUTHORIZED_PRIVATE_PRACTITIONER })]))
    })

    it("shows the reasons in IDS's ribbon attention alert, not InfoBox's padded one", () => {
      renderComponent()

      expect(theAlert()).toContainElement(theReasons())
      expect(theAlert()).toHaveClass('ids-alert--attention')
      expect(theAlert()).toHaveClass('ids-alert--ribbon')
      expect(theAlert()).not.toHaveClass('ids-alert--compact')
      expect(theAlert()).not.toHaveClass('px-2')
    })

    it("shows the three reasons as the items of IDS's bullet list", () => {
      renderComponent()

      expect(theReasons()).toHaveClass('ids-bullet-list')
      expect(within(theReasons()).getAllByRole('listitem')).toHaveLength(3)
    })

    it("puts the alert in the registration pages' 620 px column", () => {
      renderComponent()

      expect(getBySelector('.w-\\[620px\\]')).toContainElement(theAlert())
      expect(screen.queryByText(() => true, { selector: '.max-w-xl' })).not.toBeInTheDocument()
    })
  })

  it('renders nothing without the not-authorized link', () => {
    testStore.dispatch(updateUserResourceLinks([]))

    const { container } = renderComponent()

    expect(container).toBeEmptyDOMElement()
  })
})
