import { debounce } from 'lodash-es'
import { useRef, useState } from 'react'
import type { Suggestion } from '../../../../components/Inputs/Typeahead'
import Typeahead from '../../../../components/Inputs/Typeahead'
import QuestionValidationTexts from '../../../../components/Validation/QuestionValidationTexts'
import { updateCertificateDataElement } from '../../../../store/certificate/certificateActions'
import { getVisibleValidationErrors } from '../../../../store/certificate/certificateSelectors'
import { useAppDispatch, useAppSelector } from '../../../../store/store'
import type { CertificateDataElement, ConfigUeTypeahead, TextValidation, ValueText } from '../../../../types'
import { CertificateDataValidationType, CertificateDataValueType } from '../../../../types'
import { GetFilteredSuggestions } from '../../../../utils'

interface Props {
  question: CertificateDataElement
  disabled?: boolean
}

const UeTypeahead = ({ question, disabled }: Props) => {
  const questionConfig = question.config as ConfigUeTypeahead
  const textValue = getTextValue(question)
  const [text, setText] = useState(textValue != null ? textValue.text : '')
  const [suggestions, setSuggestions] = useState([] as string[])
  const dispatch = useAppDispatch()
  const validationErrors = useAppSelector(getVisibleValidationErrors(question.id))
  const textValidation = question.validation
    ? (question.validation.find((v) => v.type === CertificateDataValidationType.TEXT_VALIDATION) as TextValidation)
    : undefined
  const dispatchEditDraft = useRef(
    debounce((question: CertificateDataElement, value: string) => {
      const oldValue = question.value as ValueText
      if (value !== oldValue.text) {
        const updatedValue = getUpdatedValue(question, value)
        dispatch(updateCertificateDataElement(updatedValue))
      }
    }, 2000)
  ).current

  const handleChange: React.ChangeEventHandler<HTMLInputElement> = (event) => {
    const newText = event.currentTarget.value

    if (newText !== text) {
      setText(newText)

      if (newText === undefined || newText === null || newText === '') {
        const sortedSuggestions = [...questionConfig.typeAhead].sort()
        setSuggestions(sortedSuggestions)
        return
      }

      const result = GetFilteredSuggestions(questionConfig.typeAhead, newText)
      setSuggestions(result)
    }
  }

  const handleFocus: React.FocusEventHandler<HTMLInputElement> = () => {
    if (text === undefined || text === null || text === '') {
      const sortedSuggestions = [...questionConfig.typeAhead].sort()
      setSuggestions(sortedSuggestions)
    } else {
      const result = GetFilteredSuggestions(questionConfig.typeAhead, text)
      setSuggestions(result)
    }
  }

  const handleBlur: React.FocusEventHandler<HTMLInputElement> = () => {
    dispatchEditDraft.cancel()

    const oldValue = question.value as ValueText
    const savedValue = oldValue?.text ?? ''

    if (text === savedValue) {
      return
    }

    setText('')
    const updatedValue = getUpdatedValue(question, null)
    dispatch(updateCertificateDataElement(updatedValue))
  }

  const getSuggestions = (): Suggestion[] => {
    return suggestions.map((suggestion) => {
      return {
        label: suggestion,
        disabled: false,
        title: suggestion,
      }
    })
  }

  const onSuggestionSelected = (value: string) => {
    if (value !== text) {
      setText(value)
      dispatchEditDraft.cancel()
      const updatedValue = getUpdatedValue(question, value)
      dispatch(updateCertificateDataElement(updatedValue))
    }
  }

  return (
    <div className="grid grid-cols-12 gap-[0.9375rem]">
      <div className="col-span-6">
        <Typeahead
          data-testid={`typeahead-${question.id}`}
          disabled={disabled}
          hasValidationError={validationErrors.length > 0}
          onChange={handleChange}
          onFocus={handleFocus}
          onBlur={handleBlur}
          value={text === null ? '' : text}
          limit={textValidation ? textValidation.limit : 100}
          placeholder={questionConfig.placeholder}
          suggestions={getSuggestions()}
          onSuggestionSelected={onSuggestionSelected}
        />
        <QuestionValidationTexts validationErrors={validationErrors} />
      </div>
    </div>
  )
}

function getTextValue(question: CertificateDataElement): ValueText | null {
  if (question.value?.type !== CertificateDataValueType.TEXT) {
    return null
  }
  return question.value as ValueText
}

function getUpdatedValue(question: CertificateDataElement, text: string | null): CertificateDataElement {
  const updatedQuestion: CertificateDataElement = { ...question }
  updatedQuestion.value = { ...(updatedQuestion.value as ValueText) }
  ;(updatedQuestion.value as ValueText).text = text
  return updatedQuestion
}

export default UeTypeahead
