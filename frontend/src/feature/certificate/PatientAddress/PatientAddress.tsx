import { getByType } from '@frontend/utils'
import { debounce, isEqual } from 'lodash-es'
import { useRef, useState } from 'react'
import { useDispatch } from 'react-redux'
import styled from 'styled-components'
import TextArea from '../../../components/Inputs/TextArea'
import QuestionValidationTexts from '../../../components/Validation/QuestionValidationTexts'
import MandatoryIcon from '../../../components/utils/MandatoryIcon'
import { updateCertificatePatient } from '../../../store/certificate/certificateActions'
import {
  getCertificateResourceLinks,
  getIsEditable,
  getIsLocked,
  getPatient,
  getPatientValidationErrors,
  getShowValidationErrors,
} from '../../../store/certificate/certificateSelectors'
import { useAppSelector } from '../../../store/store'
import type { Patient } from '../../../types'
import { ResourceLinkType } from '../../../types'
import { getValidationErrors } from '../../../utils'
import CategoryHeader from '../Category/CategoryHeader'
import CategoryTitle from '../Category/CategoryTitle'
import QuestionWrapper from '../Question/QuestionWrapper'

const PATIENT_STREET_FIELD = 'grunddata.patient.postadress'
const PATIENT_ZIP_CODE_FIELD = 'grunddata.patient.postnummer'
const PATIENT_CITY_FIELD = 'grunddata.patient.postort'
const PATIENT_ADDRESS_CATEGORY_TITLE_ID = 'patientensadress'
const PATIENT_ADDRESS_CATEGORY_TITLE = 'Patientens adressuppgifter'

// The label column is as wide as its widest label with its star, and the input takes the rest. From Tailwind's lg
// screen, 940px, the rest holds the widest field in full (the care unit's phone field, 15em; the patient's city,
// 20em); below it each label stands above its input instead.
// The gaps are the form's 15px (0.9375rem) grid gap, as every field grid of the draft form has it: label to input and
// row to row in two columns; stacked, a label sits 8px above its input and each later pair's 7px margin keeps pairs 15px apart.
const Wrapper = styled.div`
  display: grid;
  grid-template-columns: minmax(0, 1fr);
  row-gap: var(--ids-8);
  align-items: center;

  & > :nth-child(2n + 3) {
    margin-top: 0.4375rem;
  }

  @media (min-width: 940px) {
    grid-template-columns: max-content minmax(0, 1fr);
    gap: 0.9375rem;

    & > :nth-child(2n + 3) {
      margin-top: 0;
    }
  }
`

const ZipCodeInput = styled.input.attrs({
  type: 'text',
  size: 6,
  maxLength: 6,
})`
  max-width: 6.5em;
`

const CityInput = styled.input.attrs({
  type: 'text',
  size: 30,
  maxLength: 30,
})`
  max-width: 20em;
`

const InputWrapper = styled.div`
  line-height: 0;
`

