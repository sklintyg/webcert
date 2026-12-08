import { UvText } from '../../../../components/UnifiedView/UvText/UvText'
import type { CertificateDataElement, ConfigUeViewText, ValueViewText } from '../../../../types'

interface Props {
  question: CertificateDataElement
}

const UeViewText = ({ question }: Props) => {
  const questionConfig = question.config as ConfigUeViewText

  return (
    <div className="grid grid-cols-12 gap-[0.9375rem]">
      <div className="col-span-6">
        {questionConfig.label && <label>{questionConfig.label}</label>}
        <UvText value={question.value as ValueViewText} />
      </div>
    </div>
  )
}

export default UeViewText
