import { useEffect, useState } from 'react'
import { useDispatch } from 'react-redux'
import { useNavigate } from 'react-router-dom'
import styled from 'styled-components'
import { IDSCard } from '../../commonComponents'
import { updateCreatedCertificateId } from '../../store/certificate/certificateActions'
import { getCertificateId } from '../../store/certificate/certificateSelectors'
import { getCertificateTypes } from '../../store/patient/patientActions'
import { getActivePatient, selectCertificateTypes } from '../../store/patient/patientSelectors'
import { useAppSelector } from '../../store/store'
import { setUserPreference } from '../../store/user/userActions'
import { getUserPreference } from '../../store/user/userSelectors'
import { selectIsLoadingInitialState } from '../../store/utils/utilsSelectors'
import Spinner from '../utils/Spinner'
import { CertificateListRow } from './CertificateListRow'

const sortByFavorite = (a: boolean, b: boolean): number => {
  if (a > b) {
    return -1
  } else if (a < b) {
    return 1
  } else {
    return 0
  }
}

/**
 * The list scrolls inside the card. `overflow-y: auto` clips at the box's edge, and IDS draws a
 * focus ring 0.25rem outside a control (a 0.125rem outline at a 0.125rem offset), so `ids-p-1`
 * keeps the ring of a row's star and "Skapa intyg" button inside the box. Tab and Shift+Tab scroll
 * the focused control to the box's edge, past that padding, so `scroll-py-1` keeps the same 0.25rem
 * free at the top and bottom when focus scrolls the list.
 */
const ScrollBox = styled.div`
  max-height: 20rem;
  overflow-y: auto;
`

export function CertificateList() {
  const certificateId = useAppSelector(getCertificateId())
  const userPreferences = useAppSelector(getUserPreference('wc.favoritIntyg'))
  const certificateTypes = useAppSelector(selectCertificateTypes)
  const patient = useAppSelector(getActivePatient)
  const isLoadingInitialState = useAppSelector(selectIsLoadingInitialState)

  const [favorites, setFavorites] = useState<string[]>([])

  const dispatch = useDispatch()
  const navigate = useNavigate()

  const handlePreferenceClick = (id: string) => {
    let updatedFavorites = []

    if (favorites.includes(id)) {
      updatedFavorites = favorites.filter((f) => f !== id)
    } else {
      updatedFavorites = [...favorites, id]
    }

    setFavorites(updatedFavorites)
    dispatch(setUserPreference({ key: 'wc.favoritIntyg', value: JSON.stringify(updatedFavorites) }))
  }

  useEffect(() => {
    if (patient) {
      dispatch(getCertificateTypes(patient.personId.id))
    }
  }, [dispatch, patient])

  useEffect(() => {
    if (userPreferences) {
      setFavorites([...JSON.parse(userPreferences)])
    }
  }, [userPreferences])

  useEffect(() => {
    if (certificateId) {
      dispatch(updateCreatedCertificateId(''))
      navigate(`/certificate/${certificateId}`)
    }
  }, [certificateId, dispatch, navigate])

  return (
    <div>
      <h2 className="ids-heading-m ids-mb-5">Skapa intyg</h2>
      {isLoadingInitialState ? (
        <Spinner />
      ) : (
        <IDSCard>
          <ScrollBox className="ids-scrollbar ids-p-1 scroll-py-1">
            {[...certificateTypes]
              .sort(({ id: a }, { id: b }) => sortByFavorite(favorites.includes(a), favorites.includes(b)))
              .map(({ label, detailedDescription, id, issuerTypeId, links, message, confirmationModal, modalLink }) => {
                return (
                  <CertificateListRow
                    modalLink={modalLink}
                    certificateName={label}
                    certificateInfo={detailedDescription}
                    id={id}
                    issuerTypeId={issuerTypeId}
                    favorite={favorites.includes(id)}
                    preferenceClick={handlePreferenceClick}
                    message={message}
                    key={id}
                    patient={patient}
                    links={links ?? []}
                    confirmationModal={confirmationModal}
                  />
                )
              })}
          </ScrollBox>
        </IDSCard>
      )}
    </div>
  )
}
