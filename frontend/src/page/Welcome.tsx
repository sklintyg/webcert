import { IDSGridColumn, IDSGridRow } from '@inera/ids-react'
import { useCallback, useEffect, useId, useState } from 'react'
import { useDispatch } from 'react-redux'
import { useNavigate } from 'react-router-dom'
import styled from 'styled-components'
import { IDSCard } from '../commonComponents'
import Checkbox from '../components/Inputs/Checkbox'
import { CustomButton } from '../components/Inputs/CustomButton'
import RadioButton from '../components/Inputs/RadioButton'
import TextArea from '../components/Inputs/TextArea'
import TextInput from '../components/Inputs/TextInput'
import { Accordion } from '../components/utils/Accordion'
import WelcomeCertificateTypes from '../components/welcome/WelcomeCertificateTypes'
import WelcomeDeepIntegration from '../components/welcome/WelcomeDeepIntegration'
import WelcomeIntegrationParameters from '../components/welcome/WelcomeIntegrationParameters'
import { WelcomeSegment } from '../components/welcome/WelcomeSegment'
import { WelcomeUsers } from '../components/welcome/WelcomeUsers'
import { useDeepCompareEffect } from '../hooks/useDeepCompareEffect'
import { useAppSelector } from '../store/store'
import { triggerFakeLogout } from '../store/user/userActions'
import { getConfig } from '../store/utils/utilsSelectors'
import { mockUserData, mockUserDataSit1 } from '../store/welcome/mockUserData'
import {
  clearWelcome,
  createNewCertificate,
  loginUser,
  populateFmb,
  updateCertificateId,
  updateCreateCertificate,
} from '../store/welcome/welcomeActions'
import type { JsonUser, MockUser } from '../store/welcome/welcomeReducer'
import {
  getAvailableCertificateTypes,
  getCertificateId,
  getCreateCertificate,
  getNavigateToCertificate,
} from '../store/welcome/welcomeSelectors'

// The profile in monospace on a surface set off from the card. The textarea sets the font and the background with
// selectors of two classes, the font as !important, so these take three. The surface follows dark mode. The size is the
// page's code size, set on its root.
const ProfileWrapper = styled.div`
  .ids-textarea .ids-textarea__textarea,
  .ids-textarea .ids-textarea__textarea:hover,
  .ids-textarea .ids-textarea__textarea:active,
  .ids-textarea .ids-textarea__textarea:focus-visible {
    background-color: var(--ids-color-surface-background-alternative);
  }

  .ids-textarea .ids-textarea__textarea {
    font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, 'Liberation Mono', monospace !important;
    font-size: var(--welcome-code-font-size);
    line-height: 1.6;
  }
`

// As QuestionAccordion.tsx's: accordion.css colours only an h1–h6 headline; the span label takes the same colour, and its
// hover colour while the toggle is hovered, so label and chevron match.
// Tailwind reads an underscore in an arbitrary value as a space, so the token's are escaped.
const labelClasses = String.raw`ids-heading-xs text-[color:var(--IDS-ACCORDION\_\_HEADLINE-COLOR)] group-hover:text-[color:var(--IDS-ACCORDION\_\_HEADLINE-HOVER-COLOR)]`

const certificateChoices = [
  { value: 'existing', label: 'Befintligt intyg' },
  { value: 'new', label: 'Skapa nytt utkast/intyg' },
] as const

type CertificateChoice = (typeof certificateChoices)[number]['value']

