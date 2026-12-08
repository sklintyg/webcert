import { useEffect } from 'react'
import { shallowEqual } from 'react-redux'
import ListHeader from '../components/List/ListHeader'
import CommonLayout from '../components/commonLayout/CommonLayout'
import WebcertHeader from '../components/header/WebcertHeader'
import { ListContainer } from '../feature/list/ListContainer'
import { noQuestionImage } from '../images'
import { resetCertificateState, updateShouldRouteAfterDelete } from '../store/certificate/certificateActions'
import { getActiveListConfig, getHasUpdatedConfig, getIsLoadingListConfig, getListError } from '../store/list/listSelectors'
import { useAppDispatch, useAppSelector } from '../store/store'
import { getNumberOfQuestionsOnUnit } from '../store/user/userSelectors'
import { ListType, ResourceLinkType } from '../types'
import { ResourceAccess } from '../utils/ResourceAccess'

export function UnhandledCertificatesPage() {
  const dispatch = useAppDispatch()
  const config = useAppSelector(getActiveListConfig, shallowEqual)
  const isLoadingListConfig = useAppSelector(getIsLoadingListConfig)
  const nbrOfQuestionsOnUnit = useAppSelector(getNumberOfQuestionsOnUnit)
  const listError = useAppSelector(getListError)

  const hasUpdatedConfig = useAppSelector(getHasUpdatedConfig)

  useEffect(() => {
    dispatch(resetCertificateState())
    dispatch(updateShouldRouteAfterDelete(true))
  })

  return (
    <ResourceAccess linkType={ResourceLinkType.ACCESS_QUESTION_LIST}>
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
          type={ListType.UNHANDLED_CERTIFICATES}
          showMessageForEmptyList={!listError && nbrOfQuestionsOnUnit === 0}
          emptyListIcon={noQuestionImage}
        />
      </CommonLayout>
    </ResourceAccess>
  )
}
