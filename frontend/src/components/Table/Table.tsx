import '@inera/ids-design/components/data-table/data-table.css'
import { forwardRef } from 'react'

interface Props extends React.HTMLAttributes<HTMLTableElement> {
  children?: React.ReactNode
}

export const Table = forwardRef<HTMLTableElement, Props>(({ children, ...props }, ref) => (
  <table className="ids-data-table" ref={ref} {...props}>
    {children}
  </table>
))
