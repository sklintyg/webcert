import { classNames, Tooltip, TooltipContent, TooltipTrigger } from '../../commonComponents'
import type { ReactNode } from 'react'
import { useId } from 'react'
import styled from 'styled-components'
import { QuestionCircleIcon } from '../../images/QuestionCircleIcon'
import { FieldLabelMandatoryAsterix } from './FieldLabelMandatoryAsterix'

/** The tooltip's trigger: the "?" `QuestionCircle` draws, in IDS's interactive text colour, so it follows the theme. */
const HelpIcon = styled.span`
  display: inline-block;
  vertical-align: middle;
  height: 20px;
  width: 20px;
  flex-shrink: 0;
  color: var(--ids-color-interactive-text-default);
`

/**
 * The IDS 9.6.1 label, CSS only: `ids-label-wrapper` > `ids-label` from
 * `@inera/ids-design/styles.css`, with the mandatory mark and the tooltip icon IDS has no class for.
 * `srOnly` hides it but for screen readers, as IDS hides a search field's label.
 */
export function FieldLabel({
  id,
  labelId,
  label,
  tooltip,
  required,
  italic,
  srOnly,
}: Readonly<{
  /** The id of the control the label is for. */
  id?: string
  /** The label's own id, for an element named by `aria-labelledby`. */
  labelId?: string
  label: string
  tooltip?: ReactNode
  required?: boolean
  italic?: boolean
  srOnly?: boolean
}>) {
  const tooltipId = useId()

  return (
    <div className={classNames('ids-label-wrapper flex flex-row gap-1', srOnly && 'ids-label-wrapper--sr-only')}>
      {required && <FieldLabelMandatoryAsterix />}
      <label id={labelId} htmlFor={id} className={classNames('ids-label', italic && 'italic', srOnly && 'ids-label--sr-only')}>
        {label}
      </label>{' '}
      {tooltip && (
        <Tooltip>
          <TooltipTrigger asChild>
            <HelpIcon role="img" tabIndex={0} aria-labelledby={tooltipId}>
              <QuestionCircleIcon style={{ width: '100%', height: '100%', verticalAlign: 'top' }} />
            </HelpIcon>
          </TooltipTrigger>
          <TooltipContent small>
            <div id={tooltipId}>{tooltip}</div>
          </TooltipContent>
        </Tooltip>
      )}
    </div>
  )
}
