import type { ChangeEvent } from 'react'
import { QuestionCircle } from '../../images'
import type { FMBDiagnosisCodeInfo } from '../../types'
import RadioButton from '../Inputs/RadioButton'

interface Props {
  fmbDiagnosisCodes: FMBDiagnosisCodeInfo[]
  selectedDiagnosisCode?: FMBDiagnosisCodeInfo
  onDiagnosisSelect: (icd10Code: string) => void
}

const FMBPanelDiagnoses = ({ fmbDiagnosisCodes, selectedDiagnosisCode, onDiagnosisSelect }: Props) => {
  const onChange = (event: ChangeEvent<HTMLInputElement>) => {
    onDiagnosisSelect(event.target.value)
  }

  return (
    <div className="ids-px-5">
      <div className="ids-py-3 border-0 border-b border-solid border-neutral-40">
        <fieldset aria-label="Diagnosis selection" className="ids-form-group__fieldset ids-form-group__fieldset--compact">
          <div className="ids-form-group__content ids-form-group__content--no-legend">
            {fmbDiagnosisCodes.map((diagnosisCode: FMBDiagnosisCodeInfo) => (
              <RadioButton
                key={diagnosisCode.originalIcd10Code}
                label={diagnosisCode.originalIcd10Description ?? ''}
                value={diagnosisCode.originalIcd10Code}
                checked={diagnosisCode.originalIcd10Code === selectedDiagnosisCode?.originalIcd10Code && !!diagnosisCode.diagnosTitle}
                id={diagnosisCode.originalIcd10Code}
                name={diagnosisCode.originalIcd10Code}
                disabled={!diagnosisCode.diagnosTitle}
                onChange={onChange}
                tooltip={!diagnosisCode.diagnosTitle ? 'Det finns inget FMB-stöd för den angivna diagnosen.' : ''}
                tooltipPlacement="left"
              >
                {diagnosisCode.icd10Code && diagnosisCode.icd10Code !== diagnosisCode.originalIcd10Code && (
                  <QuestionCircle
                    testId={'fmbInfoCircle'}
                    className="ids-ml-1 h-4 w-4"
                    tooltip={
                      'Det FMB-stöd som visas är för koden ' + diagnosisCode.icd10Code + ' - ' + diagnosisCode.icd10Description + '.'
                    }
                  />
                )}
              </RadioButton>
            ))}
          </div>
        </fieldset>
      </div>
    </div>
  )
}

export default FMBPanelDiagnoses
