import styled from 'styled-components'
import { classNames } from '../../commonComponents/utils/classNames'

const StyledButton = styled.button`
  border: none;
  background: none;
`

interface Props {
  onClick: () => void
  className?: string
  isUp: boolean
  label?: string
}

/** IDS 9.6.1's small chevron, pointing down while closed and turned up while open. */
const ArrowToggle = ({ onClick, className, isUp, label = 'Fäll ut/in innehåll' }: Props) => {
  return (
    <StyledButton onClick={onClick} tabIndex={-1} className={className} data-testid="arrowToggle" aria-expanded={isUp} aria-label={label}>
      <span
        className={classNames('ids-icon-chevron-down-small ids-icon--color-preset-1', isUp && 'ids-icon--rotate-180')}
        aria-hidden="true"
      />
      <span className="ids-sr-only" aria-hidden="true">
        {label}
      </span>
    </StyledButton>
  )
}

export default ArrowToggle
