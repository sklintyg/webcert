import { IDSCheckButton } from '@inera/ids-react'
import { SrsInformationChoice } from '../../../types'

export const SRS_RECOMMENDATIONS_BUTTON_TEXT = 'Råd och åtgärder'
export const SRS_STATISTICS_BUTTON_TEXT = 'Nationell statistik'

interface Props {
  onChange: (choice: SrsInformationChoice) => void
  currentChoice: SrsInformationChoice
}

/**
 * The two information choices as IDS 9.6.1's check buttons, `IDSCheckButton`, as Figma 1098:28770
 * draws them and as the Ärenden panel's toggles are: the current choice checked. Checking either
 * passes it on, the checked one included, and it stays checked, so one of the two always is.
 */
const SrsInformationChoices = ({ onChange, currentChoice }: Props) => (
  <div className="flex justify-center gap-2">
    <IDSCheckButton
      checked={currentChoice === SrsInformationChoice.RECOMMENDATIONS}
      onChange={() => onChange(SrsInformationChoice.RECOMMENDATIONS)}
    >
      {SRS_RECOMMENDATIONS_BUTTON_TEXT}
    </IDSCheckButton>
    <IDSCheckButton checked={currentChoice === SrsInformationChoice.STATISTICS} onChange={() => onChange(SrsInformationChoice.STATISTICS)}>
      {SRS_STATISTICS_BUTTON_TEXT}
    </IDSCheckButton>
  </div>
)

export default SrsInformationChoices
