import { complementCertificate } from '../../../store/certificate/certificateActions'
import { useAppDispatch } from '../../../store/store'
import type { ResourceLink } from '../../../types'
import { CustomButton } from '../../Inputs/CustomButton'

export function ComplementButton({ link }: { link: ResourceLink }) {
  const dispatch = useAppDispatch()
  return (
    <CustomButton
      buttonClasses="ids-button--block"
      tooltip={link.description}
      disabled={!link.enabled}
      buttonStyle="primary"
      size="s"
      text={link.name}
      icon="edit"
      onClick={() => dispatch(complementCertificate({ message: '' }))}
    />
  )
}
