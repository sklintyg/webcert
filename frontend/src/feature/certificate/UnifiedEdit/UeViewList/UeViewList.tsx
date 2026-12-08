import { Badge } from '../../../../components/UnifiedView/Badge'
import type { CertificateDataElement, ValueViewList, ConfigUeViewList, ValueViewText } from '../../../../types'

interface Props {
  question: CertificateDataElement
}

const UeViewList = ({ question }: Props) => {
  const value = question.value as ValueViewList
  const questionConfig = question.config as ConfigUeViewList

  return (
    <div className="grid grid-cols-12 gap-[0.9375rem]">
      <div className="col-span-6">
        {questionConfig.label ? <label>{questionConfig.label}</label> : ''}
        <Badge>
          {value && (
            <ul>
              {value.list.map((i: ValueViewText, index: number) => (
                <li key={index}>{i.text}</li>
              ))}
            </ul>
          )}
        </Badge>
      </div>
    </div>
  )
}

export default UeViewList
