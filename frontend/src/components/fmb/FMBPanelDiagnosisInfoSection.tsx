import type { FMBDiagnosisCodeInfoForm, FMBDiagnosisCodeInfoFormContentHeading } from '../../types'
import { ExpandableText } from '../utils/ExpandableText'

interface Props {
  header: string
  form?: FMBDiagnosisCodeInfoForm
  contentHeader?: FMBDiagnosisCodeInfoFormContentHeading
}

const FMBPanelDiagnosisInfoSection = ({ header, form, contentHeader }: Props) => {
  const maxTextLength = 250

  const getContent = (): string => {
    let text
    if (!contentHeader) {
      text = (form && form.content[0].text) ?? ''
    } else {
      text = form?.content.find((content) => content.heading === contentHeader)?.text
    }

    return text ?? ''
  }

  return (
    <div className="ids-small ids-px-5 ids-py-3">
      <p className="ids-heading-xs">{header}</p>
      {form ? (
        <div>{<ExpandableText key={header} text={getContent()} maxLength={maxTextLength} />}</div>
      ) : (
        <p className="italic">{'För den angivna diagnosen finns ingen FMB-information för ' + header}</p>
      )}
    </div>
  )
}

export default FMBPanelDiagnosisInfoSection
