import { forwardRef } from 'react'
import { classNames } from '../utils/classNames'

/**
 * `secondary`, `block`, `sBlock` and `mBlock` are kept in the signature, unused, until
 * `LinkButton` moves to IDS React: its callers use it as a text link, so it renders the IDS link.
 */
interface LinkButtonProps {
  secondary?: boolean
  block?: boolean
  sBlock?: boolean
  mBlock?: boolean
}

export const LinkButton = forwardRef<HTMLAnchorElement, React.HTMLProps<HTMLAnchorElement> & LinkButtonProps>(
  ({ secondary: _secondary, block: _block, sBlock: _sBlock, mBlock: _mBlock, children, className, ...props }, ref) => (
    <a ref={ref} {...props} className={classNames('ids-link', className ?? false)}>
      {children}
    </a>
  )
)

LinkButton.displayName = 'LinkButton'
