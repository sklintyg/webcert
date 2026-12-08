import { useAppSelector } from '../../../store/store'
import { isEqual } from 'lodash-es'
import { css } from 'styled-components'
import { Badge } from '../../../components/UnifiedView/Badge'
import { getCertificateMetaData } from '../../../store/certificate/certificateSelectors'
import CategoryHeader from '../Category/CategoryHeader'
import CategoryTitle from '../Category/CategoryTitle'
import QuestionWrapper from '../Question/QuestionWrapper'

const additionalContentStyles = css`
  p + p {
    margin-top: 0;
  }
`

const UvPatientAddress = () => {
  const metadata = useAppSelector(getCertificateMetaData, isEqual)

  return !metadata ? null : (
    <>
      <CategoryHeader>
        <CategoryTitle>Patientens adressuppgifter</CategoryTitle>
      </CategoryHeader>
      <QuestionWrapper additionalStyles={additionalContentStyles}>
        <Badge>
          <p>{metadata.patient.street}</p>
          <p>
            {metadata.patient.zipCode} {metadata.patient.city}
          </p>
        </Badge>
      </QuestionWrapper>
    </>
  )
}

export default UvPatientAddress
