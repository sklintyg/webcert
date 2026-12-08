import ErrorModalBase from './ErrorModalBase'
import type { ModalProps } from './errorUtils'

export const MODULE_PROBLEM_TITLE = 'Tekniskt fel'
export const MODULE_PROBLEM_MESSAGE = 'Utkastet kunde inte sparas. Om problemet kvarstår, kontakta din lokala IT-administratör.'

const ModuleProblem = ({ errorData }: ModalProps) => {
  return (
    <ErrorModalBase errorData={errorData} title={MODULE_PROBLEM_TITLE}>
      <p>{MODULE_PROBLEM_MESSAGE}</p>
    </ErrorModalBase>
  )
}

export default ModuleProblem
