import { isEqual } from 'lodash-es'
import { useEffect, useId, useState } from 'react'
import { useDispatch } from 'react-redux'
import { useDeepCompareEffect } from '../../hooks/useDeepCompareEffect'
import { useAppSelector } from '../../store/store'
import { getCertificateTypes, getPatients, updateCreateCertificate } from '../../store/welcome/welcomeActions'
import type { CertificateType, CreateCertificate } from '../../store/welcome/welcomeReducer'
import { getAvailableCertificateTypes, getAvailablePatients, getCreateCertificate } from '../../store/welcome/welcomeSelectors'
import Dropdown from '../Inputs/Dropdown'
import { FieldLabel } from '../Inputs/FieldLabel'
import TextInput from '../Inputs/TextInput'
import { WelcomeCertificateTypeSelect } from './WelcomeCertificateTypeSelect'
import { WelcomeFilterChips } from './WelcomeFilterChips'
import { fillTypeLabel, issuerOf, issuers, statusLabel, versionLabel } from './welcomeCertificateTypeLabels'

type IssuerChip = 'Alla' | (typeof issuers)[number]

const modifiedPatientId = (patientId: string) => {
  if (patientId.length <= 8) {
    return patientId
  } else if (patientId.includes('-')) {
    return patientId.substring(0, 13)
  } else {
    return `${patientId.substring(0, 8)}-${patientId.substring(8, 12)}`
  }
}

/** The new certificate of the type given, at its latest version, its first status and its first fill type. */
const withType = (createCertificate: CreateCertificate, type: CertificateType): CreateCertificate => ({
  ...createCertificate,
  certificateType: type.internalType,
  certificateTypeVersion: type.versions.at(-1) ?? '',
  fillType: type.fillType[0],
  status: type.statuses[0],
})

/**
 * A new certificate: the patient, the type chosen in a select that the issuer chip filters, and its version,
 * status and fill type. The type chosen is always one the chip lists: a chip that leaves it out chooses that issuer's
 * first type, in the order the types come; "Alla" leaves it chosen. Only an issuer with a type loaded has a chip, so a chip
 * always has a type to choose; while the types load, "Alla" is the only chip, and the type and its fields are disabled.
 */
