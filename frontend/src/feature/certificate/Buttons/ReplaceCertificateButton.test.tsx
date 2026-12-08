import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Provider } from 'react-redux'
import { beforeEach, expect } from 'vitest'
import { replaceCertificate } from '../../../store/certificate/certificateActions'
import { configureApplicationStore } from '../../../store/configureApplicationStore'
import dispatchHelperMiddleware, { clearDispatchedActions, dispatchedActions } from '../../../store/test/dispatchHelperMiddleware'
import ReplaceCertificateButton from './ReplaceCertificateButton'

const NAME = 'Replace button name'
const DESCRIPTION = 'Replace button description'

let testStore: EnhancedStore

const renderDefaultComponent = (enabled: boolean) => {
  render(
    <Provider store={testStore}>
      <ReplaceCertificateButton name={NAME} description={DESCRIPTION} enabled={enabled} functionDisabled={false} />
    </Provider>
  )
}

describe('Replace continue button', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([dispatchHelperMiddleware])
    clearDispatchedActions()
  })

  it('shall enable button when enabled is true', async () => {
    renderDefaultComponent(true)
    const button = screen.queryByRole('button')
    await expect(button).toBeEnabled()
  })

  it('shall disable button when enabled is false', async () => {
    renderDefaultComponent(false)
    const button = screen.queryByRole('button')
    await expect(button).toBeDisabled()
  })

  it('shall set the name passed as prop', () => {
    renderDefaultComponent(true)
    const name = screen.queryByText(NAME)
    expect(name).toBeInTheDocument()
  })

  it('shall set the description passed as prop', async () => {
    renderDefaultComponent(true)
    await userEvent.hover(screen.getByText(NAME))
    expect(await screen.findByText(DESCRIPTION)).toBeInTheDocument()
  })

  it('shall open modal when clicked', async () => {
    renderDefaultComponent(true)
    const button = screen.queryByRole('button') as HTMLButtonElement
    await userEvent.click(button)
    expect(screen.getByRole('dialog')).toBeInTheDocument()
  })

  it("shall dispatch replace certificate when dialog button 'replace' is clicked", async () => {
    renderDefaultComponent(true)
    await userEvent.click(screen.queryByRole('button') as HTMLButtonElement)
    await userEvent.click(screen.getByText('Ersätt'))
    expect(dispatchedActions.filter((action) => replaceCertificate.match(action))).toHaveLength(1)
  })

  it("shall not dispatch replace certificate when dialog button 'cancelled' is clicked", async () => {
    renderDefaultComponent(true)
    await userEvent.click(screen.queryByRole('button') as HTMLButtonElement)
    await userEvent.click(screen.getByText('Avbryt'))
    expect(dispatchedActions.filter((action) => replaceCertificate.match(action))).toHaveLength(0)
  })
})
