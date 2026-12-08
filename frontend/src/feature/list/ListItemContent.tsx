import { getByType } from '@frontend/utils'
import { useNavigate } from 'react-router-dom'
import { CustomButton } from '../../components/Inputs/CustomButton'
import PatientListInfoContent from '../../components/List/PatientListInfoContent'
import type { ForwardedListInfo, ListButtonTooltips, PatientListInfo, ResourceLink } from '../../types'
import { CertificateListItemValueType, ResourceLinkType } from '../../types'
import { formatDate } from '../../utils'
import ForwardCertificateButton from '../certificate/Buttons/ForwardCertificateButton'
import RenewCertificateButton from '../certificate/Buttons/RenewCertificateButton'

export function ListItemContent({
  value,
  valueType,
  tooltips,
  links,
  certificateId,
}: Readonly<{
  value: string | boolean | PatientListInfo | ForwardedListInfo | ResourceLink[]
  valueType: CertificateListItemValueType
  tooltips: ListButtonTooltips
  links: ResourceLink[]
  certificateId: string
}>) {
  const navigate = useNavigate()

  const openCertificate = (id: string) => {
    navigate('/certificate/' + id)
  }

  const getOpenCertificateButton = () => {
    const link = getByType(links, ResourceLinkType.READ_CERTIFICATE)
    if (link) {
      return (
        <td>
          <CustomButton
            tooltip={
              tooltips[CertificateListItemValueType.OPEN_BUTTON] ? tooltips[CertificateListItemValueType.OPEN_BUTTON] : link.description
            }
            buttonStyle="secondary"
            size="s"
            icon="log"
            onClick={() => openCertificate(certificateId)}
          >
            {link.name}
          </CustomButton>
        </td>
      )
    } else {
      return <td />
    }
  }

  const getRenewCertificateButton = () => {
    const link = getByType(links, ResourceLinkType.RENEW_CERTIFICATE)
    if (link) {
      return (
        <td>
          <RenewCertificateButton
            name={link.name}
            description={
              tooltips[CertificateListItemValueType.RENEW_BUTTON] ? tooltips[CertificateListItemValueType.RENEW_BUTTON] : link.description
            }
            enabled={link.enabled}
            functionDisabled={false}
            body={link.body}
            certificateId={certificateId}
            buttonStyle="secondary"
            size="s"
          />
        </td>
      )
    } else {
      return <td />
    }
  }

  const getForwardedButton = (info: ForwardedListInfo) => {
    const forwardDraft = getByType(links, ResourceLinkType.FORWARD_CERTIFICATE)
    const forwardQuestion = getByType(links, ResourceLinkType.FORWARD_QUESTION)
    const link = forwardDraft ?? forwardQuestion
    if (link && info) {
      return (
        <td>
          <ForwardCertificateButton
            name={link.name}
            description={tooltips[CertificateListItemValueType.FORWARD] ? tooltips[CertificateListItemValueType.FORWARD] : link.description}
            functionDisabled={false}
            enabled={link.enabled}
            forwarded={info.forwarded}
            unitName={info.unitName}
            careProviderName={info.careProviderName}
            certificateId={certificateId}
            certificateType={info.certificateType}
            type={link.type}
            buttonStyle="secondary"
            size="s"
          />
        </td>
      )
    } else {
      return <td />
    }
  }

  const getListItemContent = () => {
    switch (valueType) {
      case CertificateListItemValueType.TEXT:
        return <td>{value as string}</td>
      case CertificateListItemValueType.DATE:
        return <td>{formatDate(value as string)}</td>
      case CertificateListItemValueType.PATIENT_INFO:
        return (
          <td>
            <PatientListInfoContent info={value as PatientListInfo} />
          </td>
        )
      case CertificateListItemValueType.OPEN_BUTTON:
        return getOpenCertificateButton()
      case CertificateListItemValueType.RENEW_BUTTON:
        return getRenewCertificateButton()
      case CertificateListItemValueType.FORWARD_BUTTON:
        return getForwardedButton(value as ForwardedListInfo)
      case CertificateListItemValueType.FORWARD:
        return value ? (
          <td className="text-center">
            <span className="ids-icon-check-small ids-icon--color-preset-1" aria-hidden="true" />
          </td>
        ) : (
          <td />
        )
      case CertificateListItemValueType.HIDDEN:
      default:
        return <td />
    }
  }

  return getListItemContent()
}
