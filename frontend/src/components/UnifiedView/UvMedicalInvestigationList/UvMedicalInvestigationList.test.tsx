import { render, screen } from '@testing-library/react'
import type { ComponentProps } from 'react'
import { fakeCertificateValue, fakeMedicalInvestigationListElement } from '../../../faker'
import type { CertificateDataElement, ConfigUeMedicalInvestigationList, ValueMedicalInvestigationList } from '../../../types/certificate'
import { UvMedicalInvestigationList } from './UvMedicalInvestigationList'

const QUESTION_ID = 'questionId'

// Fixed rows, each date and source its own: a random date can repeat, and a text query then finds two
const typeOptions = [
  { id: '1', label: 'Neuropsykiatriskt utlåtande', code: 'CODE_2' },
  { id: '2', label: 'Underlag från habiliteringen', code: 'CODE_3' },
  { id: '3', label: 'Underlag från arbetsterapeut', code: 'CODE_4' },
]
const rows = [
  { id: 'row1', code: 'CODE_2', date: '2026-01-15', informationSource: 'Neuropsykiatriska kliniken' },
  { id: 'row2', code: 'CODE_3', date: '2026-02-20', informationSource: 'Habiliteringen' },
  { id: 'row3', code: 'CODE_4', date: '2026-03-25', informationSource: 'Arbetsterapeuten' },
]

const question: CertificateDataElement = fakeMedicalInvestigationListElement({
  id: QUESTION_ID,
  config: {
    list: rows.map(({ id }) => ({
      investigationTypeId: `${id}.investigationType`,
      dateId: `${id}.date`,
      informationSourceId: `${id}.informationSource`,
      typeOptions,
    })),
  },
  value: {
    list: rows.map(({ id, code, date, informationSource }) =>
      fakeCertificateValue.medicalInvestigation({
        investigationType: { id: `${id}.investigationType`, code },
        date: { id: `${id}.date`, date },
        informationSource: { id: `${id}.informationSource`, text: informationSource },
      })
    ),
  },
})[QUESTION_ID]

const emptyQuestion: CertificateDataElement = fakeMedicalInvestigationListElement({ value: { list: [] }, id: QUESTION_ID })[QUESTION_ID]

const value = question.value as ValueMedicalInvestigationList
const config = question.config as ConfigUeMedicalInvestigationList
const emptyValue = emptyQuestion.value as ValueMedicalInvestigationList
const emptyConfig = emptyQuestion.config as ConfigUeMedicalInvestigationList

const renderComponent = (props: ComponentProps<typeof UvMedicalInvestigationList>) => {
  render(<UvMedicalInvestigationList {...props} />)
}

it('renders without crashing', () => {
  expect(() => renderComponent({ value, config })).not.toThrow()
})

it('renders empty value text if value is empty', () => {
  renderComponent({ value: emptyValue, config: emptyConfig })
  expect(screen.getByText('Ej angivet')).toBeInTheDocument()
})

it('renders date if question value is not empty', () => {
  renderComponent({ value, config })
  expect(screen.getByText(value.list[0].date.date as string)).toBeInTheDocument()
})

it('renders information source if question value is not empty', () => {
  renderComponent({ value, config })
  expect(screen.getByText(value.list[0].informationSource.text as string)).toBeInTheDocument()
})

it('renders investigation type if question value is not empty', () => {
  renderComponent({ value, config })
  expect(screen.getAllByTestId('informationSource').length > 0).toBeTruthy()
})
