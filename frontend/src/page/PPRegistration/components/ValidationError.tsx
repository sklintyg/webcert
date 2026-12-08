import { IDSErrorMessage } from '@inera/ids-react'
import type { ReactNode } from 'react'
import { hasNoChildren } from '../../../commonComponents'

/**
 * A field's first validation message in `IDSErrorMessage` from `@inera/ids-react`, as
 * `InvalidPersonIdMessage`. The alert is the message's text, inside IDS's text element, so that it is
 * announced without IDS's icon.
 */
export function ValidationError({ children }: { children: ReactNode }) {
  if (hasNoChildren(children)) {
    return null
  }

  return (
    <IDSErrorMessage show>
      <span role="alert">{Array.isArray(children) ? children[0] : children}</span>
    </IDSErrorMessage>
  )
}
