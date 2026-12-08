import { CustomButton } from '../../../components/Inputs/CustomButton'
import ModalBase from '../../../components/utils/Modal/ModalBase'

type PPCancelDialogProps = {
  open: boolean
  onStay: () => void
  onLeave: () => void
}

/**
 * The private practitioner pages' leave dialog, as the design draws it: a close X, "Ja, lämna sidan" secondary
 * first and "Nej, stanna kvar" primary second, so staying is the primary choice. On `ModalBase`, not `ConfirmModal`,
 * because `ConfirmModal` always puts its decline button first as secondary. The close X, Escape and a click on the
 * overlay stay, as "Nej, stanna kvar" does. Used by the steps' button row and by `/edit`.
 */
export function PPCancelDialog({ open, onStay, onLeave }: Readonly<PPCancelDialogProps>) {
  return (
    <ModalBase
      open={open}
      handleClose={onStay}
      enableCross
      title="Dina uppgifter sparas inte"
      content="Om du lämnar sidan sparas inte dina ändringar. Vill du avbryta?"
      buttons={
        <>
          <CustomButton buttonStyle="secondary" onClick={onLeave}>
            Ja, lämna sidan
          </CustomButton>
          <CustomButton buttonStyle="primary" onClick={onStay}>
            Nej, stanna kvar
          </CustomButton>
        </>
      }
    />
  )
}
