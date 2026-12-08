import { useState } from 'react'
import { useDispatch } from 'react-redux'
import Checkbox from '../../../components/Inputs/Checkbox'
import InfoBox from '../../../components/utils/InfoBox'
import { ConfirmModal } from '../../../components/utils/Modal/ConfirmModal'
import { createNewCertificate } from '../../../store/certificate/certificateActions'
import type { Patient } from '../../../types'

interface Props {
  patient: Patient
  setOpen: (val: boolean) => void
  open: boolean
}

export const LuaenaConfirmModal = ({ patient, setOpen, open }: Props) => {
  const dispatch = useDispatch()
  const [disabled, setDisabled] = useState(true)

  return (
    <ConfirmModal
      modalTitle="Kontrollera att du använder dig av rätt läkarutlåtande"
      confirmButtonText="Gå vidare"
      disabled={false}
      confirmButtonDisabled={disabled}
      setOpen={setOpen}
      open={open}
      onConfirm={() => dispatch(createNewCertificate({ certificateType: 'luae_na', patientId: patient.personId.id }))}
    >
      <InfoBox type="observe">
        <p>Du är på väg att utfärda Läkarutlåtande för aktivitetsersättning vid nedsatt arbetsförmåga för</p>
        <strong>
          {patient.fullName} - {patient.personId.id}
        </strong>
      </InfoBox>
      <div className="flex flex-col gap-4">
        <p>Läkarutlåtande för aktivitetsersättning vid nedsatt arbetsförmåga är till för personer under 30 år.</p>
        <p>För personer över 30 år rekommenderar vi Läkarutlåtande för sjukersättning.</p>
        <p>Kontrollera en extra gång att du använder dig av rätt läkarutlåtande.</p>
        <Checkbox
          label="Jag är säker på att jag vill utfärda Läkarutlåtande för aktivitetsersättning vid nedsatt arbetsförmåga."
          onChange={(event) => {
            setDisabled(!event.currentTarget.checked)
          }}
        />
      </div>
    </ConfirmModal>
  )
}
