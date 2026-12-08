import { useAppSelector } from '../../../store/store'
import { isEqual } from 'lodash-es'
import { getCertificateEvents, getCertificateMetaData } from '../../../store/certificate/certificateSelectors'
import CategoryTitle from '../Category/CategoryTitle'

// 54:4159's last card: IDS's brand top border (its card carries ids-card--border-top in Certificate.tsx),
// the heading with the calendar glyph and the signing date at its right, then the care unit's lines.
const UvCareUnitAddress = () => {
  const metadata = useAppSelector(getCertificateMetaData, isEqual)
  const signedCertificate = useAppSelector(getCertificateEvents, isEqual)
  const signedCertificateDate =
    metadata?.signed ??
    signedCertificate
      .filter((obj) => obj && obj.type === 'SIGNED')
      .sort((a, b) => b.timestamp.localeCompare(a.timestamp))
      .reduce((acc, obj) => (obj?.timestamp ? obj.timestamp : acc), '')

  if (!metadata) return null

  function formatDate(date: string) {
    const d = new Date(date)
    let month = '' + (d.getMonth() + 1)
    let day = '' + d.getDate()
    const year = d.getFullYear()

    if (month.length < 2) month = '0' + month
    if (day.length < 2) day = '0' + day

    return `${[year, month, day].join('-')}`
  }

  return (
    <>
      <div className="ids-card__border-top" />
      <div className="ids-mb-3 flex items-start justify-between">
        <CategoryTitle>Ovanstående uppgifter och bedömningar bekräftas</CategoryTitle>
        <div className="flex shrink-0 items-center">
          <span className="ids-icon-calendar ids-icon--m ids-mr-2" aria-hidden="true" />
          <p className="ids-body">{formatDate(signedCertificateDate)}</p>
        </div>
      </div>
      <h3 className="ids-heading-xs ids-mb-3">Namn och kontaktuppgifter till vårdenheten</h3>
      <div className="ids-body">
        <p className="ids-mt-0">{metadata?.issuedBy?.fullName}</p>
        <p className="ids-mt-0">{metadata.unit.unitName}</p>
        <p className="ids-mt-0">{metadata.unit.address}</p>
        <p className="ids-mt-0">
          {metadata.unit.zipCode} {metadata.unit.city}
        </p>
        <p className="ids-mt-0">{metadata.unit.phoneNumber}</p>
      </div>
    </>
  )
}

export default UvCareUnitAddress
