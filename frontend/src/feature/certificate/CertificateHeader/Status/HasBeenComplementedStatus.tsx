import { Link } from 'react-router-dom'
import StatusWithIcon from '../../../../components/utils/StatusWithIcon'
import type { CertificateRelation } from '../../../../types'
import { CertificateStatus } from '../../../../types'

interface Props {
  relation: CertificateRelation | undefined
}

const HasBeenComplementedStatus = ({ relation }: Props) => {
  if (!relation) {
    return null
  }

  const getText = () => {
    const status = relation.status
    switch (status) {
      case CertificateStatus.UNSIGNED:
        return 'Det finns redan en påbörjad komplettering.'
      case CertificateStatus.SIGNED:
        return 'Intyget har kompletterats med ett annat intyg.'
    }
  }

  const getLink = () => {
    const status = relation.status
    switch (status) {
      case CertificateStatus.UNSIGNED:
        return 'Öppna utkastet.'
      case CertificateStatus.SIGNED:
        return 'Öppna intyget.'
      default:
        return ''
    }
  }

  return (
    <StatusWithIcon icon={'ErrorOutlineIcon'} additionalTextStyles={'text-error'}>
      {getText()}{' '}
      <Link className={'text-error'} to={`/certificate/${relation.certificateId}`}>
        {getLink()}
      </Link>
    </StatusWithIcon>
  )
}

export default HasBeenComplementedStatus
