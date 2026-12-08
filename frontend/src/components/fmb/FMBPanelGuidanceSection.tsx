import { QuestionCircle } from '../../images'
import type { FMBDiagnosisCodeInfo, FMBDiagnosisCodeInfoForm } from '../../types'
import { FMBDiagnosisCodeInfoFormType } from '../../types'
import FMBPanelGuidanceInfo from './FMBPanelGuidanceInfo'

interface Props {
  fmbDiagnosisCodeInfo: FMBDiagnosisCodeInfo
}

const FMBPanelGuidanceSection = ({ fmbDiagnosisCodeInfo }: Props) => {
  const workCapacityList = fmbDiagnosisCodeInfo.forms?.filter(
    (form: FMBDiagnosisCodeInfoForm) => form.name === FMBDiagnosisCodeInfoFormType.FMB_WORK_CAPACITY
  )

  return (
    <div className="ids-small ids-px-5 ids-py-3">
      <p className="ids-heading-xs flex items-center">
        Vägledning för sjukskrivning
        <QuestionCircle
          className="ids-ml-1 h-4 w-4"
          tooltip={'Vägledning för sjukskrivning vid ' + fmbDiagnosisCodeInfo.originalIcd10Description + '.'}
        />
      </p>
      {!workCapacityList ||
        (workCapacityList.length === 0 && (
          <p className="italic">För den angivna diagnosen finns ingen FMB-information för Vägledning för sjukskrivning</p>
        ))}
      {workCapacityList &&
        workCapacityList.map((form: FMBDiagnosisCodeInfoForm) => <FMBPanelGuidanceInfo info={form.content[0]} key={form.name} />)}
    </div>
  )
}

export default FMBPanelGuidanceSection
