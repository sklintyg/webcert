import { isEqual } from 'lodash-es'
import { useState } from 'react'
import { useBlocker, useNavigate } from 'react-router-dom'
import CommonLayout from '../../components/commonLayout/CommonLayout'
import WebcertHeader from '../../components/header/WebcertHeader'
import { CustomButton } from '../../components/Inputs/CustomButton'
import Spinner from '../../components/utils/Spinner'
import { useLogout } from '../../hooks/useLogout'
import { useGetPrivatePractitionerQuery, useUpdatePrivatePractitionerMutation } from '../../store/pp/ppApi'
import { resetEditForm as resetStep01Form, validateData as validateStep01Data } from '../../store/pp/ppStep01ReducerSlice'
import { resetEditForm as resetStep02Form, validateData as validateStep02Data } from '../../store/pp/ppStep02ReducerSlice'
import store, { useAppDispatch, useAppSelector } from '../../store/store'
import { ResourceLinkType } from '../../types'
import { ResourceAccess } from '../../utils/ResourceAccess'
import WCDynamicLink from '../../utils/WCDynamicLink'
import { AddressLookupStatusBox } from './components/AddressLookupStatusBox'
import { PPCancelDialog } from './components/PPCancelDialog'
import { PPFieldset } from './components/PPFieldset'
import { PPPage } from './components/PPPage'
import { PPStep01Fields } from './components/PPStep01/PPStep01Fields'
import { PPStep01Intro } from './components/PPStep01/PPStep01Intro'
import { PPStep02Fields } from './components/PPStep02/PPStep02Fields'
import { PPStep02Intro } from './components/PPStep02/PPStep02Intro'
import { PPStep03Fields } from './components/PPStep03/PPStep03Fields'
import { PPStep03Intro } from './components/PPStep03/PPStep03Intro'
import { StatusBox } from './components/StatusBox'
import { HOSPStatusBox } from './components/HOSPStatusBox'
import { UnauthorizedStatusBox } from './components/UnauthorizedStatusBox'
import { useFocusFirstInvalid } from './hooks/useFocusFirstInvalid'

function PPRegistrationEdit() {
  const dispatch = useAppDispatch()
  const navigate = useNavigate()
  const { isLoading } = useGetPrivatePractitionerQuery()
  const focusFirstInvalid = useFocusFirstInvalid()
  const [showCancelModal, setShowCancelModal] = useState(false)
  const { position, careUnitName, typeOfCare, healthcareServiceType, workplaceCode } = useAppSelector(
    (state) => state.ui.pp.step01.data,
    isEqual
  )
  const { phoneNumber, email, address, zipCode, city, county, municipality } = useAppSelector((state) => state.ui.pp.step02.data, isEqual)

  const [trigger, { isLoading: isLoadingRegistration, isError: isRegistrationError }] = useUpdatePrivatePractitionerMutation()
  const { logout } = useLogout()
  const changesStep01 = useAppSelector((state) => state.ui.pp.step01.hasUnsavedChanges)
  const changesStep02 = useAppSelector((state) => state.ui.pp.step02.hasUnsavedChanges)
  const hasUnsavedChanges = changesStep01 || changesStep02

  const blocker = useBlocker((rx) => {
    if (hasUnsavedChanges && rx.currentLocation.pathname !== rx.nextLocation.pathname) {
      setShowCancelModal(true)
      return true
    }
    return false
  })

  if (isLoading) {
    return <Spinner />
  }

  const stay = () => {
    setShowCancelModal(false)
    blocker.reset?.()
  }

  const leave = () => {
    setShowCancelModal(false)
    dispatch(resetStep01Form())
    dispatch(resetStep02Form())
    if (blocker.state === 'blocked') {
      blocker.proceed()
    }
  }

  return (
    <PPPage>
      <PPCancelDialog open={showCancelModal} onStay={stay} onLeave={leave} />

      <PPStep01Intro headingSize="s" />
      <PPFieldset>
        <PPStep01Fields />
      </PPFieldset>
      <PPStep02Intro headingSize="s" />
      <PPFieldset>
        <PPStep02Fields />
      </PPFieldset>
      {/* The address lookup's alert, when shown, stands 20 px under section 2's card, the card's own margin, and 20 px
          above "Socialstyrelsens uppgifter", as a heading stands under a card: its own 12 px margin collapses into this
          one. */}
      <AddressLookupStatusBox wrapperClassName="ids-mb-5" />
      <PPStep03Intro headingSize="s" />
      {/* The HOSP alert, when shown, stands 20 px above section 3's card, the edit page design's gap between a section's
          blocks: its own 12 px margin and this 8 px gap, since margins do not collapse in a flex column. */}
      <div className="flex flex-col gap-2">
        <HOSPStatusBox />
        <PPFieldset>
          <PPStep03Fields />
        </PPFieldset>
      </div>

      {/* The alerts stand 20 px above the button row, as the design draws the edit page: the last one's own 12 px margin
          collapses into this one, and the two stay 12 px apart. */}
      <div className="ids-mb-5">
        <StatusBox type="INFO">
          För att ändringarna ska visas i nya intyg som du skapar måste du spara och logga ut och sedan logga in i Webcert igen. Ändringarna
          kommer inte att visas på redan signerade intyg.
        </StatusBox>

        {isRegistrationError && (
          <StatusBox type="ERROR">
            Ett tekniskt fel har uppstått. Kontot kan inte sparas. Försök igen senare. Om problemet kvarstår, kontakta{' '}
            <WCDynamicLink linkKey={'ineraKundserviceAnmalFel'} />
          </StatusBox>
        )}
      </div>

      <div className="flex gap-3">
        <CustomButton buttonStyle="secondary" onClick={() => navigate('/')}>
          Avbryt
        </CustomButton>
        <CustomButton
          buttonStyle="primary"
          onClick={() => {
            if (isLoadingRegistration) {
              return null
            }

            dispatch(validateStep01Data())
            dispatch(validateStep02Data())
            const step01Errors = store.getState().ui.pp.step01.errors
            const step02Errors = store.getState().ui.pp.step02.errors

            if (Object.keys({ ...step01Errors, ...step02Errors }).length > 0) {
              focusFirstInvalid()
            } else {
              trigger({
                address,
                careUnitName,
                city,
                county,
                email,
                healthcareServiceType,
                municipality,
                phoneNumber,
                position,
                typeOfCare,
                workplaceCode,
                zipCode,
              })
                .unwrap()
                .then(() => logout())
                .catch(() => {
                  // Error is handled by isRegistrationError state
                })
            }
          }}
        >
          Spara och logga ut
        </CustomButton>
      </div>
    </PPPage>
  )
}

export function PPRegistraionEditWithRedirect() {
  return (
    <ResourceAccess linkType={ResourceLinkType.ACCESS_EDIT_PRIVATE_PRACTITIONER}>
      <CommonLayout header={<WebcertHeader />}>
        {/* The title, its preamble and the divider across the page, as the design draws the edit page and the start page
            writes its own; shown while the form loads, and above the not-authorized alert. */}
        <h1 className="ids-heading-l ids-mb-3">Ändra uppgifter</h1>
        <p className="ids-preamble">Här kan du se och administrera dina registrerade uppgifter för dig och din verksamhet.</p>
        <hr className="ids-divider ids-my-5" />
        <UnauthorizedStatusBox />
        <PPRegistrationEdit />
      </CommonLayout>
    </ResourceAccess>
  )
}
