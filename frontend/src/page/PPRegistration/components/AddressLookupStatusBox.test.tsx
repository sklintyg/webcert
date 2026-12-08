import { render, screen, waitFor } from '@testing-library/react'
import axios from 'axios'
import MockAdapter from 'axios-mock-adapter'
import { Provider } from 'react-redux'
import { api } from '../../../store/api'
import { resetForm, updateField } from '../../../store/pp/ppStep02ReducerSlice'
import store from '../../../store/store'
import { AddressLookupStatusBox } from './AddressLookupStatusBox'

let fakeAxios: MockAdapter

const getBySelector = (selector: string) => screen.getByText(() => true, { selector })

const renderComponent = (wrapperClassName?: string) =>
  render(
    <Provider store={store}>
      <AddressLookupStatusBox wrapperClassName={wrapperClassName} />
    </Provider>
  )

describe('AddressLookupStatusBox', () => {
  beforeEach(() => {
    fakeAxios = new MockAdapter(axios)
  })

  afterEach(() => {
    fakeAxios.restore()
    store.dispatch(resetForm())
    store.dispatch(api.util.resetApiState())
  })

  it("shows the address lookup's error in an alert when the lookup for the current postcode fails", async () => {
    fakeAxios.onGet('/api/config/area/12345').reply(500)
    renderComponent()

    // The postcode's listener fires the lookup
    store.dispatch(updateField({ field: 'zipCode', value: '12345' }))

    const text = await screen.findByText('Ett tekniskt fel har uppstått. Adressuppgifter kan inte hämtas. Försök igen senare.')
    expect(screen.getByRole('alert')).toContainElement(text)
  })

  it('renders nothing without a postcode, nor when the lookup for the postcode succeeds', async () => {
    fakeAxios
      .onGet('/api/config/area/12345')
      .reply(200, [{ zipCode: '12345', city: 'Stockholm', municipality: 'Stockholm', county: 'Stockholm' }])
    const { container } = renderComponent()

    expect(container).toBeEmptyDOMElement()

    store.dispatch(updateField({ field: 'zipCode', value: '12345' }))
    await waitFor(() => {
      expect(api.endpoints.getZipCodeInfo.select('12345')(store.getState()).isSuccess).toBe(true)
    })

    expect(container).toBeEmptyDOMElement()
  })

  it('puts the alert in a div with the wrapper class when the lookup fails', async () => {
    fakeAxios.onGet('/api/config/area/12345').reply(500)
    renderComponent('ids-mb-5')

    store.dispatch(updateField({ field: 'zipCode', value: '12345' }))

    const statusBox = await screen.findByRole('alert')
    expect(getBySelector('div.ids-mb-5')).toContainElement(statusBox)
  })

  it('renders no wrapper div when the lookup for the postcode succeeds', async () => {
    fakeAxios
      .onGet('/api/config/area/12345')
      .reply(200, [{ zipCode: '12345', city: 'Stockholm', municipality: 'Stockholm', county: 'Stockholm' }])
    const { container } = renderComponent('ids-mb-5')

    store.dispatch(updateField({ field: 'zipCode', value: '12345' }))
    await waitFor(() => {
      expect(api.endpoints.getZipCodeInfo.select('12345')(store.getState()).isSuccess).toBe(true)
    })

    expect(container).toBeEmptyDOMElement()
  })
})
