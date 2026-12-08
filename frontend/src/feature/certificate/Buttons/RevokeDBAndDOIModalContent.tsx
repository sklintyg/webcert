import '@inera/ids-design/components/alert/alert.css'
import { useAppSelector } from '../../../store/store'
import { isEqual } from 'lodash-es'
import { getCertificateMetaData, getIsLocked } from '../../../store/certificate/certificateSelectors'

export const RevokeDBAndDOIModalContent = () => {
  const locked = useAppSelector(getIsLocked)
  const metadata = useAppSelector(getCertificateMetaData, isEqual)
  const isDodsbevis = metadata?.type === 'db'
  const isDodsorsaksIntyg = metadata?.type === 'doi'

  return (
    <>
      {/* IDS's attention alert at its own size, as Figma 1363:17844 draws it, not InfoBox's smaller one. */}
      <div className="ids-alert ids-alert--attention ids-alert--compact">
        <div className="ids-alert__content">
          <span className="ids-alert__content-icon" aria-hidden="true" />
          <div className="ids-alert__content-text">
            {locked ? (
              <p>Om du behöver korrigera innehållet i utkastet, ska du istället kopiera utkastet och skapa ett nytt intyg.</p>
            ) : (
              <p>
                <span className="font-bold">Du ska endast makulera om intyget är utfärdat på fel person.</span> Om du behöver ändra
                innehållet i intyget ska du välja ”Avbryt” och därefter välja ”Ersätt”.
              </p>
            )}
          </div>
        </div>
      </div>
      {(isDodsbevis || isDodsorsaksIntyg) && locked ? (
        <p>Genom att trycka på "Makulera" makulerar du det låsta utkastet i Webcert. </p>
      ) : isDodsbevis ? (
        <>
          <p>För att makulera ett dödsbevis som är skickat på fel person måste du genomföra följande två steg:</p>
          <ol>
            <li>
              <b>Kontakta omedelbart Skatteverket</b> på telefon <b style={{ whiteSpace: 'nowrap' }}>010-574 94 89</b> för att begära att
              intyget makuleras. <br />
              <i>OBS! telefonnumret gäller endast för att makulera Dödsbevis, inga andra frågor.</i>
            </li>
            <li>Tryck på "Makulera" för att makulera dödsbeviset i Webcert.</li>
          </ol>
        </>
      ) : (
        <>
          <p>För att makulera ett dödsorsaksintyg som är skickat på fel person måste du genomföra följande två steg:</p>
          <ol>
            <li>
              Kontakta omedelbart Socialstyrelsen (Dödsorsaksproduktionen) på telefon <b style={{ whiteSpace: 'nowrap' }}>075-247 30 00</b>{' '}
              för att begära att intyget makuleras.
            </li>
            <li>Tryck på "Makulera" för att makulera dödsorsaksintyget i Webcert.</li>
          </ol>
        </>
      )}
    </>
  )
}
