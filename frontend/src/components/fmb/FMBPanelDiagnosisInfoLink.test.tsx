import { render, screen } from '@testing-library/react'
import type { FMBDiagnosisCodeInfo } from '../../types'
import FMBPanelDiagnosisInfoLink from './FMBPanelDiagnosisInfoLink'

const ICON = '<span class="ids-icon-external-link-small ids-icon--text-end" aria-hidden="true"></span>'

const renderLink = (info: Partial<FMBDiagnosisCodeInfo>) => {
  render(
    <FMBPanelDiagnosisInfoLink
      fmbDiagnosisCodeInfo={{
        index: 0,
        icd10Code: 'F320',
        icd10Description: 'Depressiv episod',
        referenceLink: 'https://roi.socialstyrelsen.se/fmb/depression/473',
        ...info,
      }}
    />
  )
}

describe('FMBPanelDiagnosisInfoLink', () => {
  it('keeps the last word of the description and the icon together in a nowrap span', () => {
    renderLink({ referenceDescription: 'Information om Depressiv episod hos Socialstyrelsen' })
    expect(screen.getByRole('link', { name: 'Information om Depressiv episod hos Socialstyrelsen' })).toContainHTML(
      `Information om Depressiv episod hos <span class="whitespace-nowrap">Socialstyrelsen${ICON}</span>`
    )
  })

  it('keeps the last word and the icon together when the description ends in a space', () => {
    renderLink({ referenceDescription: 'Information om Depressiv episod hos Socialstyrelsen ' })
    expect(screen.getByRole('link', { name: 'Information om Depressiv episod hos Socialstyrelsen' })).toContainHTML(
      `Information om Depressiv episod hos <span class="whitespace-nowrap">Socialstyrelsen${ICON}</span>`
    )
  })

  it('puts a description without a space wholly in the nowrap span', () => {
    renderLink({ referenceDescription: 'Socialstyrelsen' })
    expect(screen.getByRole('link', { name: 'Socialstyrelsen' })).toContainHTML(`<span class="whitespace-nowrap">Socialstyrelsen${ICON}</span>`)
  })

  it('renders the icon alone in the span when there is no description', () => {
    renderLink({ referenceDescription: undefined })
    expect(screen.getByRole('link')).toContainHTML(`<span class="whitespace-nowrap">${ICON}</span>`)
  })

  it('renders nothing when there is no reference link', () => {
    renderLink({ referenceDescription: 'Information om Depressiv episod hos Socialstyrelsen', referenceLink: undefined })
    expect(screen.queryByText('Mer information')).not.toBeInTheDocument()
    expect(screen.queryByRole('link')).not.toBeInTheDocument()
  })
})
