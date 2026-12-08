import '@inera/ids-design/components/alert/alert.css'
import '@inera/ids-design/components/button-group/button-group.css'
import { useAppSelector } from '../../store/store'
import { getByType } from '@frontend/utils'
import { format } from 'date-fns'
import { debounce } from 'lodash-es'
import type { ChangeEvent } from 'react'
import { useEffect, useRef, useState } from 'react'
import { useDispatch } from 'react-redux'
import { Link } from 'react-router-dom'
import styled from 'styled-components'
import {
  createAnswer,
  deleteAnswer,
  editAnswer,
  gotoComplement,
  handleQuestion,
  sendAnswer,
  updateAnswerDraftSaved,
} from '../../store/question/questionActions'
import { isAnswerDraftSaved, isQuestionFunctionDisabled } from '../../store/question/questionSelectors'
import type { Answer, Question } from '../../types'
import { CertificateStatus, QuestionType, ResourceLinkType } from '../../types'
import Checkbox from '../Inputs/Checkbox'
import { CustomButton } from '../Inputs/CustomButton'
import TextArea from '../Inputs/TextArea'
import { ExpandableText } from '../utils/ExpandableText'
import InfoBox from '../utils/InfoBox'
import ButtonWithConfirmModal from '../utils/Modal/ButtonWithConfirmModal'
import CheckboxWithConfirmModal from '../utils/Modal/CheckboxWithConfirmModal'
import StatusWithIcon from '../utils/StatusWithIcon'
import InvalidCharactersInfoBox from '../../feature/certificate/UnifiedEdit/InvalidCharactersInfoBox'
import useIso8859Sanitization from '../../feature/certificate/UnifiedEdit/hooks/useIso8859Sanitization'
import fkAvatar from './avatar-forsakringskassan.svg'

// Figma 79:4848's "Box link", in IDS's box link colours. IDS's `ids-box-link` styles only an `a`,
// and this one is a button, since it moves to a question in the certificate rather than to a page.
const ComplementCard = styled.button`
  display: flex;
  align-items: center;
  gap: 0.5rem;
  width: 100%;
  padding: 0.5rem 1rem;
  font-family: var(--IDS-FONT-FAMILY-BASE);
  font-size: 1rem;
  line-height: 1.5rem;
  text-align: left;
  cursor: pointer;
  color: var(--IDS-BOX-LINK__COLOR);
  background-color: var(--IDS-BOX-LINK__BACKGROUND-COLOR);
  border: 0.0625rem solid var(--IDS-BOX-LINK__BORDER-COLOR);
  border-radius: var(--IDS-BOX-LINK__BORDER-RADIUS);

  &:hover {
    color: var(--IDS-BOX-LINK__HOVER-COLOR);
    background-color: var(--IDS-BOX-LINK__HOVER-BACKGROUND-COLOR);
    border-color: var(--IDS-BOX-LINK__HOVER-BORDER-COLOR);
    text-decoration: underline;
    text-underline-offset: 0.125rem;
    text-decoration-thickness: 0.0938rem;
  }

  &:active {
    color: var(--IDS-BOX-LINK--ACTIVE-COLOR);
    background-color: var(--IDS-BOX-LINK--ACTIVE__BACKGROUND-COLOR);
    border-color: var(--IDS-BOX-LINK--ACTIVE__BORDER-COLOR);
  }

  &:focus-visible {
    outline: 0.125rem solid var(--IDS-FOCUS__OUTLINE-COLOR);
    outline-offset: 0;
  }
`

const formatSent = (sent: string) => format(new Date(sent), 'yyyy-MM-dd HH:mm')

// A message's own line breaks, and long words broken at the card's edge.
const PRE_LINE_TEXT = 'whitespace-pre-line break-words'

// Figma 78:3488 and 78:3564's 48 px avatars: Försäkringskassan's logo, and IDS's user glyph in the
// interactive colour for anyone else. Both are decorative, since the author's name follows.
const Avatar = ({ author }: { author: string }) =>
  author === 'Försäkringskassan' ? (
    <img src={fkAvatar} alt="" className="h-12 w-12 shrink-0" />
  ) : (
    <span className="ids-icon-user ids-icon--color-preset-1 shrink-0 text-[3rem]" aria-hidden="true" />
  )

interface AuthorRowProps {
  author: string
  subject: string
  contactInfo?: string[]
  authorTestId: string
  subjectTestId: string
}

// Figma 79:4838: the avatar, then the author over the subject. The contact info, which Figma does not
// draw, goes under the subject.
const AuthorRow = ({ author, subject, contactInfo, authorTestId, subjectTestId }: AuthorRowProps) => (
  <div className="flex items-start gap-3">
    <Avatar author={author} />
    <div className="flex min-w-0 flex-col gap-1">
      <p className="ids-heading-xs" data-testid={authorTestId}>
        {author}
      </p>
      <p className="ids-body" data-testid={subjectTestId}>
        {subject}
      </p>
      {contactInfo && contactInfo.length > 0 && <p className="ids-body">{contactInfo.join(', ')}</p>}
    </div>
  </div>
)

