import { IDSHeader1177AdminAvatar } from '@inera/ids-react'
import { shallowEqual } from 'react-redux'
import ProtectedUserApprovalModal from '../../feature/certificate/Modals/ProtectedUserApprovalModal'
import { useAppSelector } from '../../store/store'
import { getUser, getUserResourceLink, isPrivatePractitioner } from '../../store/user/userSelectors'
import type { ResourceLink } from '../../types'
import { ResourceLinkType } from '../../types'
import { useLogout } from '../../hooks/useLogout'
import { AvatarMenuEntries } from './WebcertHeaderAvatarEntries'
import type { UnitEntries } from './WebcertHeaderUnit'
import { useUnitEntries } from './WebcertHeaderUnit'
import type { PrivatePractitionerEntries, PrivatePractitionerStatus } from './WebcertUserDetails'
import { usePrivatePractitionerEntries } from './WebcertUserDetails'

/** "Ej behörig" wins over "Ej registrerad" when both links are enabled. */
const getPrivatePractitionerStatus = (notAuthorizedLink?: ResourceLink, registerLink?: ResourceLink): PrivatePractitionerStatus => {
  if (notAuthorizedLink?.enabled) return 'notAuthorized'
  if (registerLink?.enabled) return 'notRegistered'
  return 'authorized'
}

/** The avatar's lines and its menu's entries, each entry present only when it is shown. */
export type Avatar = {
  username: string
  unit?: string
  /** That the unit line ends with a bold "(Inaktiv)": `inactiveUnitClassName` adds it, as IDS takes the line as text only */
  unitInactive: boolean
  unitEntries: UnitEntries
  privatePractitionerEntries: PrivatePractitionerEntries
  privatePractitionerPortal?: ResourceLink
  /** That the menu has an entry, so that the avatar has a menu */
  hasMenuEntry: boolean
}

const statusLabels: Record<PrivatePractitionerStatus, string | undefined> = {
  authorized: undefined,
  notAuthorized: 'Ej behörig',
  notRegistered: 'Ej registrerad',
}

/**
 * The class that ends an IDS avatar's unit line, the avatar's or the mobile avatar's, with a bold "(Inaktiv)" (`index.css`):
 * IDS takes the line as a string, which it also uses as the line's `title`, so the bold part cannot be in it.
 */
export const inactiveUnitClassName = 'wc-avatar--inactive-unit'

/**
 * The avatar of the logged-in user, the same for the avatar and the mobile avatar: name - role, and care giver - unit once a
 * unit is chosen, the care giver left out for a private practitioner and marked inactive for an inactive unit; a private
 * practitioner who is not authorized or not registered has the name alone and the status in place of the unit. Undefined
 * before the user is loaded.
 */
export function useAvatar(): Avatar | undefined {
  const user = useAppSelector(getUser, shallowEqual)
  const privatePractitioner = useAppSelector(isPrivatePractitioner)
  const privatePractitionerPortal = useAppSelector(getUserResourceLink(ResourceLinkType.PRIVATE_PRACTITIONER_PORTAL))
  const notAuthorizedLink = useAppSelector(getUserResourceLink(ResourceLinkType.NOT_AUTHORIZED_PRIVATE_PRACTITIONER))
  const registerLink = useAppSelector(getUserResourceLink(ResourceLinkType.ACCESS_REGISTER_PRIVATE_PRACTITIONER))
  const privatePractitionerStatus = getPrivatePractitionerStatus(notAuthorizedLink, registerLink)
  const unitEntries = useUnitEntries()
  const privatePractitionerEntries = usePrivatePractitionerEntries(privatePractitionerStatus)
  const { link: logoutLink } = useLogout()

  if (!user) return undefined

  const statusLabel = statusLabels[privatePractitionerStatus]
  const role = privatePractitioner ? 'Läkare' : user.role
  const username = statusLabel ? user.name : `${user.name} - ${role}`
  const unitLine = privatePractitioner
    ? user.loggedInUnit.unitName
    : `${user.loggedInCareProvider.unitName} - ${user.loggedInUnit.unitName}`
  const unit = statusLabel ?? (user.loggedInUnit.unitId ? unitLine : undefined)
  const unitInactive = !statusLabel && unitEntries.inactive
  // Each entry is present only when it is shown
  const hasMenuEntry = [
    unitEntries.changeUnitLink,
    unitEntries.inactive,
    privatePractitionerEntries.editLink,
    privatePractitionerPortal,
    logoutLink,
  ].some(Boolean)

  return { username, unit, unitInactive, unitEntries, privatePractitionerEntries, privatePractitionerPortal, hasMenuEntry }
}

type AvatarWithoutMenuProps = {
  username: string
  unit?: string
}

/**
 * The avatar for a user with no entry in its menu: IDS's avatar draws a button that opens its menu even when the menu is empty,
 * so this draws its name and unit with IDS's own classes, without the button, the chevron and the menu. Such a user, an
 * integrated one, uses Webcert on desktop only: the `--unresponsive` modifier keeps the desktop look at every width, and there
 * is no mobile avatar for it. An inactive unit has a menu entry, so it never shows here.
 */
const AvatarWithoutMenu = ({ username, unit }: Readonly<AvatarWithoutMenuProps>) => (
  <div className="ids-header-1177-admin-avatar ids-header-1177-admin-avatar--unresponsive">
    <div className="ids-header-1177-admin-avatar__menu-wrapper">
      <div className="ids-header-1177-admin-avatar__button cursor-default">
        <span className="ids-header-1177-admin-avatar__user-icon" aria-hidden="true" />
        <div className="ids-header-1177-admin-avatar__user">
          <div className="ids-header-1177-admin-avatar__name" title={username}>
            {username}
          </div>
          {unit && (
            <div className="ids-header-1177-admin-avatar__unit" title={unit}>
              {unit}
            </div>
          )}
        </div>
      </div>
    </div>
  </div>
)

type WebcertHeaderUserProps = {
  avatar: Avatar
  /** That the avatar has a menu; the header decides it for both avatars */
  hasMenu: boolean
}

/**
 * The header's avatar: the lines of `useAvatar`, and a menu with its entries; without a menu, as for an integrated user, the
 * avatar without a menu.
 */
const WebcertHeaderUser = ({ avatar, hasMenu }: Readonly<WebcertHeaderUserProps>) => {
  const user = useAppSelector(getUser, shallowEqual)
  const protectedUserApprovalKey = 'wc.vardperson.sekretess.approved'
  const showProtectedUserApprovalModal = user?.preferences?.[protectedUserApprovalKey] !== 'true' && !!user?.protectedPerson

  return (
    <>
      <ProtectedUserApprovalModal showModal={showProtectedUserApprovalModal} preferenceKey={protectedUserApprovalKey} />
      {hasMenu ? (
        <IDSHeader1177AdminAvatar
          username={avatar.username}
          unit={avatar.unit}
          className={avatar.unitInactive ? inactiveUnitClassName : undefined}
        >
          <AvatarMenuEntries avatar={avatar} />
        </IDSHeader1177AdminAvatar>
      ) : (
        <AvatarWithoutMenu username={avatar.username} unit={avatar.unit} />
      )}
    </>
  )
}

export default WebcertHeaderUser
