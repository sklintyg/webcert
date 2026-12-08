interface Props {
  title: string
  description: string
}

const ListHeader = ({ title, description }: Props) => {
  return (
    <div>
      {/* The heading, the description under it, the divider 20 below, the content 20 below that. */}
      <div className="wc-container ids-pt-5">
        <div className="ids-pb-5">
          <h1 className="ids-heading-m">{title}</h1>
          <p className="ids-body ids-mt-3">{description}</p>
        </div>
        <div className="ids-divider" />
      </div>
    </div>
  )
}

export default ListHeader
