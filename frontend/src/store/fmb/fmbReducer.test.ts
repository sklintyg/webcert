import type { EnhancedStore } from '@reduxjs/toolkit'
import { fakeCertificate } from '../../faker'
import type { FMBDiagnosisCodeInfo, ValueDateRangeList, ValueDiagnosisList } from '../../types'
import { CertificateDataValueType } from '../../types'
import { resetCertificateState, updateCertificate } from '../certificate/certificateActions'
import { configureApplicationStore } from '../configureApplicationStore'
import {
  setDiagnosisListValue,
  setPatientId,
  setPeriodWarning,
  setSickLeavePeriodValue,
  updateFMBDiagnosisCodeInfo,
  updateFMBPanelActive,
} from './fmbActions'

const codeInfo: FMBDiagnosisCodeInfo = {
  icd10Code: 'F430',
  icd10Description: 'Akut stressreaktion',
  originalIcd10Code: 'F430',
  originalIcd10Description: 'Akut stressreaktion',
  index: 0,
}

const sickLeavePeriod: ValueDateRangeList = {
  type: CertificateDataValueType.DATE_RANGE_LIST,
  list: [{ type: CertificateDataValueType.DATE_RANGE, id: 'HELT_NEDSATT', from: '2026-09-24', to: '2026-12-18' }],
}

const diagnoses: ValueDiagnosisList = {
  type: CertificateDataValueType.DIAGNOSIS_LIST,
  list: [{ type: CertificateDataValueType.DIAGNOSIS, id: '1', code: 'F430', description: 'Akut stressreaktion', terminology: 'ICD_10_SE' }],
}

const fillFMBState = (store: EnhancedStore) => {
  store.dispatch(updateFMBPanelActive(true))
  store.dispatch(setPatientId('191212121212'))
  store.dispatch(setSickLeavePeriodValue(sickLeavePeriod))
  store.dispatch(setDiagnosisListValue(diagnoses))
  store.dispatch(updateFMBDiagnosisCodeInfo(codeInfo))
  store.dispatch(setPeriodWarning('warning'))
}

describe('fmbReducer', () => {
  let store: EnhancedStore

  beforeEach(() => {
    store = configureApplicationStore([])
  })

  it('clears the warning, codes, values and patient on resetCertificateState', () => {
    store.dispatch(updateCertificate(fakeCertificate({ metadata: { id: 'draft-1' } })))
    fillFMBState(store)

    store.dispatch(resetCertificateState())

    const fmb = store.getState().ui.uiFMB
    expect(fmb.sickLeavePeriodWarning).toBe('')
    expect(fmb.fmbDiagnosisCodeInfo).toEqual([])
    expect(fmb.sickLeavePeriodValue).toBeNull()
    expect(fmb.diagnosisListValue).toBeNull()
    expect(fmb.patientId).toBe('')
    expect(fmb.fmbPanelActive).toBe(false)
    expect(fmb.certificateId).toBe('')
  })

  it('clears the state and stores the new id when a certificate with another id is loaded', () => {
    store.dispatch(updateCertificate(fakeCertificate({ metadata: { id: 'draft-1' } })))
    fillFMBState(store)

    store.dispatch(updateCertificate(fakeCertificate({ metadata: { id: 'draft-2' } })))

    const fmb = store.getState().ui.uiFMB
    expect(fmb.sickLeavePeriodWarning).toBe('')
    expect(fmb.fmbDiagnosisCodeInfo).toEqual([])
    expect(fmb.sickLeavePeriodValue).toBeNull()
    expect(fmb.diagnosisListValue).toBeNull()
    expect(fmb.patientId).toBe('')
    expect(fmb.fmbPanelActive).toBe(false)
    expect(fmb.certificateId).toBe('draft-2')
  })

  it('keeps the warning when the same certificate is loaded again', () => {
    store.dispatch(updateCertificate(fakeCertificate({ metadata: { id: 'draft-1' } })))
    fillFMBState(store)

    store.dispatch(updateCertificate(fakeCertificate({ metadata: { id: 'draft-1' } })))

    const fmb = store.getState().ui.uiFMB
    expect(fmb.sickLeavePeriodWarning).toBe('warning')
    expect(fmb.fmbDiagnosisCodeInfo).toEqual([codeInfo])
  })
})
