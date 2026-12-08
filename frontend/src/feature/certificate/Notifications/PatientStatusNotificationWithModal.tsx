import type { ReactNode } from 'react'
import { IDSBadge } from '../../../commonComponents'
import TextWithInfoModal from '../../../components/utils/Modal/TextWithInfoModal'
import type { PatientStatusType } from './PatientStatusNotification'
import { patientStatusBadges } from './PatientStatusNotification'

interface Props {
  status: boolean
  title: string
  modalTitle: string
  type: PatientStatusType
  children: ReactNode
}

const PatientStatusNotificationWithModal = ({ status, title, modalTitle, type, children }: Props) => {
  if (!status) return null

  const badge = patientStatusBadges[type]

  return (
    <IDSBadge type={badge.type} icon={badge.icon}>
      <TextWithInfoModal text={title} modalTitle={modalTitle}>
        {children}
      </TextWithInfoModal>
    </IDSBadge>
  )
}

export default PatientStatusNotificationWithModal
