import InfoBox from '../../utils/InfoBox'

interface Props {
  diagnosisCode?: string
  title: string
}

export const EmptySrsRecommendations = ({ diagnosisCode, title }: Props) => {
  return (
    // One item of the panel's column, its title the recommendation groups' Heading XS.
    <div>
      <h3 className="ids-heading-xs ids-mb-2">{title}</h3>
      <InfoBox type="observe">
        {`För ${diagnosisCode ? diagnosisCode : 'vald diagnoskod'} finns ingen SRS-information för detta fält.`}
      </InfoBox>
    </div>
  )
}
