import { useEffect } from 'react'
import { shallowEqual } from 'react-redux'
import { ListContainer } from '../feature/list/ListContainer'
import {
  getActiveListConfig,
  getActiveListFilter,
  getHasUpdatedConfig,
  getIsLoadingList,
  getIsLoadingListConfig,
  getListTotalCount,
} from '../store/list/listSelectors'

import CommonLayout from '../components/commonLayout/CommonLayout'
import WebcertHeader from '../components/header/WebcertHeader'
import ListHeader from '../components/List/ListHeader'
import { isFilterDefault } from '../feature/list/listUtils'
import { noDraftsImage } from '../images'
import { resetCertificateState, updateShouldRouteAfterDelete } from '../store/certificate/certificateActions'
import { useAppDispatch, useAppSelector } from '../store/store'
import { ListType, ResourceLinkType } from '../types'
import { ResourceAccess } from '../utils/ResourceAccess'

export function SignedCertificatesPage() {
  const dispatch = useAppDispatch()
  const config = useAppSelector(getActiveListConfig, shallowEqual)
  const filter = useAppSelector(getActiveListFilter, shallowEqual)
  const isLoadingListConfig = useAppSelector(getIsLoadingListConfig)
  const isLoadingList = useAppSelector(getIsLoadingList)
  const totalCount = useAppSelector(getListTotalCount)
  const hasUpdatedConfig = useAppSelector(getHasUpdatedConfig)

  useEffect(() => {
    dispatch(resetCertificateState())
    dispatch(updateShouldRouteAfterDelete(true))
  })

  return (
    <ResourceAccess linkType={ResourceLinkType.ACCESS_SIGNED_CERTIFICATES_LIST}>
      <CommonLayout
        header={
          <>
            <WebcertHeader />
            {(!isLoadingListConfig || hasUpdatedConfig) && (
              <ListHeader
                title={config?.title ? config.title : ''}
                description={config?.description ? config.description : ''}
              />
            )}
          </>
        }
      >
        <ListContainer
          type={ListType.CERTIFICATES}
          showMessageForEmptyList={!isLoadingList && isFilterDefault(config?.filters, filter?.values) && totalCount === 0}
          emptyListIcon={noDraftsImage}
        />
      </CommonLayout>
    </ResourceAccess>
  )
}
