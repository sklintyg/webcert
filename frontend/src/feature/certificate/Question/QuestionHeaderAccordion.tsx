import { useId } from 'react'
import styled from 'styled-components'
import Icon from '../../../components/image/image/Icon'
import MandatoryIcon from '../../../components/utils/MandatoryIcon'
import { getQuestion, getVisibleValidationErrors } from '../../../store/certificate/certificateSelectors'
import { useAppSelector } from '../../../store/store'
import type { CertificateDataConfig } from '../../../types'
import { ConfigTypes } from '../../../types'
import { HelpTextToggle } from './HelpTextToggle'
import { headlineClasses, subHeadlineClasses } from './QuestionHeading'

interface Props {
  config: CertificateDataConfig
  displayMandatory: boolean
  questionId: string
}

// Block-level, so beside MandatoryIcon's floated star a long heading narrows instead of dropping
// below the star.
const Wrapper = styled.div`
  display: flex;
  align-items: center;
`
const HeaderErrorHighlight = styled.span<{ error?: boolean }>`
  border-bottom-width: 0.0625rem;
  border-bottom-style: solid;
  border-bottom-color: ${({ error }) => (error ? 'var(--ids-color-feedback-border-error)' : 'transparent')};
`

const QuestionHeaderAccordion = ({ config, displayMandatory, questionId }: Props) => {
  const validationErrors = useAppSelector(getVisibleValidationErrors(questionId))
  const parent = useAppSelector(getQuestion(questionId))
  const parentIsCategory = parent?.config.type === ConfigTypes.CATEGORY
  const helpTextId = useId()
  const isSubHeading = Boolean(config.header) || !parentIsCategory
  const heading = isSubHeading ? (
    <h4 className={subHeadlineClasses} data-testid="question-sub-heading">
      {config.text}
    </h4>
  ) : (
    <h3 className={headlineClasses}>{config.text}</h3>
  )

  return (
    <>
      {config.header && <h3 className={headlineClasses}>{config.header}</h3>}
      {config.description ? (
        <HelpTextToggle
          id={helpTextId}
          heading={
            <HeaderErrorHighlight data-testid="question-header-error-highlight" error={parentIsCategory && validationErrors.length > 0}>
              {displayMandatory && <MandatoryIcon />}
              <Wrapper>
                {config.icon && <Icon iconType={config.icon} includeTooltip={true} />}
                {heading}
              </Wrapper>
            </HeaderErrorHighlight>
          }
          description={config.description}
        />
      ) : (
        <div>
          <HeaderErrorHighlight data-testid="question-header-error-highlight" error={parentIsCategory && validationErrors.length > 0}>
            {displayMandatory && <MandatoryIcon />}
            <Wrapper>{heading}</Wrapper>
          </HeaderErrorHighlight>
        </div>
      )}
    </>
  )
}

export default QuestionHeaderAccordion
