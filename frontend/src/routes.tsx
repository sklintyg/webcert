import { createRoutesFromChildren, Outlet, Route } from 'react-router-dom'
import ErrorComponent from './components/error/ErrorComponent'
import SubscriptionWarningModal from './feature/subscription/SubscriptionWarningModal'
import { useNavigateEffect } from './hooks/useNavigateEffect'
import { CertificateDraftsPage } from './page/CertificateDraftsPage'
import CertificatePage from './page/CertificatePage'
import { CreatePageWithRedirect } from './page/CreatePage'
import ErrorPage from './page/ErrorPage'
import { PPRegistrationDone } from './page/PPRegistration/PPRegistrationDone'
import { PPRegistraionEditWithRedirect } from './page/PPRegistration/PPRegistrationEdit'
import { PPRegistrationPreview } from './page/PPRegistration/PPRegistrationPreview'
import { PPRegistrationStart } from './page/PPRegistration/PPRegistrationStart'
import { PPRegistrationStep01 } from './page/PPRegistration/PPRegistrationStep01'
import { PPRegistrationStep02 } from './page/PPRegistration/PPRegistrationStep02'
import { PPRegistrationStep03 } from './page/PPRegistration/PPRegistrationStep03'
import { PPLayout } from './page/PPRegistration/components/PPLayout'
import { SearchPageWithRedirect } from './page/SearchPage'
import { SelectUnitPage } from './page/SelectUnitPage'
import { SignedCertificatesPage } from './page/SignedCertificatesPage'
import { StartPage } from './page/StartPage'
import { UnauthorizedPage } from './page/UnauthorizedPage'
import { UnhandledCertificatesPage } from './page/UnhandledCertificatesPage'
import { LoggedInUserRedirect } from './utils/LoggedInUserRedirect'
import { useAppDispatch } from './store/store'
import { throwError } from './store/error/errorActions'
import { createErrorRequest } from './store/error/errorCreator'
import { ErrorCode, ErrorType } from './store/error/errorReducer'
import { ErrorBoundary } from 'react-error-boundary'
import { ErrorMessage } from './components/ErrorMessage/ErrorMessage'

/**
 * Lazy, so the welcome page's mock users stay out of the scripts index.html loads (SR-7);
 * a static import brings them back, and SpaServingIT#theScriptsTheAppLoadsCarryNoMockUser fails.
 */
const loadWelcome = () => import('./page/Welcome').then(({ default: Component }) => ({ Component }))

function NavigateEffectWrapper() {
  useNavigateEffect()
  return (
    <>
      <ErrorComponent />
      <SubscriptionWarningModal />
      <Outlet />
    </>
  )
}

function ErrorBoundaryWrapper() {
  const dispatch = useAppDispatch()

  const onError = (error: Error) => {
    dispatch(
      throwError(
        createErrorRequest(ErrorType.ROUTE, ErrorCode.UNEXPECTED_ERROR, error.message, undefined, error.stack ? error.stack : undefined)
      )
    )
  }

  return <ErrorBoundary fallbackRender={ErrorMessage} onError={onError} />
}

export const routes = createRoutesFromChildren(
  <Route path="/" element={<NavigateEffectWrapper />} errorElement={<ErrorBoundaryWrapper />}>
    <Route
      index
      element={
        <LoggedInUserRedirect>
          <StartPage />
        </LoggedInUserRedirect>
      }
    />
    <Route path="certificate/:certificateId/sign/:error" element={<CertificatePage />} />
    <Route path="certificate/:certificateId/launch-unit-selection" element={<SelectUnitPage />} />
    <Route path="certificate/:certificateId" element={<CertificatePage />} />
    <Route path="certificate/:certificateId/questions" element={<CertificatePage />} />
    <Route path="welcome" lazy={loadWelcome} />
    <Route path="welcome.html" lazy={loadWelcome} />
    <Route path="error" element={<ErrorPage />} />
    <Route path="error.jsp" element={<ErrorPage />} />
    <Route path="create/:patientId?" element={<CreatePageWithRedirect />} />
    <Route path="search" element={<SearchPageWithRedirect />} />
    <Route path="list/draft" element={<CertificateDraftsPage />} />
    <Route path="list/certificate" element={<SignedCertificatesPage />} />
    <Route path="list/unhandledcertificates" element={<UnhandledCertificatesPage />} />
    <Route path="register" element={<PPLayout />}>
      <Route index element={<PPRegistrationStart />} />
      <Route path="step-1" element={<PPRegistrationStep01 />} />
      <Route path="step-2" element={<PPRegistrationStep02 />} />
      <Route path="step-3" element={<PPRegistrationStep03 />} />
      <Route path="preview" element={<PPRegistrationPreview />} />
    </Route>
    <Route path="register/done" element={<PPRegistrationDone />} />
    <Route path="edit" element={<PPRegistraionEditWithRedirect />} />
    <Route path="unauthorized" element={<UnauthorizedPage />} />
  </Route>
)
