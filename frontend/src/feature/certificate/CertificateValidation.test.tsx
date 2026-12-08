import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Provider } from 'react-redux'
import { scroller } from 'react-scroll'
import { fakeCategoryElement, fakeCertificate, fakeCertificateValidationError, fakeTextFieldElement } from '../../faker'
import { showValidationErrors, updateCertificate } from '../../store/certificate/certificateActions'
import { configureApplicationStore } from '../../store/configureApplicationStore'
import CertificateValidation from './CertificateValidation'

const GRUND_FOR_MEDICINSKT_UNDERLAG = 'Grund för medicinskt underlag'
const SYSSELSATTNING = 'Sysselsättning'

let testStore: EnhancedStore

const renderComponent = () =>
  render(
    <Provider store={testStore}>
      <CertificateValidation />
    </Provider>
  )

describe('CertificateValidation component', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([])
  })

  it('shall be null if no errors exist', (): void => {
    testStore.dispatch(
      updateCertificate(
        fakeCertificate({
          data: {
            ...fakeCategoryElement({ id: 'grundformu', index: 1, config: { text: GRUND_FOR_MEDICINSKT_UNDERLAG } }),
            ...fakeTextFieldElement({ id: '1.1', parent: 'grundformu' }),
          },
        })
      )
    )
    testStore.dispatch(showValidationErrors())

    const { container } = renderComponent()

    expect(container).toBeEmptyDOMElement()
  })

  it('shall display all validation errors', (): void => {
    testStore.dispatch(
      updateCertificate(
        fakeCertificate({
          data: {
            ...fakeCategoryElement({ id: 'grundformu', index: 1, config: { text: GRUND_FOR_MEDICINSKT_UNDERLAG } }),
            ...fakeTextFieldElement({ id: '1.1', parent: 'grundformu', validationErrors: [fakeCertificateValidationError()] }),
            ...fakeCategoryElement({ id: 'sysselsattning', index: 2, config: { text: SYSSELSATTNING } }),
            ...fakeTextFieldElement({ id: '28', parent: 'sysselsattning', validationErrors: [fakeCertificateValidationError()] }),
          },
        })
      )
    )
    testStore.dispatch(showValidationErrors())

    renderComponent()

    expect(
      screen.getByText('Utkastet saknar uppgifter i följande avsnitt (klicka på länken för att komma till avsnittet):')
    ).toBeInTheDocument()
    expect(screen.getByText(GRUND_FOR_MEDICINSKT_UNDERLAG)).toBeInTheDocument()
    expect(screen.getByText(SYSSELSATTNING)).toBeInTheDocument()
  })

  it("shall hold the sentence and every link in IDS's error alert, each link an IDS link", (): void => {
    testStore.dispatch(
      updateCertificate(
        fakeCertificate({
          data: {
            ...fakeCategoryElement({ id: 'grundformu', index: 1, config: { text: GRUND_FOR_MEDICINSKT_UNDERLAG } }),
            ...fakeTextFieldElement({ id: '1.1', parent: 'grundformu', validationErrors: [fakeCertificateValidationError()] }),
            ...fakeCategoryElement({ id: 'sysselsattning', index: 2, config: { text: SYSSELSATTNING } }),
            ...fakeTextFieldElement({ id: '28', parent: 'sysselsattning', validationErrors: [fakeCertificateValidationError()] }),
          },
        })
      )
    )
    testStore.dispatch(showValidationErrors())

    renderComponent()

    const alert = screen.getByTestId('certificate-validation')
    expect(alert).toHaveClass('ids-alert', 'ids-alert--error')
    expect(within(alert).getByText(/Utkastet saknar uppgifter i följande avsnitt/)).toBeInTheDocument()
    const links = within(alert).getAllByRole('link')
    expect(links).toHaveLength(2)
    for (const link of links) {
      expect(link).toHaveClass('ids-link')
    }
  })
  it('shall scroll to a section when its link is reached with Tab and followed with Enter', async () => {
    const scrollTo = vi.spyOn(scroller, 'scrollTo').mockImplementation(() => undefined)
    testStore.dispatch(
      updateCertificate(
        fakeCertificate({
          data: {
            ...fakeCategoryElement({ id: 'grundformu', index: 1, config: { text: GRUND_FOR_MEDICINSKT_UNDERLAG } }),
            ...fakeTextFieldElement({ id: '1.1', parent: 'grundformu', validationErrors: [fakeCertificateValidationError()] }),
          },
        })
      )
    )
    testStore.dispatch(showValidationErrors())
    renderComponent()

    await userEvent.tab()
    expect(screen.getByRole('link', { name: GRUND_FOR_MEDICINSKT_UNDERLAG })).toHaveFocus()
    await userEvent.keyboard('{Enter}')

    expect(scrollTo).toHaveBeenCalledWith('grundformu', expect.objectContaining({ containerId: 'questions-container' }))
    scrollTo.mockRestore()
  })
})
