import type { ReactNode } from 'react'
import { IDSCard } from '../../../commonComponents'

export function PPFieldset({ children }: { children: ReactNode }) {
  return (
    <IDSCard className="ids-mb-5">
      <div className="flex flex-col gap-3">{children}</div>
    </IDSCard>
  )
}
