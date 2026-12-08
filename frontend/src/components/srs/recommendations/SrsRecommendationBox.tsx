import React from 'react'
import { useDispatch } from 'react-redux'
import { logSrsInteraction } from '../../../store/srs/srsActions'
import type { SrsRecommendation } from '../../../types'
import { SrsEvent } from '../../../types'
import { ExpandableList } from '../../utils/ExpandableList'
import { ExpandableTextWithTitle } from '../../utils/ExpandableTextWithTitle'
import { EmptySrsRecommendations } from './EmptySrsRecommendations'

interface Props {
  recommendations: SrsRecommendation[]
  isEmpty: boolean
  diagnosisCode?: string
  diagnosisDescription?: string
  title: string
  id: string
}

/**
 * A group of recommendations, Figma 1098:28770: its title Heading XS, the diagnosis in small bold
 * text, then the recommendations as a bulleted list of body text, 12 px apart, four shown at first.
 */
export const SrsRecommendationsBox = React.forwardRef<HTMLDivElement, Props>(
  ({ recommendations, isEmpty, diagnosisCode, diagnosisDescription, title, id }, ref) => {
    const dispatch = useDispatch()

    const logInteraction = (event: SrsEvent, shouldLog: boolean) => {
      if (shouldLog) {
        dispatch(logSrsInteraction(event))
      }
    }

    if (!recommendations || recommendations.length == 0 || isEmpty) {
      return <EmptySrsRecommendations diagnosisCode={diagnosisCode} title={title} />
    }

    return (
      <div ref={ref}>
        <h3 className="ids-heading-xs">{title}</h3>
        {diagnosisCode && diagnosisDescription && (
          <p className="ids-small ids-mt-2 font-bold">
            {diagnosisCode} - {diagnosisDescription}
          </p>
        )}
        <ul className="ids-body ids-ml-6 list-disc">
          <ExpandableList
            nbrOfVisibleItems={4}
            items={recommendations.map((recommendation, index) => {
              return (
                <li className="ids-mt-3" key={`${id}${index}`}>
                  <ExpandableTextWithTitle
                    text={recommendation.recommendationText ? recommendation.recommendationText : 'Text saknas'}
                    title={recommendation.recommendationTitle ? recommendation.recommendationTitle : 'Titel saknas'}
                    onClick={(currentExpanded) => logInteraction(SrsEvent.SRS_MEASURES_EXPAND_ONE_CLICKED, currentExpanded)}
                  />
                </li>
              )
            })}
            onClick={(currentExpanded) => logInteraction(SrsEvent.SRS_MEASURES_SHOW_MORE_CLICKED, currentExpanded)}
          />
        </ul>
      </div>
    )
  }
)
