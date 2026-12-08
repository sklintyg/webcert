import type { ReactNode } from 'react'

interface Props {
  content: ReactNode
}

/** A side panel tab's header with content of its own, on the panel body's padding (Figma 7:9226) over a rule in the IDS border colour. */
const PanelHeaderCustomized = ({ content }: Props) => {
  return (
    <div className="sticky bottom-0 flex justify-between ids-px-5 ids-py-3 border-0 border-b border-solid border-neutral-40 bg-white">
      {content}
    </div>
  )
}

export default PanelHeaderCustomized
