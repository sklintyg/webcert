import { useState } from 'react'
import QuestionValidationTexts from '../../../../components/Validation/QuestionValidationTexts'
import { updateCertificateDataElement } from '../../../../store/certificate/certificateActions'
import { getVisibleValidationErrors } from '../../../../store/certificate/certificateSelectors'
import { useAppDispatch, useAppSelector } from '../../../../store/store'
import type {
  CertificateDataElement,
  ConfigUeMedicalInvestigationList,
  ValueMedicalInvestigation,
  ValueMedicalInvestigationList,
} from '../../../../types'
import { UeMedicalInvestigation } from './UeMedicalInvestigation'

export function UeMedicalInvestigationList({ question, disabled }: { disabled?: boolean; question: CertificateDataElement }) {
  const dispatch = useAppDispatch()
  const questionValue = question.value as ValueMedicalInvestigationList
  const questionConfig = question.config as ConfigUeMedicalInvestigationList
  const fields = questionConfig.list
    .map(({ investigationTypeId, dateId, informationSourceId }) => [investigationTypeId, dateId, informationSourceId])
    .flat()

  const validationErrors = useAppSelector(getVisibleValidationErrors(question.id))
  const [questionValueList, setQuestionValueList] = useState<ValueMedicalInvestigation[]>(questionValue.list)

  const handleChange = (index: number) => (value: ValueMedicalInvestigation) =>
    updateList(questionValueList.map((item, i) => (i === index ? value : item)))

  const updateList = (list: ValueMedicalInvestigation[]) => {
    setQuestionValueList(list)
    dispatch(
      updateCertificateDataElement({
        ...question,
        value: {
          ...questionValue,
          list,
        },
      })
    )
  }

  return (
    <>
      {/* 20 px above each form group but its parent's first: the draft form's spacing between groups */}
      <div className="mt-5 grid grid-cols-1 gap-y-5 first:mt-0">
        {questionConfig.list.map((config, index) => {
          const value = questionValueList[index]
          const itemValidationErrors = validationErrors.filter(({ field }) =>
            [config.investigationTypeId, config.dateId, config.informationSourceId].includes(field)
          )
          const emptyField = validationErrors.some((v) => v.field === 'underlag')
          return (
            <UeMedicalInvestigation
              questionConfig={questionConfig}
              config={config}
              disabled={disabled}
              error={index === 0 && validationErrors.length === 1 && emptyField}
              key={index}
              onChange={handleChange(index)}
              validation={question.validation}
              validationErrors={itemValidationErrors}
              value={value}
            />
          )
        })}
      </div>
      <QuestionValidationTexts validationErrors={validationErrors.filter(({ field }) => !fields.includes(field))} />
    </>
  )
}
