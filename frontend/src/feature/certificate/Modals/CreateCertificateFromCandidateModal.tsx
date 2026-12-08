import React, { useEffect } from 'react'
import { useDispatch } from 'react-redux'
import { createCertificateFromCandidate } from '../../../store/certificate/certificateActions'
import { CustomButton } from '../../../components/Inputs/CustomButton'
import ModalBase from '../../../components/utils/Modal/ModalBase'
import { CopyIcon } from '../../../images'
import type { ResourceLink } from '../../../types'
import { sanitizeText } from '../../../utils'

interface Props {
  resourceLink: ResourceLink | undefined
}

const CreateCertificateFromCandidateModal = ({ resourceLink }: Props) => {
  const dispatch = useDispatch()
  const [open, setOpen] = React.useState(false)

  const handleClose = () => {
    setOpen(false)
  }

  useEffect(() => {
    if (resourceLink && resourceLink.enabled) {
      setOpen(true)
    }
  }, [resourceLink])

  if (!resourceLink) {
    return null
  }

  const handleConfirm = () => {
    dispatch(createCertificateFromCandidate())
  }

  return (
    <ModalBase
      open={open}
      handleClose={handleClose}
      title={resourceLink.title ?? resourceLink.name}
      content={<div className={'ids-pb-4'} dangerouslySetInnerHTML={sanitizeText(resourceLink.body as string)}></div>}
      buttons={
        <>
          <CustomButton onClick={handleClose} buttonStyle="default" text="Avbryt" />
          <CustomButton onClick={handleConfirm} buttonStyle={'primary'}>
            <CopyIcon className="ids-mr-1" />
            Kopiera
          </CustomButton>
        </>
      }
    />
  )
}

export default CreateCertificateFromCandidateModal
