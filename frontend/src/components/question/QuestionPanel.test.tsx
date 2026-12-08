import type { EnhancedStore } from '@reduxjs/toolkit'
import { act, render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Provider } from 'react-redux'
import { MemoryRouter } from 'react-router-dom'
import { fakeCertificate, fakeResourceLink } from '../../faker'
import { updateCertificate } from '../../store/certificate/certificateActions'
import { configureApplicationStore } from '../../store/configureApplicationStore'
import { setErrorId, updateIsLoadingQuestions, updateQuestions } from '../../store/question/questionActions'
import { questionMiddleware } from '../../store/question/questionMiddleware'
import type { Question } from '../../types'
import { CertificateStatus, QuestionType, ResourceLinkType } from '../../types'
import QuestionPanel from './QuestionPanel'

let testStore: EnhancedStore

const renderDefaultComponent = () => {
  render(
    <Provider store={testStore}>
      <MemoryRouter>
        <QuestionPanel />
      </MemoryRouter>
    </Provider>
  )
}

function createQuestion(handled = true): Question {
  return {
    author: 'author',
    id: String(Math.random()),
    forwarded: true,
    handled,
    lastUpdate: '2021-07-08',
    message: 'message',
    sent: '2021-07-08',
    complements: [],
    subject: 'subject',
    reminders: [],
    type: QuestionType.COORDINATION,
    links: [],
    certificateId: '',
  }
}

const addComplementsToQuestion = (question: Question): Question =>
  ({
    ...question,
    type: QuestionType.COMPLEMENT,
    complements: [{ questionId: 'questionId', valueId: 'valueId', questionText: 'questionText', message: 'complementMessage' }],
  }) as Question

