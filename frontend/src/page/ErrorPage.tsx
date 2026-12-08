import { useEffect } from 'react'
import { useDispatch } from 'react-redux'
import { useLocation } from 'react-router-dom'
import DisplayError from '../components/error/DisplayError'
import type { ErrorRoute } from '../components/error/ErrorComponent'
import ErrorCopyText from '../components/error/ErrorCopyText'
import { WebcertFooter } from '../components/footer/WebcertFooter'
import WebcertHeader from '../components/header/WebcertHeader'
import { throwError } from '../store/error/errorActions'
import { ErrorCode, ErrorType } from '../store/error/errorReducer'
import './ErrorPage.css'

const ReasonParamErrorCodeMap = new Map<string, ErrorCode>([
  ['login.failed', ErrorCode.LOGIN_FAILED],
  ['login.hsaerror', ErrorCode.LOGIN_HSA_ERROR],
  ['login.medarbetaruppdrag', ErrorCode.LOGIN_MEDARBETARUPPDRAG_SAKNAS],
  ['auth-exception', ErrorCode.AUTHORIZATION_PROBLEM],
  ['auth-exception-sekretessmarkering', ErrorCode.AUTHORIZATION_PROBLEM_SEKRETESSMARKERING],
  ['auth-exception-subscription', ErrorCode.AUTHORIZATION_PROBLEM_SUBSCRIPTION],
  ['auth-exception-resource', ErrorCode.AUTHORIZATION_PROBLEM_RESOURCE],
  ['auth-exception-user-already-active', ErrorCode.AUTHORIZATION_USER_SESSION_ALREADY_ACTIVE],
  ['integration.nocontent', ErrorCode.INTEGRATION_NOCONTENT],
  ['unknown', ErrorCode.UNKNOWN_INTERNAL_PROBLEM],
  ['pu-problem', ErrorCode.UNKNOWN_INTERNAL_PROBLEM],
  ['missing-parameter', ErrorCode.UNKNOWN_INTERNAL_PROBLEM],
])

const ErrorPage = () => {
  const location = useLocation()
  const dispatch = useDispatch()
  let errorCode: string | undefined
  let errorId: string | undefined

  const excludeErrorId = [
    ErrorCode.AUTHORIZATION_PROBLEM_SEKRETESSMARKERING_ENHET,
    ErrorCode.TIMEOUT,
    ErrorCode.AUTHORIZATION_PROBLEM_SUBSCRIPTION,
  ]

  const shouldExcludeErrorId = () => {
    return excludeErrorId.some((code) => code.toString() === errorCode)
  }

  if (location.state) {
    const state = location.state as ErrorRoute
    errorCode = state.errorCode
    errorId = state.errorId
  }

  useEffect(() => {
    if (location.search) {
      const params = new URLSearchParams(location.search)
      const reason = params.get('reason') ?? ''
      const errorCode = ReasonParamErrorCodeMap.get(reason) as ErrorCode
      dispatch(throwError({ type: ErrorType.ROUTE, errorCode }))
    }
  }, [dispatch, location.search])

  // Figma 197:8621's message: centred on the alternative background, 20 px under the header, 16 px apart. The
  // illustration is a 64 px box holding IDS's warning glyph at 42 px, in the error colour.
  return (
    <div className="flex min-h-screen flex-col">
      <WebcertHeader variant="noUser" />
      {/* The header's skip link moves focus here */}
      <div id="content" tabIndex={-1} className="ids-bg-2 grow">
        <div className="ids-pt-5 flex flex-col items-center text-center">
          <div className="flex h-16 w-16 items-center justify-center">
            <span className="ids-icon-warning ids-icon--color-error wc-error-page-icon" aria-hidden="true" />
          </div>
          <div className="wc-error-page ids-text-max-width ids-mt-4">
            <DisplayError errorCode={errorCode} />
          </div>
          {!shouldExcludeErrorId() && errorId && <ErrorCopyText errorId={errorId} />}
        </div>
      </div>
      <WebcertFooter />
    </div>
  )
}

export default ErrorPage
