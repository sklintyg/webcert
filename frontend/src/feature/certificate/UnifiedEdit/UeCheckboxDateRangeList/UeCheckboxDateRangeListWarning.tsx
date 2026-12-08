import { useAppSelector } from '../../../../store/store'
import InfoBox from '../../../../components/utils/InfoBox'
import { getPeriodWarning } from '../../../../store/fmb/fmbSelectors'

export function UeCheckboxDateRangeListWarning() {
  const warning = useAppSelector(getPeriodWarning)

  if (warning === '' || warning == null) return null

  return (
    <div className="ids-mb-4">
      <InfoBox type="observe" activateIconWrap>
        <p>{warning}</p>
      </InfoBox>
    </div>
  )
}
