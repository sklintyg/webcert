import styled from 'styled-components'

// 54:4159: a read-only answer is body text, with no box. The name is kept for its importers. A list
// is indented 1.5rem, as IDS's ids-bullet-list.
export const Badge = styled.div.attrs({
  className: 'ids-body',
})`
  overflow-wrap: anywhere;
  white-space: pre-wrap;

  ul {
    list-style: unset;
    padding-left: 1.5rem;
  }

  &:empty {
    display: none;
  }
`
