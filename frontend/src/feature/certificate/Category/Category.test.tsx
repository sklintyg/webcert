import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Provider } from 'react-redux'
import { fakeCategoryElement, fakeCertificate } from '../../../faker'
import { updateCertificate } from '../../../store/certificate/certificateActions'
import { certificateMiddleware } from '../../../store/certificate/certificateMiddleware'
import { configureApplicationStore } from '../../../store/configureApplicationStore'
import dispatchHelperMiddleware, { clearDispatchedActions } from '../../../store/test/dispatchHelperMiddleware'
import Category from './Category'

let testStore: EnhancedStore

const renderComponent = () => {
  render(
    <Provider store={testStore}>
      <Category id="category" />
    </Provider>
  )
}

describe('Category', () => {
  beforeEach(() => {
    clearDispatchedActions()
    testStore = configureApplicationStore([dispatchHelperMiddleware, certificateMiddleware])
  })

  it('should render description', () => {
    const element = fakeCategoryElement({ id: 'category', config: { description: 'En annan beskrivning' } })

    testStore.dispatch(updateCertificate(fakeCertificate({ data: { ...element } })))
    renderComponent()

    expect(screen.getByText('En annan beskrivning')).toBeInTheDocument()
  })

  it('should show the help text button for an editable category with a description', () => {
    const element = fakeCategoryElement({ id: 'category', config: { description: 'En annan beskrivning' } })

    testStore.dispatch(updateCertificate(fakeCertificate({ data: { ...element } })))
    renderComponent()

    expect(screen.getByRole('button', { name: 'Visa hjälptext' })).toBeInTheDocument()
    expect(screen.getByRole('heading', { level: 2 })).toHaveClass('ids-heading-s')
  })

  it('should not show the help text button for a read-only category', () => {
    const element = fakeCategoryElement({ id: 'category', readOnly: true, config: { description: 'En annan beskrivning' } })

    testStore.dispatch(updateCertificate(fakeCertificate({ data: { ...element } })))
    renderComponent()

    expect(screen.queryByRole('button', { name: 'Visa hjälptext' })).not.toBeInTheDocument()
  })

  it('should not render description if question is disabled', () => {
    const element = fakeCategoryElement({ id: 'category', disabled: true, config: { description: 'En annan beskrivning' } })

    testStore.dispatch(updateCertificate(fakeCertificate({ data: { ...element } })))
    renderComponent()

    expect(screen.queryByText('En annan beskrivning')).not.toBeInTheDocument()
  })

  it('should not render description if question is read only', () => {
    const element = fakeCategoryElement({ id: 'category', readOnly: true, config: { description: 'En annan beskrivning' } })

    testStore.dispatch(updateCertificate(fakeCertificate({ data: { ...element } })))
    renderComponent()

    expect(screen.queryByText('En annan beskrivning')).not.toBeInTheDocument()
  })

  it('should not render description if description is missing', () => {
    const element = fakeCategoryElement({ id: 'category', config: { description: '' } })

    testStore.dispatch(updateCertificate(fakeCertificate({ data: { ...element } })))
    renderComponent()

    expect(screen.queryByText('En annan beskrivning')).not.toBeInTheDocument()
  })

  it('should draw a divider under the heading of a visible category', () => {
    const element = fakeCategoryElement({ id: 'category', config: { description: '' } })

    testStore.dispatch(updateCertificate(fakeCertificate({ data: { ...element } })))
    renderComponent()

    const divider = screen.getByRole('separator')
    expect(divider).toHaveClass('ids-divider')
    expect(screen.getByRole('heading', { level: 2 }).compareDocumentPosition(divider)).toBe(Node.DOCUMENT_POSITION_FOLLOWING)
  })

  it('should draw no divider for an invisible category', () => {
    const element = fakeCategoryElement({ id: 'category', visible: false, config: { description: '' } })

    testStore.dispatch(updateCertificate(fakeCertificate({ data: { ...element } })))
    renderComponent()

    expect(screen.queryByRole('separator')).not.toBeInTheDocument()
  })

  it('should draw one divider under an open help text', async () => {
    const element = fakeCategoryElement({ id: 'category', config: { description: 'En annan beskrivning' } })

    testStore.dispatch(updateCertificate(fakeCertificate({ data: { ...element } })))
    renderComponent()
    await userEvent.click(screen.getByRole('button', { name: 'Visa hjälptext' }))

    expect(screen.getByText('En annan beskrivning')).toBeVisible()
    expect(screen.getAllByRole('separator')).toHaveLength(1)
  })
})
