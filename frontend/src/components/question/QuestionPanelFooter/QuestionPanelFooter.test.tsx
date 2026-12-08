import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Provider } from 'react-redux'
import { MemoryRouter } from 'react-router-dom'
import { fakeCertificate, fakeQuestion, fakeResourceLink } from '../../../faker'
import { answerComplementCertificate, complementCertificate, updateCertificate } from '../../../store/certificate/certificateActions'
import { configureApplicationStore } from '../../../store/configureApplicationStore'
import { questionMiddleware } from '../../../store/question/questionMiddleware'
import dispatchHelperMiddleware, { clearDispatchedActions, dispatchedActions } from '../../../store/test/dispatchHelperMiddleware'
import type { Question } from '../../../types'
import { QuestionType, ResourceLinkType } from '../../../types'
import { flushPromises } from '../../../utils/flushPromises'
import { QuestionPanelFooter } from './QuestionPanelFooter'

let testStore: EnhancedStore

const renderComponent = (questions: Question[]) => {
  render(
    <Provider store={testStore}>
      <MemoryRouter>
        <QuestionPanelFooter questions={questions} />
      </MemoryRouter>
    </Provider>
  )
}

function createQuestion(): Question {
  return fakeQuestion({
    author: 'author',
    id: String(Math.random()),
    forwarded: true,
    handled: true,
    lastUpdate: '2021-07-08',
    message: 'message',
    sent: '2021-07-08',
    complements: [{ questionId: 'questionId', valueId: 'valueId', questionText: 'questionText', message: 'complementMessage' }],
    subject: 'subject',
    reminders: [],
    type: QuestionType.COORDINATION,
    links: [
      {
        type: ResourceLinkType.COMPLEMENT_CERTIFICATE,
        enabled: true,
        description: 'beskrivning',
        name: 'Komplettera',
      },
      { type: ResourceLinkType.CANNOT_COMPLEMENT_CERTIFICATE, enabled: true, description: 'beskrivning', name: 'Kan inte komplettera' },
    ],
  })
}

