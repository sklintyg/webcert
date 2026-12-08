import { render, screen } from '@testing-library/react'
import { Provider } from 'react-redux'
import { fakeResourceLink } from '../../../faker'
import { configureApplicationStore } from '../../../store/configureApplicationStore'
import { ResourceLinkType } from '../../../types'
import { CannotComplementButton } from './CannotComplementButton'

describe('CannotComplementButton', () => {
  it("starts the button with IDS's small chat glyph, and no image", () => {
    render(
      <Provider store={configureApplicationStore([])}>
        <CannotComplementButton
          link={fakeResourceLink({ type: ResourceLinkType.CANNOT_COMPLEMENT_CERTIFICATE, name: 'Kan ej komplettera' })}
        />
      </Provider>
    )
    expect(screen.getByRole('button', { name: 'Kan ej komplettera' }).innerHTML).toMatch(
      /^<span class="ids-icon-chat-small" aria-hidden="true"><\/span>/
    )
    expect(screen.queryByRole('img')).not.toBeInTheDocument()
  })
})
