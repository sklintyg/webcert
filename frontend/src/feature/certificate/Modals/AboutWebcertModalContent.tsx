import { IDSLink } from '@inera/ids-react'
import { shallowEqual } from 'react-redux'
import ExternalLinkIcon from '../../../components/image/image/ExternalLinkIcon'
import { useAppSelector } from '../../../store/store'
import { getDynamicLink } from '../../../store/utils/utilsSelectors'
import WCDynamicLink from '../../../utils/WCDynamicLink'

type ArrowLinkProps = {
  linkKey: string
}

/**
 * A link of the links file on a line of its own: IDS's link with an arrow before its text, which IDS
 * does not draw, and the external-link icon after it, the footer's column link without the footer's colours. Nothing until the
 * links have loaded.
 */
const ArrowLink = ({ linkKey }: Readonly<ArrowLinkProps>) => {
  const link = useAppSelector(getDynamicLink(linkKey), shallowEqual)

  if (!link) {
    return null
  }

  // A flex line, so the paragraph is as tall as IDS's inline-flex link and not its line box with the link on the baseline
  return (
    <p className="flex">
      <IDSLink>
        <a href={link.url} target={link.target} rel="noreferrer">
          <span className="ids-icon-arrow-right-small ids-icon--text-start" aria-hidden="true" />
          <span>
            {link.text}
            <ExternalLinkIcon />
          </span>
        </a>
      </IDSLink>
    </p>
  )
}

/** The content of the header's "Om Webcert" dialog: two opening paragraphs and six sections. */
const AboutWebcertModalContent = () => {
  return (
    <div className="[&_h3]:pb-2 [&_h3]:pt-2 [&_p]:pb-2 [&_ul+p]:pt-1 [&_ul]:pb-2">
      <p className={'pt-4'}>
        Webcert är en tjänst som drivs av <WCDynamicLink linkKey={'ineraStartsida'} />.
      </p>
      <p>Webcert är utvecklat för senaste versionen av webbläsare Edge Chromium och Chrome.</p>

      <h3 className="ids-heading-xs">Användning av iText</h3>
      <p>
        För att kunna generera utskrifter av intygen använder sig Webcert av <WCDynamicLink linkKey={'iText7'} />. För mer information under
        vilka villkor iText7 får användas läs mer om AGPL 3.0 på <WCDynamicLink linkKey={'agpl3'} />. För Webcerts källkod och
        upphovsrättslicens, besök <WCDynamicLink linkKey={'github'} />.
      </p>

      <h3 className="ids-heading-xs">Tillgänglighetsredogörelse</h3>
      <ArrowLink linkKey="webcertTillganglighetsredogorelse" />

      <h3 className="ids-heading-xs">Behandling av personuppgifter</h3>
      <p>
        Inera behandlar personuppgifter som personuppgiftsansvarig för det egna bolagets verksamhet och i sin roll som personuppgiftsbiträde
        för regioner och kommuner. Inera värnar om den personliga integriteten och eftersträvar alltid en hög nivå av dataskydd.
      </p>
      <ArrowLink linkKey="ineraIntegritetspolicyOmHur" />

      <h3 className="ids-heading-xs">Användandet av kakor (cookies)</h3>
      <p>
        Webcert använder kakor (cookies) för att den här webbplatsen ska fungera på ett bra sätt för dig. Genom att logga in accepterar du
        vår användning av kakor.
      </p>
      <p>
        Webcert använder så kallade sessionskakor, som lagras temporärt i din dators minne under tiden du är inne på webbplatsen.
        Sessionskakor sparar ingen personlig information om dig och de försvinner när du stänger din webbläsare. Sessionskakor:
      </p>
      <ul>
        <li>säkerställer att du kan navigera i tjänsten utan att behöva logga in på nytt varje gång du går till en ny sida</li>
        <li>används för att de filtrerinställningar du gör finns kvar under tiden du är inloggad.</li>
      </ul>
      <p>
        För att vara säker på att kakorna inte sparas i din dator efter avslutad session måste du stänga webbläsaren när du har loggat ut.
      </p>
      <p>
        Om du inte accepterar användningen av kakor kan du ställa in din webbläsare så att kakor blockeras. Väljer du att inte acceptera
        kakor kan du inte identifiera dig med e-legitimation i denna e-tjänst.
      </p>
      <ArrowLink linkKey="ptsCookiesLasOm" />

      <h3 className="ids-heading-xs">Kontakt och support</h3>
      <p>
        Tekniska frågor och frågor om användning av Webcert hanteras i första hand av din lokala IT- och supportorganisation. Vid frågor
        gällande inloggning och signering med e-legitimation kontakta din lokala IT- och supportorganisation alternativt din leverantör av
        e-legitimation.
      </p>
      <p>
        Om din lokala support inte kan besvara din fråga ska de i sin tur kontakta <WCDynamicLink linkKey={'ineraSupportFooter'} />.
      </p>
      <p>
        Har du som användare synpunkter på tjänsten kan du kontakta <WCDynamicLink linkKey={'ineraSupportFooter'} />.
      </p>

      <h3 className="ids-heading-xs">Läs mer om Webcert</h3>
      <ArrowLink linkKey="webcertManual" />
      <ArrowLink linkKey="webcertInformationsyta" />
    </div>
  )
}

export default AboutWebcertModalContent