describe('QuestionPanelFooter', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([dispatchHelperMiddleware, questionMiddleware])
  })

  afterEach(() => {
    clearDispatchedActions()
  })

  describe('not started complement', () => {
    const expectedQuestion = createQuestion()

    it('display complement button if resource link is available', () => {
      renderComponent([expectedQuestion])
      expect(screen.getByText('Komplettera')).toBeInTheDocument()
    })

    it('complement certificate if button clicked', async () => {
      renderComponent([expectedQuestion])
      await userEvent.click(screen.getByText('Komplettera'))

      flushPromises()
      const complementCertificateAction = dispatchedActions.find((action) => complementCertificate.match(action))
      expect(complementCertificateAction).toBeTruthy()
    })

    it('display cannot complement button if resource link is available', () => {
      renderComponent([expectedQuestion])
      expect(screen.getByText('Kan inte komplettera')).toBeInTheDocument()
    })

    it('shows the no-medical-information notice as an attention alert', async () => {
      renderComponent([expectedQuestion])
      await userEvent.click(screen.getByText('Kan inte komplettera'))
      expect(screen.getByText(() => true, { selector: '.ids-alert--attention' })).toHaveTextContent(
        'Ingen medicinsk information får anges.'
      )
    })

    it('complement certificate with a new certificate and message', async () => {
      renderComponent([expectedQuestion])
      await userEvent.click(screen.getByText('Kan inte komplettera'))
      await userEvent.click(screen.getByText('Ingen ytterligare medicinsk information kan anges.'))
      const newMessage = 'Det här är ett meddelande'
      const messageField = screen.getByRole('textbox')
      await userEvent.type(messageField, newMessage)
      await userEvent.click(screen.getByText('Skicka svar'))

      flushPromises()
      const complementCertificateAction = dispatchedActions.find((action) => complementCertificate.match(action))
      expect(complementCertificateAction?.payload.message).toEqual(newMessage)
    })

    it('answer complement with a message', async () => {
      renderComponent([expectedQuestion])
      await userEvent.click(screen.getByText('Kan inte komplettera'))
      await userEvent.click(screen.getByText('Ingen på vårdenheten kan ansvara för det medicinska innehållet i intyget.'))
      const newMessage = 'Det här är ett meddelande'
      const messageField = screen.getByRole('textbox')
      await userEvent.type(messageField, newMessage)
      await userEvent.click(screen.getByText('Skicka svar'))

      flushPromises()
      const answerComplementCertificateAction = dispatchedActions.find((action) => answerComplementCertificate.match(action))
      expect(answerComplementCertificateAction?.payload).toEqual(newMessage)
    })

    it('display forward button if resource link is available', () => {
      renderComponent([expectedQuestion])
      flushPromises()
      const resourceLinks = [fakeResourceLink({ type: ResourceLinkType.FORWARD_QUESTION })]
      testStore.dispatch(
        updateCertificate(
          fakeCertificate({
            metadata: { id: 'certificateId' },
            links: resourceLinks,
          })
        )
      )
      const question = createQuestion()
      question.links.push(resourceLinks[0])
      renderComponent([question])

      expect(screen.getByText('Vidarebefordra')).toBeInTheDocument()
    })

    it('does not display forward button if resource link is not available', () => {
      renderComponent([expectedQuestion])
      expect(screen.queryByText('Vidarebefordra')).not.toBeInTheDocument()
    })

    it('Should answer complement when resource link is CANNOT_COMPLEMENT_CERTIFICATE_ONLY_MESSAGE', async () => {
      const link = fakeResourceLink({ type: ResourceLinkType.CANNOT_COMPLEMENT_CERTIFICATE_ONLY_MESSAGE })
      const question = fakeQuestion({ links: [link] })
      renderComponent([question])
      await userEvent.click(screen.getByText('Kan ej komplettera'))
      await userEvent.click(screen.getByText('Ingen ytterligare medicinsk information kan anges.'))
      const newMessage = 'Det här är ett meddelande'
      const messageField = screen.getByRole('textbox')
      await userEvent.type(messageField, newMessage)
      await userEvent.click(screen.getByText('Skicka svar'))

      flushPromises()
      const answerComplementCertificateAction = dispatchedActions.find((action) => answerComplementCertificate.match(action))
      expect(answerComplementCertificateAction?.payload).toEqual(newMessage)
    })
  })

  describe('the buttons as Figma 78:4525 draws them', () => {
    const complementLink = fakeResourceLink({ type: ResourceLinkType.COMPLEMENT_CERTIFICATE, name: 'Komplettera' })
    const cannotComplementLink = fakeResourceLink({ type: ResourceLinkType.CANNOT_COMPLEMENT_CERTIFICATE, name: 'Kan ej komplettera' })
    const forwardLink = fakeResourceLink({ type: ResourceLinkType.FORWARD_QUESTION, name: 'Vidarebefordra' })

    // The wrappers the footer's column stretches: `CustomButton`'s `div.custom-button`, a direct child of the column that
    // carries the `[&>.custom-button]:w-full` variant. They have no role or text of their own, so they are found by the
    // variant's selector: a text matcher that accepts any element (`testing-library/no-node-access`).
    const STRETCHED_WRAPPER = '[class~="[&>.custom-button]:w-full"] > .custom-button'

    function renderWithLinks(links: Question['links'], forwarded = false) {
      testStore.dispatch(updateCertificate(fakeCertificate({ metadata: { id: 'certificateId', forwarded } })))
      renderComponent([fakeQuestion({ links })])
    }

    it('orders the buttons as Figma', () => {
      renderWithLinks([complementLink, cannotComplementLink, forwardLink])

      expect(screen.getAllByRole('button').map((button) => button.getAttribute('aria-label'))).toEqual([
        'Kan ej komplettera',
        'Vidarebefordra',
        'Komplettera',
      ])
    })

    it('only Komplettera is primary', () => {
      renderWithLinks([complementLink, cannotComplementLink, forwardLink])

      expect(screen.getByRole('button', { name: 'Komplettera' })).not.toHaveClass('ids-button--secondary')
      expect(screen.getByRole('button', { name: 'Kan ej komplettera' })).toHaveClass('ids-button--secondary')
      expect(screen.getByRole('button', { name: 'Vidarebefordra' })).toHaveClass('ids-button--secondary')
    })

    it('each button is at size s and fills its wrapper', () => {
      renderWithLinks([complementLink, cannotComplementLink, forwardLink])

      expect(screen.getByRole('button', { name: 'Kan ej komplettera' })).toHaveClass('ids-button--s', 'ids-button--block')
      expect(screen.getByRole('button', { name: 'Vidarebefordra' })).toHaveClass('ids-button--s', 'ids-button--block')
      expect(screen.getByRole('button', { name: 'Komplettera' })).toHaveClass('ids-button--s', 'ids-button--block')
    })

    it('the column stretches each button wrapper to its width', () => {
      renderWithLinks([complementLink, cannotComplementLink, forwardLink])

      const stretchedWrappers = screen.getAllByText(() => true, { selector: STRETCHED_WRAPPER })
      expect(stretchedWrappers).toHaveLength(3)
      expect(stretchedWrappers[0]).toContainElement(screen.getByRole('button', { name: 'Kan ej komplettera' }))
      expect(stretchedWrappers[1]).toContainElement(screen.getByRole('button', { name: 'Vidarebefordra' }))
      expect(stretchedWrappers[2]).toContainElement(screen.getByRole('button', { name: 'Komplettera' }))
    })

    it('Vidarebefordra fills its wrapper once the question is forwarded', () => {
      renderWithLinks([complementLink, cannotComplementLink, forwardLink], true)

      expect(screen.getByRole('button', { name: 'Vidarebefordra' })).toHaveClass('ids-button--block')
    })

    it('the cannot-complement-only-message link takes the same place and style', () => {
      renderWithLinks([
        complementLink,
        fakeResourceLink({ type: ResourceLinkType.CANNOT_COMPLEMENT_CERTIFICATE_ONLY_MESSAGE, name: 'Kan ej komplettera' }),
      ])

      expect(screen.getAllByRole('button').map((button) => button.getAttribute('aria-label'))).toEqual([
        'Kan ej komplettera',
        'Komplettera',
      ])
      expect(screen.getByRole('button', { name: 'Kan ej komplettera' })).toHaveClass('ids-button--secondary')
    })
  })
})
