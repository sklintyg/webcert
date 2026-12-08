import ExternalLinkIcon from '../image/image/ExternalLinkIcon'
import TextWithInfoModal from '../utils/Modal/TextWithInfoModal'

interface Props {
  className?: string
}

/**
 * The footer's "Hantering av kakor", a link-styled button that opens the dialog about cookies. Its content is Figma 28:691's: 16 px
 * between every block, heading or paragraph. The gap does it, so the dialog's own 0.25em between paragraphs is zeroed here, by a
 * selector that outranks the dialog's.
 */
export const FooterCookiesModal = ({ className }: Props) => (
  <TextWithInfoModal modalTitle="Om kakor (cookies)" text="Hantering av kakor" className={className} enableCross primaryButton>
    <div className="flex flex-col gap-4 [.ids-dialog_&>p+p]:mt-0">
      <p>
        Vi använder kakor (cookies) för att den här webbplatsen ska fungera på ett bra sätt för dig. Genom att logga in accepterar du vår
        användning av kakor.
      </p>
      <h3>Så här använder vi kakor</h3>
      <p>
        Den typ av kakor som används på den här webbplatsen kallas för sessionskakor. De lagras temporärt i din dators minne under tiden du
        är inne på webbplatsen. Sessionskakor sparar ingen personlig information om dig, och de försvinner när du stänger din webbläsare.
      </p>
      <p>
        I Webcert används sessionskakor för att du ska kunna navigera i tjänsten utan att behöva logga in på nytt varje gång du går till en
        ny sida. De används också för att de filterinställningar du gör ska finnas kvar under hela tiden du är inloggad. För att vara säker
        på att kakorna inte sparas i din dator efter avslutad session måste du stänga webbläsaren när du har loggat ut.
      </p>
      <h3>Undvika kakor</h3>
      <p>
        Vill du inte acceptera kakor kan din webbläsare ställas in så att du automatiskt nekar till lagring av kakor eller informeras varje
        gång en webbplats begär att få lagra en kaka. Genom webbläsaren kan också tidigare lagrade kakor raderas. Se webbläsarens hjälpsidor
        för mer information.
      </p>
      <p>Väljer du att inte acceptera kakor så kan du inte identifiera dig med e-legitimation i denna e-tjänst.</p>
      <p>
        Mer information om kakor kan du finna på{' '}
        <a href="https://pts.se/internet-och-telefoni/kakor-cookies/" target="_blank" rel="noreferrer">
          Kommunikationsmyndigheten PTS sida om{' '}
          <span className="whitespace-nowrap">
            kakor
            <ExternalLinkIcon />
          </span>
        </a>
      </p>
    </div>
  </TextWithInfoModal>
)
