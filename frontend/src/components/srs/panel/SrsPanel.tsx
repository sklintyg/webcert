import { useCallback, useEffect, useRef, useState } from 'react'
import PanelHeader from '../../../feature/certificate/CertificateSidePanel/PanelHeader'
import { getQuestions, getRecommendations, getSRSCodes, logSrsInteraction } from '../../../store/srs/srsActions'
import {
  getCertificateId,
  getDiagnosisCode,
  getDiagnosisCodes,
  getHasError,
  getLoading,
  getPatientId,
  getSupportedDiagnosisCode,
  hasLoggedMeasuresDisplayed,
} from '../../../store/srs/srsSelectors'
import { useAppDispatch, useAppSelector } from '../../../store/store'
import { SrsEvent, SrsInformationChoice } from '../../../types'
import Spinner from '../../utils/Spinner'
import SrsInformationChoices from '../choices/SrsInformationChoices'
import SRSSickleaveChoices from '../choices/SrsSickLeaveChoices'
import { SrsMinimizedView } from '../minimizedView/SrsMinimizedView'
import SrsRecommendations from '../recommendations/SrsRecommendations'
import SrsRisk from '../risk/SrsRisk'
import { isScrolledIntoView } from '../srsUtils'
import SrsNationalStatistics from '../statistics/SrsNationalStatistics'
import SrsPanelEmptyInfo from './SrsPanelEmptyInfo'
import SrsPanelError from './SrsPanelError'
import SRSPanelFooter from './SrsPanelFooter'
import SrsPanelNoSupportInfo from './SrsPanelNoSupportInfo'
import { getIsMainDiagnosisEmpty, getMainDiagnosisCode } from '../../../store/certificate/certificateSelectors'

export const SRS_TITLE = 'Risk för sjukskrivning längre än 90 dagar'

interface Props {
  minimizedView?: boolean
  isPanelActive: boolean
}

const SrsPanel = ({ minimizedView, isPanelActive }: Props) => {
  const dispatch = useAppDispatch()
  const patientId = useAppSelector(getPatientId)
  const certificateId = useAppSelector(getCertificateId)
  const diagnosisCodes = useAppSelector(getDiagnosisCodes)
  const hasError = useAppSelector(getHasError)
  const isLoading = useAppSelector(getLoading)
  const diagnosisCodeForPredictions = useAppSelector(getDiagnosisCode(SrsInformationChoice.RECOMMENDATIONS))
  const hasLoggedMeasuresDisplay = useAppSelector(hasLoggedMeasuresDisplayed)
  const [informationChoice, setInformationChoice] = useState(SrsInformationChoice.RECOMMENDATIONS)

  const isEmpty = useAppSelector(getIsMainDiagnosisEmpty)
  const supportedDiagnosisCode = useAppSelector(getSupportedDiagnosisCode)
  const hasSupportedDiagnosisCode = supportedDiagnosisCode.length > 0
  const mainDiagnosisCode = useAppSelector(getMainDiagnosisCode)

  const ref = useRef<HTMLDivElement>(null)
  const measuresRef = useRef<HTMLDivElement>(null)
  const footerRef = useRef<HTMLDivElement>(null)

  const logMeasuresDisplayed = useCallback(() => {
    if (measuresRef && measuresRef.current && footerRef && footerRef.current) {
      const isMeasuresVisible = isScrolledIntoView(measuresRef.current, true, footerRef.current.clientHeight)
      if (isMeasuresVisible) {
        dispatch(logSrsInteraction(SrsEvent.SRS_MEASURES_DISPLAYED))
      }
    }
  }, [dispatch])

  const handleScroll = useCallback(() => {
    if (isPanelActive) {
      dispatch(logSrsInteraction(SrsEvent.SRS_PANEL_ACTIVATED))
      if (!hasLoggedMeasuresDisplay) {
        logMeasuresDisplayed()
      }
    }
  }, [isPanelActive, dispatch, hasLoggedMeasuresDisplay, logMeasuresDisplayed])

  useEffect(() => {
    const currentRef = ref.current
    currentRef?.addEventListener('scroll', handleScroll)
    return () => {
      currentRef?.removeEventListener('scroll', handleScroll)
    }
  }, [handleScroll, ref, dispatch, logMeasuresDisplayed, hasLoggedMeasuresDisplay])

  useEffect(() => {
    if (isPanelActive && !isEmpty && diagnosisCodes.length == 0) {
      dispatch(getSRSCodes())
    }
  }, [isEmpty, diagnosisCodes, dispatch, isPanelActive])

  useEffect(() => {
    if (isPanelActive && supportedDiagnosisCode && mainDiagnosisCode && mainDiagnosisCode !== diagnosisCodeForPredictions) {
      dispatch(getRecommendations({ patientId: patientId, code: mainDiagnosisCode, certificateId: certificateId }))
      dispatch(getQuestions(mainDiagnosisCode))
    }
  }, [diagnosisCodeForPredictions, supportedDiagnosisCode, certificateId, patientId, dispatch, mainDiagnosisCode, isPanelActive])

  const updateInformationChoice = (choice: SrsInformationChoice) => {
    setInformationChoice(choice)
    if (choice === SrsInformationChoice.STATISTICS) {
      dispatch(logSrsInteraction(SrsEvent.SRS_STATISTICS_ACTIVATED))
    }
  }

  const getContent = () => {
    if (isLoading) {
      return <Spinner />
    }

    if (hasError) {
      return <SrsPanelError />
    }

    if (isEmpty) {
      return <SrsPanelEmptyInfo />
    }

    if (!hasSupportedDiagnosisCode) {
      return <SrsPanelNoSupportInfo />
    }

    if (minimizedView) {
      return <SrsMinimizedView ref={measuresRef} />
    }

    return (
      <>
        <SRSSickleaveChoices />
        <SrsRisk />
        <SrsInformationChoices onChange={updateInformationChoice} currentChoice={informationChoice} />
        {informationChoice === SrsInformationChoice.RECOMMENDATIONS ? <SrsRecommendations ref={measuresRef} /> : <SrsNationalStatistics />}
      </>
    )
  }

  return (
    <>
      <PanelHeader description={SRS_TITLE} />
      {/* Figma 1098:28770's body: 20 px at the sides, 12 px at the top, its items 20 px apart. */}
      <div ref={ref} className="ids-px-5 ids-pt-3 ids-pb-5 flex flex-col gap-5 overflow-y-auto">
        {getContent()}
      </div>
      {hasSupportedDiagnosisCode && <SRSPanelFooter ref={footerRef} informationChoice={informationChoice} />}
    </>
  )
}

export default SrsPanel
