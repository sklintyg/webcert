import { useAppSelector } from '../../../store/store'
import React from 'react'
import { useDispatch } from 'react-redux'
import SidePanelFooter from '../../../feature/certificate/CertificateSidePanel/Footer/SidePanelFooter'
import { logSrsInteraction } from '../../../store/srs/srsActions'
import { getDiagnosisCode, getDiagnosisDescription } from '../../../store/srs/srsSelectors'
import { SrsEvent, SrsInformationChoice } from '../../../types'
import ExternalLinkIcon from '../../image/image/ExternalLinkIcon'
import { getSKRLink } from '../srsUtils'

interface Props {
  informationChoice: SrsInformationChoice
}
const SrsPanelFooter = React.forwardRef<HTMLDivElement, Props>(({ informationChoice }, ref) => {
  const dispatch = useDispatch()
  const diagnosisDescription = useAppSelector(getDiagnosisDescription(informationChoice))
  const diagnosisCode = useAppSelector(getDiagnosisCode(informationChoice))
  const link = getSKRLink(diagnosisCode ?? '')

  const onClick = () => {
    if (informationChoice === SrsInformationChoice.STATISTICS) {
      dispatch(logSrsInteraction(SrsEvent.SRS_STATISTICS_LINK_CLICKED))
    } else {
      dispatch(logSrsInteraction(SrsEvent.SRS_MEASURES_LINK_CLICKED))
    }
  }

  return (
    <SidePanelFooter>
      {/* Figma 1098:28770's footer: "Mer information" in bold body text over IDS's link in text. */}
      <div className="ids-body flex flex-col" ref={ref}>
        <p className="font-bold">Mer information</p>
        <a className="ids-anchor" href={link} target="_blank" rel="noreferrer" onClick={onClick}>
          Information om {diagnosisDescription} hos Rätt{' '}
          <span className="whitespace-nowrap">
            Sjukskrivning
            <ExternalLinkIcon />
          </span>
        </a>
      </div>
    </SidePanelFooter>
  )
})

export default SrsPanelFooter
