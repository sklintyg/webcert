import type { IDSBadgeProps } from '../../../commonComponents'
import { IDSBadge } from '../../../commonComponents'

export type PatientStatusType = 'info' | 'observe' | 'protected_person' | 'deceased' | 'test_indicated'

interface PatientStatusBadge {
  type: NonNullable<IDSBadgeProps['type']>
  icon: string
}

/**
 * The IDS badge and icon each patient flag is shown as, on the patient view and the certificate
 * page alike. The test person is an attention badge, the other information flags info badges.
 */
export const patientStatusBadges: Record<PatientStatusType, PatientStatusBadge> = {
  deceased: { type: 'attention', icon: 'attention' },
  protected_person: { type: 'attention', icon: 'locked' },
  test_indicated: { type: 'attention', icon: 'information' },
  info: { type: 'info', icon: 'information' },
  observe: { type: 'info', icon: 'attention' },
}

interface Props {
  status: boolean
  title: string
  type: PatientStatusType
}

const PatientStatusNotification = ({ status, title, type }: Props) => {
  if (!status) return null

  const badge = patientStatusBadges[type]

  return (
    <IDSBadge type={badge.type} icon={badge.icon}>
      {title}
    </IDSBadge>
  )
}

export default PatientStatusNotification
