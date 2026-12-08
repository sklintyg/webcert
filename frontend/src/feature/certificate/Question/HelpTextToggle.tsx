import type { ReactNode } from 'react'
import { useState } from 'react'
import styled from 'styled-components'
import { Text } from '../../../components/utils/Text'
import { QuestionCircleIcon } from '../../../images/QuestionCircleIcon'
import { sanitizeText } from '../../../utils'

// The help-text button, the 20 px "?" that QuestionCircle shows too, in the interactive text colour on no background
// until hovered, when it takes the interactive background as IDS's buttons do. The icon is drawn in currentColor, so
// the hover can turn it light. IDS 9.6.1's round icon button, `ids-button ids-button--icon`, is 36 px with
// `!important` sizes, so this one is styled here.
const HelpButton = styled.button`
  display: inline-flex;
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
  width: var(--ids-20);
  height: var(--ids-20);
  padding: 0;
  border: none;
  border-radius: 50%;
  background: none;
  color: var(--ids-color-interactive-text-default);
  cursor: pointer;

  &:hover {
    background-color: var(--ids-color-interactive-background-hover);
    color: var(--ids-color-interactive-text-on-hover);
  }

  /* IDS's focus outline for every button stays; only its square corners are put back to round. */
  &&:focus-visible {
    border-radius: 50%;
  }
`

// The heading and its button align at the top, and the button is centred on the heading's first line,
// not on the heading's box, which carries the heading's margin and, when it wraps, its other lines: its
// block margins are half the line less its 20 px, so it takes the line's height in the row. The line is
// Heading XS's or small text's, or, for a category's h3, Heading S's.
const HeadingRow = styled.div`
  display: flex;
  align-items: flex-start;

  & > ${HelpButton} {
    margin-top: calc((var(--ids-font-line-height-heading-xs) - var(--ids-20)) / 2);
    margin-bottom: calc((var(--ids-font-line-height-heading-xs) - var(--ids-20)) / 2);
  }

  &:has(h3) > ${HelpButton} {
    margin-top: calc((var(--ids-font-line-height-heading-s) - var(--ids-20)) / 2);
    margin-bottom: calc((var(--ids-font-line-height-heading-s) - var(--ids-20)) / 2);
  }
`

// Figma 144:7374's box: at most 137 px high, then it scrolls.
const HelpText = styled(Text)`
  max-height: 8.5625rem;
`

type HelpTextToggleProps = {
  id: string
  heading: ReactNode
  description: string
  /** false leaves out the divider under the open text, for a caller that draws one of its own there */
  divider?: boolean
}

/**
 * A heading with a "?" button after it, which opens and closes the help text below the
 * heading. The text stays in the DOM, `hidden` while closed, with the divider under it only while open
 * (unless `divider` is false), and the button names it by `aria-controls`. It renders no heading of its own.
 */
export function HelpTextToggle({ id, heading, description, divider = true }: Readonly<HelpTextToggleProps>) {
  const [open, setOpen] = useState(false)

  return (
    <>
      <HeadingRow>
        {heading}
        <HelpButton
          type="button"
          className="ids-ml-2"
          aria-label="Visa hjälptext"
          aria-expanded={open}
          aria-controls={id}
          onClick={() => setOpen((isOpen) => !isOpen)}
        >
          <QuestionCircleIcon style={{ width: '100%', height: '100%', verticalAlign: 'top' }} />
        </HelpButton>
      </HeadingRow>
      <HelpText id={id} hidden={!open} className="ids-body ids-scrollbar ids-mt-3" dangerouslySetInnerHTML={sanitizeText(description)} />
      {open && divider && <hr className="ids-divider ids-my-3" />}
    </>
  )
}
