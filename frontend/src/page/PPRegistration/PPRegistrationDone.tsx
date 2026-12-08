import CommonLayout from '../../components/commonLayout/CommonLayout'
import WebcertHeader from '../../components/header/WebcertHeader'
import { CustomButton } from '../../components/Inputs/CustomButton'
import { useLogout } from '../../hooks/useLogout'
import { PPPage } from './components/PPPage'
import { StatusBox } from './components/StatusBox'

export function PPRegistrationDone() {
  const { logout } = useLogout()

  return (
    <CommonLayout header={<WebcertHeader />}>
      <h1 className="ids-heading-l ids-mb-5">Skapa konto</h1>
      <PPPage>
        <h2 className="ids-heading-m ids-mb-3">Ditt konto är skapat</h2>
        {/* 20 px above "Till Webcert", as the design draws the done page: StatusBox's own 12 px margin collapses into this one. */}
        <div className="ids-mb-5">
          <StatusBox type="INFO">
            <p className="ids-mb-4">
              Om uppgifter avseende din läkarlegitimation har hämtats från Socialstyrelsen kan du logga in och börja använda Webcert.
            </p>
            <p className="ids-mb-4">
              Om uppgifter avseende din läkarlegitimation behöver hämtas från Socialstyrelsen får du ett mejl till din registrerade
              mejladress när du kan börja använda Webcert.
            </p>
            <p>
              De uppgifter du har lämnat om dig själv och din verksamhet i Webcert är sparade. Du kan ändra dessa när du vill genom att
              klicka på “Ändra uppgifter” i menyn.
            </p>
          </StatusBox>
        </div>
        <CustomButton buttonStyle="primary" onClick={() => logout()}>
          Till Webcert
        </CustomButton>
      </PPPage>
    </CommonLayout>
  )
}
