import WCDynamicLink from '../../../utils/WCDynamicLink'
import ErrorModalBase from './ErrorModalBase'
import type { ModalProps } from './errorUtils'

export const SIGN_CERTIFICATE_ERROR_TITLE = 'Signering misslyckades'

const SignCertificateError = ({ errorData }: ModalProps) => {
  return (
    <ErrorModalBase errorData={errorData} title={SIGN_CERTIFICATE_ERROR_TITLE}>
      <p>Intyget har inte signerats. Detta beror på ett tekniskt fel eller att signeringen avbrutits.</p>
      <p>
        Prova igen om en stund. Om problemet kvarstår, kontakta i första hand din lokala IT-avdelning och i andra hand{' '}
        <WCDynamicLink linkKey="ineraKundserviceAnmalFel" />.
      </p>
    </ErrorModalBase>
  )
}

export default SignCertificateError
