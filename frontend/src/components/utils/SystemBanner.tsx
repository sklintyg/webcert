import '@inera/ids-design/components/alert/alert.css'
import type { ReactNode } from 'react'
import { classNames } from '../../commonComponents/utils/classNames'
import type { Banner } from '../../types/utils'
import { sanitizeText } from '../../utils/sanitizeText'

interface Props {
  banner: Banner
  children?: ReactNode
}

const getVariant = (priority: string) => {
  if (priority === 'HOG') {
    return 'ids-alert--error'
  } else if (priority === 'MEDEL') {
    return 'ids-alert--attention'
  }
  return 'ids-alert--info'
}

/**
 * The system banner above the header: IDS 9.6.1's ribbon alert in CSS only, square and full width, as
 * Figma 280:9743 draws it, its variant by the banner's priority. Its content is in `.wc-container`, so
 * the text lines up with the header's. It has no role, as `InfoBox` has none: a role would make it a live
 * region that screen readers announce. The message is the backend's HTML; a link in it opens in a new
 * tab, with IDS 9.6.1's external-link glyph at the text's end, named so it says so.
 */
const SystemBanner = ({ banner }: Props) => {
  const modifyBannerContent = (content: string) => {
    let bannerContent = content
    bannerContent = bannerContent.replace(
      /<\/a>/g,
      '<span class="ids-icon-external-link-small ids-icon--text-end" role="img" aria-label="Länken öppnas i ny flik"></span></a>'
    )
    bannerContent = bannerContent.replace(/<a/g, '<a target="_blank"')
    return sanitizeText(bannerContent)
  }

  return (
    <div className={classNames('ids-alert', getVariant(banner.priority), 'ids-alert--ribbon', 'rounded-none')}>
      <div className="ids-alert__content wc-container">
        <span className="ids-alert__content-icon" aria-hidden="true" />
        <div className="ids-alert__content-text" dangerouslySetInnerHTML={modifyBannerContent(banner.message)} />
      </div>
    </div>
  )
}

export default SystemBanner
