import { getByType } from '@frontend/utils'
import type { AnyAction, EnhancedStore } from '@reduxjs/toolkit'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { isEqual } from 'lodash-es'
import { Provider } from 'react-redux'
import { MemoryRouter } from 'react-router-dom'
import { fakeCertificateRelation } from '../../faker'
import { apiCallBegan } from '../../store/api/apiActions'
import { apiMiddleware } from '../../store/api/apiMiddleware'
import { addRequest } from '../../store/api/requestSlice'
import { configureApplicationStore } from '../../store/configureApplicationStore'
import {
  editAnswer,
  gotoComplement,
  toggleQuestionFunctionDisabler,
  updateAnswerDraftSaved,
  updateQuestion,
} from '../../store/question/questionActions'
import { questionMiddleware } from '../../store/question/questionMiddleware'
import { getQuestions } from '../../store/question/questionSelectors'
import { useAppSelector } from '../../store/store'
import dispatchHelperMiddleware, { clearDispatchedActions, dispatchedActions } from '../../store/test/dispatchHelperMiddleware'
import type { Complement, Question } from '../../types'
import { CertificateStatus, QuestionType, ResourceLinkType } from '../../types'
import QuestionItem from './QuestionItem'

let testStore: EnhancedStore

const setupStore = () => configureApplicationStore([dispatchHelperMiddleware, apiMiddleware, questionMiddleware])

const actionHasSimilarPayload = (action: AnyAction | undefined, payload: unknown) => {
  if (!action || !action.payload) return false
  if (payload instanceof Object) {
    return Boolean(
      Object.entries(payload).filter(
        ([prop, val]) =>
          Object.prototype.hasOwnProperty.call(payload, prop) &&
          Object.prototype.hasOwnProperty.call(action.payload, prop) &&
          isEqual(action.payload[prop], val)
      )
    )
  }
  return true
}

const addAnswerDraftToQuestion = (question: Question, message: string): Question =>
  ({
    ...question,
    answer: { author: '', id: '', message, sent: '' },
  }) as Question

const addAnswerToQuestion = (question: Question, message: string): Question =>
  ({
    ...question,
    answer: { author: 'answerAuthor', id: 'answerId', message, sent: '2021-07-16' },
  }) as Question

const addReminderToQuestion = (question: Question, message: string): Question =>
  ({
    ...question,
    reminders: [{ author: 'Försäkringskassan', id: 'reminderId', message, sent: '2021-07-16' }],
  }) as Question

const handleQuestion = (question: Question): Question =>
  ({
    ...question,
    handled: true,
  }) as Question

const addComplementsToQuestion = (question: Question, complements: Complement[]): Question =>
  ({
    ...question,
    type: QuestionType.COMPLEMENT,
    complements: [...complements],
  }) as Question

const addLastDateToReplyToQuestion = (question: Question, lastDateToReply: string): Question => ({
  ...question,
  lastDateToReply,
})

const createComplementWithLongText = (): Question => ({
  type: QuestionType.COMPLEMENT,
  author: 'author',
  id: 'id',
  forwarded: true,
  handled: false,
  lastUpdate: '2021-07-08',
  message:
    'message message message message message message message message message' +
    'message message message message message message message message message message message ' +
    'message message message message message message message message message' +
    'message message message message message message message message message',
  sent: '2021-07-08',

  complements: [],
  subject: 'subject',
  reminders: [],
  links: [
    {
      type: ResourceLinkType.ANSWER_QUESTION,
      enabled: true,
      name: 'Svara',
      description: 'Svara på fråga',
    },
    {
      type: ResourceLinkType.HANDLE_QUESTION,
      enabled: true,
      name: 'Hantera',
      description: 'Hantera fråga',
    },
  ],
  certificateId: 'certificateId',
})

const createQuestionWithLongText = (): Question => ({
  type: QuestionType.COORDINATION,
  author: 'author',
  id: 'id',
  forwarded: true,
  handled: false,
  lastUpdate: '2021-07-08',
  message:
    'message message message message message message message message message' +
    'message message message message message message message message message message message ' +
    'message message message message message message message message message' +
    'message message message message message message message message message',
  sent: '2021-07-08',

  complements: [],
  subject: 'subject',
  reminders: [],
  links: [
    {
      type: ResourceLinkType.ANSWER_QUESTION,
      enabled: true,
      name: 'Svara',
      description: 'Svara på fråga',
    },
    {
      type: ResourceLinkType.HANDLE_QUESTION,
      enabled: true,
      name: 'Hantera',
      description: 'Hantera fråga',
    },
  ],
  certificateId: 'certificateId',
})

