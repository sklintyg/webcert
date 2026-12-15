import { isEqual } from 'lodash-es'
import { useEffect, useState } from 'react'
import PanelHeader from '../../feature/certificate/CertificateSidePanel/PanelHeader'
import { getCertificate } from '../../store/certificate/certificateSelectors'
import { initializeFMBPanel } from '../../store/fmb/fmbActions'
import { getDiagnosisListValue, getFMBDiagnosisCodes } from '../../store/fmb/fmbSelectors'
import { useAppDispatch, useAppSelector } from '../../store/store'
import type { FMBDiagnosisCodeInfo } from '../../types'
import FMBPanelDiagnoses from './FMBPanelDiagnoses'
import FMBPanelDiagnosisInfo from './FMBPanelDiagnosisInfo'
import FMBPanelFooter from './FMBPanelFooter'
import bookIllustration from './illustration-book.svg'

/**
 * The FMB tab. Its empty states, Figma 1848:13851: IDS's book pictogram at 96 px over the text, 20 px apart, in a centred column
 * 20 px inside the panel's sides and below its heading. The state for a code outside ICD-10-SE, which Figma does not draw, has
 * the same column. The column grows to fill the tab's height, so the footer below it sits at the panel's bottom.
 */
const FMBPanel = () => {
  const dispatch = useAppDispatch()
  const certificateId = useAppSelector((state) => getCertificate(state)?.metadata.id)
  const fmbDiagnosisCodes = useAppSelector(getFMBDiagnosisCodes, isEqual)
  const [selectedDiagnosisCode, setSelectedDiagnosisCode] = useState<FMBDiagnosisCodeInfo>()
  const diagnosisValue = useAppSelector(getDiagnosisListValue, isEqual)
  const isIcd10Chosen =
    !diagnosisValue || diagnosisValue.list.length === 0 || diagnosisValue.list[0]?.terminology.toLowerCase().includes('icd')

  const onDiagnosisSelect = (icd10Code: string) => {
    const fmbDiagnoseCode = fmbDiagnosisCodes.find((value) => value.originalIcd10Code === icd10Code)
    if (fmbDiagnoseCode) {
      setSelectedDiagnosisCode(fmbDiagnoseCode)
    }
  }

  const isEmpty = (): boolean => fmbDiagnosisCodes.length === 0

  const isNoDiagnosesSelected = (): boolean =>
    fmbDiagnosisCodes.find((value) => value === selectedDiagnosisCode && value.diagnosTitle) === undefined

  const selectDefaultDiagnosis = () => {
    const fmbDiagnoseCode = fmbDiagnosisCodes.reduce((previousValue, currentValue) => {
      if (!previousValue.diagnosTitle && currentValue.diagnosTitle) {
        return currentValue
      }

      return previousValue
    })
    if (fmbDiagnoseCode !== selectedDiagnosisCode) {
      setSelectedDiagnosisCode(fmbDiagnoseCode)
    }
  }

  const hasSeveralDiagnoses = (): boolean => {
    return fmbDiagnosisCodes.length > 1
  }

  if (!isEmpty() && isNoDiagnosesSelected()) {
    selectDefaultDiagnosis()
  }

  // certificateId is not read here: it re-initialises the panel when another certificate is opened, and only then.
  useEffect(() => {
    dispatch(initializeFMBPanel())
  }, [dispatch, certificateId])

  return !isIcd10Chosen ? (
    <div className="flex grow flex-col items-center gap-5 ids-px-5 ids-py-5">
      <img className="h-24 w-24" src={bookIllustration} alt={'Inget FMB-stöd'} />
      <p className="ids-body text-center">FMB-stödet finns enbart för koder som ingår i ICD-10-SE.</p>
    </div>
  ) : (
    <>
      <PanelHeader description="Diagnosspecifik information" />
      {isEmpty() ? (
        <div className="flex grow flex-col items-center gap-5 ids-px-5 ids-py-5">
          <img className="h-24 w-24" src={bookIllustration} alt={'Ingen diagnos vald'} />
          <p className="ids-body text-center">Ange minst en diagnos för att få FMB-stöd.</p>
        </div>
      ) : (
        <>
          <FMBPanelDiagnoses
            fmbDiagnosisCodes={fmbDiagnosisCodes}
            selectedDiagnosisCode={selectedDiagnosisCode}
            onDiagnosisSelect={onDiagnosisSelect}
          />
          {selectedDiagnosisCode && (
            <FMBPanelDiagnosisInfo fmbDiagnosisCodeInfo={selectedDiagnosisCode} hasSeveralDiagnoses={hasSeveralDiagnoses()} />
          )}
        </>
      )}
      <FMBPanelFooter />
    </>
  )
}

export default FMBPanel
