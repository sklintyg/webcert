import type { ReactNode } from 'react'
import { useState } from 'react'
import Icon from '../../../components/image/image/Icon'
import { Accordion } from '../../../components/utils/Accordion'
import type { ConfigAccordion } from '../../../types'

interface Props {
  accordion: ConfigAccordion
  icon?: string
  open: boolean
  children: ReactNode
}

// accordion.css colours only an h1–h6 headline; the span label takes the same colour, and its hover colour while the
// toggle is hovered, so label and chevron match.
// Tailwind reads an underscore in an arbitrary value as a space, so the token's are escaped.
const labelClasses = String.raw`ids-heading-xs text-[color:var(--IDS-ACCORDION\_\_HEADLINE-COLOR)] group-hover:text-[color:var(--IDS-ACCORDION\_\_HEADLINE-HOVER-COLOR)]`

/**
 * A question's free text behind IDS's accordion, "Visa fritextfältet" while closed and "Dölj fritextfältet" while
 * open. It starts open when `open` is set on the first render and keeps its own state after that. A set icon renders
 * before it, outside its button, since the icon's tooltip makes it focusable.
 */
const QuestionAccordion = ({ accordion, icon, children, open }: Props) => {
  const [expanded, setExpanded] = useState(open)

  return (
    <>
      {icon && <Icon iconType={icon} includeTooltip={true} />}
      <Accordion
        headline={<span className={labelClasses}>{expanded ? accordion.closeText : accordion.openText}</span>}
        headlineSize="xs"
        expanded={expanded}
        onExpandedChange={setExpanded}
      >
        {accordion.header && <h4 className="ids-small">{accordion.header}</h4>}
        {children}
      </Accordion>
    </>
  )
}

export default QuestionAccordion
