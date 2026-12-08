import type { ReactNode } from 'react'
import { Fragment, useState } from 'react'
import styled from 'styled-components'
import { classNames } from '../../commonComponents/utils/classNames'
import { LinkButton } from '../../styles/styledComponents'

/**
 * A unit's name, as IDS's link at the cell's text size (`ids-link ids-link--small`). Disabled, the
 * logged-in unit, it cannot be chosen and keeps its rest colour on hover; `$bold` draws it bold.
 * Shared by the care unit's row here and the dialog's other rows.
 */
export const NameButton = styled(LinkButton)<{ $bold?: boolean }>`
  padding: 0;
  text-align: left;

  &&& {
    ${(props) => props.$bold && 'font-weight: var(--ids-font-weight-label);'}
  }

  &:disabled {
    cursor: default;
  }

  &:disabled:hover {
    color: var(--IDS-LINK--COLOR-PRESET-1__COLOR);
  }
`

/** The chevron and the name side by side, 8 px apart; a long name wraps beside the chevron, not under it. */
const NameLayout = styled.div`
  display: flex;
  align-items: center;
  gap: var(--ids-8);
`

/**
 * The chevron, Figma 786:12197: IDS's 16 px chevron in the link colour, with IDS's hover. A native
 * button in the tab order, so Enter and Space expand and collapse the row.
 */
const ToggleButton = styled.button`
  display: inline-flex;
  flex-shrink: 0;
  border: none;
  background: none;
  padding: 0;
  cursor: pointer;

  &:focus-visible {
    outline: 0.125rem solid var(--IDS-FOCUS__OUTLINE-COLOR);
    outline-offset: 0.125rem;
  }
`

const RowName = styled(NameButton)`
  flex: 1;
  min-width: 0;
`

interface Props {
  rowContent: string[]
  id: string
  handleClick: (event: React.MouseEvent) => void
  disabled?: boolean
  children: ReactNode
}

const ExpandableTableRow = ({ rowContent, id, handleClick, children, disabled }: Props) => {
  const [isExpanded, setIsExpanded] = useState(false)

  const handleToggle = () => {
    setIsExpanded(!isExpanded)
  }

  return (
    <Fragment key={id}>
      <tr>
        {rowContent.map((cell, idx) => {
          if (idx === 0) {
            return (
              <td key={idx}>
                <NameLayout>
                  <ToggleButton
                    type="button"
                    onClick={handleToggle}
                    aria-expanded={isExpanded}
                    aria-label="Fäll ut/in innehåll"
                    data-testid="arrowToggle"
                  >
                    <span
                      className={classNames(
                        isExpanded ? 'ids-icon-chevron-up' : 'ids-icon-chevron-down',
                        'ids-icon--s ids-icon--color-preset-1 ids-icon--interactive'
                      )}
                      aria-hidden="true"
                    />
                  </ToggleButton>
                  <RowName
                    className="ids-link ids-link--small"
                    $bold={disabled}
                    type="button"
                    id={id}
                    onClick={handleClick}
                    disabled={disabled}
                  >
                    {cell}
                  </RowName>
                </NameLayout>
              </td>
            )
          }

          return <td key={idx}>{cell}</td>
        })}
      </tr>
      {isExpanded ? children : null}
    </Fragment>
  )
}

export default ExpandableTableRow
