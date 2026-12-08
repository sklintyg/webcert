import styled from 'styled-components'

// Both cause-of-death cards, the signed one (1016:16050) and the draft (1016:15551), draw the letter
// at 48 px in the body text's font and colour, 48 px (var(--ids-48)) before the fields beside it.
// IDS 9.6.1 has no 48 px type style, so it takes the body-text tokens at 3rem. The column is wider
// than the widest glyph (D, 35 px), so the fields beside A–D start at one x. A div, not a p: IDS's
// `.ids--light p { margin: 0 }` would outrank the margin.
export const CauseOfDeathLetter = styled.div`
  flex-shrink: 0;
  min-width: 2.5rem;
  margin-right: var(--ids-48);
  color: var(--ids-color-surface-text-on-default);
  font-family: var(--ids-font-family-body-text);
  font-weight: var(--ids-font-weight-body-text);
  font-size: 3rem;
  line-height: 1;
`
