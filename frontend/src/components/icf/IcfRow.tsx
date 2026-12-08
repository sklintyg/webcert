import { useState } from 'react'
import styled from 'styled-components'
import type { IcfCode } from '../../types'
import Checkbox from '../Inputs/Checkbox'

const TitleWrapper = styled.div`
  display: flex;
  justify-content: space-between;
`

// IDS's link on a button
const ShowMoreButton = styled.button.attrs({ className: 'ids-link' })`
  background: none;
  border: none;
  padding: 0;
`

interface Props {
  icfCode: IcfCode
  checked: boolean
  onCodeAdd: (icfCodeToAdd: string) => void
  onCodeRemove: (icfCodeToRemove: string) => void
  parentId: string
}

const IcfRow = ({ icfCode, checked, onCodeAdd, onCodeRemove }: Props) => {
  const [displayDescription, setDisplayDescription] = useState(false)

  const handleCheckbox: React.ChangeEventHandler<HTMLInputElement> = (event) => {
    if (event.target.checked) {
      onCodeAdd(event.target.value)
    } else {
      onCodeRemove(event.target.value)
    }
  }

  return (
    <div className="ids-pb-4 ids-pl-1 ids-pr-1">
      <TitleWrapper>
        <Checkbox
          id={icfCode.title}
          onChange={handleCheckbox}
          label={icfCode.title}
          checked={checked}
          value={icfCode.title}
        />
        <ShowMoreButton onClick={() => setDisplayDescription(!displayDescription)} data-testid={`${icfCode.title}-showmore`}>
          {displayDescription ? 'Visa mindre' : 'Visa mer'}
        </ShowMoreButton>
      </TitleWrapper>
      {displayDescription && (
        <>
          <p>{icfCode.description}</p>
          {icfCode.includes && (
            <>
              <strong className="ids-mt-2">Innefattar</strong>
              <p>{icfCode.includes}</p>
            </>
          )}
        </>
      )}
    </div>
  )
}

export default IcfRow
