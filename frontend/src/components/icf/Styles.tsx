import styled from 'styled-components'
import { getFilter } from '../../utils'

export const Root = styled.div`
  position: relative;
  height: 0;
  z-index: var(--IDS-Z-FLOATING);
`

// Figma 413:8868's panel: IDS's elevated surface, as the suggestion list and the date picker's calendar take it
export const Panel = styled.div`
  overflow: hidden;
  border: 0.0625rem solid var(--ids-color-surface-border-elevated-1);
  border-radius: var(--ids-border-radius-medium);
  box-shadow: var(--IDS-BOX-SHADOW-ELEVATED-2);
  background-color: var(--ids-color-surface-background-default);
`

// a divider between two groups of categories, none under a group's heading
export const CategoryWrapper = styled.div`
  padding: 0.75rem;
  padding-bottom: 0;

  & + & {
    border-top: 0.0625rem solid var(--ids-color-surface-border-default);
  }
`

export const ButtonWrapper = styled.div`
  display: flex;
  gap: 0.5em;
`

// the link at the left and "Stäng" at the right, in that order in the DOM too, under a divider
export const Footer = styled.div`
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 0.0625rem solid var(--ids-color-surface-border-default);
`

export const ScrollDiv = styled.div`
  overflow: auto;
  max-height: 300px;
`

export const ValuesWrapper = styled.div`
  display: flex;
  gap: 0.5rem;
  flex-shrink: 0;
  align-items: start;
  flex-wrap: wrap;
`

export const WhiteLogo = styled.img`
  width: 20px;
  height: 20px;
  margin-right: 5px;
  filter: ${getFilter('white')};
`
