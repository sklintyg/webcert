import { isEqual } from 'lodash-es'
import React from 'react'
import styled from 'styled-components'
import { QuestionCircle } from '../../images'
import { getOriginalIcd10Codes } from '../../store/icf/icfSelectors'
import { useAppSelector } from '../../store/store'
import type { Icd10Code, IcfCode } from '../../types'
import IcfRow from './IcfRow'

// the group's heading, its diagnoses in body weight (Figma 413:8868)
const IcdWrapper = styled.div`
  margin: 0 0 var(--ids-8);
`

interface Props {
  icd10Codes: Icd10Code[]
  icfCodes: IcfCode[]
  icfCodeValues?: string[]
  onAddCode: (icfCodeToAdd: string) => void
  onRemoveCode: (icfCodeToRemove: string) => void
  parentId: string
}

const IcfCategory = ({ icd10Codes, icfCodes, icfCodeValues, onAddCode, onRemoveCode, parentId }: Props) => {
  const originalIcd10Codes = useAppSelector(getOriginalIcd10Codes, isEqual)

  const getChecked = (icfCode: string, icfCodeValues?: string[]): boolean => {
    if (!icfCodeValues) return false

    return icfCodeValues.some((code) => code === icfCode)
  }

  const isOriginalIcd10Code = (icd10Code: string) => {
    return originalIcd10Codes.some((code: string) => code === icd10Code)
  }

  const getIcfTitles = () => {
    return (
      <IcdWrapper>
        {icd10Codes.map((code, i) => {
          return (
            <React.Fragment key={i}>
              <span className="ids-mr-1">
                {code.title}{' '}
                {!isOriginalIcd10Code(code.code) && (
                  <QuestionCircle
                    tooltip={`Det ICF-stöd som visas är för koden ${code.code} - ${code.title}`}
                    testId={'originalWarningIcf'}
                    tabIndex={0}
                  />
                )}
              </span>
              {icd10Codes.length > 1 && i + 1 !== icd10Codes.length && <span className="ids-mr-1"> |</span>}
            </React.Fragment>
          )
        })}
      </IcdWrapper>
    )
  }

  const getIcfRows = () => {
    return icfCodes.map((icfCode, i) => (
      <IcfRow
        parentId={parentId}
        checked={getChecked(icfCode.title, icfCodeValues)}
        key={i}
        icfCode={icfCode}
        onCodeAdd={onAddCode}
        onCodeRemove={onRemoveCode}
      />
    ))
  }

  return (
    <>
      {getIcfTitles()}
      <div>{getIcfRows()}</div>
    </>
  )
}

export default IcfCategory
