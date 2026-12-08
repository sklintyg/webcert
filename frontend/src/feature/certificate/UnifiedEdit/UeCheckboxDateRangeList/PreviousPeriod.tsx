import InfoBox from '../../../../components/utils/InfoBox'

export function PreviousPeriod({ previousPeriod }: { previousPeriod: string }) {
  return (
    <div className="ids-mb-4">
      <InfoBox type={'info'} activateIconWrap>
        <p>{previousPeriod}</p>
      </InfoBox>
    </div>
  )
}
