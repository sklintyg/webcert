import type { ReactNode } from 'react'
import { classNames } from '../../../../commonComponents'

interface Props {
  additionalStyles?: string
  children: ReactNode
}

/** A side panel tab's footer, kept at the bottom of the panel, on IDS's alternative surface. */
const SidePanelFooter = ({ children, additionalStyles }: Props) => {
  return (
    <div
      className={classNames(
        'sticky bottom-0 ids-px-5 ids-py-3 border border-solid border-neutral-40 bg-[color:var(--ids-color-surface-background-alternative)] text-[color:var(--ids-color-surface-text-on-alternative)]',
        additionalStyles
      )}
    >
      <div className="flex items-center">{children}</div>
    </div>
  )
}

export default SidePanelFooter
