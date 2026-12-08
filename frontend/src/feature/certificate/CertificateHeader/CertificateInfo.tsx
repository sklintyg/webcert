import { IDSHeaderPatient } from '@inera/ids-react'
import type { ReactNode } from 'react'
import type { CertificateMetadata } from '../../../types'
import PatientStatusNotifications from '../Notifications/PatientStatusNotifications'

type CertificateInfoProps = {
  certificateMetadata: CertificateMetadata
  buttons: ReactNode
}

/**
 * The certificate page's patient header. IDS's `name` slot carries the certificate name and `ssn` the patient line under
 * it (`stack`), as Figma draws them; the slot is a `span`, so the page's one level-1 heading is a visually hidden copy of
 * the name.
 *
 * Figma draws no person icon before the name, and the flags under the patient line, 10 px below it and in line with the
 * name. IDS 9.6.1 has no prop for either, so Webcert's classes override IDS's internal ones (`__id`, `__content`,
 * `__info`) on this header only; the patient view keeps IDS's layout. The flags row is `PatientStatusNotifications`' root
 * `div`, empty without a flag, so the gap above it applies only when it holds one (`:not(:empty)`: Firefox 115 lacks
 * `:has()`), and its badges' bottom margin, `PatientStatusNotifications`' `[&>*]:mb-2.5`, is cancelled here by the last
 * class, which goes when that margin does. The class string stays a JSX attribute string, because `\_\_` (Tailwind
 * reads `__` as spaces) loses its backslash in a JS string. Drop the classes when IDS gets a prop for the icon or the
 * flags' place, and recheck them on every IDS upgrade; the test fails if IDS renames an element.
 */
const CertificateInfo = ({ certificateMetadata, buttons }: CertificateInfoProps) => {
  const { name, patient } = certificateMetadata
  const previousPersonId = patient.previousPersonId ? ` fd. ${patient.previousPersonId.id}` : ''

  return (
    <IDSHeaderPatient
      data-testid="certificate-patient-header"
      className="wc-certificate-patient-header [&_.ids-header-patient\_\_id]:pl-0 [&_.ids-header-patient\_\_id]:before:hidden
        [&_.ids-header-patient\_\_content]:flex-col [&_.ids-header-patient\_\_info]:ml-0
        [&_.ids-header-patient\_\_info>div:not(:empty)]:mt-2.5 [&_.ids-header-patient\_\_info>div>*]:mb-0"
      stack
      name={name}
      ssn={`${patient.fullName}, ${patient.personId.id}${previousPersonId}`}
      buttons={buttons}
    >
      <h1 className="ids-sr-only">{name}</h1>
      <PatientStatusNotifications />
    </IDSHeaderPatient>
  )
}

export default CertificateInfo
