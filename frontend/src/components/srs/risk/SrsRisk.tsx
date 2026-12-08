import '@inera/ids-design/components/accordion/accordion.css'
import { useAppSelector } from '../../../store/store'
import type { CSSProperties } from 'react'
import { useEffect, useId, useRef, useState } from 'react'
import { useDispatch } from 'react-redux'
import { classNames } from '../../../commonComponents'
import { getPredictions, logSrsInteraction, updateSrsAnswers } from '../../../store/srs/srsActions'
import { getMainDiagnosisCode } from '../../../store/certificate/certificateSelectors'
import { getCertificateId, getPatientId, getPreviousAnswers, getSickLeaveChoice } from '../../../store/srs/srsSelectors'
import type { SrsAnswer } from '../../../types'
import { SrsEvent, SrsSickLeaveChoice } from '../../../types'
import SrsRiskForm from './SrsRiskForm'
import SrsRiskGraph from './SrsRiskGraph'
import SrsRiskOpinion from './SrsRiskOpinion'

export const SRS_RISK_BUTTON_TEXT = 'Beräkna risk här'

// IDS draws no disabled accordion: a disabled one takes IDS's disabled text colour through the
// accordion's own colour variables, which its headline and chevron read, and the not-allowed cursor.
// Set through `style`, where the cursor outranks IDS's `.ids-accordion .ids-accordion__button` rule
// rather than tying with it.
// Tailwind reads an underscore in an arbitrary value as a space, so the token's are escaped.
const HEADLINE_LABEL_CLASSES = String.raw`ids-heading-s text-[color:var(--IDS-ACCORDION\_\_HEADLINE-COLOR)] group-hover:text-[color:var(--IDS-ACCORDION\_\_HEADLINE-HOVER-COLOR)]`

const DISABLED_ACCORDION_BUTTON: CSSProperties & Record<`--${string}`, string> = {
  '--IDS-ACCORDION__HEADLINE-COLOR': 'var(--ids-color-interactive-text-disabled)',
  '--IDS-ACCORDION__HEADLINE-HOVER-COLOR': 'var(--ids-color-interactive-text-disabled)',
  cursor: 'not-allowed',
}

const SrsRisk = () => {
  const dispatch = useDispatch()
  const [expanded, setExpanded] = useState(false)
  const ref = useRef<null | HTMLDivElement>(null)
  const id = useId()
  const headlineId = `srs-risk-headline-${id}`
  const contentId = `srs-risk-content-${id}`

  const patientId = useAppSelector(getPatientId)
  const certificateId = useAppSelector(getCertificateId)
  const sickLeaveChoice = useAppSelector(getSickLeaveChoice)
  const mainDiagnosisCode = useAppSelector(getMainDiagnosisCode)
  const previousAnswers = useAppSelector(getPreviousAnswers)
  const isCalculatingRiskDisabled = sickLeaveChoice === SrsSickLeaveChoice.EXTENSION_AFTER_60_DAYS

  useEffect(() => {
    if (isCalculatingRiskDisabled) {
      setExpanded(false)
    }
  }, [isCalculatingRiskDisabled])

  const onButtonClicked = () => {
    dispatch(logSrsInteraction(SrsEvent.SRS_PANEL_ACTIVATED))
    if (expanded) {
      dispatch(logSrsInteraction(SrsEvent.SRS_HIDE_QUESTIONS_CLICKED))
    } else {
      dispatch(logSrsInteraction(SrsEvent.SRS_SHOW_QUESTIONS_CLICKED))
    }

    setExpanded(!expanded)
  }

  const onCalculateRisk = (answers: SrsAnswer[]) => {
    dispatch(
      getPredictions({
        patientId: patientId,
        certificateId: certificateId,
        code: mainDiagnosisCode ?? '',
        answers: answers,
        daysIntoSickLeave: sickLeaveChoice === SrsSickLeaveChoice.EXTENSION ? 45 : undefined,
      })
    )

    dispatch(updateSrsAnswers(answers))
    dispatch(logSrsInteraction(SrsEvent.SRS_CALCULATE_CLICKED))
    setExpanded(false)

    if (ref.current) {
      ref.current.scrollIntoView()
    }
  }

  // "Beräkna risk" as IDS 9.6.1's accordion, CSS only: the markup IDSAccordion in @inera/ids-react
  // renders, headline size s, Figma 1100:29408, copied rather than imported because IDSAccordion
  // has no disabled state, which the button needs. accordion.css colours only an h1–h6 headline, and
  // a heading inside a button is invalid, so the label is a span in Heading S taking the accordion's
  // colour, and its hover colour while the button is hovered (`group`), as QuestionAccordion's.
  // The content is a section, named by the headline. The form is mounted only while open, as before.
  return (
    <div ref={ref} className="flex flex-col gap-5">
      <SrsRiskGraph ref={ref} />
      <SrsRiskOpinion />
      <div className={classNames('ids-accordion', expanded && 'ids-accordion--expanded')}>
        <button
          type="button"
          className="ids-accordion__button ids-accordion__button--s group"
          style={isCalculatingRiskDisabled ? DISABLED_ACCORDION_BUTTON : undefined}
          aria-expanded={expanded}
          aria-controls={contentId}
          disabled={isCalculatingRiskDisabled}
          onClick={onButtonClicked}
        >
          <div
            id={headlineId}
            className={classNames(
              'ids-accordion__headline ids-accordion__headline-1 ids-accordion__headline--s',
              expanded && 'ids-accordion__headline--expanded'
            )}
          >
            <span className="ids-accordion__headline-icon" aria-hidden="true" />
            <div className="ids-accordion__headline-content">
              <div className="ids-accordion__headline-text">
                <span className={HEADLINE_LABEL_CLASSES}>{SRS_RISK_BUTTON_TEXT}</span>
              </div>
            </div>
          </div>
        </button>
        <section id={contentId} aria-hidden={!expanded} aria-labelledby={headlineId} className="ids-accordion__content">
          {expanded && <SrsRiskForm previousAnswers={previousAnswers} onClick={onCalculateRisk} />}
        </section>
      </div>
    </div>
  )
}

export default SrsRisk
