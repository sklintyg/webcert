import { useParams } from 'react-router-dom'
import CommonLayout from '../components/commonLayout/CommonLayout'
import WebcertHeader from '../components/header/WebcertHeader'
import ExpandableTableRow from '../components/Table/ExpandableTableRow'
import SimpleTable from '../components/Table/SimpleTable'
import ModalBase from '../components/utils/Modal/ModalBase'
import { useAppSelector } from '../store/store'
import { getCareProviders, getSelectUnitHeading } from '../store/user/userSelectors'
import type { CareUnit, Unit } from '../types'

function getUnitResumeUrl(certificateId: string, unit: CareUnit | Unit) {
  return `/visa/intyg/${certificateId}/resume?enhet=${unit.unitId}`
}

function SelectUnitRow({ unit, certificateId }: { unit: CareUnit | Unit; certificateId: string }) {
  return (
    <tr key={unit.unitId}>
      <td>
        <a href={getUnitResumeUrl(certificateId, unit)}>{unit.unitName}</a>
      </td>
    </tr>
  )
}

export function SelectUnitPage() {
  const { certificateId } = useParams<{ certificateId: string }>()
  const modalTitle = useAppSelector(getSelectUnitHeading)
  const careProviders = useAppSelector(getCareProviders)

  if (!certificateId) {
    return null
  }

  return (
    <CommonLayout header={<WebcertHeader variant="noUser" />}>
      <ModalBase
        maxWidth="55rem"
        title={modalTitle}
        open={true}
        focusTrap={false}
        content={
          <>
            {careProviders.map((careProvider) => (
              <SimpleTable
                key={careProvider.id}
                headings={[
                  {
                    title: careProvider.missingSubscription ? `${careProvider.name} (Abonnemang saknas)` : careProvider.name,
                    adjustCellToText: false,
                  },
                ]}
              >
                {careProvider.careUnits.map((careUnit) =>
                  careUnit.units.length > 0 ? (
                    <ExpandableTableRow
                      key={careUnit.unitId}
                      rowContent={[careUnit.unitName]}
                      id={careUnit.unitId}
                      handleClick={() => {
                        window.location.replace(getUnitResumeUrl(certificateId, careUnit))
                      }}
                      disabled={false}
                    >
                      {careUnit.units.map((unit) => (
                        <SelectUnitRow key={unit.unitId} certificateId={certificateId} unit={unit} />
                      ))}
                    </ExpandableTableRow>
                  ) : (
                    <SelectUnitRow key={careUnit.unitId} certificateId={certificateId} unit={careUnit} />
                  )
                )}
              </SimpleTable>
            ))}
          </>
        }
        handleClose={() => {
          throw new Error('Function not implemented.')
        }}
        buttons={undefined}
        closeOnBackdropClick={false}
      />
    </CommonLayout>
  )
}
