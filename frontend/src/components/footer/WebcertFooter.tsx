import { IDSFooter1177Admin, IDSLink, IDSMobileMenu, IDSMobileMenuItem } from '@inera/ids-react'
import { shallowEqual } from 'react-redux'
import { useAppSelector } from '../../store/store'
import { getDynamicLink } from '../../store/utils/utilsSelectors'
import ExternalLinkIcon from '../image/image/ExternalLinkIcon'
import { FooterCookiesModal } from './FooterCookiesModal'

/** The links file's keys of the footer's two link columns, in Figma 17:2079's order. */
const FIRST_COLUMN_LINK_KEYS = ['webcertManual', 'webcertInformationsyta']
const SECOND_COLUMN_LINK_KEYS = ['webcertTillganglighet', 'ineraSupportFooter']

const PERSONAL_DATA_LINK_KEY = 'ineraIntegritetspolicy'

const BRAND_LINK_KEY = 'ineraStartsida'

/** The keys among `linkKeys` that the store holds a link for, so that a row is rendered only around a link. */
const useLoadedLinkKeys = (linkKeys: string[]) =>
  useAppSelector((state) => linkKeys.filter((key) => getDynamicLink(key)(state)), shallowEqual)

type FooterLinkProps = {
  linkKey: string
  /**
   * `column`: IDS's footer link, with Figma's arrow before its text, which IDS does not draw. `subFooter`: IDS's sub-footer link,
   * colour preset 3 in the small size. `mobileLinks`: the same at the size IDS gives the button beside it in the mobile links, 1rem.
   * `mobileMenu`: the bare link, which IDS's mobile menu item styles.
   */
  variant: 'column' | 'subFooter' | 'mobileLinks' | 'mobileMenu'
}

/**
 * A link of the links file, opened as the file says, with the external-link icon at the end of its text, in a span with the text,
 * as IDS places an end icon. Nothing until the links have loaded.
 */
const FooterLink = ({ linkKey, variant }: Readonly<FooterLinkProps>) => {
  const link = useAppSelector(getDynamicLink(linkKey), shallowEqual)

  if (!link) {
    return null
  }

  const anchor = (
    <a href={link.url} target={link.target} rel="noreferrer">
      {variant === 'column' && <span className="ids-icon-arrow-right-small ids-icon--text-start" aria-hidden="true" />}
      <span>
        {link.text}
        <ExternalLinkIcon />
      </span>
    </a>
  )

  switch (variant) {
    case 'column':
      return <IDSLink footer>{anchor}</IDSLink>
    case 'subFooter':
      return (
        <IDSLink small colorPreset={3}>
          {anchor}
        </IDSLink>
      )
    case 'mobileLinks':
      return <IDSLink colorPreset={3}>{anchor}</IDSLink>
    case 'mobileMenu':
      return anchor
  }
}

const ColumnLinks = ({ linkKeys }: Readonly<{ linkKeys: string[] }>) => {
  const loadedKeys = useLoadedLinkKeys(linkKeys)

  return (
    <ul>
      {loadedKeys.map((key) => (
        <li key={key}>
          <FooterLink linkKey={key} variant="column" />
        </li>
      ))}
    </ul>
  )
}

const MobileMenu = () => {
  const loadedKeys = useLoadedLinkKeys([...FIRST_COLUMN_LINK_KEYS, ...SECOND_COLUMN_LINK_KEYS])

  return (
    <IDSMobileMenu>
      {loadedKeys.map((key) => (
        <IDSMobileMenuItem key={key} link={<FooterLink linkKey={key} variant="mobileMenu" />} />
      ))}
    </IDSMobileMenu>
  )
}

/** The sentence keeps its subject while the link is not in the store: "Inera AB" as plain text. */
const BrandText = () => {
  const hasBrandLink = useLoadedLinkKeys([BRAND_LINK_KEY]).length > 0

  return (
    <p>
      Webcert drivs av {hasBrandLink ? <FooterLink linkKey={BRAND_LINK_KEY} variant="subFooter" /> : 'Inera AB'} på uppdrag av Sveriges
      regioner.
    </p>
  )
}

/**
 * The start page's footer: IDS's 1177-admin footer as Figma 17:2079 draws it, without the dark-mode toggle, as the views are styled
 * for light mode alone. At 1023px and below IDS hides the link columns and the sub-footer's two sides and shows its mobile menu,
 * mobile links and mobile sub-footer instead, so each link is in both.
 */
export const WebcertFooter = () => (
  <IDSFooter1177Admin
    headline="Webcert"
    col1={<ColumnLinks linkKeys={FIRST_COLUMN_LINK_KEYS} />}
    col2={<ColumnLinks linkKeys={SECOND_COLUMN_LINK_KEYS} />}
    subFooterLeft={
      <>
        <FooterLink linkKey={PERSONAL_DATA_LINK_KEY} variant="subFooter" />
        <FooterCookiesModal className="ids-link--color-3 ids-link--small" />
      </>
    }
    subFooterRight={<BrandText />}
    mobileMenu={<MobileMenu />}
    mobileLinks={
      <>
        <FooterLink linkKey={PERSONAL_DATA_LINK_KEY} variant="mobileLinks" />
        <FooterCookiesModal className="ids-link--color-3" />
      </>
    }
    subFooterMobile={<BrandText />}
  >
    <p>
      Webcert används för att utfärda och hantera digitala intyg. Här får du överblick över dina patienters intyg, kan se aktuell
      status, historik och händelser i intygen samt skicka intygen digitalt till mottagaren.
    </p>
  </IDSFooter1177Admin>
)
