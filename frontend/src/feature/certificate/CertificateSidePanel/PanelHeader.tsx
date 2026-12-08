interface Props {
  description: string
  /** The heading's id, for a region that takes its name from the heading by `aria-labelledby`. */
  id?: string
}

/**
 * A side panel tab's heading, an h2: Heading S over a 1 px rule in the IDS border colour, inside the
 * panel body's 20 px side padding.
 */
const PanelHeader = ({ description, id }: Props) => {
  return (
    <div className="sticky bottom-0 ids-px-5 ids-pt-3">
      <h2 id={id} className="ids-heading-s ids-py-4 border-0 border-b border-solid border-neutral-40">
        {description}
      </h2>
    </div>
  )
}

export default PanelHeader
