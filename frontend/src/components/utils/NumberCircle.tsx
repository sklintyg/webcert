import '@inera/ids-design/components/notification-badge/notification-badge.css'
import { classNames } from '../../commonComponents/utils/classNames'

interface Props {
  number: number | string
  type: 'primary' | 'secondary'
  className?: string
}

/**
 * The count in CSS only, `@inera/ids-design` 9.6.1's `notification-badge`, as `@inera/ids-react`'s
 * `IDSNotificationBadge` renders it. `secondary`, the header tabs' count and the count on an outline
 * button, takes `--info`, as Figma draws the count badge; `primary`, the count on a filled button,
 * takes the white `--secondary`.
 */
export const NumberCircle = ({ number, type, className }: Props) => {
  const modifier = type === 'secondary' ? 'ids-notification-badge--info' : 'ids-notification-badge--secondary'

  return <span className={classNames('ids-notification-badge', modifier, 'ids-ml-2', className)}>{number}</span>
}