const createQuestion = (): Question => ({
  type: QuestionType.COORDINATION,
  author: 'author',
  id: 'id',
  forwarded: true,
  handled: false,
  lastUpdate: '2021-07-08',
  message: 'message',
  sent: '2021-07-08',

  complements: [],
  contactInfo: ['Fk kontaktinfo'],
  subject: 'subject',
  reminders: [],
  links: [
    {
      type: ResourceLinkType.ANSWER_QUESTION,
      enabled: true,
      name: 'Svara',
      description: 'Svara på fråga',
    },
    {
      type: ResourceLinkType.HANDLE_QUESTION,
      enabled: true,
      name: 'Hantera',
      description: 'Hantera fråga',
    },
  ],
  certificateId: 'certificateId',
})

// The IDS checkbox has no role of its own but generic.
const idsCheckboxAround = (checkbox: HTMLElement) =>
  screen.getAllByRole('generic').find((element) => element.classList.contains('ids-checkbox') && element.contains(checkbox))

const renderComponent = (question: Question) => {
  render(
    <Provider store={testStore}>
      <MemoryRouter>
        <QuestionItem question={question} />
      </MemoryRouter>
    </Provider>
  )
}

const renderFromStore = () => {
  function ConnectedQuestionItem() {
    const questions = useAppSelector(getQuestions)
    if (questions.length === 0) return null
    return <QuestionItem question={questions[0]} />
  }
  render(
    <Provider store={testStore}>
      <MemoryRouter>
        <ConnectedQuestionItem />
      </MemoryRouter>
    </Provider>
  )
}

