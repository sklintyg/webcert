import { useAppSelector } from '../../../store/store'
import { useEffect, useState } from 'react'
import { useDispatch } from 'react-redux'
import { CustomButton } from '../../../components/Inputs/CustomButton'
import ModalBase from '../../../components/utils/Modal/ModalBase'
import { createCertificateFromCandidateWithMessage } from '../../../store/certificate/certificateActions'
import { getModalData } from '../../../store/certificate/certificateSelectors'
import type { ModalData, ResourceLink } from '../../../types'
import { sanitizeText } from '../../../utils'

interface Props {
  resourceLink: ResourceLink | undefined
}

const CreateCertificateFromCandidateWithMessageModal = ({ resourceLink }: Props) => {
  const dispatch = useDispatch()
  const [open, setOpen] = useState(false)
  const [showButton, setShowButton] = useState(true)
  const [modalData, setModalData] = useState<ModalData>({ title: resourceLink?.name ?? '', message: resourceLink?.body ?? '' })
  const modal = useAppSelector(getModalData())

  const handleClose = () => {
    setOpen(false)
  }

  useEffect(() => {
    if (modal) {
      setShowButton(false)
      setModalData(modal)
    }
  }, [modal])

  useEffect(() => {
    if (resourceLink && resourceLink.enabled) {
      setOpen(true)
    }
  }, [resourceLink])

  if (!resourceLink) {
    return null
  }

  const handleConfirm = () => {
    if (showButton) {
      dispatch(createCertificateFromCandidateWithMessage())
    }
  }

  return (
    <ModalBase
      open={open}
      handleClose={handleClose}
      title={modalData.title}
      content={<div className={'ids-pb-4'} dangerouslySetInnerHTML={sanitizeText(modalData.message as string)}></div>}
      buttons={
        <>
          <CustomButton onClick={handleClose} buttonStyle="default" text={showButton ? 'Avbryt' : 'Stäng'} />
          {showButton && <CustomButton onClick={handleConfirm} buttonStyle={'primary'} text={'Visa'} />}
        </>
      }
    />
  )
}

export default CreateCertificateFromCandidateWithMessageModal