const Welcome = () => {
  const certificateId = useAppSelector(getCertificateId())
  const createCertificate = useAppSelector(getCreateCertificate())
  const config = useAppSelector(getConfig)
  const isSit1 = config.ppHost.includes('sit1')
  const availableUsers = isSit1 ? [...mockUserData, ...mockUserDataSit1] : mockUserData
  const navigateToCertificate = useAppSelector(getNavigateToCertificate())
  const certificateTypes = useAppSelector(getAvailableCertificateTypes())

  const [selectedUser, setSelectedUser] = useState(availableUsers[0])
  // "Fristående" starts ticked: a quick standalone login is the common case.
  const [jsonUser, setJsonUser] = useState({ ...availableUsers[0], origin: 'NORMAL', authenticationMethod: 'FAKE' } as JsonUser)
  const [existingCertificateId, setExistingCertificateId] = useState('')
  const [isCreateNewCertificate, setIsCreateNewCertificate] = useState(false)
  const [isFakeLogin, setFakeLogin] = useState(true)
  const [showDeepIntegrationParameters, setShowDeepIntegrationParameters] = useState(false)
  const [isOtherParametersExpanded, setIsOtherParametersExpanded] = useState(false)
  const [isHelpLinksExpanded, setIsHelpLinksExpanded] = useState(false)
  const formId = useId()

  // "Fristående" is the profile's origin, whichever way it was set: the box, or the profile edited.
  const isFreestanding = jsonUser.origin === 'NORMAL'
  // The login's one rule, for the button and the submit alike: a standalone login, a new draft or an id; and for a new
  // draft, the certificate types loaded, since it is created with one.
  const canLogin =
    (isFreestanding || isCreateNewCertificate || existingCertificateId.trim().length > 0) && !(isCreateNewCertificate && certificateTypes === null)

  const dispatch = useDispatch()
  const navigate = useNavigate()

  const performLogin = useCallback(() => {
    dispatch(loginUser(jsonUser))
  }, [dispatch, jsonUser])

  useDeepCompareEffect(() => {
    const updatedCreateCertificate = {
      ...createCertificate,
      personId: jsonUser.hsaId,
      unitId: jsonUser.enhetId,
    }
    dispatch(updateCreateCertificate(updatedCreateCertificate))
    dispatch(triggerFakeLogout())
  }, [createCertificate, dispatch, jsonUser.enhetId, jsonUser.hsaId])

  useEffect(() => {
    if (!certificateId) {
      return
    }

    if (!isFakeLogin) {
      window.open('/visa/intyg/' + certificateId, '_self')
    } else {
      performLogin()
    }
  }, [certificateId, dispatch, isFakeLogin, performLogin])

  useEffect(() => {
    if (!navigateToCertificate) {
      return
    }
    if (certificateId.length === 0) {
      // The start page's LoggedInUserRedirect picks the user's first page, as after a real login
      navigate('/')
      dispatch(clearWelcome())
    } else if (isFreestanding) {
      navigate(`/certificate/${certificateId}`)
      dispatch(clearWelcome())
    }
  }, [certificateId, dispatch, isFreestanding, navigate, navigateToCertificate])

  if (navigateToCertificate && !isFreestanding) {
    return <WelcomeDeepIntegration certificateId={certificateId} unitId={isFakeLogin ? jsonUser.enhetId : ''} />
  }

  const handleSelectUser = (selectedUser: MockUser) => {
    setSelectedUser(selectedUser)

    // The origin stays as the user set it, "Fristående" ticked or not.
    setJsonUser({ ...selectedUser, origin: jsonUser.origin, authenticationMethod: 'FAKE' })

    handleUpdateCreateCertificate(selectedUser.hsaId, selectedUser.enhetId)
  }

  const handleUpdateCreateCertificate = (hsaId: string, unitId: string) => {
    const updatedCreateCertificate = { ...createCertificate }
    updatedCreateCertificate.personId = hsaId
    updatedCreateCertificate.unitId = unitId
    dispatch(updateCreateCertificate(updatedCreateCertificate))
  }

  const handleLogin = (event: React.FormEvent) => {
    event.preventDefault()
    if (!canLogin) {
      return
    }
    if (isCreateNewCertificate) {
      dispatch(createNewCertificate(createCertificate))
    } else if (existingCertificateId.length > 0) {
      dispatch(updateCertificateId(existingCertificateId))
    } else {
      performLogin()
    }
  }

  const handleDeepIntegrationParametersCheckbox = (event: React.ChangeEvent<HTMLInputElement>) => {
    setShowDeepIntegrationParameters(event.target.checked)
    if (!event.target.checked) {
      setFakeLogin(true)
    }
  }

  const handleFreestandingOriginCheckbox = (event: React.ChangeEvent<HTMLInputElement>) => {
    if (event.target.checked) {
      setJsonUser({ ...selectedUser, origin: 'NORMAL', authenticationMethod: 'FAKE' })
    } else {
      setJsonUser({ ...selectedUser, origin: 'DJUPINTEGRATION', authenticationMethod: 'FAKE' })
    }
  }

  const handleUserChange = (event: React.ChangeEvent<HTMLTextAreaElement>) => {
    const jsonUser = JSON.parse(event.currentTarget.value)
    setJsonUser(jsonUser)
    handleUpdateCreateCertificate(jsonUser.hsaId, jsonUser.enhetId)
  }

  const dispatchPopulateFmb = () => {
    dispatch(populateFmb())
  }

  // The root: the page surface and text, so the page follows dark mode under its cards; and a 13 px code text, which has
  // no size token, as one custom property for the profile, the HSA-ids and the type codes.
  return (
    <div className="min-h-screen bg-[color:var(--ids-color-surface-background-default)] text-[color:var(--ids-color-surface-text-on-default)] [--welcome-code-font-size:0.8125rem]">
      <div className="mx-auto w-full max-w-[1440px] px-5 py-10">
        <h1 className="ids-heading-l ids-mb-5">Testinloggningar för Webcert</h1>
        {/* m: below IDS's 1024 px breakpoint the columns stack. */}
        <IDSGridRow>
          <IDSGridColumn cols="7" m="12">
            <div className="flex flex-col gap-6">
              <WelcomeUsers users={availableUsers} selectedUser={selectedUser} onSelect={handleSelectUser} />
              <form id={formId} className="flex flex-col gap-6" onSubmit={handleLogin}>
                <IDSCard>
                  <div className="flex flex-col gap-4">
                    <h2 className="ids-heading-m m-0">Intyg</h2>
                    <WelcomeSegment<CertificateChoice>
                      legend="Intyg"
                      options={certificateChoices}
                      value={isCreateNewCertificate ? 'new' : 'existing'}
                      onChange={(choice) => setIsCreateNewCertificate(choice === 'new')}
                    />
                    {isCreateNewCertificate ? (
                      <WelcomeCertificateTypes />
                    ) : (
                      <TextInput
                        label="Intygs-id"
                        value={existingCertificateId}
                        onChange={(e) => setExistingCertificateId(e.target.value)}
                        type="text"
                        placeholder="intygsid"
                        autoComplete="on"
                      />
                    )}
                  </div>
                </IDSCard>
                {showDeepIntegrationParameters && (
                  <IDSCard>
                    <div className="flex flex-col gap-4">
                      <h2 className="ids-heading-m m-0">Integrationsparametrar</h2>
                      <WelcomeIntegrationParameters />
                    </div>
                  </IDSCard>
                )}
              </form>
              {/* The accordions below the cards, ruled above and between, not in a card. */}
              <div className="border-0 border-t border-solid border-[color:var(--ids-color-surface-border-default)]">
                <Accordion
                  headline={<span className={labelClasses}>Övriga parametrar</span>}
                  expanded={isOtherParametersExpanded}
                  onExpandedChange={setIsOtherParametersExpanded}
                >
                  <CustomButton buttonStyle="secondary" type="button" onClick={dispatchPopulateFmb}>
                    Populera FMB
                  </CustomButton>
                </Accordion>
                <Accordion
                  headline={<span className={labelClasses}>Hjälplänkar</span>}
                  expanded={isHelpLinksExpanded}
                  onExpandedChange={setIsHelpLinksExpanded}
                >
                  <p>Nedan finns ett antal snabblänkar till hjälpfunktioner för utvecklings- och teständamål.</p>
                  <p>
                    <a href="https://webcert-devtest.intyg.nordicmedtest.se/version.jsp" target="_blank" rel="noreferrer">
                      Versions- och bygginformation
                    </a>
                  </p>
                  <p>
                    <a href="https://webcert-devtest.intyg.nordicmedtest.se/pubapp/apis/index.html" target="_blank" rel="noreferrer">
                      REST-endpoints
                    </a>
                  </p>
                  <p>
                    <a href="https://webcert-devtest.intyg.nordicmedtest.se/pubapp/simulator/index.html" target="_blank" rel="noreferrer">
                      Ärendeverktyget
                    </a>
                  </p>
                </Accordion>
              </div>
            </div>
          </IDSGridColumn>
          <IDSGridColumn cols="5" m="12">
            {/* The login options and "Logga in" first, reached without scrolling past "Intyg". Outside the form, as the page's
                state holds the options; "Logga in" is the form's by `form`, so Enter in "Intygs-id" logs in as the button does. */}
            <div className="flex flex-col gap-6">
              <IDSCard>
                <div className="flex flex-col gap-4">
                  <h2 className="ids-heading-m m-0">Inloggning</h2>
                  <div className="flex flex-wrap gap-x-8 gap-y-3">
                    <RadioButton
                      key={'fake'}
                      label={'Fake-inloggning'}
                      value={'fake'}
                      checked={isFakeLogin}
                      id={'fake'}
                      name={'loginMethod'}
                      onChange={() => setFakeLogin(true)}
                    />
                    <RadioButton
                      key={'siths'}
                      label={'SITHS-inloggning'}
                      value={'siths'}
                      checked={!isFakeLogin}
                      id={'siths'}
                      name={'loginMethod'}
                      onChange={() => setFakeLogin(false)}
                    />
                  </div>
                  <div className="flex flex-wrap gap-x-8 gap-y-3">
                    <Checkbox
                      id="isFreestanding"
                      label="Fristående"
                      checked={isFreestanding}
                      disabled={showDeepIntegrationParameters}
                      onChange={handleFreestandingOriginCheckbox}
                    />
                    <Checkbox
                      id="isDeepIntegration"
                      label="Integrationsparametrar"
                      checked={showDeepIntegrationParameters}
                      disabled={isFreestanding}
                      onChange={handleDeepIntegrationParametersCheckbox}
                    />
                  </div>
                  <CustomButton buttonStyle="primary" type="submit" form={formId} disabled={!canLogin}>
                    Logga in
                  </CustomButton>
                </div>
              </IDSCard>
              <IDSCard>
                <div className="flex flex-col gap-4">
                  <h2 id="welcome-profile-heading" className="ids-heading-m m-0">
                    Inloggningsprofil
                  </h2>
                  <ProfileWrapper>
                    <TextArea
                      aria-labelledby="welcome-profile-heading"
                      value={JSON.stringify(jsonUser, undefined, 4)}
                      rows={11}
                      spellCheck={false}
                      onChange={handleUserChange}
                    />
                  </ProfileWrapper>
                </div>
              </IDSCard>
            </div>
          </IDSGridColumn>
        </IDSGridRow>
      </div>
    </div>
  )
}

export default Welcome
