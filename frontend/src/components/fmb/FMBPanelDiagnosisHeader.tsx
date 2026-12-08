interface Props {
  title: string
}

const FMBPanelDiagnosisHeader = ({ title }: Props) => {
  return (
    <div className="bg-[color:var(--ids-color-surface-background-alternative)]">
      <p className="ids-heading-xs ids-px-5 ids-py-2">{title}</p>
    </div>
  )
}

export default FMBPanelDiagnosisHeader
