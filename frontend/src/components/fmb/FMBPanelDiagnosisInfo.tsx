import type { FMBDiagnosisCodeInfo } from '../../types'
import { FMBDiagnosisCodeInfoFormContentHeading, FMBDiagnosisCodeInfoFormType } from '../../types'
import InfoBox from '../utils/InfoBox'
import FMBPanelDiagnosisHeader from './FMBPanelDiagnosisHeader'
import FMBPanelDiagnosisInfoLink from './FMBPanelDiagnosisInfoLink'
import FMBPanelDiagnosisInfoSection from './FMBPanelDiagnosisInfoSection'
import FMBPanelGuidanceSection from './FMBPanelGuidanceSection'
import FMBPanelRelatedDiagnoses from './FMBPanelRelatedDiagnoses'

interface Props {
  fmbDiagnosisCodeInfo: FMBDiagnosisCodeInfo
  hasSeveralDiagnoses: boolean
}

const FMBPanelDiagnosisInfo = ({ fmbDiagnosisCodeInfo, hasSeveralDiagnoses }: Props) => {
  if (!fmbDiagnosisCodeInfo.diagnosTitle) {
    return (
      <div className="flex h-full flex-col items-center ids-px-5 ids-py-3">
        <InfoBox type={'info'}>
          <p>
            {hasSeveralDiagnoses
              ? 'För de angivna diagnoserna finns för tillfället inget FMB-stöd.'
              : 'För den angivna diagnosen finns för tillfället inget FMB-stöd.'}
          </p>
        </InfoBox>
      </div>
    )
  }

  return (
    <div className="overflow-y-auto">
      <FMBPanelGuidanceSection fmbDiagnosisCodeInfo={fmbDiagnosisCodeInfo} />
      <FMBPanelDiagnosisHeader title={fmbDiagnosisCodeInfo.diagnosTitle} />
      <FMBPanelRelatedDiagnoses fmbDiagnosisCodeInfo={fmbDiagnosisCodeInfo} />
      <FMBPanelDiagnosisInfoSection
        header={'Funktionsnedsättning'}
        form={fmbDiagnosisCodeInfo.forms?.find((form) => form.name === FMBDiagnosisCodeInfoFormType.FMB_DISABILITY)}
      />
      <FMBPanelDiagnosisInfoSection
        header={'Aktivitetsbegränsning'}
        form={fmbDiagnosisCodeInfo.forms?.find((form) => form.name === FMBDiagnosisCodeInfoFormType.FMB_ACTIVITY_LIMITATION)}
      />
      <FMBPanelDiagnosisInfoSection
        header={'Information om rehabilitering'}
        form={fmbDiagnosisCodeInfo.forms?.find((form) => form.name === FMBDiagnosisCodeInfoFormType.FMB_REHABILITATION_INFORMATION)}
      />
      <FMBPanelDiagnosisInfoSection
        header={'Försäkringsmedicinsk information'}
        form={fmbDiagnosisCodeInfo.forms?.find((form) => form.name === FMBDiagnosisCodeInfoFormType.FMB_DIAGNOSIS)}
        contentHeader={FMBDiagnosisCodeInfoFormContentHeading.FMB_GENERAL_INFO}
      />
      <FMBPanelDiagnosisInfoSection
        header={'Symtom, prognos, behandling'}
        form={fmbDiagnosisCodeInfo.forms?.find((form) => form.name === FMBDiagnosisCodeInfoFormType.FMB_DIAGNOSIS)}
        contentHeader={FMBDiagnosisCodeInfoFormContentHeading.FMB_SYMPTOM_PROGNOSIS_TREATMENT}
      />
      <FMBPanelDiagnosisInfoLink fmbDiagnosisCodeInfo={fmbDiagnosisCodeInfo} />
    </div>
  )
}

export default FMBPanelDiagnosisInfo
