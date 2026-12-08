import { debounce, isEqual } from 'lodash-es'
import { useEffect, useRef, useState } from 'react'
import styled from 'styled-components'
import TextArea from '../../../components/Inputs/TextArea'
import QuestionValidationTexts from '../../../components/Validation/QuestionValidationTexts'
import MandatoryIcon from '../../../components/utils/MandatoryIcon'
import { updateCertificateUnit } from '../../../store/certificate/certificateActions'
import {
  getCareUnitValidationErrors,
  getIsEditable,
  getIsLocked,
  getShowValidationErrors,
  getUnit,
} from '../../../store/certificate/certificateSelectors'
import { useAppDispatch, useAppSelector } from '../../../store/store'
import type { Unit } from '../../../types'
import { getValidationErrors } from '../../../utils'
import CategoryHeader from '../Category/CategoryHeader'
import CategoryTitle from '../Category/CategoryTitle'
import QuestionWrapper from '../Question/QuestionWrapper'
import InvalidCharactersInfoBox from '../UnifiedEdit/InvalidCharactersInfoBox'
import useIso8859Sanitization from '../UnifiedEdit/hooks/useIso8859Sanitization'

export const CARE_UNIT_ADDRESS_FIELD = 'grunddata.skapadAv.vardenhet.postadress'
export const CARE_UNIT_ZIP_CODE_FIELD = 'grunddata.skapadAv.vardenhet.postnummer'
export const CARE_UNIT_CITY_FIELD = 'grunddata.skapadAv.vardenhet.postort'
export const CARE_UNIT_PHONE_NUMBER_FIELD = 'grunddata.skapadAv.vardenhet.telefonnummer'
const CARE_UNIT_ADDRESS_CATEGORY_TITLE_ID = 'vardenhetensadress'
const CARE_UNIT_ADDRESS_CATEGORY_TITLE = 'Vårdenhetens adress'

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

const PhoneNumberInput = styled.input.attrs({
  type: 'text',
  size: 20,
  maxLength: 20,
})`
  max-width: 15em;
`

const InputWrapper = styled.div`
  line-height: 0;
`