const PatientAddress = () => {
  const isShowValidationError = useAppSelector(getShowValidationErrors)
  const validationErrors = useAppSelector(getPatientValidationErrors(), isEqual)
  const patient = useAppSelector(getPatient, isEqual)
  const resourceLinks = useAppSelector(getCertificateResourceLinks, isEqual)
  const disabled = useAppSelector(getIsLocked)
  const displayPatientAddressInCertificate =
    getByType(resourceLinks, ResourceLinkType.DISPLAY_PATIENT_ADDRESS_IN_CERTIFICATE)?.enabled ?? false
  const editable =
    useAppSelector(getIsEditable) &&
    resourceLinks.some((link) => link.type === ResourceLinkType.DISPLAY_PATIENT_ADDRESS_IN_CERTIFICATE) &&
    displayPatientAddressInCertificate

  // An address the user may not change is read-only, not disabled: IDS draws a disabled field in pale grey italics,
  // too faint to read, and a read-only one in the body text's colour. A locked draft stays disabled, as all its fields are.
  const [patientInfo, setPatientInfo] = useState<Patient>(patient as Patient)

  const dispatch = useDispatch()

  const streetValidationErrors = getValidationErrors(validationErrors, PATIENT_STREET_FIELD)
  const zipCodeValidationErrors = getValidationErrors(validationErrors, PATIENT_ZIP_CODE_FIELD)
  const cityValidationErrors = getValidationErrors(validationErrors, PATIENT_CITY_FIELD)

  const dispatchEditDraft = useRef(
    debounce((state: Patient) => {
      dispatch(updateCertificatePatient(state))
    }, 1000)
  ).current

  if (!patient) {
    return null
  }

  const handleChange = (event: React.ChangeEvent<HTMLTextAreaElement | HTMLInputElement>) => {
    const { name, value } = event.target
    const updatedPatient = { ...patientInfo, [name]: value } as Patient

    setPatientInfo(updatedPatient)
    dispatchEditDraft(updatedPatient)
  }

  const handleNumericChange = (event: React.ChangeEvent<HTMLTextAreaElement | HTMLInputElement>) => {
    const value = event.target.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1')
    let updatedPatient = { ...patientInfo, [event.target.name]: value }

    if (event.target.name === 'zipCode' && value.length > 3) {
      const zipValue = [value.split('').slice(0, 3), ' ', value.split('').slice(3, 5)].flat().join('')
      updatedPatient = { ...patientInfo, [event.target.name]: zipValue }
    }

    setPatientInfo(updatedPatient)
    dispatchEditDraft(updatedPatient)
  }

  return (
    <>
      <CategoryHeader>
        <CategoryTitle titleId={PATIENT_ADDRESS_CATEGORY_TITLE_ID}>{PATIENT_ADDRESS_CATEGORY_TITLE}</CategoryTitle>
      </CategoryHeader>
      <QuestionWrapper>
        <Wrapper>
          {/* each label's cell is one row that does not wrap, its star then the label, so the label is shown whole and never drops under the star */}
          <div className="flex whitespace-nowrap">
            {!disabled && !patientInfo.street && <MandatoryIcon />}
            <label htmlFor="patientAddress">Postadress</label>
          </div>
          <InputWrapper>
            <TextArea
              hasValidationError={isShowValidationError && (!patientInfo.street || streetValidationErrors.length > 0)}
              disabled={disabled}
              readOnly={!editable}
              onChange={handleChange}
              name="street"
              value={patientInfo.street}
              maxLength={209}
              rows={1}
              disableCounter={true}
              autoResize={true}
            />
            <QuestionValidationTexts validationErrors={streetValidationErrors} />
          </InputWrapper>

          <div className="flex whitespace-nowrap">
            {!disabled && !patientInfo.zipCode && <MandatoryIcon />}
            <label htmlFor="patientZipCode">Postnummer</label>
          </div>
          <InputWrapper>
            <ZipCodeInput
              disabled={disabled}
              readOnly={!editable}
              className="ids-input__input"
              aria-invalid={(isShowValidationError && (!patient.zipCode || zipCodeValidationErrors.length > 0)) || undefined}
              onChange={handleNumericChange}
              name="zipCode"
              id="zipCode"
              value={patientInfo.zipCode}
            />
            <QuestionValidationTexts validationErrors={zipCodeValidationErrors} />
          </InputWrapper>

          <div className="flex whitespace-nowrap">
            {!disabled && !patientInfo.city && <MandatoryIcon />}
            <label htmlFor="patientCity">Postort</label>
          </div>
          <InputWrapper>
            <CityInput
              disabled={disabled}
              readOnly={!editable}
              className="ids-input__input"
              aria-invalid={(isShowValidationError && (!patient.city || cityValidationErrors.length > 0)) || undefined}
              onChange={handleChange}
              name="city"
              id="city"
              value={patientInfo.city}
            />
            <QuestionValidationTexts validationErrors={cityValidationErrors} />
          </InputWrapper>
        </Wrapper>
      </QuestionWrapper>
    </>
  )
}

export default PatientAddress
