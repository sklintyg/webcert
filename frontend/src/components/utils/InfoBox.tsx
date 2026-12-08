import '@inera/ids-design/components/alert/alert.css'
import type { ReactNode } from 'react'
import styled from 'styled-components'
import { classNames } from '../../commonComponents/utils/classNames'
import protectedPersonIcon from '../../images/lock-closed.svg'
import deceasedIcon from '../../images/warning.svg'
import { getFilter } from '../../utils/getFilters'

// In the place of IDS's `ids-alert__content-icon`, at the legacy alert's icon size, as the alert keeps its compact size.
const Img = styled.img<{ filter: string }>`
  filter: ${(props) => props.filter};
  float: inline-start;
  flex-shrink: 0;
  width: 1.2rem;
  height: 1.2rem;
  margin-right: 0.5rem;
`

interface Props {
  type: 'info' | 'error' | 'success' | 'observe' | 'protected_person' | 'deceased'
  additionalStyles?: string
  additionalWrapperStyles?: string
  squared?: boolean
  activateIconWrap?: boolean
  children: ReactNode
}

const variants: Record<Props['type'], string> = {
  info: 'ids-alert--info',
  error: 'ids-alert--error',
  success: 'ids-alert--success',
  observe: 'ids-alert--attention',
  protected_person: 'ids-alert--info',
  deceased: 'ids-alert--info',
}

const images: Partial<Record<Props['type'], string>> = {
  protected_person: protectedPersonIcon,
  deceased: deceasedIcon,
}

/**
 * The alert in CSS only, written from `@inera/ids-design` 9.6.1's `alert` and shaped like the compact
 * alert `@inera/ids-react`'s `IDSAlert` renders: the icon and the text in `ids-alert__content`, no
 * headline. It has no role, as `IDSAlert` with `noRole`: a role would make every notice a live region
 * that screen readers announce. A protected person and a deceased one, which IDS has no variant for,
 * are the info alert with their own image in place of IDS's glyph. `squared` and `activateIconWrap`
 * are Tailwind classes, which outrank IDS's rules: the corners square, and the content a block, so the
 * text wraps under the floated icon. Every type keeps the legacy alert's compact size by Tailwind classes
 * too, in place of IDS's larger padding, radius and text: 4 by 8 px padding, 10 px corners, 14 px text
 * on a 23 px line. `squared` takes `rounded-none` in place of the 10 px corners, not beside them, since
 * the arbitrary value would outrank it.
 */
const InfoBox = ({ type, children, additionalStyles, squared, additionalWrapperStyles, activateIconWrap }: Props) => {
  const image = images[type]

  return (
    <div
      className={classNames(
        'ids-alert',
        variants[type],
        'ids-alert--compact',
        'px-2 py-1',
        squared ? 'rounded-none' : 'rounded-[10px]',
        additionalStyles
      )}
    >
      <div className={classNames('ids-alert__content', 'text-sm', activateIconWrap && 'block', additionalWrapperStyles)}>
        {image ? (
          <Img src={image} alt="" filter={getFilter('grey-500')} />
        ) : (
          <span className="ids-alert__content-icon" aria-hidden="true" />
        )}
        <span className="ids-alert__content-text leading-[23px]">{children}</span>
      </div>
    </div>
  )
}

export default InfoBox
