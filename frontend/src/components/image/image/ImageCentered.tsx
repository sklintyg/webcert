import type { ReactNode } from 'react'
import styled from 'styled-components'

const EmptyWrapper = styled.div`
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px;
  height: 100%;
  overflow-y: 100%;
`

interface Props {
  imgSrc: string
  alt: string
  width?: number
  children: ReactNode
}

const ImageCentered = ({ imgSrc, alt, width, children }: Props) => {
  return (
    <EmptyWrapper>
      <img className="ids-mt-6 ids-mb-2" src={imgSrc} alt={alt} width={width} />
      {children}
    </EmptyWrapper>
  )
}

export default ImageCentered
