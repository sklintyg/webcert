import classnames from 'classnames'
import type { ReactNode } from 'react'
import React from 'react'
import { LinkButton } from '../../../styles'
import { CustomButton } from '../../Inputs/CustomButton'
import ModalBase from './ModalBase'

interface Props {
  text: string
  modalTitle: string
  className?: string
  children: ReactNode
  /** The dialog's close cross beside "Stäng". */
  enableCross?: boolean
  /** "Stäng" as the primary button, in place of the secondary one. */
  primaryButton?: boolean
}

const TextWithInfoModal = ({ text, modalTitle, children, className, enableCross, primaryButton }: Props) => {
  const [open, setOpen] = React.useState(false)

  const handleClickOpen = () => {
    setOpen(true)
  }

  const handleClose = () => {
    setOpen(false)
  }

  return (
    <>
      <LinkButton className={classnames('ids-link', className)} onClick={handleClickOpen}>
        {text}
      </LinkButton>
      <ModalBase
        open={open}
        handleClose={handleClose}
        title={modalTitle}
        content={children}
        enableCross={enableCross}
        buttons={<CustomButton onClick={handleClose} buttonStyle={primaryButton ? 'primary' : 'default'} text="Stäng" />}
      />
    </>
  )
}

export default TextWithInfoModal
