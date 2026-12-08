import { useAppSelector } from '../../../store/store'
import { QuestionCircle } from '../../../images'
import { getDiagnosisCode, getDiagnosisDescription } from '../../../store/srs/srsSelectors'
import { SrsInformationChoice } from '../../../types'
import SrsNationalStatisticsLineChart from './SrsNationalStatisticsLineChart'

export const SRS_STATISTICS_TITLE = 'Andel avslutade sjukskrivningsfall*'
export const SRS_STATISTICS_INFO = '*Sjukskrivningsfall som påbörjades 2017 (Källa: Försäkringskassan)'

const SrsNationalStatistics = () => {
  const diagnosisCode = useAppSelector(getDiagnosisCode(SrsInformationChoice.STATISTICS))
  const diagnosisDescription = useAppSelector(getDiagnosisDescription(SrsInformationChoice.STATISTICS))
  const infoTooltip = `Den statistik som visas är för koden ${diagnosisCode} - ${diagnosisDescription}.`

  return (
    // No frame draws it: the recommendation groups' heading and diagnosis line over the chart.
    <div>
      <h3 className="ids-heading-xs">
        {SRS_STATISTICS_TITLE} {diagnosisCode}
      </h3>
      <p className="ids-small ids-mt-2 ids-mb-2 font-bold">
        {diagnosisDescription} <QuestionCircle className="ids-ml-2" tooltip={infoTooltip} />
      </p>
      <SrsNationalStatisticsLineChart />
      <p className="ids-small">{SRS_STATISTICS_INFO}</p>
    </div>
  )
}

export default SrsNationalStatistics
