import { useEffect, useState, useCallback } from 'react'
import styled from 'styled-components'
import type { ApiGenericError } from '../../../store/api/apiActions'
import { apiSilentGenericError } from '../../../store/api/apiActions'
import { useAppDispatch } from '../../../store/store'
import { getCertificateTypeInfoModal } from '../../../store/patient/patientThunks'
import type { CertificateTypeInfoModalData } from '../../../types'
import TextWithDynamicLinks from '../../../utils/TextWithDynamicLinks'
import { CustomButton } from '../../Inputs/CustomButton'
import ModalBase from './ModalBase'

const ModalContent = styled.div`
  white-space: pre-line;

  p + p {
    margin-top: 0.7em !important;
  }
`

interface Props {
  certificateType: string
  patientId: string
  open: boolean
  setOpen: (open: boolean) => void
}

// The thunk rejects with { error } when the request fails, and with { message, payload } when it is already pending.
const isApiGenericError = (value: unknown): value is ApiGenericError => typeof value === 'object' && value !== null && 'error' in value

export const CertificateTypeInfoModal = ({ certificateType, patientId, open, setOpen }: Props) => {
  const dispatch = useAppDispatch()
  const [modalData, setModalData] = useState<CertificateTypeInfoModalData | null>(null)
  const [loading, setLoading] = useState(false)

  const handleClose = useCallback(() => {
    setOpen(false)
    setModalData(null)
  }, [setOpen])

  useEffect(() => {
    if (open && !modalData) {
      setLoading(true)
      dispatch(getCertificateTypeInfoModal({ certificateType, patientId }))
        .unwrap()
        .then((data) => setModalData(data))
        .finally(() => {
          setLoading(false)
        })
        .catch((error: unknown) => {
          if (isApiGenericError(error)) {
            dispatch(apiSilentGenericError(error))
          }
        })
    }
  }, [open, certificateType, patientId, dispatch, modalData])

  if (!open) {
    return null
  }

  return (
    <ModalBase
      open={open}
      handleClose={handleClose}
      title={modalData?.title ?? 'Laddar...'}
      content={
        <ModalContent>
          {loading && <p>Laddar...</p>}
          {!loading && modalData && <TextWithDynamicLinks text={modalData.description} />}
        </ModalContent>
      }
      buttons={<CustomButton onClick={handleClose} buttonStyle="primary" text="Stäng" />}
    />
  )
}
