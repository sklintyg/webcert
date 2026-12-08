import { useAppSelector } from '../../../store/store'
import { useState } from 'react'
import Checkbox from '../../../components/Inputs/Checkbox'
import InfoBox from '../../../components/utils/InfoBox'
import { ConfirmModal } from '../../../components/utils/Modal/ConfirmModal'
import type { RootState } from '../../../store/reducer'
import { useDeleteCertificate } from '../hooks/useDeleteCertificate'

interface Props {
  certificateId: string
  setOpen: (val: boolean) => void
  open: boolean
}

export const LuaenaConfirmModalIntegrated = ({ certificateId, setOpen, open }: Props) => {
  const [disabled, setDisabled] = useState(true)
  const deleteCertificate = useDeleteCertificate(certificateId)
  const patient = useAppSelector((state: RootState) => state.ui.uiCertificate.certificate?.metadata.patient)

  if (!patient) {
    return null
  }

  return (
    <ConfirmModal
      modalTitle="Kontrollera att du använder dig av rätt läkarutlåtande"
      confirmButtonText="Gå vidare"
      declineButtonText="Radera"
      disabled={false}
      confirmButtonDisabled={disabled}
      setOpen={setOpen}
      open={open}
      onConfirm={() => null}
      onClose={deleteCertificate}
      closeOnBackdropClick={false}
    >
      <InfoBox type="observe">
        <p>Du är på väg att utfärda Läkarutlåtande för aktivitetsersättning vid nedsatt arbetsförmåga för</p>
        <p className="font-bold">
          {patient.fullName} - {patient.personId.id}
        </p>
      </InfoBox>
      <div className="flex flex-col gap-4">
        <p>Läkarutlåtande för aktivitetsersättning vid nedsatt arbetsförmåga är till för personer under 30 år.</p>
        <p>För personer över 30 år rekommenderar vi Läkarutlåtande för sjukersättning.</p>
        <p>Kontrollera en extra gång att du använder dig av rätt läkarutlåtande.</p>
        <p>Om du valt fel intyg välj Radera.</p>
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
