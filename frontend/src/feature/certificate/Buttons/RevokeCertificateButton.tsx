import { isEqual } from 'lodash-es'
import { useState } from 'react'
import { useDispatch } from 'react-redux'
import type { ButtonSize } from '../../../components/Inputs/CustomButton'
import ButtonWithConfirmModal from '../../../components/utils/Modal/ButtonWithConfirmModal'
import type { RevokeCertificateReason } from '../../../store/certificate/certificateActions'
import { revokeCertificate } from '../../../store/certificate/certificateActions'
import { getCertificateMetaData } from '../../../store/certificate/certificateSelectors'
import { useAppSelector } from '../../../store/store'
import { CertificateStatus } from '../../../types'
import { RevokeCertificateModalContent } from './RevokeCertificateModalContent'
import { RevokeDBAndDOIModalContent } from './RevokeDBAndDOIModalContent'

interface Props {
  name: string
  description: string
  enabled: boolean
  functionDisabled: boolean
  size?: ButtonSize
}

const RevokeCertificateButton = ({ name, description, enabled, functionDisabled, size }: Props) => {
  const [dispatchObject, setDispatchObject] = useState<null | RevokeCertificateReason>(null)
  const dispatch = useDispatch()
  const metadata = useAppSelector(getCertificateMetaData, isEqual)
  const isDodsbevis = metadata?.type === 'db'
  const isDodsorsaksIntyg = metadata?.type === 'doi'
  const [confirmButtonDisabled, setConfirmButtonDisabled] = useState(isDodsbevis || isDodsorsaksIntyg ? false : true)

  const handleRevokeForm = (obj: RevokeCertificateReason) => {
    setDispatchObject(obj)
    const disabledConfirmButton = handleDisabled(obj)

    setConfirmButtonDisabled(disabledConfirmButton)
  }

  const handleDispatch = () => {
    if (dispatchObject) {
      dispatch(revokeCertificate(dispatchObject))
    } else {
      dispatch(revokeCertificate({ reason: '', message: '', title: '' }))
    }
  }

  const handleDisabled = (dispatchObject: RevokeCertificateReason): boolean => {
    if (dispatchObject.message.length > 0 && dispatchObject.reason === 'ANNAT_ALLVARLIGT_FEL') {
      return false
    } else if (dispatchObject.reason === 'FEL_PATIENT') {
      return false
    }
    return true
  }

  return (
    <ButtonWithConfirmModal
      onClose={() => (isDodsbevis || isDodsorsaksIntyg ? setConfirmButtonDisabled(false) : setConfirmButtonDisabled(true))}
      confirmButtonDisabled={confirmButtonDisabled || functionDisabled}
      buttonStyle="secondary"
      name={name}
      disabled={!enabled}
      description={description}
      icon="trash-can"
      modalTitle={metadata?.status === CertificateStatus.LOCKED ? 'Makulera låst utkast' : 'Makulera intyg'}
      onConfirm={handleDispatch}
      confirmButtonText="Makulera"
      buttonTestId="revoke-certificate-button"
      size={size}
    >
      {isDodsbevis || isDodsorsaksIntyg ? (
        <RevokeDBAndDOIModalContent />
      ) : (
        <RevokeCertificateModalContent onChange={handleRevokeForm} type={metadata?.type} />
      )}
    </ButtonWithConfirmModal>
  )
}

export default RevokeCertificateButton
