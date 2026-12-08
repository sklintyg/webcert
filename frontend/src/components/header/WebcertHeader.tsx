import { IDSHeader1177Admin, IDSHeader1177AdminItem } from '@inera/ids-react'
import CareProviderModal from '../../feature/careProvider/CareProviderModal'
import AboutWebcertModalContent from '../../feature/certificate/Modals/AboutWebcertModalContent'
import { useAppSelector } from '../../store/store'
import { getLoggedInCareProvider, getUser, getUserResourceLink } from '../../store/user/userSelectors'
import { getConfig } from '../../store/utils/utilsSelectors'
import type { Banner } from '../../types'
import { ResourceLinkType } from '../../types'
import SystemBanners from '../notification/SystemBanners'
import TextWithInfoModal from '../utils/Modal/TextWithInfoModal'
import SystemBanner from '../utils/SystemBanner'
import { WebcertHeaderMobileMenu } from './WebcertHeaderMobileMenu'
import { WebcertHeaderNav } from './WebcertHeaderNav'
import WebcertHeaderUser, { useAvatar } from './WebcertHeaderUser'
import { WebcertHeaderUserMobile } from './WebcertHeaderUserMobile'

type WebcertHeaderProps = {
  /**
   * `user`, the default: the logged-in user's header. `noUser`: the logo, the brand and the system banners alone, with no unit
   * dialog, for the pages that show nothing of the session: the unit selection and the error page. `loggedOut`: `noUser` and the
   * link for creating an account as a private practitioner, for the start page.
   */
  variant?: 'user' | 'noUser' | 'loggedOut'
}

function WebcertHeader({ variant = 'user' }: Readonly<WebcertHeaderProps>) {
  const user = useAppSelector(getUser)
  const config = useAppSelector(getConfig)
  const loggedInCareProvider = useAppSelector(getLoggedInCareProvider)
  const careProviders = user?.careProviders
  const displayWarningNormalOriginBanner = useAppSelector(getUserResourceLink(ResourceLinkType.WARNING_NORMAL_ORIGIN))
  const avatar = useAvatar()
  const isUser = variant === 'user'
  // One rule for both avatars: none but in the user header; the avatar's menu and the mobile avatar only with a menu entry, so
  // a user with none, an integrated one who uses desktop only, gets the avatar without a menu and no mobile avatar
  const headerAvatar = isUser ? avatar : undefined
  const menuAvatar = headerAvatar?.hasMenuEntry ? headerAvatar : undefined

  const missingSubscription = () => {
    if (loggedInCareProvider?.unitId == null) {
      return false
    } else {
      return careProviders?.filter((careProvider) => loggedInCareProvider?.unitId === careProvider.id)[0].missingSubscription
    }
  }

  const subscriptionWarning: Banner = {
    message:
      'Abonnemang för Webcert saknas. Du har endast tillgång till Webcert för att läsa, skriva ut och makulera eventuella tidigare utfärdade intyg.',
    priority: 'MEDEL',
  }
  const warningNormalOrigin: Banner = {
    message:
      'Du har loggat in i fristående Webcert. Intyg som skapas här synkroniseras inte med journalsystemet. Om ditt journalsystem är integrerat med Webcert ska du skapa intyg via journalsystemet. Om ditt journalsystem saknar integration med Webcert kan du fortsätta här.',
    priority: 'MEDEL',
  }
  // The user's warnings speak of the current unit, so the headers without a user have none, whatever the session holds
  const banners: React.ReactNode[] = isUser
    ? [
        missingSubscription() && <SystemBanner key="system-banner-1" banner={subscriptionWarning} />,
        displayWarningNormalOriginBanner && <SystemBanner key="system-banner-2" banner={warningNormalOrigin} />,
      ].filter(Boolean)
    : []

  return (
    <>
      {/* The unit dialog is the session's: a standalone user without a unit would get it, with no close, over a page without a user */}
      {isUser && <CareProviderModal />}
      <SystemBanners />
      <IDSHeader1177Admin
        logo={
          // IDS draws the logo in CSS, so its name is text for screen readers only
          <span className="ids-header-1177-admin__logo-link cursor-default">
            <span className="ids-sr-only">1177</span>
          </span>
        }
        brandText="Webcert"
        skipToContentLink={<a href="#content">Till sidans huvudinnehåll</a>}
        items={
          <>
            {isUser && (
              <IDSHeader1177AdminItem icon="question" mobile>
                <TextWithInfoModal text="Om Webcert" modalTitle="Om Webcert" enableCross primaryButton>
                  <AboutWebcertModalContent />
                </TextWithInfoModal>
              </IDSHeader1177AdminItem>
            )}
            {variant === 'loggedOut' && (
              // On mobile IDS shows the item as its icon, and the link keeps its text as its name
              <IDSHeader1177AdminItem icon="user" mobile>
                <a href={config.ppHost}>Skapa konto som privatläkare</a>
              </IDSHeader1177AdminItem>
            )}
          </>
        }
        avatar={headerAvatar && <WebcertHeaderUser avatar={headerAvatar} hasMenu={menuAvatar !== undefined} />}
        // The pages are the user's: the headers without a user have no nav and no mobile menu, whatever the session's links
        mobileMenu={isUser ? <WebcertHeaderMobileMenu /> : undefined}
      >
        {isUser && <WebcertHeaderNav>{menuAvatar && <WebcertHeaderUserMobile avatar={menuAvatar} />}</WebcertHeaderNav>}
        {banners}
      </IDSHeader1177Admin>
    </>
  )
}

export default WebcertHeader