const UeCareUnitAddress = () => {
  const dispatch = useAppDispatch()
  const isShowValidationError = useAppSelector(getShowValidationErrors)
  const validationErrors = useAppSelector(getCareUnitValidationErrors(), isEqual)
  const unit = useAppSelector(getUnit(), isEqual)
  const disabled = useAppSelector(getIsLocked)
  const editable = useAppSelector(getIsEditable)

  const {
    sanitize: sanitizeAddress,
    showWarning: showAddressWarning,
    sanitizedInitialValue: sanitizedInitialAddress,
  } = useIso8859Sanitization(unit.address ?? '')
  const {
    sanitize: sanitizeCity,
    showWarning: showCityWarning,
    sanitizedInitialValue: sanitizedInitialCity,
  } = useIso8859Sanitization(unit.city ?? '')
  const [careUnitInfo, setCareUnitInfo] = useState<Unit>({ ...unit, address: sanitizedInitialAddress, city: sanitizedInitialCity })

  useEffect(() => {
    const hasChanges = sanitizedInitialAddress !== (unit.address ?? '') || sanitizedInitialCity !== (unit.city ?? '')
    if (!disabled && editable && hasChanges) {
      dispatch(updateCertificateUnit({ ...unit, address: sanitizedInitialAddress, city: sanitizedInitialCity }))
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  const addressValidationErrors = getValidationErrors(validationErrors, CARE_UNIT_ADDRESS_FIELD)
  const zipCodeValidationErrors = getValidationErrors(validationErrors, CARE_UNIT_ZIP_CODE_FIELD)
  const cityValidationErrors = getValidationErrors(validationErrors, CARE_UNIT_CITY_FIELD)
  const phoneNumberValidationErrors = getValidationErrors(validationErrors, CARE_UNIT_PHONE_NUMBER_FIELD)

  const dispatchEditDraft = useRef(
    debounce((state: Unit) => {
      dispatch(updateCertificateUnit(state))
    }, 1000)
  ).current

  const handleChange = (event: React.ChangeEvent<HTMLTextAreaElement | HTMLInputElement>) => {
    const { name, value } = event.target
    const sanitizedValue = name === 'address' ? sanitizeAddress(value) : name === 'city' ? sanitizeCity(value) : value
    const updatedUnit = { ...careUnitInfo, [name]: sanitizedValue } as Unit

    setCareUnitInfo(updatedUnit)
    dispatchEditDraft(updatedUnit)
  }

  const handleNumericChange = (event: React.ChangeEvent<HTMLTextAreaElement | HTMLInputElement>) => {
    const value = event.target.value.replace(/[^0-9]/g, '').replace(/(\..*)\./g, '$1')
    let updatedUnit = { ...careUnitInfo, [event.target.name]: value }

    if (event.target.name === 'zipCode' && value.length > 3) {
      const zipValue = [value.split('').slice(0, 3), ' ', value.split('').slice(3, 5)].flat().join('')
      updatedUnit = { ...careUnitInfo, [event.target.name]: zipValue }
    }

    setCareUnitInfo(updatedUnit)
    dispatchEditDraft(updatedUnit)
  }

  return (
    <>
      <CategoryHeader>
        <CategoryTitle titleId={CARE_UNIT_ADDRESS_CATEGORY_TITLE_ID}>{CARE_UNIT_ADDRESS_CATEGORY_TITLE}</CategoryTitle>
      </CategoryHeader>
      <QuestionWrapper>
        <Wrapper>
          {/* each label's cell is one row that does not wrap, its star then the label, so the label is shown whole and never drops under the star */}
          <div className="flex whitespace-nowrap">
            {!careUnitInfo.address && <MandatoryIcon />}
            <label htmlFor="address">Postadress</label>
          </div>
          <InputWrapper>
            <TextArea
              hasValidationError={isShowValidationError && (!careUnitInfo.address || addressValidationErrors.length > 0)}
              maxLength={209}
              disabled={disabled || !editable}
              onChange={handleChange}
              name="address"
              rows={1}
              value={careUnitInfo.address}
              disableCounter={true}
              autoResize={true}
            />
            {isShowValidationError && addressValidationErrors.length > 0 && (
              <QuestionValidationTexts validationErrors={getValidationErrors(validationErrors, CARE_UNIT_ADDRESS_FIELD)} />
            )}
          </InputWrapper>

          <div className="flex whitespace-nowrap">
            {!careUnitInfo.zipCode && <MandatoryIcon />}
            <label htmlFor="zipCode">Postnummer</label>
          </div>
          <InputWrapper>
            <ZipCodeInput
              disabled={disabled || !editable}
              className="ids-input__input"
              aria-invalid={(isShowValidationError && (!careUnitInfo.zipCode || zipCodeValidationErrors.length > 0)) || undefined}
              onChange={handleNumericChange}
              name="zipCode"
              id="zipCode"
              value={careUnitInfo.zipCode}
            />
            {isShowValidationError && zipCodeValidationErrors.length > 0 && (
              <QuestionValidationTexts validationErrors={zipCodeValidationErrors} />
            )}
          </InputWrapper>

          <div className="flex whitespace-nowrap">
            {!careUnitInfo.city && <MandatoryIcon />}
            <label htmlFor="city">Postort</label>
          </div>
          <InputWrapper>
            <CityInput
              disabled={disabled || !editable}
              className="ids-input__input"
              aria-invalid={(isShowValidationError && (!careUnitInfo.city || cityValidationErrors.length > 0)) || undefined}
              onChange={handleChange}
              name="city"
              id="city"
              value={careUnitInfo.city}
            />
            {isShowValidationError && cityValidationErrors.length > 0 && (
              <QuestionValidationTexts validationErrors={cityValidationErrors} />
            )}
          </InputWrapper>

          <div className="flex whitespace-nowrap">
            {!careUnitInfo.phoneNumber && <MandatoryIcon />}
            <label htmlFor="phoneNumber">Telefonnummer</label>
          </div>
          <InputWrapper>
            <PhoneNumberInput
              disabled={disabled || !editable}
              className="ids-input__input"
              aria-invalid={(isShowValidationError && (!careUnitInfo.phoneNumber || phoneNumberValidationErrors.length > 0)) || undefined}
              onChange={handleNumericChange}
              name="phoneNumber"
              id="phoneNumber"
              value={careUnitInfo.phoneNumber}
            />
            {isShowValidationError && phoneNumberValidationErrors.length > 0 && (
              <QuestionValidationTexts validationErrors={phoneNumberValidationErrors} />
            )}
          </InputWrapper>
        </Wrapper>
        <InvalidCharactersInfoBox visible={showAddressWarning || showCityWarning} />
      </QuestionWrapper>
    </>
  )
}

export default UeCareUnitAddress
