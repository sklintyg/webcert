import '@inera/ids-design/components/form/spinner/spinner.css'
import { classNames } from '../../commonComponents/utils/classNames'

interface Props {
  text?: string
  size?: 'small' | 'large' | undefined
  className?: string
}

/**
 * The spinner in CSS only, written from `@inera/ids-design` 9.6.1's `spinner` and the markup
 * `@inera/ids-react`'s `IDSSpinner` renders: three bounces, the third with no rule of its own in the
 * CSS. The text under it stays visible, in IDS's small or preamble size.
 */
const Spinner = ({ text, size, className }: Props) => {
  return (
    <div data-testid="spinner">
      <div className={classNames('ids-spinner', className)}>
        <div className="ids-bounce-1"></div>
        <div className="ids-bounce-2"></div>
        <div className="ids-bounce-3"></div>
      </div>
      <p className={classNames(size === 'small' ? 'ids-small' : 'ids-preamble', 'ids-pt-3')}>{text}</p>
    </div>
  )
}

export default Spinner
