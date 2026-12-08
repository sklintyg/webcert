import { useAppSelector } from '../../store/store'
import { getConfig } from '../../store/utils/utilsSelectors'
import Logout from '../../utils/Logout'
import WebcertHeaderUnit from './WebcertHeaderUnit'
import type { Avatar } from './WebcertHeaderUser'
import { WebcertUserDetails } from './WebcertUserDetails'

/**
 * Closes the avatar menu an entry is in, the avatar's or the mobile avatar's, through IDS's own toggle, that avatar's button,
 * and puts the focus on that button, so a dialog the entry opens gives the focus back to it. IDS closes the menu by itself only
 * for a link.
 */
const closeAvatarMenu = (entry: HTMLElement) => {
  const avatarButton = entry
    .closest('.ids-header-1177-admin-avatar, .ids-header-1177-admin-avatar-mobile')
    ?.querySelector<HTMLButtonElement>(
      '.ids-header-1177-admin-avatar__button[aria-expanded="true"], .ids-header-1177-admin-avatar-mobile__button[aria-expanded="true"]'
    )
  avatarButton?.click()
  avatarButton?.focus()
}

type AvatarMenuEntriesProps = {
  avatar: Avatar
}

/**
 * The avatar menu's entries: the unit's, the private practitioner's, the portal, and "Logga ut" below a divider. IDS renders the
 * avatar's and the mobile avatar's menus each from its own children, so both are given these.
 */
export const AvatarMenuEntries = ({
  avatar: { unitEntries, privatePractitionerEntries, privatePractitionerPortal },
}: Readonly<AvatarMenuEntriesProps>) => {
  const ppHost = useAppSelector((state) => getConfig(state).ppHost)

  const goToPrivatePractitionerPortal = (entry: HTMLElement) => {
    closeAvatarMenu(entry)
    window.open(`${ppHost}?from=${window.location.pathname}`, '_blank')
  }

  return (
    <>
      <WebcertHeaderUnit entries={unitEntries} closeMenu={closeAvatarMenu} />
      <WebcertUserDetails entries={privatePractitionerEntries} />
      {privatePractitionerPortal && (
        <button type="button" className="ids-link" onClick={(event) => goToPrivatePractitionerPortal(event.currentTarget)}>
          {privatePractitionerPortal.name}
        </button>
      )}
      {/* The divider is hidden when nothing is above or below it */}
      <hr className="first:hidden last:hidden" />
      <Logout />
    </>
  )
}
