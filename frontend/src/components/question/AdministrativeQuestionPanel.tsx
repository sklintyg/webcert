import { useAppSelector } from '../../store/store'
import { getIsLoadingQuestions } from '../../store/question/questionSelectors'
import type { Question } from '../../types'
import Spinner from '../utils/Spinner'
import QuestionForm from './QuestionForm'
import QuestionItem from './QuestionItem'
import chatIllustration from './illustration-chat.svg'
import { getQuestionsOrderedByLastUpdatedAndHandled } from './questionUtils'

interface Props {
  administrativeQuestions: Question[]
  isQuestionFormVisible: boolean
  administrativeQuestionDraft: Question
}

/**
 * The administrative list, Figma 78:3214: the new-question form, then the questions stacked 20 px
 * apart on the panel's 20 px side padding, or the empty state, Figma 88:4311: the chat
 * illustration at 96 px over the text.
 */
const AdministrativeQuestionPanel = ({ administrativeQuestions, isQuestionFormVisible, administrativeQuestionDraft }: Props) => {
  const isLoadingQuestions = useAppSelector(getIsLoadingQuestions)

  return (
    <div className="flex h-full flex-col gap-5 overflow-y-auto ids-px-5 ids-py-3">
      {isQuestionFormVisible && <QuestionForm questionDraft={administrativeQuestionDraft} />}
      {isLoadingQuestions && <Spinner />}
      {getQuestionsOrderedByLastUpdatedAndHandled(administrativeQuestions).map((administrativeQuestion) => (
        <QuestionItem key={administrativeQuestion.id} question={administrativeQuestion} />
      ))}
      {!isLoadingQuestions && administrativeQuestions.length === 0 && (
        <div className="flex flex-col items-center gap-5 ids-py-5">
          <img className="h-24 w-24" src={chatIllustration} alt={'Inga frågor'} />
          <p className="ids-body text-center">Det finns inga administrativa frågor för detta intyg.</p>
        </div>
      )}
    </div>
  )
}

export default AdministrativeQuestionPanel
