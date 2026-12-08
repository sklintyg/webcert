import { render, screen } from '@testing-library/react'
import { Provider } from 'react-redux'
import { MemoryRouter } from 'react-router-dom'
import { updateCertificateSignStatus } from '../../../store/certificate/certificateActions'
import store from '../../../store/store'
import { CertificateSignStatus } from '../../../types'
import { SignCertificateErrorModal } from './SignCertificateErrorModal'

function renderComponent() {
  render(
    <Provider store={store}>
      <MemoryRouter>
        <SignCertificateErrorModal />
      </MemoryRouter>
    </Provider>
  )
}

describe('SignCertificateErrorModal', () => {
  it('opens when the signing failed, with a level 3 sub-heading in IDS heading XS', () => {
    store.dispatch(updateCertificateSignStatus(CertificateSignStatus.FAILED))
    renderComponent()
    expect(screen.getByRole('dialog', { name: 'Någonting gick fel' })).toBeInTheDocument()
    expect(screen.getByRole('heading', { level: 3, name: 'Problem att signera?' })).toHaveClass('ids-heading-xs')
  })

  it('stays closed when the signing was aborted', () => {
    store.dispatch(updateCertificateSignStatus(CertificateSignStatus.ABORT))
    renderComponent()
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
  })
})
