import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Provider } from 'react-redux'
import { createMemoryRouter, RouterProvider } from 'react-router-dom'
import { resetForm as resetStep01Form, updateField as updateStep01Field } from '../../../store/pp/ppStep01ReducerSlice'
import { resetForm as resetStep02Form, updateField as updateStep02Field } from '../../../store/pp/ppStep02ReducerSlice'
import store from '../../../store/store'
import { PPRegistrationAction } from './PPRegistrationActions'

const DIALOG_TITLE = 'Dina uppgifter sparas inte'
const DIALOG_TEXT = 'Om du lämnar sidan sparas inte dina ändringar. Vill du avbryta?'

const renderActions = (initialEntry: string, prevStep?: number) => {
  const router = createMemoryRouter(
    [
      { path: '/', element: <p>Startsidan för inloggade</p> },
      { path: '/register', element: <p>Skapa konto i Webcert</p> },
      { path: '/register/step-2', element: <p>Steg 2</p> },
      { path: '/register/:step', element: <PPRegistrationAction prevStep={prevStep} /> },
    ],
    { initialEntries: [initialEntry] }
  )
  render(
    <Provider store={store}>
      <RouterProvider router={router} />
    </Provider>
  )
}

const openCancelDialog = async () => {
  await userEvent.click(screen.getByRole('button', { name: 'Avbryt' }))
  return screen.findByRole('dialog', { name: DIALOG_TITLE })
}

describe('PPRegistrationAction', () => {
  beforeEach(() => {
    store.dispatch(updateStep01Field({ field: 'careUnitName', value: 'Vårdcentralen' }))
    store.dispatch(updateStep02Field({ field: 'phoneNumber', value: '0701234567' }))
  })

  afterEach(() => {
    store.dispatch(resetStep01Form())
    store.dispatch(resetStep02Form())
  })

  it("shows Avbryt as a tertiary button, Tillbaka as a secondary one and the way forward as the primary submit, in Figma's order", () => {
    renderActions('/register/step-1')

    const [cancel, back, forward] = screen.getAllByRole('button')
    expect(cancel).toHaveTextContent('Avbryt')
    expect(cancel).toHaveClass('ids-button', 'ids-button--tertiary')
    expect(cancel).toHaveAttribute('type', 'button')
    expect(cancel).not.toHaveClass('ids-button--s')
    expect(back).toHaveTextContent('Tillbaka')
    expect(back).toHaveClass('ids-button', 'ids-button--secondary')
    expect(forward).toHaveTextContent('Fortsätt')
    expect(forward).toHaveClass('ids-button')
    expect(forward).not.toHaveClass('ids-button--secondary')
    expect(forward).not.toHaveClass('ids-button--tertiary')
    expect(forward).toHaveAttribute('type', 'submit')
  })

  it('goes back to the start page from Tillbaka when there is no previous step', async () => {
    renderActions('/register/step-1')

    await userEvent.click(screen.getByRole('button', { name: 'Tillbaka' }))

    expect(await screen.findByText('Skapa konto i Webcert')).toBeInTheDocument()
  })

  it('goes back to the previous step from Tillbaka', async () => {
    renderActions('/register/step-3', 2)

    await userEvent.click(screen.getByRole('button', { name: 'Tillbaka' }))

    expect(await screen.findByText('Steg 2')).toBeInTheDocument()
  })

  it('opens the cancel dialog with its title and text from Avbryt', async () => {
    renderActions('/register/step-1')

    const dialog = await openCancelDialog()

    expect(within(dialog).getByText(DIALOG_TEXT)).toBeInTheDocument()
    expect(within(dialog).getByRole('button', { name: 'Close modal' })).toBeInTheDocument()
  })

  it("shows the cancel dialog's leave button as secondary first and its stay button as primary second", async () => {
    renderActions('/register/step-1')

    const dialog = await openCancelDialog()

    // The close X comes first, in the dialog's top corner.
    const [, leave, stay] = within(dialog).getAllByRole('button')
    expect(leave).toHaveTextContent('Ja, lämna sidan')
    expect(leave).toHaveClass('ids-button', 'ids-button--secondary')
    expect(stay).toHaveTextContent('Nej, stanna kvar')
    expect(stay).toHaveClass('ids-button')
    expect(stay).not.toHaveClass('ids-button--secondary')
  })

  it("empties both steps' data and goes to the start page when the user leaves", async () => {
    renderActions('/register/step-1')

    const dialog = await openCancelDialog()
    await userEvent.click(within(dialog).getByRole('button', { name: 'Ja, lämna sidan' }))

    expect(await screen.findByText('Startsidan för inloggade')).toBeInTheDocument()
    expect(store.getState().ui.pp.step01.data.careUnitName).toBe('')
    expect(store.getState().ui.pp.step02.data.phoneNumber).toBe('')
  })

  it('closes the dialog and keeps the step and its data when the user stays', async () => {
    renderActions('/register/step-1')

    const dialog = await openCancelDialog()
    await userEvent.click(within(dialog).getByRole('button', { name: 'Nej, stanna kvar' }))

    expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Avbryt' })).toBeInTheDocument()
    expect(store.getState().ui.pp.step01.data.careUnitName).toBe('Vårdcentralen')
    expect(store.getState().ui.pp.step02.data.phoneNumber).toBe('0701234567')
  })
})
