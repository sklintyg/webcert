import type { KeyboardEventHandler } from 'react'
import React, { useCallback, useEffect, useRef, useState } from 'react'
import styled from 'styled-components'
import { sanitizeText } from '../../utils'
import TextInput from './TextInput'

interface Props extends React.ComponentProps<typeof TextInput> {
  suggestions: Suggestion[]
  onSuggestionSelected: (value: string) => void
  onClose?: () => void
  getItemText?: (item: string, value: string | number | readonly string[] | undefined) => string
  moreResults?: boolean
  'data-testid'?: string
}

export interface Suggestion {
  label: string
  disabled: boolean
  title: string | null
}

const Root = styled.div`
  position: relative;
`

// IDS 9.6.1 has no listbox and Figma draws no suggestion list: the panel takes IDS's elevated
// surface, as its dropdowns and the datepicker's calendar do, and the options the colours IDS gives
// a selected day (active), a hovered form field (hovered) and disabled text (disabled).
const SuggestionListWrapper = styled.div`
  position: absolute;
  left: 0;
  right: 0;
  z-index: var(--IDS-Z-FLOATING);
  min-width: 20rem;
  overflow: hidden;
  border: 0.0625rem solid var(--ids-color-surface-border-elevated-1);
  border-radius: var(--IDS-BORDER-RADIUS-MEDIUM);
  box-shadow: var(--IDS-BOX-SHADOW-ELEVATED-2);
  background-color: var(--ids-color-surface-background-elevated-1);
  color: var(--ids-color-surface-text-on-elevated-1);
`

const SuggestionList = styled.ul`
  list-style-type: none;
  text-align: left;
  max-height: 17.5rem;
  overflow-y: auto;
  scroll-behavior: smooth;
  padding: 5px 0;

  .active {
    background-color: var(--ids-color-interactive-background-default);
    color: var(--ids-color-interactive-text-on-default);
  }

  .hovered {
    background-color: var(--ids-color-form-background-hover);
  }

  .disabled {
    color: var(--ids-color-interactive-text-disabled);
    cursor: not-allowed !important;
  }
`
const SuggestionListItem = styled.li`
  padding: 3px 20px;
  cursor: pointer;
`

const MoreResultsListItem = styled.div`
  padding: 7px 20px;
  font-style: italic;
  color: var(--ids-color-surface-text-subtle-on-elevated-1);
  border-bottom: 0.0625rem solid var(--ids-color-surface-border-elevated-1);
  cursor: auto;
`

const Typeahead = React.forwardRef<HTMLInputElement, Props>(
  ({ suggestions, onSuggestionSelected, onClose, onChange, onBlur, onKeyDown, onClick, moreResults, getItemText, ...props }, ref) => {
    const [cursor, setCursor] = useState(-1)
    const [hovered, setHovered] = useState<number>(-1)
    const typeaheadList = useRef<null | HTMLUListElement>(null)
    const [open, setOpen] = useState(false)

    const handleClose = useCallback(() => {
      setHovered(-1)
      setOpen(false)
      onClose && onClose()
    }, [onClose])

    const onSelect = useCallback(
      (suggestion: Suggestion) => {
        if (!suggestion.disabled) {
          onSuggestionSelected(suggestion.label)
          setHovered(-1)
          setOpen(false)
        }
      },
      [onSuggestionSelected]
    )

    useEffect(() => {
      setCursor(suggestions.length > 0 ? 0 : -1)
    }, [open, suggestions])

    const scrollToItem = useCallback((index: number) => {
      const element = typeaheadList.current
      if (index >= 0 && element != null && element.children[index] != null) {
        element.children[index].scrollIntoView({ behavior: 'smooth', block: 'nearest', inline: 'nearest' })
      }
    }, [])

    const handleKeyDown: KeyboardEventHandler = useCallback(
      (event) => {
        if (open && suggestions.length > 0) {
          switch (event.key) {
            case 'ArrowDown': {
              if (suggestions.some((val) => !val.disabled)) {
                let index = suggestions.findIndex(({ disabled }, index) => index >= (cursor + 1) % suggestions.length && !disabled)
                if (index === -1) {
                  index = suggestions.findIndex(({ disabled }) => !disabled, 0)
                }
                setCursor(index)
                scrollToItem(index)
              }
              event.preventDefault()
              break
            }
            case 'ArrowUp': {
              if (suggestions.some((val) => !val.disabled)) {
                let index = -1
                const startIndex = cursor <= 0 ? suggestions.length - 1 : cursor - 1
                for (let i = startIndex; i >= 0; i--) {
                  if (!suggestions[i].disabled) {
                    index = i
                    break
                  }
                }
                if (index === -1) {
                  for (let i = suggestions.length - 1; i > startIndex; i--) {
                    if (!suggestions[i].disabled) {
                      index = i
                      break
                    }
                  }
                }
                if (index !== -1) {
                  setCursor(index)
                  scrollToItem(index)
                }
              }
              event.preventDefault()
              break
            }
            case 'Tab':
            case 'Enter':
              if (suggestions.length >= cursor && cursor >= 0) {
                suggestions[cursor] && onSelect(suggestions[cursor])
              }
              event.preventDefault()
              break
            case 'Escape':
              handleClose()
              break
          }
        }
      },
      [cursor, handleClose, onSelect, open, scrollToItem, suggestions]
    )

    const updateHovered = (i: number) => {
      setHovered(i)
      setCursor(i)
    }

    const getItemClassName = (item: Suggestion, index: number) => {
      const isCursor = index === cursor
      const isHoverDifferentFromCursor = cursor >= 0 && hovered === index && hovered !== cursor
      if (item.disabled) {
        return 'disabled'
      } else if (isHoverDifferentFromCursor) {
        return 'hovered'
      } else if (isCursor) {
        return 'active'
      }
    }

    return (
      <Root>
        <TextInput
          ref={ref}
          onClick={(evt) => {
            setOpen(true)
            onClick && onClick(evt)
          }}
          onChange={(evt) => {
            setOpen(true)
            onChange && onChange(evt)
          }}
          onBlur={(evt) => {
            handleClose()
            onBlur && onBlur(evt)
          }}
          onKeyDown={(evt) => {
            handleKeyDown(evt)
            onKeyDown && onKeyDown(evt)
          }}
          arial-activedescendant={cursor >= 0 && open ? `typeahead-list-option-${cursor}` : undefined}
          {...props}
        />
        {open && suggestions.length > 0 && (
          <SuggestionListWrapper
            // A press in the panel, its scrollbar and the note included, keeps focus on the input, whose blur would close the list
            onMouseDown={(event) => event.preventDefault()}
          >
            {moreResults && (
              <MoreResultsListItem>Det finns fler träffar än vad som kan visas i listan, förfina sökningen.</MoreResultsListItem>
            )}
            <SuggestionList data-testid={`${props['data-testid'] ?? 'typeahead'}-list`} ref={typeaheadList}>
              {suggestions.map((item, index) => (
                <SuggestionListItem
                  data-testid={`${props['data-testid'] ?? 'typeahead'}-list-option-${index}`}
                  key={item.label}
                  role="option"
                  title={item.title ?? 'unknown-title'}
                  className={getItemClassName(item, index)}
                  onMouseDown={() => onSelect(item)}
                  onMouseEnter={() => updateHovered(index)}
                  onMouseLeave={() => setHovered(-1)}
                  dangerouslySetInnerHTML={sanitizeText(getItemText ? getItemText(item.label, props.value) : item.label)}
                />
              ))}
            </SuggestionList>
          </SuggestionListWrapper>
        )}
      </Root>
    )
  }
)

export default Typeahead
