import type { ReactNode } from 'react'
import { useCallback, useState } from 'react'
import { CustomButton } from '../../Inputs/CustomButton'
import type { ButtonSize } from '../../Inputs/CustomButton'
import ModalBase from './ModalBase'

interface Props {
  disabled: boolean
  name: string
  /** The trigger's IDS icon, as `CustomButton`'s `icon`. */
  icon?: string
  modalTitle: string
  onConfirm: () => void
  confirmButtonText: string
  buttonTestId?: string
  additionalConfirmButtonStyles?: string
  confirmButtonDisabled?: boolean
  declineButtonText?: string
  additionalButtonStyles?: string
  buttonStyle?: 'primary' | 'secondary' | 'success' | 'default'
  confirmButtonStyle?: 'primary' | 'secondary' | 'success' | 'default'
  description: string
  onClick?: () => void
  onClose?: () => void
  hideDeclineButton?: boolean
  hideConfirmButton?: boolean
  buttonClasses?: string
  /** The trigger's IDS button size, as `CustomButton`'s `size`; absent, `CustomButton`'s default. */
  size?: ButtonSize
  children: ReactNode
}

const ButtonWithConfirmModal = (props: Props) => {
  const [open, setOpen] = useState(false)

  const handleClickOpen = () => {
    setOpen(true)

    props.onClick?.()
  }

  const handleConfirm = () => {
    setOpen(false)
    props.onConfirm()
  }

  const handleClose = useCallback(() => {
    setOpen(false)

    props.onClose?.()
  }, [setOpen, props])

  return (
    <>
      <CustomButton
        tooltip={props.description}
        buttonStyle={props.buttonStyle ? props.buttonStyle : 'primary'}
        disabled={props.disabled}
        className={props.additionalButtonStyles}
        onClick={handleClickOpen}
        icon={props.icon}
        text={props.name}
        data-testid={props.buttonTestId}
        buttonClasses={props.buttonClasses}
        size={props.size}
      />
      <ModalBase
        open={open}
        handleClose={handleClose}
        title={props.modalTitle}
        content={props.children}
        buttons={
          <>
            {props.hideDeclineButton !== true && (
              <CustomButton
                onClick={handleClose}
                buttonStyle="default"
                text={props.declineButtonText ? props.declineButtonText : 'Avbryt'}
              />
            )}
            {props.hideConfirmButton !== true && (
              <CustomButton
                buttonStyle={props.confirmButtonStyle ? props.confirmButtonStyle : 'primary'}
                className={props.additionalConfirmButtonStyles}
                disabled={props.confirmButtonDisabled}
                onClick={handleConfirm}
                text={props.confirmButtonText}
              />
            )}
          </>
        }
      />
    </>
  )
}

export default ButtonWithConfirmModal
