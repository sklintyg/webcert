import { useDispatch } from 'react-redux'
import ErrorModalBase from './ErrorModalBase'
import type { ModalProps } from './errorUtils'
import { reloadPage } from './errorUtils'

export const RELOAD_CONFIRM_BUTTON_TEXT = 'Ladda om'
export const RELOAD_CLOSE_BUTTON_TEXT = 'Stäng'

const ReloadModal = ({ errorData, title, children }: ModalProps & { title: string }) => {
  const dispatch = useDispatch()

  return (
    <ErrorModalBase
      errorData={errorData}
      title={title}
      confirmButtonText={RELOAD_CONFIRM_BUTTON_TEXT}
      closeButtonText={RELOAD_CLOSE_BUTTON_TEXT}
      onConfirm={reloadPage(errorData, dispatch)}
    >
      {children}
    </ErrorModalBase>
  )
}

export default ReloadModal
