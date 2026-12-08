import type { FMBDiagnosisCodeInfo } from '../../types'
import ExternalLinkIcon from '../image/image/ExternalLinkIcon'

interface Props {
  fmbDiagnosisCodeInfo: FMBDiagnosisCodeInfo
}

const FMBPanelDiagnosisInfoLink = ({ fmbDiagnosisCodeInfo }: Props) => {
  if (!fmbDiagnosisCodeInfo.referenceLink) {
    return null
  }

  const description = (fmbDiagnosisCodeInfo.referenceDescription ?? '').trimEnd()
  const lastWordStart = description.lastIndexOf(' ') + 1

  return (
    <div className="ids-small ids-px-5 ids-py-3">
      <p className="ids-heading-xs">Mer information</p>
      <a href={fmbDiagnosisCodeInfo.referenceLink} target="_blank" rel="noreferrer">
        {description.slice(0, lastWordStart)}
        <span className="whitespace-nowrap">
          {description.slice(lastWordStart)}
          <ExternalLinkIcon />
        </span>
      </a>
    </div>
  )
}

export default FMBPanelDiagnosisInfoLink
