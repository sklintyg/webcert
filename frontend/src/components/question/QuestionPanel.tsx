import { IDSCheckButton } from '@inera/ids-react'
import { isEqual } from 'lodash-es'
import { useState } from 'react'
import PanelHeaderCustomized from '../../feature/certificate/CertificateSidePanel/PanelHeaderCustomized'
import { getCertificateResourceLink, getIsSigned } from '../../store/certificate/certificateSelectors'
import {
  getErrorId,
  getIsLoadingQuestions,
  getQuestionDraft,
  getQuestions,
  isCreateQuestionsAvailable,
  isDisplayingCertificateDraft,
} from '../../store/question/questionSelectors'
import { Tooltip, TooltipContent, TooltipTrigger } from '../../commonComponents'
import { useAppSelector } from '../../store/store'
import type { Question } from '../../types'
import { QuestionType, ResourceLinkType } from '../../types'
import { FetchQuestionsProblem } from '../error/errorPageContent/FetchQuestionsProblem'
import { NumberCircle } from '../utils/NumberCircle'
import AdministrativeQuestionPanel from './AdministrativeQuestionPanel'
import ComplementQuestionPanel from './ComplementQuestionPanel'
import { QuestionPanelFooter } from './QuestionPanelFooter/QuestionPanelFooter'
import { getNumberOfUnhandledQuestions, getShouldComplementedBeActive } from './questionUtils'

type QuestionTypeCheckButtonProps = {
  label: string
  count?: number
  checked: boolean
  disabled?: boolean
  tooltip?: string
  onSelect: () => void
}

/**
 * One of the panel's two toggles, IDS 9.6.1's `IDSCheckButton`, Figma 78:3873's "Check button":
 * checked while its list is shown, the count in IDS's information badge, as Figma draws it on
 * either state. Checking it selects its list; unchecking the checked one does nothing, so one of
 * the two stays selected.
 *
 * Only a disabled toggle is wrapped in the tooltip, which shows the link's description: the wrapper
 * takes the hover, since IDS's disabled input and label take no pointer events, and a disabled
 * input takes no keys. An enabled toggle is not wrapped, because the tooltip's click handling
 * cancels the Space keydown on its way up and the checkbox would not toggle by keyboard.
 *
 * 2.125rem high, IDS's own height with the 24 px badge inside (1 px border, 4 px padding), and as
 * wide as its column in the row below, whether or not a count shows. The content is centred in it.
 */
const QuestionTypeCheckButton = ({ label, count, checked, disabled, tooltip, onSelect }: QuestionTypeCheckButtonProps) => {
  const checkButton = (
    <IDSCheckButton
      className="h-[2.125rem] w-full items-center whitespace-nowrap"
      checked={checked}
      disabled={disabled}
      onChange={onSelect}
    >
      {label}
      {count ? <NumberCircle type="secondary" number={count} /> : null}
    </IDSCheckButton>
  )
  if (!disabled) return checkButton
  return (
    <Tooltip>
      <TooltipTrigger>{checkButton}</TooltipTrigger>
      <TooltipContent small>{tooltip}</TooltipContent>
    </Tooltip>
  )
}

/**
 * The Ärenden panel, Figma 88:3852: the two toggles, IDS check buttons, over the complement or
 * the administrative list, and the footer's actions pinned below.
 */
const QuestionPanel = () => {
  const isLoadingQuestions = useAppSelector(getIsLoadingQuestions)
  return isLoadingQuestions ? null : <QuestionPanelInner />
}

const QuestionPanelInner = () => {
  const isCertificateDraft = useAppSelector(isDisplayingCertificateDraft)
  const isQuestionFormVisible = useAppSelector(isCreateQuestionsAvailable)
  const isSigned = useAppSelector(getIsSigned())
  const questionAdministrative = useAppSelector(getCertificateResourceLink(ResourceLinkType.QUESTIONS_ADMINISTRATIVE))
  const questionDraft = useAppSelector(getQuestionDraft, isEqual)
  const questions = useAppSelector(getQuestions, isEqual)
  const complementQuestions = questions.filter((question) => question.type === QuestionType.COMPLEMENT)
  const administrativeQuestions = questions.filter((question) => question.type !== QuestionType.COMPLEMENT)
  const [isComplementSelected, setIsComplementSelected] = useState(
    getShouldComplementedBeActive(administrativeQuestions, complementQuestions) || questionAdministrative?.enabled === false
  )
  const errorId = useAppSelector(getErrorId)

  const getButtonNumber = (questions: Question[]) => {
    if (!isSigned) return undefined
    return getNumberOfUnhandledQuestions(questions)
  }
  // The panel on IDS's default surface, Figma 88:3852's content frame; the list scrolls between the
  // toggle row and the footer.
  return (
    <div className="flex grow flex-col overflow-auto bg-white">
      {errorId ? (
        <>
          <PanelHeaderCustomized content={null} />
          <FetchQuestionsProblem errorId={errorId} />
        </>
      ) : (
        <>
          <PanelHeaderCustomized
            content={
              // Two equal columns that fill the row, 8 px apart as Figma 78:3873's chips, or one under the
              // other at full width when the panel is narrower than two. 15.5rem is the narrowest a column
              // holds the widest content, a checked "Kompletteringsbegäran" with a two-digit count: 238 px
              // with one digit by Figma 78:3883's metrics and IDS's border, about 247 with two.
              <div className="grid w-full grid-cols-[repeat(auto-fit,minmax(min(100%,15.5rem),1fr))] gap-2">
                <QuestionTypeCheckButton
                  label="Kompletteringsbegäran"
                  count={getButtonNumber(complementQuestions)}
                  checked={isComplementSelected}
                  onSelect={() => setIsComplementSelected(true)}
                />
                <QuestionTypeCheckButton
                  label="Administrativa frågor"
                  count={getButtonNumber(administrativeQuestions)}
                  checked={!isComplementSelected}
                  disabled={questionAdministrative && questionAdministrative.enabled === false}
                  tooltip={questionAdministrative?.description}
                  onSelect={() => setIsComplementSelected(false)}
                />
              </div>
            }
          />
          <div className="grow overflow-y-auto">
            {isComplementSelected ? (
              <ComplementQuestionPanel complementQuestions={complementQuestions} isDisplayingCertificateDraft={isCertificateDraft} />
            ) : (
              <AdministrativeQuestionPanel
                administrativeQuestions={administrativeQuestions}
                isQuestionFormVisible={isQuestionFormVisible}
                administrativeQuestionDraft={questionDraft}
              />
            )}
          </div>
          <QuestionPanelFooter questions={questions} />
        </>
      )}
    </div>
  )
}

export default QuestionPanel
