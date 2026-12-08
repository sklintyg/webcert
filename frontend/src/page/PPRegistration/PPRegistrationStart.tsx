import { useNavigate } from 'react-router-dom'
import { CustomButton } from '../../components/Inputs/CustomButton'
import { useLogout } from '../../hooks/useLogout'
import { PPPage } from './components/PPPage'
import illustrationDocument from './illustration-document.svg'
import illustrationIdCard from './illustration-id-card.svg'
import illustrationSign from './illustration-sign.svg'

/** The three steps the start page's design draws, each with its 64 × 64 illustration from that design. */
const steps = [
  {
    heading: 'Steg 1 - Lämna uppgifter',
    text: 'Du lämnar uppgifter om dig själv och din verksamhet. Uppgifterna behövs för att du ska kunna använda alla funktioner i Webcert.',
    illustration: illustrationDocument,
  },
  {
    heading: 'Steg 2 - Uppgifter verifieras',
    text: 'Din yrkeslegitimation verifieras automatiskt mot Socialstyrelsens register över legitimerad hälso- och sjukvårdspersonal (HOSP).',
    illustration: illustrationIdCard,
  },
  {
    heading: 'Steg 3 - börja använda Webcert',
    text: 'Efter godkänd verifiering mot Socialstyrelsens register över legitimerad hälso- och sjukvårdspersonal (HOSP) kan du börja använda Webcert.',
    illustration: illustrationSign,
  },
]

export function PPRegistrationStart() {
  const navigate = useNavigate()
  const { logout, link } = useLogout()

  if (!link) {
    return null
  }

  return (
    <div>
      <h1 className="ids-heading-l ids-mb-3">Skapa konto i Webcert</h1>
      <p className="ids-preamble ids-mb-9">
        Du har genomfört en beställning av abonnemang för Webcert i Ineras kundportal. Du som har eller är på väg att få en
        läkarlegitimation kan nu skapa ett konto i Webcert.
      </p>
      <p className="ids-preamble">
        Intyg som utfärdas med BankID är enbart den enskilde läkarens intyg och kan inte kopplas samman, överlåtas eller delas med någon
        organisation.
      </p>
      <hr className="ids-divider ids-my-5" />
      <PPPage>
        <div className="flex flex-col gap-5">
          <h2 className="ids-heading-m">Så fungerar det</h2>
          {steps.map(({ heading, text, illustration }) => (
            <div key={heading} className="flex items-center gap-5">
              <div className="flex flex-1 flex-col gap-3">
                <h3 className="ids-heading-s">{heading}</h3>
                <p className="ids-body">{text}</p>
              </div>
              <img src={illustration} alt="" className="h-16 w-16 shrink-0" />
            </div>
          ))}
        </div>
      </PPPage>
      <div className="ids-mt-5 flex gap-3">
        <CustomButton type="submit" onClick={logout}>
          Avbryt och logga ut
        </CustomButton>
        <CustomButton buttonStyle="primary" onClick={() => navigate('/register/step-1')}>
          Skapa konto
        </CustomButton>
      </div>
    </div>
  )
}
