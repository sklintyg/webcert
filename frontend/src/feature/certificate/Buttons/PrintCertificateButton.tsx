import { isDraft } from '@reduxjs/toolkit'
import React from 'react'
import { useDispatch } from 'react-redux'
import styled from 'styled-components'
import { CustomButton } from '../../../components/Inputs/CustomButton'
import type { ButtonSize } from '../../../components/Inputs/CustomButton'
import ButtonWithConfirmModal from '../../../components/utils/Modal/ButtonWithConfirmModal'
import { printCertificate } from '../../../store/certificate/certificateActions'
import type { CertificateMetadata } from '../../../types'
import { isLocked, sanitizeText } from '../../../utils'

interface Props {
  name: string
  description: string
  enabled: boolean
  body?: string
  certificateMetadata: CertificateMetadata
  size?: ButtonSize
}

const IFrame = styled.iframe`
  display: none;
`

const PrintCertificateButton = ({ name, description, enabled, certificateMetadata, body, size }: Props) => {
  const dispatch = useDispatch()
  const iframeRef = React.useRef<HTMLIFrameElement>(null)

  return (
    <>
      <IFrame ref={iframeRef}></IFrame>
      {body ? (
        <ButtonWithConfirmModal
          description={description}
          disabled={!enabled}
          buttonStyle="primary"
          name={name}
          modalTitle={isDraft(certificateMetadata) || isLocked(certificateMetadata) ? 'Skriv ut utkast' : 'Skriv ut intyg'}
          icon="print"
          onConfirm={() => iframeRef.current && dispatch(printCertificate({ ...certificateMetadata, iframe: iframeRef.current }))}
          confirmButtonText="Skriv ut"
          buttonTestId="print-certificate-button"
          size={size}
        >
          <div dangerouslySetInnerHTML={sanitizeText(body)}></div>
        </ButtonWithConfirmModal>
      ) : (
        <CustomButton
          tooltip={description}
          disabled={!enabled}
          buttonStyle="primary"
          data-testid="print-certificate-button"
          text={name}
          icon="print"
          onClick={() => iframeRef.current && dispatch(printCertificate({ ...certificateMetadata, iframe: iframeRef.current }))}
          size={size}
        />
      )}
    </>
  )
}

export default PrintCertificateButton
