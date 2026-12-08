import type { FMBDiagnosisCodeInfoFormContent } from '../../types'

interface Props {
  info: FMBDiagnosisCodeInfoFormContent
}

const FMBPanelGuidanceInfo = ({ info }: Props) => {
  if (info.text) {
    return (
      <ul className="ids-ml-6 list-disc">
        <li>{info.text}</li>
      </ul>
    )
  }

  return info.list ? (
    <ul className="ids-ml-6 list-disc">
      {info.list.map((item: string) => (
        <li key={item} className="ids-mt-2">
          {item}
        </li>
      ))}
    </ul>
  ) : null
}

export default FMBPanelGuidanceInfo
