import '@inera/ids-design/components/card/card.css'
import {isEqual} from 'lodash-es'
import {useEffect, useRef} from 'react'
import {useDispatch} from 'react-redux'
import {scroller} from 'react-scroll'
import styled from 'styled-components'
import InfoBox from '../../components/utils/InfoBox'
import SpinnerBackdrop from '../../components/utils/SpinnerBackdrop'
import {clearGotoCertificateDataElement} from '../../store/certificate/certificateActions'
import type {CertificateStructure} from '../../store/certificate/certificateSelectors'
import {
  getCertificateDataElements,
  getCertificateResourceLink,
  getGotoId,
  getIsComplementingCertificate,
  getIsShowSpinner,
  getIsSigned,
  getSpinnerText,
} from '../../store/certificate/certificateSelectors'
import {useAppSelector} from '../../store/store'
import {CertificateDataElementStyleEnum, ConfigTypes, ResourceLinkType} from '../../types'
import CareUnit from './CareUnit/CareUnit'
import Category from './Category/Category'
import {CertificateFooter} from './CertificateFooter/CertificateFooter'
import CertificateValidation from './CertificateValidation'
import PatientAddressInfo from './PatientAddress/PatientAddressInfo'
import {QuestionValidationError} from './Question/QuestionValidationError'
import {QuestionWithSubQuestions} from './Question/QuestionWithSubQuestions'
import ResponsibleHospName from './ResponsibleHospName'
import SigningForm from './Signing/SigningForm'

const Wrapper = styled.div`
  overflow-y: auto;
  height: 100%;

  -webkit-transform: translateZ(0); // Fix for disappearing sign button INTYGFV-14332

  .contentPaperWrapper {
    padding-left: 32px;
    padding-right: 32px;
  }
`

// The attrs' type names className a string, so a card can add an IDS modifier such as ids-card--border-top.
const CategoryWrapper = styled.div.attrs<object, { className: string; 'data-testid': string }>({
  className: 'ids-card ',
  'data-testid': 'certificate-card',
})`
  :empty {
    display: none;
  }
  :not(:last-child) {
    margin-bottom: var(--ids-20);
  }
`

const Certificate = () => {
  const dispatch = useDispatch()
  const certificateStructure = useAppSelector(getCertificateDataElements, isEqual)
  const showSpinner = useAppSelector(getIsShowSpinner)
  const spinnerText = useAppSelector(getSpinnerText)
  const gotoId = useAppSelector(getGotoId)
  const isComplementingCertificate = useAppSelector(getIsComplementingCertificate)
  const isSigned = useAppSelector(getIsSigned())
  const certificateContainerRef = useRef<HTMLDivElement>(null)
  const certificateContainerId = 'questions-container'
  const showPatientAddress = useAppSelector(getCertificateResourceLink(ResourceLinkType.DISPLAY_PATIENT_ADDRESS_IN_CERTIFICATE))

  useEffect(() => {
    if (gotoId) {
      scroller.scrollTo(gotoId, {
        duration: 250,
        smooth: true,
        containerId: certificateContainerId,
        offset: -80,
      })
      dispatch(clearGotoCertificateDataElement())
    }
  }, [gotoId, dispatch])

  const filterHidden = (data: CertificateStructure): boolean => {
    if (!data.style || isSigned) return true
    return data.style !== CertificateDataElementStyleEnum.HIDDEN
  }

  return (
    <SpinnerBackdrop open={showSpinner} spinnerText={spinnerText}>
      <Wrapper id={certificateContainerId} ref={certificateContainerRef} className="ids-bg-2 ids-p-5">
        {isComplementingCertificate && (
          <InfoBox type="observe" additionalStyles="ids-mt-4">
            <p> Försäkringskassan har begärt kompletteringar på intyget. </p>
          </InfoBox>
        )}
        <ResponsibleHospName />
        {showPatientAddress && (
          <CategoryWrapper>
            <PatientAddressInfo />
          </CategoryWrapper>
        )}
        {certificateStructure &&
          certificateStructure
            .filter((data) => filterHidden(data))
            .reduce((result, data) => {
              const last = result[result.length - 1]
              if (data.component === ConfigTypes.CATEGORY) {
                return [...result, [data]]
              } else if (last) {
                return [...result.slice(0, -1), [...last, data]]
              }
              return result
            }, [] as CertificateStructure[][])
            .map((structure, index) => {
              const category = structure[0].component === ConfigTypes.CATEGORY ? structure[0] : null
              return (
                <CategoryWrapper key={index}>
                  {structure.map(({ id, subQuestionIds, component }) => {
                    if (component === ConfigTypes.CATEGORY) {
                      return <Category key={id} id={id} />
                    } else {
                      return <QuestionWithSubQuestions key={id} questionIds={[id, ...subQuestionIds]} />
                    }
                  })}
                  {category && <QuestionValidationError id={category.id} />}
                </CategoryWrapper>
              )
            })}
        <CategoryWrapper className="ids-card--border-top">
          <CareUnit />
        </CategoryWrapper>
        <CertificateValidation />
        <CertificateFooter />
        <SigningForm />
      </Wrapper>
    </SpinnerBackdrop>
  )
}

export default Certificate
