import { render, screen } from '@testing-library/react'
import { Provider } from 'react-redux'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import store from '../../store/store'
import { PPRegistrationDone } from './PPRegistrationDone'

const renderComponent = () =>
  render(
    <Provider store={store}>
      <MemoryRouter initialEntries={['/done']}>
        <Routes>
          <Route path="/done" element={<PPRegistrationDone />} />
          <Route path="/" element="Start" />
        </Routes>
      </MemoryRouter>
    </Provider>
  )

it('should render without issues', () => {
  expect(() => renderComponent()).not.toThrow()
})

it('shows the title and the heading in IDS\'s type, the info alert and "Till Webcert"', () => {
  renderComponent()

  expect(screen.getByRole('heading', { name: 'Skapa konto', level: 1 })).toHaveClass('ids-heading-l')
  expect(screen.getByRole('heading', { name: 'Ditt konto är skapat', level: 2 })).toHaveClass('ids-heading-m')
  expect(screen.getByText(/har hämtats från Socialstyrelsen kan du logga in/, { selector: '.ids-alert--info p' })).toBeInTheDocument()
  expect(screen.getByText(/behöver hämtas från Socialstyrelsen får du ett mejl/, { selector: '.ids-alert--info p' })).toBeInTheDocument()
  expect(screen.getByText(/De uppgifter du har lämnat om dig själv/, { selector: '.ids-alert--info p' })).toBeInTheDocument()
  expect(screen.getByRole('button', { name: 'Till Webcert' })).toBeInTheDocument()
})
