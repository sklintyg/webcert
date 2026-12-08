import '@inera/ids-design/components/accordion/accordion.css'
import classNames from 'classnames'
import type { ReactNode } from 'react'
import { useEffect, useId, useRef, useState } from 'react'

type HeadlineSize = 'm' | 's' | 'xs'

// Each size's classes in full, so a grep against accordion.css finds every one.
const sizeClasses: Record<HeadlineSize, { button: string; headline: string }> = {
  m: { button: 'ids-accordion__button--m', headline: 'ids-accordion__headline--m' },
  s: { button: 'ids-accordion__button--s', headline: 'ids-accordion__headline--s' },
  xs: { button: 'ids-accordion__button--xs', headline: 'ids-accordion__headline--xs' },
}

type AccordionProps = {
  headline: ReactNode
  headlineSize?: HeadlineSize
  expanded: boolean
  onExpandedChange: (expanded: boolean) => void
  noBorder?: boolean
  children: ReactNode
  className?: string
}

/**
 * IDS 9.6.1's accordion, written from `@inera/ids-react`'s `accordion-base.js` and `accordion.js`, its props shaped
 * like `IDSAccordion`'s in its controlled form: the caller holds the open state. Inside an `.ids-card` it is lean, as
 * `IDSAccordion` makes it. The headline's parts are spans where IDS has divs, since a button takes phrasing content
 * only; IDS's CSS gives each its display. The content is a `section` named by the headline where IDS has a `div` with an
 * explicit `region` role: the same role, implicit, for SonarQube's rule against the explicit one.
 */
export function Accordion({ headline, headlineSize = 'm', expanded, onExpandedChange, noBorder = false, children, className }: Readonly<AccordionProps>) {
  const id = useId()
  const headlineId = `accordion-header-${id}`
  const contentId = `accordion-content-${id}`
  const rootRef = useRef<HTMLDivElement>(null)
  const [lean, setLean] = useState(false)

  // The card around it is in the DOM only after the first render.
  useEffect(() => {
    setLean(rootRef.current?.closest('.ids-card') != null)
  }, [])

  return (
    <div
      ref={rootRef}
      className={classNames(
        'ids-accordion',
        { 'ids-accordion--expanded': expanded, 'ids-accordion--lean': lean, 'ids-accordion--no-border': noBorder },
        className
      )}
    >
      {/* `group` lets a headline that is not an h1–h6, which accordion.css colours on hover, take the hover colour too. */}
      <button
        type="button"
        className={classNames('ids-accordion__button group', sizeClasses[headlineSize].button)}
        aria-expanded={expanded}
        aria-controls={contentId}
        onClick={() => onExpandedChange(!expanded)}
      >
        <span
          id={headlineId}
          className={classNames('ids-accordion__headline ids-accordion__headline-1', sizeClasses[headlineSize].headline, {
            'ids-accordion__headline--expanded': expanded,
          })}
        >
          <span className="ids-accordion__headline-icon" aria-hidden="true" />
          <span className="ids-accordion__headline-content">
            <span className="ids-accordion__headline-text">{headline}</span>
          </span>
        </span>
      </button>
      <section id={contentId} aria-labelledby={headlineId} aria-hidden={!expanded} className="ids-accordion__content">
        {children}
      </section>
    </div>
  )
}
