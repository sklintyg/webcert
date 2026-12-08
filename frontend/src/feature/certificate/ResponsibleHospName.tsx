import '@inera/ids-design/components/card/card.css'
import { useAppSelector } from '../../store/store'
import { getCertificateResourceLink, getIsUnsigned, getResponsibleHospName } from '../../store/certificate/certificateSelectors'
import { ResourceLinkType } from '../../types'
import { hasOriginDeepIntegration } from '../../store/user/userSelectors'

const ResponsibleHospName = () => {
  const isUnsigned = useAppSelector(getIsUnsigned())
  const responsibleHospName = useAppSelector(getResponsibleHospName)
  const signCertificateLink = useAppSelector(getCertificateResourceLink(ResourceLinkType.SIGN_CERTIFICATE))
  const originDeepIntegration = useAppSelector(hasOriginDeepIntegration)

  if (!isUnsigned || signCertificateLink || !originDeepIntegration) {
    return null
  }

  return (
    <div className="ids-card ids-mb-5 flex justify-end text-right">
      <div>
        <p className="ids-small font-bold">Ansvarig intygsutfärdare</p>
        <span className="ids-small">{!responsibleHospName ? 'Ej angivet' : responsibleHospName}</span>
      </div>
      <div className="ids-mx-2">
        <span className="ids-icon-user-large ids-icon--color-preset-1 text-[2rem]" aria-hidden="true" />
      </div>
    </div>
  )
}

export default ResponsibleHospName
