import styled from 'styled-components'

/** A list row with a line below it but the last; the rows sit in a grid with a row gap, such as iu-grid-rows, which spaces the line from the next row. */
export const DividedRow = styled.div`
  &:not(:last-child) {
    padding-bottom: 1.25rem;
    border-bottom: 0.0625rem solid var(--IDS-DIVIDER__COLOR);
  }
`
