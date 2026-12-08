import WCDynamicLink from '../../../utils/WCDynamicLink'
import ErrorModalBase from './ErrorModalBase'
import type { ModalProps } from './errorUtils'

export const PU_PROBLEM_TITLE = 'Personuppgiftstjänsten svarar inte'
export const PU_PROBLEM_MESSAGE =
  'Åtgärden kan inte genomföras eftersom den kräver att personuppgifter kan hämtas från personuppgiftsregistret. Prova igen om en stund.'
export const PU_PROBLEM_MESSAGE_2 = 'Om problemet kvarstår, kontakta i förstahand din lokala IT-avdelning och i andrahand '

const PuProblem = ({ errorData }: ModalProps) => {
  return (
    <ErrorModalBase errorData={errorData} title={PU_PROBLEM_TITLE}>
      <p>{PU_PROBLEM_MESSAGE}</p>
      <p>
        {PU_PROBLEM_MESSAGE_2}
        <WCDynamicLink linkKey={'ineraKundserviceAnmalFel'} />.
      </p>
    </ErrorModalBase>
  )
}

export default PuProblem
