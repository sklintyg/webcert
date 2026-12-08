import { useCallback, useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import styled from 'styled-components'
import { clearPatientError, getPatient } from '../../store/patient/patientActions'
import { getActivePatient } from '../../store/patient/patientSelectors'
import { useAppDispatch, useAppSelector } from '../../store/store'
import { isPersonIdValid, useKeyPress } from '../../utils'
import { CustomButton } from '../Inputs/CustomButton'
import PersonIdInput from '../Inputs/PersonIdInput'
import PatientSearchError from './PatientSearchError'

// The button sits on the field's bottom edge, beside the field under its label.
const FormWrapper = styled.div`
  display: flex;
  align-items: flex-end;
`

const PatientSearch = () => {
  const [patientId, setPatientId] = useState('')
  const patient = useAppSelector(getActivePatient)
  const dispatch = useAppDispatch()
  const enterPress = useKeyPress('Enter')
  const navigate = useNavigate()

  const onSubmit = useCallback(() => {
    dispatch(getPatient(patientId))
  }, [dispatch, patientId])

  useEffect(() => {
    if (enterPress && isPersonIdValid(patientId)) {
      onSubmit()
    }
  }, [enterPress, onSubmit, patientId])

  useEffect(() => {
    if (patient) {
      navigate(`/create/${encodeURIComponent(btoa(patientId))}`)
    }
  }, [patient, patientId, navigate])

  const onChange = (formattedPatientId: string) => {
    dispatch(clearPatientError())
    setPatientId(formattedPatientId)
    if (formattedPatientId.length === 0) {
      onFocus()
    }
  }

  const onFocus = () => {
    dispatch(clearPatientError())
  }

  return (
    <>
      <h1 className="ids-heading-m">Sök patient</h1>
      <FormWrapper className="ids-mt-5">
        {/* 418 px; the label on one line from md up, overhanging the field; 4 px under it for the focus outline. */}
        <PersonIdInput
          label="Patientens personnummer eller samordningsnummer"
          className="w-[418px] [&_.ids-label-wrapper]:mb-1 md:[&_label]:whitespace-nowrap"
          onFormattedChange={onChange}
          value={patientId}
          onFocus={onFocus}
          light
        />
        <CustomButton
          className="ids-ml-3"
          text="Sök"
          disabled={!isPersonIdValid(patientId)}
          buttonStyle="primary"
          onClick={onSubmit}
          tooltip="Gå vidare för att skapa eller söka efter intyg för patienten."
        />
      </FormWrapper>
      <PatientSearchError />
    </>
  )
}
export default PatientSearch
