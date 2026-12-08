import { render, screen } from '@testing-library/react'
import { vi } from 'vitest'
import { fakeResourceLink } from '../../faker'
import { ResourceLinkType } from '../../types'
import { CreateCertificateButton } from './CreateCertificateButton'

describe('CreateCertificateButton', () => {
  it("starts the button with IDS's small document glyph, and no image", () => {
    const link = fakeResourceLink({ type: ResourceLinkType.CREATE_CERTIFICATE, name: 'Skapa intyg', enabled: true })
    render(<CreateCertificateButton {...link} id="fk7804" disabled={false} onClick={vi.fn()} />)
    expect(screen.getByRole('button', { name: 'Skapa intyg' }).innerHTML).toMatch(
      /^<span class="ids-icon-document-small" aria-hidden="true"><\/span>/
    )
    expect(screen.queryByRole('img')).not.toBeInTheDocument()
  })
})
