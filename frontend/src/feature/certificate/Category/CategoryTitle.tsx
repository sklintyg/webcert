import type { ReactNode } from 'react'

interface Props {
  titleId?: string
  children: ReactNode
}

const CategoryTitle = ({ titleId, children }: Props) => {
  return (
    <h2 id={titleId} className="ids-heading-s">
      {children}
    </h2>
  )
}

export default CategoryTitle
