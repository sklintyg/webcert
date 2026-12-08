import classnames from 'classnames'
import type { ReactNode } from 'react'
import { useEffect, useRef, useState } from 'react'
import styled from 'styled-components'
import CertificateDeletedModal from '../../feature/certificate/RemovedCertificate/CertificateDeletedModal'
import { WebcertFooter } from '../footer/WebcertFooter'
import { DatePickerBoundryContext } from '../Inputs/DatePickerCustom/DatePickerBoundryContext'

const Root = styled.div`
  height: 100vh;
  display: flex;
  flex-direction: column;
`

const Content = styled.div`
  overflow: auto;
  flex-grow: 1;
`

const NoFlexGrow = styled.div`
  flex-grow: 0;
`

interface Props {
  header?: React.ReactNode
  subHeader?: React.ReactNode
  noPadding?: boolean
  /** No footer, and the content stays a block rather than a flex column */
  noFooter?: boolean
  /**
   * The children fill the height of the scrolling content themselves, as the certificate page's columns do, and are not boxed: the
   * footer's layout grows only the box, so a page with a side panel passes `noFooter`
   */
  hasSidePanel?: boolean
  children: ReactNode
}

const CommonLayout = ({ header, subHeader, children, hasSidePanel = false, noPadding = false, noFooter = false }: Props) => {
  const contentRef = useRef<HTMLDivElement>(null)
  const [boundryRef, setBoundryRef] = useState<React.RefObject<HTMLElement>>()
  const hasFooter = !noFooter

  useEffect(() => {
    setBoundryRef(contentRef)
  }, [contentRef])

  return (
    <DatePickerBoundryContext.Provider value={boundryRef}>
      <Root className="ids-bg-2">
        {header && <NoFlexGrow>{header}</NoFlexGrow>}
        {subHeader && <NoFlexGrow>{subHeader}</NoFlexGrow>}
        {/* The header's skip link moves focus here */}
        <Content
          ref={contentRef}
          id="content"
          tabIndex={-1}
          className={classnames({ 'wc-container': hasSidePanel, 'popper-boundry': true, 'flex flex-col': hasFooter })}
        >
          <CertificateDeletedModal />
          {hasSidePanel ? (
            children
          ) : (
            <div className={classnames('wc-container', { 'ids-pt-5 ids-pb-5': !noPadding, 'shrink-0 grow': hasFooter })}>{children}</div>
          )}
          {/* Inside the scrolling content, so the footer scrolls with the page rather than taking viewport height; the content is then a
              flex column whose page box grows, so the footer meets the bottom of a short page, and neither shrinks, so it never
              squeezes them */}
          {hasFooter && (
            <div className="shrink-0">
              <WebcertFooter />
            </div>
          )}
        </Content>
      </Root>
    </DatePickerBoundryContext.Provider>
  )
}

export default CommonLayout