describe('QuestionPanel', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([questionMiddleware])
  })

  it('renders without crashing', () => {
    expect(() => renderDefaultComponent()).not.toThrow()
  })

  it('displays header for complement questions', () => {
    renderDefaultComponent()
    expect(screen.getByText('Kompletteringsbegäran')).toBeInTheDocument()
  })

  it('should not display header while questions are loading', () => {
    testStore.dispatch(updateIsLoadingQuestions(true))
    renderDefaultComponent()
    expect(screen.queryByText('Kompletteringsbegäran')).not.toBeInTheDocument()
  })

  it('displays number of unhandled questions in the complement questions header if signed certificate', () => {
    const certificate = fakeCertificate({ metadata: { status: CertificateStatus.SIGNED } })
    testStore.dispatch(updateCertificate(certificate))
    testStore.dispatch(updateQuestions([addComplementsToQuestion(createQuestion(false)), addComplementsToQuestion(createQuestion())]))

    renderDefaultComponent()

    const component = screen.getByText('Kompletteringsbegäran')
    const numberOfQuestions = within(component).getByText('1')
    expect(numberOfQuestions).toBeInTheDocument()
  })

  it('displays no number of unhandled questions in the complement questions header if unsigned certificate', () => {
    const certificate = fakeCertificate({ metadata: { status: CertificateStatus.UNSIGNED } })
    testStore.dispatch(updateCertificate(certificate))
    testStore.dispatch(updateQuestions([addComplementsToQuestion(createQuestion(false)), addComplementsToQuestion(createQuestion())]))

    renderDefaultComponent()

    const component = screen.getByText('Kompletteringsbegäran')
    const numberOfQuestions = within(component).queryByText('1')
    expect(numberOfQuestions).not.toBeInTheDocument()
  })

  it('displays no number of questions in the complement questions header', () => {
    renderDefaultComponent()

    const component = screen.getByText('Kompletteringsbegäran')
    const numberOfQuestions = within(component).queryByText('0')
    expect(numberOfQuestions).not.toBeInTheDocument()
  })

  it('displays no number of questions in the complement questions header if all questions are handled', () => {
    testStore.dispatch(updateQuestions([addComplementsToQuestion(createQuestion()), addComplementsToQuestion(createQuestion())]))
    renderDefaultComponent()

    const component = screen.getByText('Kompletteringsbegäran')
    const numberOfQuestions = within(component).queryByText('0')
    expect(numberOfQuestions).not.toBeInTheDocument()
  })

  it('displays number of questions in the administrative questions header', () => {
    renderDefaultComponent()
    expect(screen.getByText('Administrativa frågor')).toBeInTheDocument()
  })

  it('displays number of unhandled questions in the administrative questions header if signed certificate', () => {
    const certificate = fakeCertificate({ metadata: { status: CertificateStatus.SIGNED } })
    testStore.dispatch(updateCertificate(certificate))
    testStore.dispatch(updateQuestions([createQuestion(false), createQuestion()]))
    renderDefaultComponent()

    const component = screen.getByText('Administrativa frågor')
    const numberOfQuestions = within(component).getByText('1')
    expect(numberOfQuestions).toBeInTheDocument()
  })

  it('displays no number of unhandled questions in the administrative questions header if unsigned certificate', () => {
    const certificate = fakeCertificate({ metadata: { status: CertificateStatus.UNSIGNED } })
    testStore.dispatch(updateCertificate(certificate))
    testStore.dispatch(updateQuestions([createQuestion(false), createQuestion()]))
    renderDefaultComponent()

    const component = screen.getByText('Administrativa frågor')
    const numberOfQuestions = within(component).queryByText('1')
    expect(numberOfQuestions).not.toBeInTheDocument()
  })

  it('displays no number of questions in the administrative questions header', () => {
    renderDefaultComponent()

    const component = screen.getByText('Administrativa frågor')
    const numberOfQuestions = within(component).queryByText('0')
    expect(numberOfQuestions).not.toBeInTheDocument()
  })

  it('displays no number of questions in the administrative questions header if all questions are handled', () => {
    testStore.dispatch(updateQuestions([createQuestion(), createQuestion()]))
    renderDefaultComponent()

    const component = screen.getByText('Administrativa frågor')
    const numberOfQuestions = within(component).queryByText('0')
    expect(numberOfQuestions).not.toBeInTheDocument()
  })

  it('renders the two toggles as IDS check buttons, Kompletteringsbegäran checked by default', () => {
    renderDefaultComponent()

    const complement = screen.getByRole('checkbox', { name: 'Kompletteringsbegäran' })
    const administrative = screen.getByRole('checkbox', { name: 'Administrativa frågor' })
    expect(complement).toHaveClass('ids-check-button__input')
    expect(administrative).toHaveClass('ids-check-button__input')
    expect(complement).toBeChecked()
    expect(administrative).not.toBeChecked()
  })

  it('checks Administrativa frågor and unchecks Kompletteringsbegäran when Administrativa frågor is clicked', async () => {
    renderDefaultComponent()

    await userEvent.click(screen.getByRole('checkbox', { name: 'Administrativa frågor' }))

    expect(screen.getByRole('checkbox', { name: 'Administrativa frågor' })).toBeChecked()
    expect(screen.getByRole('checkbox', { name: 'Kompletteringsbegäran' })).not.toBeChecked()
  })

  it('keeps the checked toggle checked, and its list shown, when it is clicked again', async () => {
    renderDefaultComponent()

    await userEvent.click(screen.getByRole('checkbox', { name: 'Kompletteringsbegäran' }))

    expect(screen.getByRole('checkbox', { name: 'Kompletteringsbegäran' })).toBeChecked()
    expect(screen.getByText('Det finns ingen kompletteringsbegäran på detta intyg.')).toBeInTheDocument()

    await userEvent.click(screen.getByRole('checkbox', { name: 'Administrativa frågor' }))
    await userEvent.click(screen.getByRole('checkbox', { name: 'Administrativa frågor' }))

    expect(screen.getByRole('checkbox', { name: 'Administrativa frågor' })).toBeChecked()
    expect(screen.getByText('Det finns inga administrativa frågor för detta intyg.')).toBeInTheDocument()

    await userEvent.click(screen.getByRole('checkbox', { name: 'Kompletteringsbegäran' }))

    expect(screen.getByRole('checkbox', { name: 'Kompletteringsbegäran' })).toBeChecked()
    expect(screen.getByRole('checkbox', { name: 'Administrativa frågor' })).not.toBeChecked()
    expect(screen.getByText('Det finns ingen kompletteringsbegäran på detta intyg.')).toBeInTheDocument()
  })

  it('checks Administrativa frågor, and shows its list, when it is focused and Space is pressed', async () => {
    renderDefaultComponent()

    act(() => screen.getByRole('checkbox', { name: 'Administrativa frågor' }).focus())
    await userEvent.keyboard(' ')

    expect(screen.getByRole('checkbox', { name: 'Administrativa frågor' })).toBeChecked()
    expect(screen.getByText('Det finns inga administrativa frågor för detta intyg.')).toBeInTheDocument()
  })

  it('gives both check buttons the same fixed size whether or not they show a count', () => {
    const certificate = fakeCertificate({ metadata: { status: CertificateStatus.SIGNED } })
    testStore.dispatch(updateCertificate(certificate))
    testStore.dispatch(updateQuestions([addComplementsToQuestion(createQuestion(false)), createQuestion()]))
    renderDefaultComponent()

    const [complement, administrative] = screen.getAllByText(() => true, { selector: '.ids-check-button' })
    expect(within(complement).getByText('1')).toBeInTheDocument()
    expect(within(administrative).queryByText('0')).not.toBeInTheDocument()
    expect(complement).toHaveClass('w-full', 'h-[2.125rem]')
    expect(administrative).toHaveClass('w-full', 'h-[2.125rem]')
  })

  it('shows the count in the IDS information badge on the checked and the unchecked toggle', () => {
    const certificate = fakeCertificate({ metadata: { status: CertificateStatus.SIGNED } })
    testStore.dispatch(updateCertificate(certificate))
    testStore.dispatch(updateQuestions([addComplementsToQuestion(createQuestion(false)), createQuestion(false)]))
    renderDefaultComponent()

    expect(within(screen.getByText('Kompletteringsbegäran')).getByText('1')).toHaveClass('ids-notification-badge--info')
    expect(within(screen.getByText('Administrativa frågor')).getByText('1')).toHaveClass('ids-notification-badge--info')
  })

  it('shows the disabled Administrativa frågor its link description on hover', async () => {
    testStore.dispatch(
      updateCertificate(
        fakeCertificate({
          links: [
            fakeResourceLink({
              type: ResourceLinkType.QUESTIONS_ADMINISTRATIVE,
              description: 'Funktionen finns inte för detta intyg.',
              enabled: false,
            }),
          ],
        })
      )
    )
    renderDefaultComponent()

    await userEvent.hover(screen.getByText('Administrativa frågor'))

    expect(screen.getByText('Funktionen finns inte för detta intyg.')).toBeInTheDocument()
  })

  it('should display error message if questions could not be fetched', () => {
    testStore.dispatch(setErrorId('errorId'))
    renderDefaultComponent()
    expect(screen.getByRole('heading', { level: 2, name: 'Ärenden kunde inte visas' })).toHaveClass('ids-heading-xs')
  })

  it('should render complement tab', () => {
    renderDefaultComponent()
    expect(screen.getByText('Kompletteringsbegäran')).toBeInTheDocument()
  })

  it('should render questions tab', () => {
    renderDefaultComponent()
    expect(screen.getByText('Administrativa frågor')).toBeInTheDocument()
  })

  it('should show complement tab as default', () => {
    renderDefaultComponent()
    expect(screen.getByText('Det finns ingen kompletteringsbegäran på detta intyg.')).toBeInTheDocument()
  })

  it('should allow user to switch tab', async () => {
    renderDefaultComponent()
    await userEvent.click(screen.getByText('Administrativa frågor'))
    expect(screen.getByText('Det finns inga administrativa frågor för detta intyg.')).toBeInTheDocument()
  })

  it('Administrative question button should be enabled by default', async () => {
    testStore.dispatch(updateCertificate(fakeCertificate()))

    renderDefaultComponent()
    expect(screen.getByRole('checkbox', { name: 'Administrativa frågor' })).toBeEnabled()
  })

  it('Should disable administrative question button with link', async () => {
    testStore.dispatch(
      updateCertificate(
        fakeCertificate({
          links: [
            fakeResourceLink({
              type: ResourceLinkType.QUESTIONS_ADMINISTRATIVE,
              description: 'Funktionen finns inte för detta intyg.',
              enabled: false,
            }),
          ],
        })
      )
    )

    renderDefaultComponent()
    expect(screen.getByRole('checkbox', { name: 'Administrativa frågor' })).toBeDisabled()
  })
})
