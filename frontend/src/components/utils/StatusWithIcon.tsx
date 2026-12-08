import type { ReactNode } from 'react'
import styled from 'styled-components'
import { ArrowLeftIcon, AttentionIcon } from '../../images'
import CheckIcon from '../../images/CheckIcon'

const Wrapper = styled.div`
  display: flex;
  align-items: center;

  .statusContent > a,
  .statusContent > button {
    font-size: 0.875rem;
    line-height: 1.25rem;
  }
`

interface Props {
  icon?: 'CheckIcon' | 'ErrorOutlineIcon' | 'ArrowLeft'
  additionalWrapperStyles?: string
  additionalTextStyles?: string
  isModal?: boolean
  children: ReactNode
}

const StatusWithIcon = ({ isModal, icon, children, additionalWrapperStyles, additionalTextStyles }: Props) => {
  const getIcon = (icon: Props['icon']) => {
    switch (icon) {
      case 'CheckIcon':
        return <CheckIcon />
      case 'ErrorOutlineIcon':
        return <AttentionIcon className={additionalTextStyles} />
      case 'ArrowLeft':
        return <ArrowLeftIcon className={additionalTextStyles} />
      case undefined:
        return null
    }
  }

  return (
    <Wrapper className={`status ${additionalWrapperStyles}`}>
      {icon && getIcon(icon)}
      <div className={`ids-ml-2 statusContent ${isModal ? '' : 'ids-small'} ${additionalTextStyles}`}>
        {children}
      </div>
    </Wrapper>
  )
}

export default StatusWithIcon
