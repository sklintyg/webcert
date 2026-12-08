import { QuestionCircle } from '../../images'
import type { FMBDiagnosisCodeInfo } from '../../types'

interface Props {
  fmbDiagnosisCodeInfo: FMBDiagnosisCodeInfo
}

const FMBPanelRelatedDiagnoses = ({ fmbDiagnosisCodeInfo }: Props) => {
  return (
    <div className="ids-small ids-px-5 ids-py-3">
      <p className="ids-heading-xs flex items-center">
        Relaterade diagnoskoder (ICD-10-SE)
        <QuestionCircle
          className="ids-ml-1 h-4 w-4"
          tooltip={'Informationen nedan gäller för angivna diagnoskoder, men kan även vara relevant för fler diagnoskoder.'}
        />
      </p>
      <p>{fmbDiagnosisCodeInfo.relatedDiagnoses}</p>
    </div>
  )
}

export default FMBPanelRelatedDiagnoses
