import type { EnhancedStore } from '@reduxjs/toolkit'
import { render, screen } from '@testing-library/react'
import { Provider } from 'react-redux'
import { updateCertificate } from '../../store/certificate/certificateActions'
import { configureApplicationStore } from '../../store/configureApplicationStore'
import { updateUser } from '../../store/user/userActions'
import ResponsibleHospName from './ResponsibleHospName'
import { fakeCertificate, fakeCertificateMetaData, fakeUser } from '../../faker'
import { CertificateStatus, ResourceLinkType } from '../../types'

let testStore: EnhancedStore

const queryBySelector = (selector: string) => screen.queryByText(() => true, { selector })

const renderDefaultComponent = () => {
  render(
    <Provider store={testStore}>
      <ResponsibleHospName />
    </Provider>
  )
}

const RESPONSIBLE_HOSP_NAME = 'Doctor Test-Doctorsson'
const RESPONSIBLE_CERTIFICATE_ISSUER = 'Ansvarig intygsutfärdare'
const NOT_SPECIFIED = 'Ej angivet'

const setState = (certificateStatus: CertificateStatus, responsibleHospName: string, type?: ResourceLinkType, userOrigin?: string) => {
  const certificate = fakeCertificate({
    links: type ? [{ type, name: '', description: '', enabled: true }] : [],
    metadata: fakeCertificateMetaData({ status: certificateStatus, responsibleHospName }),
  })
  testStore.dispatch(updateUser(fakeUser({ origin: userOrigin })))
  testStore.dispatch(updateCertificate(certificate))
}

describe('ResponsibleHospName', () => {
  beforeEach(() => {
    testStore = configureApplicationStore([])
  })

  it('shall not render responsible certificate issuer when user has resource link sign', () => {
    setState(CertificateStatus.UNSIGNED, RESPONSIBLE_HOSP_NAME, ResourceLinkType.SIGN_CERTIFICATE, '')
    renderDefaultComponent()
    expect(screen.queryByText(RESPONSIBLE_CERTIFICATE_ISSUER)).not.toBeInTheDocument()
    expect(screen.queryByText(RESPONSIBLE_HOSP_NAME)).not.toBeInTheDocument()
    expect(screen.queryByText(NOT_SPECIFIED)).not.toBeInTheDocument()
    expect(queryBySelector('.ids-icon-user-large')).not.toBeInTheDocument()
  })

  it('shall not render responsible certificate issuer when certificate status not unsigned', () => {
    setState(CertificateStatus.SIGNED, RESPONSIBLE_HOSP_NAME, ResourceLinkType.SIGN_CERTIFICATE, '')
    renderDefaultComponent()
    expect(screen.queryByText(RESPONSIBLE_CERTIFICATE_ISSUER)).not.toBeInTheDocument()
    expect(screen.queryByText(RESPONSIBLE_HOSP_NAME)).not.toBeInTheDocument()
    expect(screen.queryByText(NOT_SPECIFIED)).not.toBeInTheDocument()
    expect(queryBySelector('.ids-icon-user-large')).not.toBeInTheDocument()
  })

  it('shall not render responsible certificate issuer when user has origin normal', () => {
    setState(CertificateStatus.UNSIGNED, RESPONSIBLE_HOSP_NAME, ResourceLinkType.SIGN_CERTIFICATE, 'normal')
    renderDefaultComponent()
    expect(screen.queryByText(RESPONSIBLE_CERTIFICATE_ISSUER)).not.toBeInTheDocument()
    expect(screen.queryByText(RESPONSIBLE_HOSP_NAME)).not.toBeInTheDocument()
    expect(screen.queryByText(NOT_SPECIFIED)).not.toBeInTheDocument()
    expect(queryBySelector('.ids-icon-user-large')).not.toBeInTheDocument()
  })

  it('shall render responsible certificate issuer with name when user does not have resource link sign and responsible hosp name has value', () => {
    setState(CertificateStatus.UNSIGNED, RESPONSIBLE_HOSP_NAME, ResourceLinkType.FORWARD_CERTIFICATE, 'djupintegration')
    renderDefaultComponent()
    expect(screen.getByText(RESPONSIBLE_CERTIFICATE_ISSUER)).toBeInTheDocument()
    expect(screen.getByText(RESPONSIBLE_HOSP_NAME)).toBeInTheDocument()
  })

  it('shall render responsible certificate issuer not specified when user does not have resource link sign and responsible hosp name is empty string', () => {
    setState(CertificateStatus.UNSIGNED, '', ResourceLinkType.FORWARD_CERTIFICATE, 'djupintegration')
    renderDefaultComponent()
    expect(screen.getByText(RESPONSIBLE_CERTIFICATE_ISSUER)).toBeInTheDocument()
    expect(screen.getByText(NOT_SPECIFIED)).toBeInTheDocument()
  })

  it('shall render responsible certificate issuer when user has origin djupintegration', () => {
    setState(CertificateStatus.UNSIGNED, RESPONSIBLE_HOSP_NAME, ResourceLinkType.FORWARD_CERTIFICATE, 'djupintegration')
    renderDefaultComponent()
    expect(screen.getByText(RESPONSIBLE_CERTIFICATE_ISSUER)).toBeInTheDocument()
    expect(screen.getByText(RESPONSIBLE_HOSP_NAME)).toBeInTheDocument()
  })

  it("shall show IDS's large user glyph at 32 px in the first preset colour, hidden from screen readers, and no image", () => {
    setState(CertificateStatus.UNSIGNED, RESPONSIBLE_HOSP_NAME, ResourceLinkType.FORWARD_CERTIFICATE, 'djupintegration')
    renderDefaultComponent()
    const userIcon = queryBySelector('.ids-icon-user-large')
    expect(userIcon).toHaveClass('text-[2rem]', 'ids-icon--color-preset-1')
    expect(userIcon).not.toHaveClass('ids-icon--l')
    expect(userIcon).toHaveAttribute('aria-hidden', 'true')
    expect(screen.queryByRole('img')).not.toBeInTheDocument()
  })
})
