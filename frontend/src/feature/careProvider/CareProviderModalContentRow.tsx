import type { MouseEventHandler } from 'react'
import styled from 'styled-components'
import { NameButton } from '../../components/Table/ExpandableTableRow'
import type { Unit, UnitStatistic } from '../../types'

/**
 * A sub-unit's row, Figma 786:12197: tinted across, as IDS's information background. `&&&`
 * outranks `ids-data-table`'s own cell rules.
 */
const SubRow = styled.tr`
  &&& > td {
    background-color: var(--ids-color-feedback-background-information);
  }
`

/**
 * The name cell. A sub-unit's carries IDS's `ids-table__sub-row`, its left border widened to
 * Figma's 10 px; a care unit's, which has no chevron, is inset by the chevron and its gap. Either
 * way the name starts 40 px from the table's edge, under the names of the expandable rows.
 */
const NameCell = styled.td<{ $subUnit: boolean }>`
  &&& {
    padding-left: ${(props) => (props.$subUnit ? '1.875rem' : 'var(--ids-40)')};
    ${(props) => props.$subUnit && 'border-left-width: 0.625rem;'}
  }
`

export function CareProviderModalContentRow({
  unit,
  name,
  loggedIn,
  onChoose,
  questionsOnUnit,
  draftsOnUnit,
  expanded = false,
}: {
  unit: Unit
  name: string
  loggedIn: boolean
  expanded?: boolean
  statistics?: UnitStatistic
  questionsOnUnit?: string
  draftsOnUnit?: string
  onChoose: MouseEventHandler
}) {
  const cells = (
    <>
      <NameCell $subUnit={expanded} className={expanded ? 'ids-table__sub-row' : undefined}>
        <NameButton
          className="ids-link ids-link--small"
          $bold={loggedIn}
          type="button"
          id={unit.unitId}
          onClick={onChoose}
          disabled={loggedIn}
        >
          {name}
        </NameButton>
      </NameCell>
      {questionsOnUnit && <td>{questionsOnUnit}</td>}
      {draftsOnUnit && <td>{draftsOnUnit}</td>}
    </>
  )

  return expanded ? <SubRow>{cells}</SubRow> : <tr>{cells}</tr>
}
