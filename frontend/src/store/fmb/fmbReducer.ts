import { createReducer } from '@reduxjs/toolkit'
import type { FMBDiagnosisCodeInfo, ValueDateRangeList, ValueDiagnosisList } from '../../types'
import { sortByIndex } from '../../utils'
import { resetCertificateState, updateCertificate } from '../certificate/certificateActions'
import {
  removeFMBDiagnosisCodes,
  setDiagnosisListValue,
  setPatientId,
  setPeriodWarning,
  setSickLeavePeriodValue,
  updateFMBDiagnosisCodeInfo,
  updateFMBPanelActive,
} from './fmbActions'

interface FMBState {
  /** The certificate the state belongs to: a certificate with another id starts from the initial state. */
  certificateId: string
  fmbDiagnosisCodeInfo: FMBDiagnosisCodeInfo[]
  fmbPanelActive: boolean
  sickLeavePeriodWarning: string
  patientId: string
  sickLeavePeriodValue: ValueDateRangeList | null
  diagnosisListValue: ValueDiagnosisList | null
}

const initialState: FMBState = {
  certificateId: '',
  fmbDiagnosisCodeInfo: [],
  fmbPanelActive: false,
  sickLeavePeriodWarning: '',
  patientId: '',
  sickLeavePeriodValue: null,
  diagnosisListValue: null,
}

const fmbReducer = createReducer(initialState, (builder) =>
  builder
    .addCase(updateFMBDiagnosisCodeInfo, (state, action) => {
      if (!state.fmbDiagnosisCodeInfo.some((codeInfo) => codeInfo.originalIcd10Code === action.payload.originalIcd10Code)) {
        state.fmbDiagnosisCodeInfo.push(action.payload)
        state.fmbDiagnosisCodeInfo.sort(sortByIndex)
      }
    })
    .addCase(updateFMBPanelActive, (state, action) => {
      state.fmbPanelActive = action.payload
    })
    .addCase(removeFMBDiagnosisCodes, (state, action) => {
      const index = state.fmbDiagnosisCodeInfo.findIndex((value) => value.originalIcd10Code === action.payload.originalIcd10Code)
      if (index > -1) {
        state.fmbDiagnosisCodeInfo.splice(index, 1)
      }
    })
    .addCase(setPeriodWarning, (state, action) => {
      state.sickLeavePeriodWarning = action.payload
    })
    .addCase(setPatientId, (state, action) => {
      state.patientId = action.payload
    })
    .addCase(setSickLeavePeriodValue, (state, action) => {
      state.sickLeavePeriodValue = action.payload
    })
    .addCase(setDiagnosisListValue, (state, action) => {
      state.diagnosisListValue = action.payload
    })
    .addCase(resetCertificateState, () => initialState)
    .addCase(updateCertificate, (state, action) =>
      action.payload.metadata.id === state.certificateId ? state : { ...initialState, certificateId: action.payload.metadata.id }
    )
)

export default fmbReducer