export const COMPLEMENTARY_QUESTIONS_HAS_BEEN_ANSWERED_MESSAGE = 'Kompletteringsbegäran har besvarats med ett meddelande.'

interface Props {
  question: Question
}

const QuestionItem = ({ question }: Props) => {
  const dispatch = useDispatch()
  const isSaved = useAppSelector(isAnswerDraftSaved(question.id))
  const isFormEmpty = !question.answer?.message
  const incommingMessage = question.answer?.message ?? ''
  const { sanitize, resetWarning, showWarning, sanitizedInitialValue } = useIso8859Sanitization(incommingMessage)
  const [message, setMessage] = useState(sanitizedInitialValue)
  const isFunctionDisabled = useAppSelector(isQuestionFunctionDisabled)
  const MAX_NUMBER_OF_ALLOWED_CHARACTERS: number = 4999

  useEffect(() => {
    if (question.answer && sanitizedInitialValue !== incommingMessage) {
      dispatch(editAnswer({ questionId: question.id, answer: { ...question.answer, message: sanitizedInitialValue } as Answer }))
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  useEffect(() => {
    setMessage(incommingMessage)
  }, [incommingMessage])

  const dispatchEditAnswer = useRef(
    debounce((question: Question, value: string) => {
      const updatedAnswer = { ...question.answer, message: value } as Answer
      dispatch(editAnswer({ questionId: question.id, answer: updatedAnswer }))
    }, 1000)
  ).current

  const onTextAreaChange = (event: ChangeEvent<HTMLTextAreaElement>) => {
    const sanitized = sanitize(event.currentTarget.value)
    dispatchEditAnswer(question, sanitized)
    dispatch(updateAnswerDraftSaved({ questionId: question.id, isAnswerDraftSaved: false }))
    setMessage(sanitized)
  }

  const handleCreateAnswer = () => dispatch(createAnswer(question))

  const handleSendAnswer = () => {
    resetWarning()
    dispatch(sendAnswer({ questionId: question.id, answer: { ...question.answer } as Answer }))
  }

  const handleDeleteAnswer = () => {
    resetWarning()
    dispatch(deleteAnswer(question))
  }

  const handleChange: React.ChangeEventHandler<HTMLInputElement> = (event) =>
    dispatch(
      handleQuestion({
        questionId: question.id,
        handled: event.currentTarget.checked,
      })
    )

  const handleSelect = (isSelected: boolean) =>
    dispatch(
      handleQuestion({
        questionId: question.id,
        handled: isSelected,
      })
    )

  const isAnswerButtonVisible = () => !question.answer && getByType(question.links, ResourceLinkType.ANSWER_QUESTION)?.enabled

  const isLastDateToReplyVisible = () => !question.handled && question.lastDateToReply

  const isHandleCheckboxVisible = () => getByType(question.links, ResourceLinkType.HANDLE_QUESTION)?.enabled

  const isRemindersVisible = () => question.reminders.length > 0 && !question.handled

  const isComplementsVisible = () => question.complements.length > 0

  const isComplementQuestion = () => question.type === QuestionType.COMPLEMENT

  const onClickComplement = (questionId: string, valueId: string): void => {
    dispatch(gotoComplement({ questionId, valueId }))
  }

  const isAnsweredByCertificate = (question: Question) =>
    question.answeredByCertificate && question.answeredByCertificate.status === CertificateStatus.SIGNED

  const isComplementAnsweredByMessage = (question: Question) => question.type === QuestionType.COMPLEMENT && question.answer

  // Figma 79:4835 and 78:3530's card: IDS's alternative surface, padded 16 by 20 px, its parts 12 px apart.
  // Not `ids-card`, which in 1177-admin is white, bordered and padded 12 px.
  return (
    <div
      key={question.id}
      className="ids-px-4 ids-py-5 flex flex-col gap-3 bg-[color:var(--ids-color-surface-background-alternative-elevated-1)]"
      data-testid="question-item-card"
    >
      <div className="flex items-center justify-between gap-3">
        <p className="ids-small">{formatSent(question.sent)}</p>
        {isHandleCheckboxVisible() &&
          (isComplementQuestion() ? (
            <CheckboxWithConfirmModal
              id={question.id}
              checked={question.handled}
              disabled={false}
              buttonStyle={'default'}
              modalTitle={'Markera som hanterad'}
              confirmButtonText={'Markera som hanterad'}
              name={'Hanterad'}
              onConfirm={handleSelect}
              light
            >
              <p>När ett intyg markeras som hanterad kan detta inte ångras senare.</p>
            </CheckboxWithConfirmModal>
          ) : (
            <Checkbox
              id={'hanterad' + question.id}
              label="Hanterad"
              value="hanterad"
              checked={question.handled}
              vertical={true}
              disabled={false}
              onChange={handleChange}
              light
            />
          ))}
        {!isHandleCheckboxVisible() && question.handled && <StatusWithIcon icon={'CheckIcon'}>Hanterad</StatusWithIcon>}
      </div>
      <AuthorRow
        author={question.author}
        subject={question.subject}
        contactInfo={question.contactInfo}
        authorTestId="question-item-author"
        subjectTestId="question-item-subject"
      />
      {isRemindersVisible() &&
        question.reminders.map((reminder) => (
          <div key={reminder.id} className="ids-alert ids-alert--attention ids-alert--ribbon" data-testid="question-item-reminder">
            <div className="ids-alert__content">
              <span className="ids-alert__content-icon" aria-hidden="true" />
              <div className="ids-alert__content-text flex flex-col gap-2">
                <p className="ids-heading-xs">{`Påminnelse, ${formatSent(reminder.sent)}`}</p>
                <p className={PRE_LINE_TEXT} data-testid="question-item-reminder-message">
                  {reminder.message}
                </p>
              </div>
            </div>
          </div>
        ))}
      {question.forwarded && (
        <div className="flex justify-end">
          <StatusWithIcon icon={'CheckIcon'}>Vidarebefordrad</StatusWithIcon>
        </div>
      )}
      {question.message &&
        (isComplementQuestion() ? (
          <div className={`ids-body ${PRE_LINE_TEXT}`}>
            <ExpandableText text={question.message} maxLength={230} />
          </div>
        ) : (
          <p className={`ids-body ${PRE_LINE_TEXT}`} data-testid="question-item-message">
            {question.message}
          </p>
        ))}
      {isComplementsVisible() &&
        question.complements.map((complement) => (
          <ComplementCard key={complement.questionId} onClick={() => onClickComplement(complement.questionId, complement.valueId)}>
            <span className="ids-icon-chevron-left-small shrink-0" aria-hidden="true" />
            <span>
              Visa kompletteringsbegäran för:
              <br />
              <strong>{complement.questionText}</strong>
            </span>
          </ComplementCard>
        ))}
      {isLastDateToReplyVisible() && (
        <p className="flex items-center gap-1">
          <span className="ids-icon-calendar ids-icon--m" aria-hidden="true" />
          <span className="ids-label">{`Svara senast: ${question.lastDateToReply}`}</span>
        </p>
      )}
      {isAnswerButtonVisible() && <CustomButton buttonStyle={'primary'} onClick={handleCreateAnswer} text={'Svara'} />}
      {question.answer && !question.answer.sent && (
        <div className="ids-form-group__fieldset ids-form-group__fieldset--compact">
          <div className="ids-form-group__content ids-form-group__content--no-legend">
            <TextArea light value={message} maxLength={MAX_NUMBER_OF_ALLOWED_CHARACTERS} onChange={onTextAreaChange} aria-label="Svar" />
            <InvalidCharactersInfoBox visible={showWarning} />
            <div className="flex items-center justify-between gap-3">
              <div className="ids-button-group ids-button-group--start">
                <ButtonWithConfirmModal
                  disabled={isFormEmpty || isFunctionDisabled || question.answer.message !== message}
                  buttonStyle={'secondary'}
                  size="s"
                  modalTitle={'Radera påbörjad svar'}
                  confirmButtonText={'Ja, radera'}
                  description={''}
                  name={'Avbryt'}
                  onConfirm={handleDeleteAnswer}
                >
                  <p>Är du säker på att du vill radera ditt påbörjade svar?</p>
                </ButtonWithConfirmModal>
                <CustomButton
                  disabled={isFormEmpty || isFunctionDisabled || question.answer.message !== message}
                  buttonStyle={'primary'}
                  size="s"
                  onClick={handleSendAnswer}
                  text={'Skicka'}
                />
              </div>
              {isSaved && <StatusWithIcon icon={'CheckIcon'}>Utkast sparat</StatusWithIcon>}
            </div>
          </div>
        </div>
      )}
      {isComplementAnsweredByMessage(question) && <InfoBox type="success">{COMPLEMENTARY_QUESTIONS_HAS_BEEN_ANSWERED_MESSAGE}</InfoBox>}
      {question.answer && question.answer.sent && (
        <>
          <div className="ids-divider" />
          <p className="ids-small">{formatSent(question.answer.sent)}</p>
          <AuthorRow
            author={question.answer.author}
            subject={'Re: ' + question.subject}
            contactInfo={question.answer.contactInfo}
            authorTestId="question-item-answer-author"
            subjectTestId="question-item-answer-subject"
          />
          <p className={`ids-body ${PRE_LINE_TEXT}`} data-testid="question-item-answer-message">
            {question.answer.message}
          </p>
        </>
      )}
      {isAnsweredByCertificate(question) && (
        <InfoBox type="success">
          Kompletteringsbegäran besvarades med ett nytt intyg.{' '}
          <Link className="ids-link ids-link--small" to={`/certificate/${question.answeredByCertificate?.certificateId}`}>
            Öppna intyget
          </Link>
        </InfoBox>
      )}
    </div>
  )
}

export default QuestionItem
