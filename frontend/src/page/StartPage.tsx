import '@inera/ids-design/components/box-link/box-link.css'
import { IDSCard } from '../commonComponents/Card/Card'
import { WebcertFooter } from '../components/footer/WebcertFooter'
import WebcertHeader from '../components/header/WebcertHeader'
import { useAppSelector } from '../store/store'
import { selectIsLoadingConfig } from '../store/utils/utilsSelectors'

type LoginLinkProps = {
  href: string
  label: string
}

/**
 * A login choice as IDS's box link, in its CSS alone: the markup `IDSBoxLink` (IDS 9.6.1) renders, with a decorative arrow before
 * the label, placed by IDS's `ids-box-link--start-icon` as IDS places a start icon in its dropdown buttons.
 */
const LoginLink = ({ href, label }: Readonly<LoginLinkProps>) => (
  <div className="ids-box-link">
    <div className="ids-box-link__inner">
      <span className="ids-box-link__link">
        <a href={href}>
          <span className="ids-icon-arrow-right-small ids-icon--s ids-box-link--start-icon" aria-hidden="true" />
          {label}
        </a>
      </span>
    </div>
  </div>
)

export const StartPage = () => {
  const isLoadingConfig = useAppSelector(selectIsLoadingConfig)
  const sithsUrl = '/saml2/authenticate/sithsNormal'
  const elegUrl = '/saml2/authenticate/eleg'

  return (
    <div className="flex min-h-screen flex-col">
      <WebcertHeader variant="loggedOut" />
      {/* The header's skip link moves focus here */}
      <div id="content" tabIndex={-1} className="ids-bg-2 grow">
        {/* Figma 228:6787: the column at its size in the design, 620px, centred and shrinking on a narrower window; 150px below is
            no IDS spacing step. The icon, 40px over the centred heading, is IDS's user glyph at Figma's 60px in a 100px circle, in the
            form fields' hover surface, which is Figma's #E0E7EF in light and follows the mode; IDS's largest icon size is 24px. The
            login choices are in IDS's card, at the theme's own padding. */}
        <div className="wc-container ids-pt-25 pb-[9.375rem]">
          <div className="flex items-start justify-center">
            <div className="flex min-w-0 flex-[0_1_38.75rem] flex-col gap-8">
              <div className="flex flex-col items-center gap-10">
                <div className="flex h-[6.25rem] w-[6.25rem] items-center justify-center rounded-full bg-[color:var(--ids-color-form-background-hover)]">
                  <span className="ids-icon-user text-[3.75rem]" aria-hidden="true" data-testid="start-page-icon" />
                </div>
                <h1 className="ids-heading-l m-0 text-center">Välkommen till Webcert</h1>
              </div>
              <p className="ids-preamble m-0 text-center">
                Webcert används för att utfärda digitala intyg. Här får du också överblick över dina patienters intyg. Du kan se aktuell
                status, historik och händelser i intygen. Dessutom kan du hantera all ärendekommunikation med mottagaren, till exempel
                Försäkringskassan.
              </p>
              <IDSCard>
                <div className="flex flex-col gap-5">
                  <h2 className="ids-heading-s m-0">Välj hur du vill logga in</h2>
                  {isLoadingConfig ? (
                    <p className="ids-body m-0">Laddar inloggningsalternativ...</p>
                  ) : (
                    <div className="flex flex-col gap-3">
                      <LoginLink href={sithsUrl} label="SITHS-kort" />
                      <LoginLink href={elegUrl} label="BankID" />
                    </div>
                  )}
                </div>
              </IDSCard>
            </div>
          </div>
        </div>
      </div>
      <WebcertFooter />
    </div>
  )
}
