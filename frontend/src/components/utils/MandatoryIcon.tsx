import styled from 'styled-components'

// Floated, the star stays on the line of the text after it, a heading, a paragraph or a label, as
// Figma 7:5241 draws it, without changing its users' markup. The float is live wherever the star is
// not a direct flex item, as inside QuestionHeaderAccordion's HeaderErrorHighlight; in Category's
// HelpTextToggle row and in the address grids' label cells it is a flex item, where the float has
// no effect.
// Its line is 1.25rem, the smallest line it precedes (Heading XS, small text), so a heading's second
// line is not indented by the star; the glyph keeps its 1.5rem size.
// The gap is 8 px: Figma draws 10, and IDS has no step between --ids-8 and --ids-12.
// The asterisk is drawn high in its glyph, its middle 6 px under the top of its line, so it is moved
// down, the glyph alone, by `top`, to the middle of the line after it: 4 px to the middle of a 1.25rem
// line (Heading XS, small text), 6 px to that of a 1.5rem line (Heading S, a label). Measured in the app.
const Icon = styled.span`
  position: relative;
  top: var(--ids-4);
  float: left;
  margin-right: var(--ids-8);
  font-size: 1.5rem;
  line-height: 1.25rem;
  font-weight: 400 !important;

  &:has(+ h3),
  &:has(+ label) {
    top: var(--ids-6);
  }
`

const MandatoryIcon = () => (
  <Icon data-testid="mandatory-icon" className="text-error">
    *
  </Icon>
)

export default MandatoryIcon
