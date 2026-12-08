import '@inera/ids-design/components/alert/alert.css'
import WCDynamicLink from '../../../utils/WCDynamicLink'
import { useAppSelector } from '../../../store/store'
import { isUnauthorizedPrivatePractitioner as selectIsUnauthorizedPrivatePractitioner } from '../../../store/user/userSelectors'
import { PPPage } from './PPPage'

/**
 * IDS's attention alert with its ribbon modifier: `ids-alert--ribbon` lays the icon out beside the text, as
 * the compact modifier does, at IDS's ribbon padding, 16 px on desktop and 8/12 px below 1024 px.
 * Not `InfoBox`, which adds a smaller legacy padding of its own, and not `IDSAlert`'s plain markup, which
 * needs a headline the design does not draw. It has no role, as `InfoBox` has none: a role would make it a
 * live region. IDS's glyph box is 24 px where the design draws 48 px, and IDS's bullet list keeps its own item
 * margin, bullet colour and indent.
 */
export function UnauthorizedStatusBox() {
  const isUnauthorizedPrivatePractitioner = useAppSelector(selectIsUnauthorizedPrivatePractitioner)

  if (!isUnauthorizedPrivatePractitioner) {
    return null
  }

  return (
    <PPPage>
      <div className="ids-alert ids-alert--attention ids-alert--ribbon ids-mb-4">
        <div className="ids-alert__content">
          <span className="ids-alert__content-icon" aria-hidden="true" />
          <div className="ids-alert__content-text">
            <p className="ids-mb-4">Du är inte behörig att använda Webcert. Det kan bero på att:</p>
            <ul className="ids-bullet-list">
              <li>Ditt konto är skapat och vi bearbetar din registrering.</li>
              <li>Du enligt Socialstyrelsens register för Hälso- och sjukvårdspersonal (HOSP) inte är legitimerad läkare.</li>
              <li>
                Inera AB av någon anledning har beslutat att stänga av dig från tjänsten. För mer information kontakta{' '}
                <WCDynamicLink linkKey={'ineraNationellaKundservice'} />
              </li>
            </ul>
          </div>
        </div>
      </div>
    </PPPage>
  )
}
