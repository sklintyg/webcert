import { IDSHeader1177AdminAvatarMobile } from '@inera/ids-react'
import { AvatarMenuEntries } from './WebcertHeaderAvatarEntries'
import type { Avatar } from './WebcertHeaderUser'
import { inactiveUnitClassName } from './WebcertHeaderUser'

type WebcertHeaderUserMobileProps = {
  avatar: Avatar
}

/** The header's mobile avatar, which IDS places in the nav: the avatar's name, and its unit and entries in its menu. */
export const WebcertHeaderUserMobile = ({ avatar }: Readonly<WebcertHeaderUserMobileProps>) => (
  <IDSHeader1177AdminAvatarMobile
    username={avatar.username}
    unit={avatar.unit}
    className={avatar.unitInactive ? inactiveUnitClassName : undefined}
  >
    <AvatarMenuEntries avatar={avatar} />
  </IDSHeader1177AdminAvatarMobile>
)