const WelcomeCertificateTypes = () => {
  const certificateTypes = useAppSelector(getAvailableCertificateTypes())
  const patients = useAppSelector(getAvailablePatients())
  const createCertificate = useAppSelector(getCreateCertificate())
  const dispatch = useDispatch()
  const [issuer, setIssuer] = useState<IssuerChip>('Alla')
  const id = useId()

  useEffect(() => {
    dispatch(getPatients())
    dispatch(getCertificateTypes())
  }, [dispatch])

  useDeepCompareEffect(() => {
    if (!certificateTypes) {
      return
    }

    const currentType = certificateTypes.find((t) => t.internalType === createCertificate.certificateType)
    if (!currentType) {
      return
    }

    const model = { ...createCertificate }

    if (model.certificateTypeVersion === '') model.certificateTypeVersion = currentType.versions.at(-1) ?? ''
    if (model.fillType === '') model.fillType = currentType.fillType[0]
    if (model.status === '') model.status = currentType.statuses[0]
    if (model.patientId === '' && patients?.length > 0) model.patientId = patients[0].personId.id

    if (!isEqual(model, createCertificate)) {
      dispatch(updateCreateCertificate(model))
    }
  }, [certificateTypes, createCertificate, dispatch, patients])

  const currentType = certificateTypes?.find((type) => type.internalType === createCertificate.certificateType)
  const listedTypes = certificateTypes?.filter((type) => issuer === 'Alla' || issuerOf(type) === issuer) ?? null
  const issuerChips: IssuerChip[] = ['Alla', ...issuers.filter((chip) => certificateTypes?.some((type) => issuerOf(type) === chip))]

  const handleIssuerChange = (chip: IssuerChip) => {
    setIssuer(chip)
    const firstOfIssuer = chip === 'Alla' ? undefined : certificateTypes?.find((type) => issuerOf(type) === chip)
    if (firstOfIssuer && (!currentType || issuerOf(currentType) !== chip)) {
      dispatch(updateCreateCertificate(withType(createCertificate, firstOfIssuer)))
    }
  }

  const handleTypeChange = (type: CertificateType) => {
    dispatch(updateCreateCertificate(withType(createCertificate, type)))
  }

  const handlePatientChange: React.ChangeEventHandler<HTMLSelectElement> = (event) => {
    dispatch(updateCreateCertificate({ ...createCertificate, patientId: event.currentTarget.value }))
  }

  const handlePatientIdChange: React.ChangeEventHandler<HTMLInputElement> = (event) => {
    const patientId = event.currentTarget.value.replace('-', '').substring(0, 12)
    dispatch(updateCreateCertificate({ ...createCertificate, patientId }))
  }

  const handleVersionChange: React.ChangeEventHandler<HTMLSelectElement> = (event) => {
    dispatch(updateCreateCertificate({ ...createCertificate, certificateTypeVersion: event.currentTarget.value }))
  }

  const handleStatusChange: React.ChangeEventHandler<HTMLSelectElement> = (event) => {
    const updatedCreateCertificate = { ...createCertificate, status: event.currentTarget.value }
    if (event.currentTarget.value === 'SIGNED' && updatedCreateCertificate.fillType === 'EMPTY' && currentType) {
      updatedCreateCertificate.fillType = currentType.fillType.at(-1) ?? ''
    }
    dispatch(updateCreateCertificate(updatedCreateCertificate))
  }

  const handleFilltypeChange: React.ChangeEventHandler<HTMLSelectElement> = (event) => {
    const updatedCreateCertificate = { ...createCertificate, fillType: event.currentTarget.value }
    if (event.currentTarget.value === 'EMPTY' && updatedCreateCertificate.status === 'SIGNED' && currentType) {
      updatedCreateCertificate.status = currentType.statuses[0]
    }
    dispatch(updateCreateCertificate(updatedCreateCertificate))
  }

  return (
    <div className="flex flex-col gap-4">
      <h3 className="ids-heading-s m-0">Patient</h3>
      <div className="grid gap-4 sm:grid-cols-2">
        <Dropdown label="Namn" id={`${id}-patient`} value={createCertificate.patientId} fullWidth onChange={handlePatientChange}>
          {patients.map((patient) => (
            <option key={patient.personId.id} value={patient.personId.id}>
              {patient.fullName}
            </option>
          ))}
        </Dropdown>
        <TextInput
          label="Personnummer"
          type="text"
          id={`${id}-patientId`}
          value={modifiedPatientId(createCertificate.patientId)}
          onChange={handlePatientIdChange}
          limit={13}
          autoComplete="on"
        />
      </div>
      <div className="flex flex-col gap-2">
        <FieldLabel id={`${id}-type`} labelId={`${id}-type-label`} label="Intygstyp" />
        <WelcomeFilterChips legend="Utfärdare" options={issuerChips} value={issuer} onChange={handleIssuerChange} />
        <WelcomeCertificateTypeSelect
          id={`${id}-type`}
          labelId={`${id}-type-label`}
          types={listedTypes}
          value={createCertificate.certificateType}
          onChoose={handleTypeChange}
        />
      </div>
      <div className="grid gap-4 sm:grid-cols-3">
        <Dropdown
          label="Version"
          id={`${id}-version`}
          value={createCertificate.certificateTypeVersion}
          fullWidth
          disabled={!currentType}
          onChange={handleVersionChange}
        >
          {currentType?.versions.map((version) => (
            <option key={version} value={version}>
              {versionLabel(version, currentType.versions)}
            </option>
          ))}
        </Dropdown>
        <Dropdown
          label="Status"
          id={`${id}-status`}
          value={createCertificate.status}
          fullWidth
          disabled={!currentType}
          onChange={handleStatusChange}
        >
          {currentType?.statuses.map((status) => (
            <option key={status} value={status}>
              {statusLabel(status)}
            </option>
          ))}
        </Dropdown>
        <Dropdown
          label="Ifyllnad"
          id={`${id}-fillType`}
          value={createCertificate.fillType}
          fullWidth
          disabled={!currentType}
          onChange={handleFilltypeChange}
        >
          {currentType?.fillType.map((fillType) => (
            <option key={fillType} value={fillType}>
              {fillTypeLabel(fillType)}
            </option>
          ))}
        </Dropdown>
      </div>
    </div>
  )
}

export default WelcomeCertificateTypes
