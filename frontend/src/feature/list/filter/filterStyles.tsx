import styled from 'styled-components'

/** A field filter's cell width, Figma 50:6113's 280 px; a date's error text takes it too. */
export const FILTER_CELL_WIDTH = '17.5rem'

interface WrapperProps {
  /** A field filter's cell, `FILTER_CELL_WIDTH` wide; the radio filter's row takes none. */
  cell?: boolean
}

/** A filter's label gap, Figma 50:6113's 4 px, so a focused field's outline leaves its label clear. */
export const FILTER_LABEL_GAP = '4px'

/**
 * A filter's wrapper: its field's label sits `FILTER_LABEL_GAP` above the field, where IDS puts none.
 * A filter set away from its default value looks as one at it: every field keeps IDS's own background.
 */
export const FilterWrapper = styled.div<WrapperProps>`
  ${({ cell }) => cell && `width: ${FILTER_CELL_WIDTH};`}
  .ids-label-wrapper {
    margin-bottom: ${FILTER_LABEL_GAP};
  }
`