describe('QuestionItem', () => {
  beforeEach(() => {
    testStore = setupStore()
  })

  afterEach(() => {
    clearDispatchedActions()
  })

  it('renders without crashing', () => {
    expect(() => renderComponent(createQuestion())).not.toThrow()
  })

  it('shuld show contact info', () => {
    renderComponent(createQuestion())
    expect(screen.getByText('Fk kontaktinfo')).toBeInTheDocument()
  })

  it('display answer button if the question has answer resource link', () => {
    renderComponent(createQuestion())

    expect(screen.getByText('Svara')).toBeInTheDocument()
  })

  it('display last date to reply if the question is not handled and has last date to reply string', () => {
    const expectedDate = '2021-10-25'
    const expectedText = `Svara senast: ${expectedDate}`
    renderComponent(addLastDateToReplyToQuestion(createQuestion(), expectedDate))

    expect(screen.getByText(expectedText)).toBeInTheDocument()
  })

  it('dont display last date to reply if the question is handled and only has last date to reply string', () => {
    const expectedDate = '2021-10-25'
    const expectedText = `Svara senast: ${expectedDate}`
    const question = addLastDateToReplyToQuestion(handleQuestion(createQuestion()), expectedDate)
    question.links = []
    renderComponent(question)

    expect(screen.queryByText(expectedText)).not.toBeInTheDocument()
  })

  it('dont display last date to reply if the question is not handled but has no last date to reply string', () => {
    const expectedText = 'Svara senast:'
    renderComponent(createQuestion())

    expect(screen.queryByText(expectedText)).not.toBeInTheDocument()
  })

  it('dont display answer button if the question is missing answer resource link', () => {
    const questionWithoutAnswerLink = createQuestion()
    questionWithoutAnswerLink.links = []
    renderComponent(questionWithoutAnswerLink)

    expect(screen.queryByText('Svara')).not.toBeInTheDocument()
  })

  it('dont display answer button if the question has an answer', () => {
    renderComponent(addAnswerDraftToQuestion(createQuestion(), ''))

    expect(screen.queryByText('Svara')).not.toBeInTheDocument()
  })

  describe('question with answer', () => {
    it('dont display answer button if the question has an answer', () => {
      renderComponent(addAnswerToQuestion(createQuestion(), 'Det här är ett svar'))

      expect(screen.queryByText('Svara')).not.toBeInTheDocument()
    })

    it('dont display send button if the question has an answer', () => {
      renderComponent(addAnswerToQuestion(createQuestion(), 'Det här är ett svar'))

      expect(screen.queryByText('Skicka')).not.toBeInTheDocument()
    })

    it('dont display cancel button if the question has an answer', () => {
      renderComponent(addAnswerToQuestion(createQuestion(), 'Det här är ett svar'))

      expect(screen.queryByText('Avbryt')).not.toBeInTheDocument()
    })

    it('does show message that answer has been saved if the question has an answer', () => {
      renderComponent(addAnswerToQuestion(createQuestion(), 'Det här är ett svar'))

      expect(screen.queryByText('Utkast sparat')).not.toBeInTheDocument()
    })

    it('displays author of the answer', () => {
      const question = addAnswerToQuestion(createQuestion(), 'Det här är ett svar')
      renderComponent(question)

      expect(question.answer).toBeTruthy()
      expect(screen.getByText(question.answer?.author ?? '')).toBeInTheDocument()
    })

    it('displays message of the answer', () => {
      const question = addAnswerToQuestion(createQuestion(), 'Det här är ett svar')
      renderComponent(question)

      expect(question.answer).toBeTruthy()
      expect(screen.getByText(question.answer?.message ?? '')).toBeInTheDocument()
    })

    it('displays sent of the answer', () => {
      const question = addAnswerToQuestion(createQuestion(), 'Det här är ett svar')
      renderComponent(question)

      expect(question.answer).toBeTruthy()
      expect(screen.getByText(question.answer?.sent ?? '', { exact: false })).toBeInTheDocument()
    })

    it('displays subject of the answer', () => {
      const question = addAnswerToQuestion(createQuestion(), 'Det här är ett svar')
      renderComponent(question)

      expect(question.answer).toBeTruthy()
      expect(screen.getByText(`Re: ${question.subject}`)).toBeInTheDocument()
    })
  })

  describe('answering a question with default values', () => {
    it('display default value for message', async () => {
      renderComponent(addAnswerDraftToQuestion(createQuestion(), ''))

      const message = screen.getByRole('textbox')

      await expect(message).toHaveValue('')
    })

    it('send question disabled', async () => {
      renderComponent(addAnswerDraftToQuestion(createQuestion(), ''))

      await expect(screen.getByText(/Skicka/i)).toBeDisabled()
    })

    it('cancel question disabled', async () => {
      renderComponent(addAnswerDraftToQuestion(createQuestion(), ''))

      await expect(screen.getByText(/Avbryt/i)).toBeDisabled()
    })

    it('Avbryt comes before Skicka', () => {
      renderComponent(addAnswerDraftToQuestion(createQuestion(), ''))

      expect(screen.getAllByRole('button').map((button) => button.getAttribute('aria-label'))).toEqual(['Avbryt', 'Skicka'])
    })

    it('renders Avbryt secondary and Skicka primary, both at size s', () => {
      renderComponent(addAnswerDraftToQuestion(createQuestion(), ''))
      expect(screen.getByRole('button', { name: 'Avbryt' })).toHaveClass('ids-button--secondary', 'ids-button--s')
      expect(screen.getByRole('button', { name: 'Skicka' })).toHaveClass('ids-button--s')
      expect(screen.getByRole('button', { name: 'Skicka' })).not.toHaveClass('ids-button--secondary')
    })

    it('does not show message that answer draft has been saved', () => {
      renderComponent(addAnswerDraftToQuestion(createQuestion(), ''))

      expect(screen.queryByText('Utkast sparat')).not.toBeInTheDocument()
    })
  })

  describe('answering a question with user inputs', () => {
    beforeEach(() => {
      testStore = setupStore()
    })

    afterEach(() => {
      clearDispatchedActions()
    })

    it('enable send and cancel when answer has value', async () => {
      renderComponent(addAnswerDraftToQuestion(createQuestion(), 'Det här är mitt svar!'))

      await expect(screen.getByText(/Skicka/i)).toBeEnabled()
      await expect(screen.getByText(/Avbryt/i)).toBeEnabled()
    })

    it('does show message that answer has been saved', () => {
      const question = createQuestion()
      testStore.dispatch(updateAnswerDraftSaved({ questionId: question.id, isAnswerDraftSaved: true }))
      renderComponent(addAnswerDraftToQuestion(question, 'Det här är mitt svar!'))

      expect(screen.getByText('Utkast sparat')).toBeInTheDocument()
    })

    it('should have maxLength of 4999 on the text area', () => {
      renderComponent(addAnswerDraftToQuestion(createQuestion(), ''))

      expect(screen.getByRole('textbox')).toHaveAttribute('maxlength', '4999')
    })

    it('hides message that answer has been saved if the user starts edit', async () => {
      renderComponent(addAnswerDraftToQuestion(createQuestion(), 'Det här är mitt svar!'))

      const messageField = screen.getByRole('textbox')
      await userEvent.type(messageField, 'Nu ändrar jag mitt svar')

      expect(screen.queryByText('Utkast sparat')).not.toBeInTheDocument()
    })

    it('shall delete answer when delete is confirmed', async () => {
      renderComponent(addAnswerDraftToQuestion(createQuestion(), 'Det här är mitt svar!'))

      await userEvent.click(screen.getByText('Avbryt'))
      await userEvent.click(screen.getByText('Ja, radera'))

      const action = getByType(dispatchedActions, apiCallBegan.type)

      expect(
        actionHasSimilarPayload(action, {
          url: '/api/question/id/answer',
          method: 'DELETE',
        })
      ).toEqual(true)
    })

    // TODO: Create a reliable test that doesn't use dispatchedActions
    // eslint-disable-next-line jest/no-disabled-tests
    it.skip('shall not delete answer when delete is cancelled', async () => {
      renderComponent(addAnswerDraftToQuestion(createQuestion(), 'Det här är mitt svar!'))

      await userEvent.click(screen.getByText('Avbryt'))
      await userEvent.click(screen.getAllByText('Avbryt')[1])
      expect(dispatchedActions).toHaveLength(0)
    })

    it('disable send and cancel while sending answer draft', async () => {
      testStore.dispatch(
        addRequest({
          id: '1',
          method: 'POST',
          functionDisablerType: toggleQuestionFunctionDisabler.type,
          url: '',
        })
      )
      renderComponent(addAnswerDraftToQuestion(createQuestion(), 'Det här är mitt svar!'))

      await userEvent.click(screen.getByText('Skicka'))

      await expect(screen.getByText('Skicka')).toBeDisabled()
      await expect(screen.getByText('Avbryt')).toBeDisabled()
    })

    it('disable send and cancel while deleting answer draft', async () => {
      testStore.dispatch(
        addRequest({
          id: '1',
          method: 'GET',
          functionDisablerType: toggleQuestionFunctionDisabler.type,
          url: '',
        })
      )
      renderComponent(addAnswerDraftToQuestion(createQuestion(), 'Det här är mitt svar!'))

      expect(screen.getByText('Skicka')).toBeDisabled()
      expect(screen.getByText('Avbryt')).toBeDisabled()
    })
  })

  describe('question is handled or unhandled', () => {
    beforeEach(() => {
      testStore = setupStore()
    })

    afterEach(() => {
      clearDispatchedActions()
    })

    it('display checkbox when question has resource link handled', () => {
      renderComponent(createQuestion())

      expect(screen.getByText('Hanterad')).toBeInTheDocument()
      expect(screen.getByRole('checkbox')).toBeInTheDocument()
    })

    // The question card is IDS's beige alternative surface, where the checkbox takes IDS's light variant on its IDS checkbox.
    it("gives the checkbox IDS's light variant", () => {
      renderComponent(createQuestion())

      expect(idsCheckboxAround(screen.getByRole('checkbox', { name: 'Hanterad' }))).toHaveClass('ids-checkbox--light')
    })

    it("gives a complement question's checkbox, which asks to confirm, IDS's light variant", () => {
      renderComponent(
        addComplementsToQuestion(createQuestion(), [
          {
            questionId: 'questionId',
            valueId: 'valueId',
            questionText: 'questionText',
            message: 'complementMessage',
          },
        ])
      )

      expect(idsCheckboxAround(screen.getByRole('checkbox', { name: 'Hanterad' }))).toHaveClass('ids-checkbox--light')
    })

    it('display checkbox as checked if handled', async () => {
      const question = createQuestion()
      question.handled = true
      renderComponent(question)

      await expect(screen.queryByRole('checkbox')).toBeChecked()
    })

    it('display checkbox as unchecked if unhandled', async () => {
      renderComponent(createQuestion())

      await expect(screen.queryByRole('checkbox')).not.toBeChecked()
    })

    it('dont display checkbox when question missing resource link handled', () => {
      const question = createQuestion()
      question.links = []
      renderComponent(question)

      expect(screen.queryByText('Hanterad')).not.toBeInTheDocument()
      expect(screen.queryByRole('checkbox')).not.toBeInTheDocument()
    })

    it('display as handled when question missing resource link handled but is handled', () => {
      const question = createQuestion()
      question.links = []
      question.handled = true
      renderComponent(question)

      expect(screen.getByText('Hanterad')).toBeInTheDocument()
    })

    it('dont display as handled when question missing resource link handled and is unhandled', () => {
      const question = createQuestion()
      question.links = []
      renderComponent(question)

      expect(screen.queryByText('Hanterad')).not.toBeInTheDocument()
    })

    it('shall set as handled if checkbox selected', async () => {
      renderComponent(createQuestion())

      await userEvent.click(screen.getByText('Hanterad'))

      const action = getByType(dispatchedActions, apiCallBegan.type)

      expect(
        actionHasSimilarPayload(action, {
          url: '/api/question/id/handle',
          data: { handled: true },
        })
      ).toEqual(true)
    })

    it('shall set as unhandled if checkbox deselected', async () => {
      const question = createQuestion()
      question.handled = true
      renderComponent(question)

      await userEvent.click(screen.getByText('Hanterad'))

      const action = getByType(dispatchedActions, apiCallBegan.type)

      expect(
        actionHasSimilarPayload(action, {
          url: '/api/question/id/handle',
          data: { handled: false },
        })
      ).toEqual(true)
    })

    it('shall set as handled when handle is confirmed', async () => {
      renderComponent(
        addComplementsToQuestion(createQuestion(), [
          {
            questionId: 'questionId',
            valueId: 'valueId',
            questionText: 'questionText',
            message: 'complementMessage',
          },
        ])
      )

      await userEvent.click(screen.getByText('Hanterad'))
      await userEvent.click(screen.getAllByText('Markera som hanterad')[1])

      const action = getByType(dispatchedActions, apiCallBegan.type)

      expect(
        actionHasSimilarPayload(action, {
          url: '/api/question/id/handle',
          data: { handled: true },
        })
      ).toEqual(true)
    })

    // TODO: Create a reliable test that doesn't use dispatchedActions
    // eslint-disable-next-line jest/no-disabled-tests
    it.skip('shall not set as handled when handle is cancelled', async () => {
      renderComponent(
        addComplementsToQuestion(createQuestion(), [
          {
            questionId: 'questionId',
            valueId: 'valueId',
            questionText: 'questionText',
            message: 'complementMessage',
          },
        ])
      )

      expect(dispatchedActions).toHaveLength(0)

      await userEvent.click(screen.getByText('Hanterad'))

      expect(screen.getByText(/när ett intyg markeras som hanterad kan detta inte ångras senare/i)).toBeInTheDocument()
      await userEvent.click(screen.getByText('Avbryt'))

      expect(dispatchedActions).toHaveLength(0)
    })
  })

  describe('question with reminders', () => {
    it('display reminder message', () => {
      renderComponent(addReminderToQuestion(createQuestion(), 'Nu påminner vi er att svara'))

      expect(screen.getByText(/Nu påminner vi er att svara/i)).toBeInTheDocument()
    })

    it('display reminder title', () => {
      renderComponent(addReminderToQuestion(createQuestion(), 'Nu påminner vi er att svara'))

      expect(screen.getByText(/Påminnelse/i)).toBeInTheDocument()
    })

    it('display reminder date/time', () => {
      const question = addReminderToQuestion(createQuestion(), 'Nu påminner vi er att svara')
      renderComponent(question)

      expect(screen.getByText(question.reminders[0].sent, { exact: false })).toBeInTheDocument()
    })

    it('dont display reminder if the question is handled', () => {
      renderComponent(handleQuestion(addReminderToQuestion(createQuestion(), 'Nu påminner vi er att svara')))

      expect(screen.queryByText(/Påminnelse/i)).not.toBeInTheDocument()
    })
  })

  describe('question with complements', () => {
    afterEach(() => {
      clearDispatchedActions()
    })

    it('display complement title', () => {
      renderComponent(
        addComplementsToQuestion(createQuestion(), [
          {
            questionId: 'questionId',
            valueId: 'valueId',
            questionText: 'questionText',
            message: 'complementMessage',
          },
        ])
      )
      expect(screen.getByText(/Visa kompletteringsbegäran för:/i)).toBeInTheDocument()
    })

    it('display complement question', () => {
      renderComponent(
        addComplementsToQuestion(createQuestion(), [
          {
            questionId: 'questionId',
            valueId: 'valueId',
            questionText: 'questionText',
            message: 'complementMessage',
          },
        ])
      )
      expect(screen.getByText(/questionText/i)).toBeInTheDocument()
    })

    it('goto question if complement clicked', async () => {
      renderComponent(
        addComplementsToQuestion(createQuestion(), [
          {
            questionId: 'questionId',
            valueId: 'valueId',
            questionText: 'questionText',
            message: 'complementMessage',
          },
        ])
      )
      await userEvent.click(screen.getByText(/questionText/i))

      const updateComplementsAction = dispatchedActions.find((action) => gotoComplement.match(action))
      expect(updateComplementsAction?.payload).toEqual({ questionId: 'questionId', valueId: 'valueId' })
    })
  })

  describe('question message', () => {
    it('should show exapandable text for complements with message longer than limit', () => {
      renderComponent(createComplementWithLongText())
      expect(screen.getByText('Visa mer', { exact: false })).toBeInTheDocument()
    })

    it('should not show expandable text for messages that are longer than the limit but not a complement', () => {
      renderComponent(createQuestionWithLongText())
      expect(screen.queryByText('Visa mer')).not.toBeInTheDocument()
    })
  })

  describe('forwarded', () => {
    it('should show forwarded status for forwarded question', () => {
      const question = createQuestion()
      question.forwarded = true
      renderComponent(question)
      expect(screen.getByText('Vidarebefordrad')).toBeInTheDocument()
    })

    it('should not show forwarded status for not forwarded question', () => {
      const question = createQuestion()
      question.forwarded = false
      renderComponent(question)
      expect(screen.queryByText('Vidarebefordrad')).not.toBeInTheDocument()
    })
  })

  describe('sanitization of answer draft from backend', () => {
    beforeEach(() => {
      testStore = setupStore()
    })

    afterEach(() => {
      clearDispatchedActions()
    })

    it('dispatches editAnswer on mount when answer draft contains invalid characters', () => {
      const invalidMessage = 'Hello \u{1F600} world'
      const sanitizedMessage = 'Hello  world'
      const question = addAnswerDraftToQuestion(createQuestion(), invalidMessage)
      renderComponent(question)

      const action = dispatchedActions.find(editAnswer.match)
      expect(action?.payload.answer.message).toEqual(sanitizedMessage)
    })

    it('does not dispatch editAnswer on mount when answer draft has no invalid characters', () => {
      const validMessage = 'Hello world'
      const question = addAnswerDraftToQuestion(createQuestion(), validMessage)
      renderComponent(question)

      const action = dispatchedActions.find(editAnswer.match)
      expect(action).toBeUndefined()
    })

    it('displays the sanitized message in the textarea when answer draft contains invalid characters', async () => {
      const invalidMessage = 'Hello \u{1F600} world'
      const sanitizedMessage = 'Hello  world'
      const question = addAnswerDraftToQuestion(createQuestion(), invalidMessage)
      testStore.dispatch(updateQuestion(question))
      renderFromStore()

      expect(await screen.findByRole('textbox')).toHaveValue(sanitizedMessage)
    })

    it('does not dispatch editAnswer on mount when question has no answer draft', () => {
      renderComponent(createQuestion())

      const action = dispatchedActions.find(editAnswer.match)
      expect(action).toBeUndefined()
    })
  })

  describe('the card in IDS', () => {
    // The card's parts have no role or text of their own, so they are found by a selector: a text matcher that
    // accepts any element, which throws on none or several (`testing-library/no-node-access`).
    const getBySelector = (selector: string) => screen.getByText(() => true, { selector })
    const queryBySelector = (selector: string) => screen.queryByText(() => true, { selector })

    it("renders the question on Figma's card surface", () => {
      renderComponent(createQuestion())

      expect(screen.getByTestId('question-item-card')).toHaveClass('bg-[color:var(--ids-color-surface-background-alternative-elevated-1)]')
    })

    it('shows the reminder as an attention ribbon with its date in the headline', () => {
      renderComponent(addReminderToQuestion(createQuestion(), 'Nu påminner vi er att svara'))

      expect(getBySelector('.ids-alert.ids-alert--attention.ids-alert--ribbon')).toContainElement(
        screen.getByText(/Påminnelse, 2021-07-16/)
      )
    })

    it('renders the answer under a divider with its author and date', () => {
      renderComponent(addAnswerToQuestion(createQuestion(), 'Det här är ett svar'))

      const divider = getBySelector('.ids-divider')
      expect(divider.compareDocumentPosition(screen.getByTestId('question-item-message'))).toBe(Node.DOCUMENT_POSITION_PRECEDING)
      expect(divider.compareDocumentPosition(screen.getByText('answerAuthor'))).toBe(Node.DOCUMENT_POSITION_FOLLOWING)
      expect(divider.compareDocumentPosition(screen.getByText('2021-07-16', { exact: false }))).toBe(Node.DOCUMENT_POSITION_FOLLOWING)
    })

    it('shows Hanterad once on an answered question', () => {
      renderComponent(addAnswerToQuestion(createQuestion(), 'Det här är ett svar'))

      expect(screen.getAllByRole('checkbox')).toHaveLength(1)
    })

    it("shows Försäkringskassan's avatar decoratively", () => {
      renderComponent({ ...createQuestion(), author: 'Försäkringskassan', forwarded: false })

      expect(screen.queryByAltText('Avsändarebild')).not.toBeInTheDocument()
      expect(getBySelector('img[alt=""]')).toBeInTheDocument()
      expect(getBySelector('img[alt=""]')).toHaveAttribute('src', expect.stringContaining('avatar-forsakringskassan'))
    })

    it("shows IDS's user icon for anyone else", () => {
      renderComponent({ ...createQuestion(), forwarded: false })

      expect(queryBySelector('img')).not.toBeInTheDocument()
      expect(getBySelector('.ids-icon-user')).toHaveAttribute('aria-hidden', 'true')
    })

    it('shows the answered-by-message notice as a success alert', () => {
      renderComponent(addAnswerToQuestion(addComplementsToQuestion(createQuestion(), []), 'Det här är ett svar'))

      expect(getBySelector('.ids-alert.ids-alert--success')).toHaveTextContent('Kompletteringsbegäran har besvarats med ett meddelande.')
    })

    it('shows the answered-by-certificate link at the notice text size', () => {
      renderComponent({
        ...createQuestion(),
        answeredByCertificate: fakeCertificateRelation({ status: CertificateStatus.SIGNED }),
      })

      expect(screen.getByRole('link', { name: 'Öppna intyget' })).toHaveClass('ids-link', 'ids-link--small')
    })

    it('renders no message element for a question without a message', () => {
      renderComponent({ ...createQuestion(), message: '' })

      expect(screen.queryByTestId('question-item-message')).not.toBeInTheDocument()
    })

    it('names the answer textarea Svar', () => {
      renderComponent(addAnswerDraftToQuestion(createQuestion(), 'Ett påbörjat svar'))

      expect(screen.getByRole('textbox', { name: 'Svar' })).toBeInTheDocument()
    })

    it("gives the answer textarea IDS's light variant", () => {
      renderComponent(addAnswerDraftToQuestion(createQuestion(), 'Ett påbörjat svar'))

      expect(screen.getByRole('textbox', { name: 'Svar' })).toHaveClass('ids-input--light')
    })
  })
})
