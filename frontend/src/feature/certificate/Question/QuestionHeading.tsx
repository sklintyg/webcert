import classNames from 'classnames'
import styled, { css } from 'styled-components'
import { getQuestion } from '../../../store/certificate/certificateSelectors'
import { useAppSelector } from '../../../store/store'
import type { CertificateDataElement } from '../../../types'
import { ConfigTypes } from '../../../types'

const HeadlineStyles = css`
  :empty {
    display: none;
  }
`

const QuestionHeadline = styled.h3`
  ${HeadlineStyles}
`

const QuestionSubHeadline = styled.h4`
  ${HeadlineStyles}
`

// 7:2978: a question's heading is Heading XS, a sub-question's small text bold; 8 px to its field.
const headlineTypography = 'ids-heading-xs'
const subHeadlineTypography = 'ids-small font-bold'
const editableMargin = 'ids-mb-2'
export const headlineClasses = classNames(headlineTypography, editableMargin)
export const subHeadlineClasses = classNames(subHeadlineTypography, editableMargin)

// 1338:17049: in a signed certificate the heading right above the value stands 4 px from it, and a heading above another
// heading 12 px. A heading with no text is hidden by `:empty`, so the last one with text is the one above the value.
function headingMargins(readOnly: boolean, headings: (string | undefined)[]): string[] {
  if (!readOnly) return headings.map(() => editableMargin)
  const last = headings.findLastIndex(Boolean)
  return headings.map((_, index) => (index === last ? 'ids-mb-1' : 'ids-mb-3'))
}

export function QuestionHeading({ question: { id, parent, config, readOnly } }: { question: CertificateDataElement }) {
  const questionParent = useAppSelector(getQuestion(parent))
  const questionTypeIsCategory = questionParent && questionParent.config.type === ConfigTypes.CATEGORY
  const hideLabel = config.type === ConfigTypes.UE_CAUSE_OF_DEATH
  const showLabel = readOnly && !hideLabel
  const shownLabel = showLabel ? config.label : undefined

  if (config.header) {
    const [headerMargin, textMargin, labelMargin] = headingMargins(readOnly, [config.header, config.text, shownLabel])
    return (
      <>
        <QuestionHeadline id={id} className={classNames(headlineTypography, headerMargin)}>
          {config.header}
        </QuestionHeadline>
        <QuestionSubHeadline className={classNames(subHeadlineTypography, textMargin)}>{config.text}</QuestionSubHeadline>
        {showLabel && <QuestionSubHeadline className={classNames(subHeadlineTypography, labelMargin)}>{config.label}</QuestionSubHeadline>}
      </>
    )
  }

  const [textMargin, labelMargin] = headingMargins(readOnly, [config.text, shownLabel])

  if (questionTypeIsCategory) {
    return (
      <>
        {config.text && (
          <QuestionHeadline id={id} className={classNames(headlineTypography, textMargin)}>
            {config.text}
          </QuestionHeadline>
        )}
        {showLabel && (
          <QuestionSubHeadline id={id} className={classNames(subHeadlineTypography, labelMargin)}>
            {config.label}
          </QuestionSubHeadline>
        )}
      </>
    )
  }

  return (
    <>
      {config.text && <QuestionSubHeadline className={classNames(subHeadlineTypography, textMargin)}>{config.text}</QuestionSubHeadline>}
      {showLabel && <QuestionSubHeadline className={classNames(subHeadlineTypography, labelMargin)}>{config.label}</QuestionSubHeadline>}
    </>
  )
}
