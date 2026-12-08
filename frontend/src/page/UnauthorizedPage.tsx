import WebcertHeader from '../components/header/WebcertHeader'
import CommonLayout from '../components/commonLayout/CommonLayout'
import { ResourceLinkType } from '../types'
import { ResourceAccess } from '../utils/ResourceAccess'
import { UnauthorizedStatusBox } from './PPRegistration/components/UnauthorizedStatusBox'

export function UnauthorizedPage() {
  return (
    <ResourceAccess linkType={ResourceLinkType.NOT_AUTHORIZED_PRIVATE_PRACTITIONER}>
      <CommonLayout header={<WebcertHeader />}>
        <h1 className="ids-heading-l ids-mb-3">Du är inte behörig att använda Webcert</h1>
        <UnauthorizedStatusBox />
      </CommonLayout>
    </ResourceAccess>
  )
}
