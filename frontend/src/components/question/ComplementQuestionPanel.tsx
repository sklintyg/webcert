import { useAppSelector } from '../../store/store'
import { Link } from 'react-router-dom'
import { getIsLoadingQuestions } from '../../store/question/questionSelectors'
import type { Question } from '../../types'
import { CertificateStatus } from '../../types'
import InfoBox from '../utils/InfoBox'
import Spinner from '../utils/Spinner'
import QuestionItem from './QuestionItem'
import letterIllustration from './illustration-letter.svg'
import { getQuestionsOrderedByLastUpdatedAndHandled } from './questionUtils'

interface Props {
  complementQuestions: Question[]
  isDisplayingCertificateDraft: boolean
}

/**
 * The complement list, Figma 78:3840: the questions stacked 20 px apart on the panel's 20 px side
 * padding, or the empty state, Figma 78:3300: the letter illustration at 96 px over the text.
 */
const ComplementQuestionPanel = ({ complementQuestions, isDisplayingCertificateDraft }: Props) => {
  const isLoadingQuestions = useAppSelector(getIsLoadingQuestions)

  const getContinueOnDraft = () => {
    const question = complementQuestions.find(
      (complementQuestion) =>
        complementQuestion.answeredByCertificate && complementQuestion.answeredByCertificate.status === CertificateStatus.UNSIGNED
    )

    if (question === undefined) {
      return null
    }

    return (
      <InfoBox type={'observe'}>
        <p>
          Det finns redan en påbörjad komplettering.{' '}
          <Link to={`/certificate/${question.answeredByCertificate?.certificateId}`}>Öppna utkastet</Link>
        </p>
      </InfoBox>
    )
  }

  return (
    <div className="flex flex-col gap-5 overflow-y-auto ids-px-5 ids-py-3">
      {isLoadingQuestions ? (
        <Spinner />
      ) : (
        <>
          {!isDisplayingCertificateDraft && getContinueOnDraft()}
          {getQuestionsOrderedByLastUpdatedAndHandled(complementQuestions).map((complementQuestion) => (
            <QuestionItem key={complementQuestion.id} question={complementQuestion} />
          ))}
          {complementQuestions && complementQuestions.length === 0 && (
            <div className="flex flex-col items-center gap-5 ids-py-5">
              <img className="h-24 w-24" src={letterIllustration} alt={'Inga frågor'} />
              <p className="ids-body text-center">Det finns ingen kompletteringsbegäran på detta intyg.</p>
            </div>
          )}
        </>
      )}
    </div>
  )
}

export default ComplementQuestionPanel
