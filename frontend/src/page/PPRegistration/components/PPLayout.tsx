import { useEffect } from 'react'
import { Outlet, useLocation, useNavigate } from 'react-router-dom'
import CommonLayout from '../../../components/commonLayout/CommonLayout'
import WebcertHeader from '../../../components/header/WebcertHeader'
import { useGetHOSPInformationQuery } from '../../../store/pp/ppApi'
import { useAppSelector } from '../../../store/store'
import { ResourceLinkType } from '../../../types'
import { ResourceAccess } from '../../../utils/ResourceAccess'

const steps = ['', 'step-1', 'step-2', 'step-3', 'preview', 'done']

export function PPLayout() {
  useGetHOSPInformationQuery()
  const location = useLocation()
  const navigate = useNavigate()
  const hasSomeStepOneData = useAppSelector((state) => Object.values(state.ui.pp.step01.data).some(Boolean))
  const hasSomeStepTwoData = useAppSelector((state) => Object.values(state.ui.pp.step02.data).some(Boolean))
  const path = location.pathname.split('/').at(-1)

  useEffect(() => {
    if (path) {
      if (steps.indexOf(path) > 1 && !hasSomeStepOneData) {
        navigate('/register/step-1')
      } else if (steps.indexOf(path) > 2 && !hasSomeStepTwoData) {
        navigate('/register/step-2')
      }
    }
  }, [hasSomeStepOneData, hasSomeStepTwoData, location.pathname, navigate, path])

  let title: string | null = null
  if (path) {
    if (steps.includes(path) && steps.indexOf(path) <= 4) {
      title = `Skapa konto: Steg ${steps.indexOf(path)} av 4`
    }
  }

  return (
    <ResourceAccess linkType={ResourceLinkType.ACCESS_REGISTER_PRIVATE_PRACTITIONER}>
      <CommonLayout header={<WebcertHeader />}>
        {title && <h1 className="ids-heading-l ids-mb-5">{title}</h1>}
        <Outlet />
      </CommonLayout>
    </ResourceAccess>
  )
}
