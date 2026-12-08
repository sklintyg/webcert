import type { KeyboardEvent } from 'react'
import { useEffect, useRef, useState } from 'react'
import styled from 'styled-components'
import type { CertificateType } from '../../store/welcome/welcomeReducer'
import { idsSelectClasses } from '../Inputs/Dropdown'
import { isTypeAheadMatch } from './welcomeCertificateTypeLabels'

/** How long a pause between keys ends a type-ahead query, as a native select's does. */
const TYPE_AHEAD_PAUSE_MS = 500

// A native select cannot put the code on the right of a row, so the closed select is a button drawn as a select. The
// panel takes the surface Typeahead.tsx's list does, and its rows the colours Typeahead gives a hovered and an active row.
const Panel = styled.ul`
  position: absolute;
  top: calc(100% + 0.25rem);
  left: 0;
  right: 0;
  z-index: var(--IDS-Z-FLOATING);
  max-height: 20rem;
  margin: 0;
  padding: 0;
  overflow-y: auto;
  list-style: none;
  border: 0.0625rem solid var(--ids-color-surface-border-elevated-1);
  border-radius: var(--IDS-BORDER-RADIUS-MEDIUM);
  box-shadow: var(--IDS-BOX-SHADOW-ELEVATED-2);
  background-color: var(--ids-color-surface-background-elevated-1);
  color: var(--ids-color-surface-text-on-elevated-1);

  [role='option'] {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 1rem;
    padding: 0.625rem 0.75rem;
    cursor: pointer;
  }

  [role='option'] .code {
    flex-shrink: 0;
    font-size: var(--welcome-code-font-size);
    color: var(--ids-color-surface-text-subtle-on-elevated-1);
  }

  [role='option']:hover {
    background-color: var(--ids-color-form-background-hover);
  }

  [role='option'][aria-selected='true'],
  [role='option'][aria-selected='true'] .code {
    background-color: var(--ids-color-interactive-background-default);
    color: var(--ids-color-interactive-text-on-default);
  }
`

/**
 * A native select's type-ahead: each key typed joins the query, a pause of half a second starts a new one, and `onFind`
 * gets the index of the first type the query finds, or -1.
 */
function useTypeAhead(listed: readonly CertificateType[], onFind: (index: number) => void) {
  const query = useRef('')
  const timer = useRef<ReturnType<typeof setTimeout>>()

  useEffect(() => () => clearTimeout(timer.current), [])

  const clear = () => {
    clearTimeout(timer.current)
    query.current = ''
  }

  const type = (key: string) => {
    clearTimeout(timer.current)
    query.current += key
    timer.current = setTimeout(() => {
      query.current = ''
    }, TYPE_AHEAD_PAUSE_MS)
    onFind(listed.findIndex((certificateType) => isTypeAheadMatch(certificateType, query.current)))
  }

  /** Whether a query is under way, so that a space joins it rather than opening or choosing. */
  const isTyping = () => query.current !== ''

  return { type, clear, isTyping }
}

export type WelcomeCertificateTypeSelectProps = {
  id: string
  /** The id of the label outside, which names the select and its list. */
  labelId: string
  /** The types to choose among, in the order they are listed; null while they load. */
  types: CertificateType[] | null
  /** The internal type of the type chosen. */
  value: string
  onChoose: (type: CertificateType) => void
}

/**
 * The certificate type, chosen in a select that cannot be typed in: the WAI-ARIA "select-only combobox" pattern, a
 * button with the role combobox and a listbox of the types, each row the name on the left and the code on the right.
 * Typing while it has focus finds the first type whose code holds what was typed, spaces and case ignored, or whose name
 * starts with it, as a native select's type-ahead does. While the types load it is disabled; with no type to list it
 * opens no list.
 */
export function WelcomeCertificateTypeSelect({ id, labelId, types, value, onChoose }: Readonly<WelcomeCertificateTypeSelectProps>) {
  const [open, setOpen] = useState(false)
  const [active, setActive] = useState(-1)

  const listed = types ?? []
  const chosen = listed.find((type) => type.internalType === value)
  const isOpen = open && listed.length > 0
  const listboxId = `${id}-listbox`
  const optionId = (type: CertificateType) => `${id}-option-${type.internalType}`
  const activeId = isOpen && active >= 0 && active < listed.length ? optionId(listed[active]) : undefined
  const last = listed.length - 1

  useEffect(() => {
    if (activeId) {
      document.getElementById(activeId)?.scrollIntoView({ block: 'nearest' })
    }
  }, [activeId])

  const openAt = (index: number) => {
    setOpen(true)
    setActive(index)
  }

  const chosenIndex = () =>
    Math.max(
      0,
      listed.findIndex((type) => type.internalType === value)
    )

  const typeAhead = useTypeAhead(listed, (match) => {
    if (match >= 0) {
      openAt(match)
    } else if (!isOpen) {
      openAt(chosenIndex())
    }
  })

  const close = () => {
    setOpen(false)
    setActive(-1)
    typeAhead.clear()
  }

  const choose = (type: CertificateType) => {
    onChoose(type)
    close()
  }

  // The option each moving key makes active once the list is open.
  const moves: Readonly<Record<string, () => number>> = {
    ArrowDown: () => (isOpen ? Math.min(active + 1, last) : chosenIndex()),
    ArrowUp: () => (isOpen ? Math.max(active - 1, 0) : chosenIndex()),
    Home: () => 0,
    End: () => last,
  }

  const handleKeyDown = (event: KeyboardEvent<HTMLButtonElement>) => {
    const isPrintable = event.key.length === 1 && !event.ctrlKey && !event.metaKey && !event.altKey
    if (isPrintable && (event.key !== ' ' || typeAhead.isTyping())) {
      event.preventDefault()
      typeAhead.type(event.key)
      return
    }
    const move = moves[event.key]
    if (move) {
      event.preventDefault()
      openAt(move())
      return
    }
    switch (event.key) {
      case 'Enter':
      case ' ':
        // The button would otherwise click, which toggles the list.
        event.preventDefault()
        if (!isOpen) {
          openAt(chosenIndex())
        } else if (activeId) {
          choose(listed[active])
        }
        break
      case 'Escape':
        if (isOpen) {
          event.preventDefault()
          close()
        }
        break
    }
  }

  return (
    <div className="relative">
      <div className={idsSelectClasses.root}>
        <div className={idsSelectClasses.wrapper}>
          <button
            id={id}
            type="button"
            role="combobox"
            className={idsSelectClasses.control}
            aria-labelledby={labelId}
            aria-haspopup="listbox"
            aria-expanded={isOpen}
            aria-controls={isOpen ? listboxId : undefined}
            aria-activedescendant={activeId}
            disabled={types === null}
            onClick={() => (isOpen ? close() : openAt(chosenIndex()))}
            onKeyDown={handleKeyDown}
            onBlur={close}
          >
            {types === null ? 'Hämtar intygstyper…' : chosen?.name ?? 'Välj intygstyp'}
          </button>
        </div>
      </div>
      {isOpen && (
        // A press in the list would take the focus from the button, and close the list before the click chooses.
        <Panel id={listboxId} role="listbox" aria-labelledby={labelId} onMouseDown={(event) => event.preventDefault()}>
          {listed.map((type, index) => (
            <li key={type.internalType} id={optionId(type)} role="option" aria-selected={index === active} onClick={() => choose(type)}>
              <span>{type.name}</span>
              {type.type && <span className="code">{type.type}</span>}
            </li>
          ))}
        </Panel>
      )}
    </div>
  )
}
