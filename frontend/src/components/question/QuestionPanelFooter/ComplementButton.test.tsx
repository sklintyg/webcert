import { render, screen } from '@testing-library/react'
import { Provider } from 'react-redux'
import { fakeResourceLink } from '../../../faker'
import { configureApplicationStore } from '../../../store/configureApplicationStore'
import { ResourceLinkType } from '../../../types'
import { ComplementButton } from './ComplementButton'

describe('ComplementButton', () => {
  it("starts the button with IDS's small edit glyph, and no image", () => {
    render(
      <Provider store={configureApplicationStore([])}>
        <ComplementButton link={fakeResourceLink({ type: ResourceLinkType.COMPLEMENT_CERTIFICATE, name: 'Komplettera' })} />
      </Provider>
    )
    expect(screen.getByRole('button', { name: 'Komplettera' }).innerHTML).toMatch(
      /^<span class="ids-icon-edit-small" aria-hidden="true"><\/span>/
    )
    expect(screen.queryByRole('img')).not.toBeInTheDocument()
  })
})
