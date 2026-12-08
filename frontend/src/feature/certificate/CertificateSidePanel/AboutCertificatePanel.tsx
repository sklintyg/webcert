import { useId } from 'react'
import { useAppSelector } from '../../../store/store'
import { isEqual } from 'lodash-es'
import { HTML_LIST_CLASSES } from '../../../components/utils/htmlListClasses'
import { classNames } from '../../../commonComponents'
import { getCertificateMetaData } from '../../../store/certificate/certificateSelectors'
import TextWithDynamicLinks from '../../../utils/TextWithDynamicLinks'
import PanelHeader from './PanelHeader'

/**
 * The "Om intyget" tab: the body's 20 px side padding, the certificate's name at 16 bold beside its
 * type and version at 14 regular, the description at 14/20 with 16 px under each of its paragraphs.
 * The body scrolls below the heading, which stays in view as FMB's does; the scroller is focusable,
 * so a keyboard can scroll it, and a region named by the heading.
 */
const AboutCertificatePanel = () => {
  const certMetaData = useAppSelector(getCertificateMetaData, isEqual)
  const headingId = useId()

  return (
    <div className="flex min-h-0 grow flex-col">
      <PanelHeader id={headingId} description="Om intyget" />
      <section
        aria-labelledby={headingId}
        // A scroll container must be focusable for keyboard scrolling (axe: scrollable-region-focusable)
        tabIndex={0} // NOSONAR
        className="min-h-0 grow overflow-y-auto ids-px-5 ids-py-3"
      >
        <h3 className="ids-heading-xs">
          {certMetaData && (
            <>
              {certMetaData.name}
              <span className="ids-small ids-ml-2 uppercase">
                {certMetaData.typeName ? certMetaData.typeName : certMetaData.type} {certMetaData.typeVersion}
              </span>
            </>
          )}
        </h3>
        {certMetaData?.description && (
          <p className={classNames('ids-small ids-mt-3 whitespace-pre-line [&_p]:mb-4 [&_ul]:my-2', HTML_LIST_CLASSES)}>
            <TextWithDynamicLinks text={certMetaData.description} />
          </p>
        )}
      </section>
    </div>
  )
}

export default AboutCertificatePanel
