import type { ReactNode } from 'react'
import styled from 'styled-components'
import Spinner from '../utils/Spinner'
import { Table } from './Table'
import { TableBody } from './TableBody'
import { TableCell } from './TableCell'
import { TableHeader } from './TableHeader'
import { TableRow } from './TableRow'

interface Headings {
  title: string
  adjustCellToText: boolean
}

interface Props {
  caption?: string
  headings: Headings[]
  isLoadingContent?: boolean
  children: ReactNode
}

const Caption = styled.caption`
  border-top: 0px !important;
`

const NoWrap = styled(TableCell)`
  width: 1%;
  white-space: nowrap;
`

const SimpleTable = ({ isLoadingContent, caption, children, headings }: Props) => {
  return (
    <Table>
      <TableHeader>
        <TableRow>
          {headings.map((heading, index) => {
            if (heading.adjustCellToText) {
              return <NoWrap key={index}>{heading.title}</NoWrap>
            }

            return <TableCell key={index}>{heading.title}</TableCell>
          })}
        </TableRow>
      </TableHeader>
      {caption && <Caption>{caption}</Caption>}
      <TableBody>
        {!isLoadingContent && <>{children}</>}
        {isLoadingContent && (
          <TableRow>
            <TableCell>
              <Spinner className={'ids-mt-3'} />
            </TableCell>
          </TableRow>
        )}
      </TableBody>
    </Table>
  )
}

export default SimpleTable
