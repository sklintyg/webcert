import { CustomButton } from '../../components/Inputs/CustomButton'

interface Props {
  searchTooltip: string
  resetTooltip: string
  onSearch: () => void
  onReset: () => void
  isSearchEnabled: boolean
}

const ListFilterButtons = ({ searchTooltip, onSearch, onReset, isSearchEnabled, resetTooltip }: Props) => {
  return (
    // Figma 50:3268: size m, the secondary action first and the primary last.
    <div className="flex gap-3">
      <CustomButton buttonStyle="secondary" text="Återställ sökfilter" tooltip={resetTooltip} onClick={onReset} size="m" />
      <CustomButton buttonStyle="primary" text="Sök" tooltip={searchTooltip} onClick={onSearch} disabled={!isSearchEnabled} size="m" />
    </div>
  )
}

export default ListFilterButtons
