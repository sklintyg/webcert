import { IDSHeader1177AdminMenuMobile, IDSMobileMenu, IDSMobileMenuItem, IDSNotificationBadge } from '@inera/ids-react'
import { Link } from 'react-router-dom'
import { useHeaderTabs } from './WebcertHeaderNav'

/**
 * The header's mobile menu: IDS's menu button, and IDS's mobile menu with one item per page of `useHeaderTabs`, the same as the
 * nav, the current one active and the count as a notification badge inside the item's link. With no page there is no menu.
 */
export function WebcertHeaderMobileMenu() {
  const tabs = useHeaderTabs()

  if (tabs.length === 0) {
    return null
  }

  return (
    <IDSHeader1177AdminMenuMobile>
      <IDSMobileMenu>
        {tabs.map((tab) => (
          <IDSMobileMenuItem
            key={tab.url}
            active={tab.active}
            link={
              // IDS marks the item active by its look alone, so the link says it is the current page, as the nav's does
              <Link to={tab.url} onClick={tab.onClick} aria-current={tab.active ? 'page' : undefined}>
                {tab.title}
                {tab.count !== undefined && (
                  <IDSNotificationBadge type="info" className="ids-ml-2">
                    {tab.count}
                  </IDSNotificationBadge>
                )}
              </Link>
            }
          />
        ))}
      </IDSMobileMenu>
    </IDSHeader1177AdminMenuMobile>
  )
}
