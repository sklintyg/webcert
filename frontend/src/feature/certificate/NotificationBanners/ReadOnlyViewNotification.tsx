import { useAppSelector } from '../../../store/store'
import { isEqual } from 'lodash-es'
import { getCertificateMetaData } from '../../../store/certificate/certificateSelectors'
import { getUser } from '../../../store/user/userSelectors'
import NotificationBannerBase from './NotificationBannerBase'

const ReadOnlyViewNotification = () => {
  const metadata = useAppSelector(getCertificateMetaData, isEqual)
  const user = useAppSelector(getUser)

  const shouldRender = (): boolean => {
    if (!metadata || !user) {
      return false
    }
    return metadata.careUnit.unitId !== user.loggedInCareUnit.unitId
  }

  if (!shouldRender()) return null

  return (
    <NotificationBannerBase type={'info'}>
      <p>
        Utfärdat på: {metadata?.careProvider.unitName} - {metadata?.careUnit.unitName}
      </p>
    </NotificationBannerBase>
  )
}

export default ReadOnlyViewNotification
