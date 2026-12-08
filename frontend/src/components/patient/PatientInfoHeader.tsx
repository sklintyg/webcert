import { IDSHeaderPatient } from '@inera/ids-react'
import { useDispatch } from 'react-redux'
import { useNavigate } from 'react-router-dom'
import { clearPatient } from '../../store/patient/patientActions'
import type { Patient } from '../../types'
import { CustomButton } from '../Inputs/CustomButton'
import PatientStatuses from '../notification/PatientStatuses'

interface Props {
  patient: Patient
}

/**
 * The patient view's patient header, IDS 9.6.1's `IDSHeaderPatient`. IDS shows the name in a
 * `<span>`, so the page's `<h1>`, visually hidden and first among the flags, is named by the same
 * name through `aria-label`, with no text of its own, so the name's text is on the page once.
 */
const PatientInfoHeader = ({ patient }: Props) => {
  const dispatch = useDispatch()
  const navigate = useNavigate()
  const name = patient.fullName || 'Namn okänt'

  const onSwitchPatient = () => {
    dispatch(clearPatient())
    navigate('/search')
  }

  return (
    <IDSHeaderPatient
      name={name}
      ssn={patient.personId.id}
      buttons={
        <CustomButton
          text="Byt patient"
          buttonStyle="secondary"
          size="s"
          onClick={onSwitchPatient}
          tooltip="Byt patient att skriva och söka intyg för."
          icon="swap-horizontal"
        />
      }
    >
      {/* heading-has-content: the heading's accessible name is its aria-label; its text is IDS's name span. */}
      {/* eslint-disable-next-line jsx-a11y/heading-has-content */}
      <h1 className="ids-sr-only" aria-label={name} />
      <PatientStatuses patient={patient} />
    </IDSHeaderPatient>
  )
}
export default PatientInfoHeader
