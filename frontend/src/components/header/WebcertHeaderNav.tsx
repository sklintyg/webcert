import { IDSHeader1177AdminNav, IDSHeader1177AdminNavItem, IDSNotificationBadge } from '@inera/ids-react'
import type { ReactNode } from 'react'
import { Link, useLocation } from 'react-router-dom'
import { resetListState } from '../../store/list/listActions'
import { resetPatientState } from '../../store/patient/patientActions'
import { useAppDispatch, useAppSelector } from '../../store/store'
import { getUserResourceLinks, getUserStatistics, isCareAdministrator } from '../../store/user/userSelectors'
import { getUserTabs } from '../../utils/userTabsUtils'

/** A page the header's menus link to, as the nav and the mobile menu show it. */
type HeaderTab = {
  url: string
  title: string
  /** That the page, or one it covers, is the current one */
  active: boolean
  /** The unit's count for the page, present only when above 0 */
  count?: number
  /** Resets the patient and list state when the page is not the current one */
  onClick: () => void
}

/**
 * The pages the user's resource links give, in the order of their role, for both the nav and the mobile menu: the current one
 * active, and switching to another page resets the patient and list state.
 */
export function useHeaderTabs(): HeaderTab[] {
  const dispatch = useAppDispatch()
  const location = useLocation()
  const isCareAdmin = useAppSelector(isCareAdministrator)
  const links = useAppSelector(getUserResourceLinks)
  const userStatistics = useAppSelector(getUserStatistics)

  return getUserTabs(!!isCareAdmin, userStatistics, links).map((tab) => ({
    url: tab.url,
    title: tab.title,
    active: location.pathname === tab.url || tab.matchedUrls.some((url) => location.pathname.startsWith(url)),
    count: (tab.number ?? 0) > 0 ? tab.number : undefined,
    onClick: () => {
      if (location.pathname !== tab.url) {
        dispatch(resetPatientState())
        dispatch(resetListState())
      }
    },
  }))
}

type WebcertHeaderNavProps = {
  /** The mobile avatar, which IDS places in the nav */
  children?: ReactNode
}

/**
 * The header's nav: one item per page of `useHeaderTabs`, the current one active, and the count as a notification badge inside
 * the item's link; then the mobile avatar. With no page it is there for the mobile avatar alone, so on mobile only; with neither
 * there is no nav.
 */
export function WebcertHeaderNav({ children }: Readonly<WebcertHeaderNavProps>) {
  const tabs = useHeaderTabs()

  if (tabs.length === 0 && !children) {
    return null
  }

  return (
    <IDSHeader1177AdminNav mobileOnly={tabs.length === 0}>
      {tabs.map((tab) => (
        <IDSHeader1177AdminNavItem key={tab.url} active={tab.active}>
          <Link to={tab.url} onClick={tab.onClick}>
            {tab.title}
            {tab.count !== undefined && (
              <IDSNotificationBadge type="info" className="ids-ml-2">
                {tab.count}
              </IDSNotificationBadge>
            )}
          </Link>
        </IDSHeader1177AdminNavItem>
      ))}
      {children}
    </IDSHeader1177AdminNav>
  )
}
