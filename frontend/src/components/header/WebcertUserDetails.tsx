import { Link } from 'react-router-dom'
import { useAppSelector } from '../../store/store'
import { getUserResourceLink } from '../../store/user/userSelectors'
import { ResourceLinkType } from '../../types'

/** A private practitioner's standing, by the user's resource links; any other user is `authorized`. */
export type PrivatePractitionerStatus = 'authorized' | 'notAuthorized' | 'notRegistered'

/** The avatar menu's entries for a private practitioner, each present only when it is shown. */
export type PrivatePractitionerEntries = {
  /** That the link to edit the practitioner's details is shown */
  editLink: boolean
}

/**
 * Which of a private practitioner's entries the avatar menu shows: the link to edit the details for an authorized practitioner
 * or one who is not, but never for one not registered. The status itself is on the avatar, in place of the unit.
 */
export function usePrivatePractitionerEntries(status: PrivatePractitionerStatus): PrivatePractitionerEntries {
  const editLink = useAppSelector(getUserResourceLink(ResourceLinkType.ACCESS_EDIT_PRIVATE_PRACTITIONER))

  return {
    editLink: !!editLink?.enabled && status !== 'notRegistered',
  }
}

type WebcertUserDetailsProps = {
  entries: PrivatePractitionerEntries
}

/** The avatar menu's entries for a private practitioner: the link to edit the details. */
export function WebcertUserDetails({ entries: { editLink } }: Readonly<WebcertUserDetailsProps>) {
  return (
    <>
      {editLink && (
        <Link className="ids-link ids-link--icon" to="/edit">
          <span className="ids-icon-edit ids-icon--text-start" aria-hidden="true" />
          <span>Ändra uppgifter</span>
        </Link>
      )}
    </>
  )
}
